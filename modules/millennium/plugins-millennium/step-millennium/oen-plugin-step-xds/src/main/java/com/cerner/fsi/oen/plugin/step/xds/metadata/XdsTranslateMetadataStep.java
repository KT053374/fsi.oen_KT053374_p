package com.cerner.fsi.oen.plugin.step.xds.metadata;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.bind.JAXBElement;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.common.codes.uid.CodeUIDAssistant;
import com.cerner.fsi.common.constants.datamap.SiCodeSetEnum;
import com.cerner.fsi.common.dataaccess.SiContributorSystemDataAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiContributorSystem;
import com.cerner.fsi.common.hl7.util.HL7v2ParseUtility;
import com.cerner.fsi.oen.external.schema.common.util.RimSchemaUtils;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlAcknowledgmentReceivedEvent;
import com.cerner.fsi.xds.common.metadata.XDSAuthor;
import com.cerner.fsi.xds.common.metadata.XDSCode;
import com.cerner.fsi.xds.common.metadata.XDSParentDocRelation;
import com.cerner.fsi.xds.common.metadata.XDSParentDocRelation.XDSParentDocRelationType;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSMetadataCodeTranslator;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSMetadataCodeTranslatorFactory;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry.DocumentState;
import com.cerner.mid.core.ContributorSystemMID;
import com.cerner.system.code.Code;
import com.cerner.system.code.CodeUID;
import com.cerner.system.code.Codes;

import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryResponse;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.AssociationType1;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ClassificationType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExternalIdentifierType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExtrinsicObjectType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.IdentifiableType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.RegistryObjectListType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.SlotType1;

@HandledEventTypes(EbXmlAcknowledgmentReceivedEvent.class)
public class XdsTranslateMetadataStep extends BaseStep implements XdsMessageHeaderConstants, XdsEbXmlSchemaConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsTranslateMetadataStep.class);

   private static final String XDS_METADATA_CODE_TRANSLATOR_FACTORY_NAME = "xdsMetadataCodeTranslatorFactory";

   private final MillenniumSupport millenniumSupport = new MillenniumSupport();

   private volatile SiContributorSystemDataAccessManager siContributorSystemDataAccessManager;

   private volatile XDSMetadataCodeTranslatorFactory xdsMetadataCodeTranslatorFactory;

   private final Map<String, XDSMetadataCodeTranslator> xdsMetadataCodeTranslators = new ConcurrentHashMap<String, XDSMetadataCodeTranslator>();

   private volatile Collection<CodeUID> filterOuputContentTypeCodeUids;

   @Property
   private volatile List<String> filterOutputContentTypes;

   @Property
   private volatile boolean filterDocumentsFromSendingOrg = true;

   public XdsTranslateMetadataStep()
   {
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      translate(event, event.getMessageContext());
   }

   private void translate(OpenEngineEvent event, MessageContext messageContext) throws OpenEngineException, InterruptedException
   {
      JAXBElement<?> ebXml = null;
      try
      {
         ebXml = messageContext.getMessagePayload().getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }

      if (ebXml == null || ebXml.getValue() == null || !(ebXml.getValue() instanceof AdhocQueryResponse))
      {
         throw new XdsTranslateMetadataException(XdsTranslateMetadataException.ERROR_MNEMONIC_DOC_META_TRLT_INVLD,
                 OenXdsStepI18n.get("oen.step.xds.translate_metadata.err.invalid_class", ebXml != null ? ebXml.getValue() : null), messageContext);

      }

      final RegistryObjectListType registryObjectList = ((AdhocQueryResponse) ebXml.getValue()).getRegistryObjectList();

      // Group the registry object list identifiable types into separate collections of extrinsic
      // objects and associations.
      final Collection<ExtrinsicObjectType> extrinsicObjects = new LinkedList<ExtrinsicObjectType>();
      final Collection<AssociationType1> associations = new LinkedList<AssociationType1>();
      groupIdentifiableTypes(registryObjectList.getIdentifiable(), extrinsicObjects, associations);

      final Map<String, List<XDSParentDocRelation>> parentDocRelations = new HashMap<String, List<XDSParentDocRelation>>(
            associations.size());
      for (AssociationType1 association : associations)
      {
         XDSParentDocRelationType parentDocRelationType = XDSParentDocRelationType.valueOfUrn(association.getAssociationType());
         String sourceObject = association.getSourceObject();
         if (parentDocRelationType != null && sourceObject != null)
         {
            XDSParentDocRelation parentDocRelation = new XDSParentDocRelation();
            parentDocRelation.setParentDocId(association.getTargetObject());
            parentDocRelation.setRelationType(parentDocRelationType);

            List<XDSParentDocRelation> parentDocRelationsPerSource = parentDocRelations.get(sourceObject);
            if (parentDocRelationsPerSource == null)
            {
               parentDocRelationsPerSource = new LinkedList<XDSParentDocRelation>();
               parentDocRelations.put(sourceObject, parentDocRelationsPerSource);
            }
            parentDocRelationsPerSource.add(parentDocRelation);
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[parentDocRelations = " + parentDocRelations + "]");
      }

      List<XDSRetrievedDocumentEntry> retrievedDocumentEntries = new ArrayList<XDSRetrievedDocumentEntry>(extrinsicObjects.size());
      for (ExtrinsicObjectType extrinsicObject : extrinsicObjects)
      {
         XDSRetrievedDocumentEntry retrievedDocumentEntry = translateXDSRetreivedDocumentEntry(event, extrinsicObject,
               messageContext);

         List<XDSParentDocRelation> parentDocRelationsPerSource = parentDocRelations.get(extrinsicObject.getId());
         if (parentDocRelationsPerSource != null)
         {
            for (XDSParentDocRelation parentDocRelation : parentDocRelationsPerSource)
            {
               if (XDSParentDocRelationType.REPLACE.equals(parentDocRelation.getRelationType()))
               {
                  retrievedDocumentEntry.setParentDocumentRelationship(parentDocRelation);
                  break;
               }
            }
         }

         retrievedDocumentEntries.add(retrievedDocumentEntry);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[retrievedDocumentEntries = " + retrievedDocumentEntries + "]");
      }

      retrievedDocumentEntries.removeAll(filterRetrievedDocumentEntries(event, messageContext.getMessageHeaders(),
            retrievedDocumentEntries));

      messageContext.getMessageExchange()
            .getMessageHeaders()
            .append(MESSAGE_HEADER_XDS_RETRIEVED_DOCUMENT_ENTRIES,
                  retrievedDocumentEntries.toArray(new XDSRetrievedDocumentEntry[0]));

      for (XDSRetrievedDocumentEntry retrievedDocumentEntry : retrievedDocumentEntries)
      {
         retrievedDocumentEntry.setState(DocumentState.TRANSLATED);
         getStepManager(event).submitEvent(new XdsMetadataTranslatedEvent(messageContext, retrievedDocumentEntry));
      }

   }

   private static void groupIdentifiableTypes(Collection<JAXBElement<? extends IdentifiableType>> identifiables,
         final Collection<ExtrinsicObjectType> extrinsicObjects, Collection<AssociationType1> associations)
   {
      for (JAXBElement<? extends IdentifiableType> identifiableElement : identifiables)
      {
         IdentifiableType identifiable = identifiableElement.getValue();

         if (identifiable instanceof ExtrinsicObjectType)
         {
            extrinsicObjects.add((ExtrinsicObjectType) identifiable);
         }
         else if (identifiable instanceof AssociationType1)
         {
            associations.add((AssociationType1) identifiable);
         }
      }
   }

   private XDSRetrievedDocumentEntry translateXDSRetreivedDocumentEntry(final OpenEngineEvent event,
         final ExtrinsicObjectType extrinsicObject, final MessageContext messageContext) throws XdsTranslateMetadataException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final XDSRetrievedDocumentEntry retrievedDocumentEntry = new XDSRetrievedDocumentEntry();

      retrievedDocumentEntry.setEntryUUID(extrinsicObject.getId());
      retrievedDocumentEntry.setObjectType(extrinsicObject.getObjectType());
      retrievedDocumentEntry.setAvailabilityStatus(extrinsicObject.getStatus());
      retrievedDocumentEntry.setHomeCommunityId(extrinsicObject.getHome());
      retrievedDocumentEntry.setMimeType(extrinsicObject.getMimeType());

      Number personId = (Number) messageHeaders.get(MESSAGE_HEADER_PERSON_ID);
      if (personId != null)
      {
         retrievedDocumentEntry.setPersonId(personId.longValue());
      }

      String language = null;

      for (final SlotType1 slot : extrinsicObject.getSlot())
      {
         final String name = slot.getName();
         final List<String> values = slot.getValueList().getValue();
         if (values.size() == 0)
         {
            continue;
         }

         if (RimSlotConstants.DOCUMENT_ENTRY_REPOSITORY_UNIQUE_ID_NAME.equals(name))
         {
            retrievedDocumentEntry.setRepositoryUniqueId(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_CREATION_TIME_NAME.equals(name))
         {
            retrievedDocumentEntry.setCreationTime(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_HASH_NAME.equals(name))
         {
            retrievedDocumentEntry.setHash(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_SIZE_NAME.equals(name))
         {
            try
            {
               retrievedDocumentEntry.setSize(Integer.valueOf(values.get(0)));
            }
            catch (NumberFormatException e)
            {
               log.warn(OenXdsStepI18n.get("oen.step.xds.translate_metadata.warn.size_value_empty", e));
            }
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_LANGUAGE_CODE_NAME.equals(name))
         {
            language = values.get(0);
            retrievedDocumentEntry.setLanguageCode(createMetaDataCodeFromSlot(event, slot));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_LEGAL_AUTHENTICATOR_NAME.equals(name))
         {
            retrievedDocumentEntry.setLegalAuthenticator(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_SERVICE_START_TIME_NAME.equals(name))
         {
            retrievedDocumentEntry.setServiceStartTime(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_SERVICE_STOP_TIME_NAME.equals(name))
         {
            retrievedDocumentEntry.setServiceStopTime(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_SOURCE_PATIENT_ID_NAME.equals(name))
         {
            retrievedDocumentEntry.setSourcePatientId(values.get(0));
         }
         else if (RimSlotConstants.DOCUMENT_ENTRY_SOURCE_PATIENT_INFO_NAME.equals(name))
         {
            retrievedDocumentEntry.setSourcePatientInfoPids(values);
         }
      }

      retrievedDocumentEntry.setDocumentTitle(RimSchemaUtils.getInternationalStringValue(extrinsicObject.getName(), language));

      retrievedDocumentEntry.setDocumentComments(RimSchemaUtils.getInternationalStringValue(extrinsicObject.getDescription(),
            language));

      retrievedDocumentEntry.setClassCode(createEmptyMetaDataCode());
      retrievedDocumentEntry.setFormatCode(createEmptyMetaDataCode());
      retrievedDocumentEntry.setHealthCareFacilityTypeCode(createEmptyMetaDataCode());
      retrievedDocumentEntry.setPracticeSettingCode(createEmptyMetaDataCode());
      retrievedDocumentEntry.setTypeCode(createEmptyMetaDataCode());

      for (final ClassificationType classification : extrinsicObject.getClassification())
      {
         final String classificationScheme = classification.getClassificationScheme();

         if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_CLASS_CODE.equals(classificationScheme))
         {
            retrievedDocumentEntry.setClassCode(createMetaDataCodeFromClassification(event, classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_FORMAT_CODE.equals(classificationScheme))
         {
            retrievedDocumentEntry.setFormatCode(createMetaDataCodeFromClassification(event, classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_HEALTH_CARE_FACILITY_TYPE_CODE.equals(classificationScheme))
         {
            retrievedDocumentEntry.setHealthCareFacilityTypeCode(createMetaDataCodeFromClassification(event, classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_PRACTICE_SETTING_CODE.equals(classificationScheme))
         {
            retrievedDocumentEntry.setPracticeSettingCode(createMetaDataCodeFromClassification(event, classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_CONFIDENTIALITY_CODE.equals(classificationScheme))
         {
            retrievedDocumentEntry.getConfidentialityCodes().add(createMetaDataCodeFromClassification(event, classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_TYPE_CODE.equals(classificationScheme))
         {
            retrievedDocumentEntry.setTypeCode(createMetaDataCodeFromClassification(event, classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_AUTHOR.equals(classificationScheme))
         {
            retrievedDocumentEntry.getAuthors().add(createAuthor(classification));
         }
         else if (RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_EVENT_CODE_LIST.equals(classificationScheme))
         {
            retrievedDocumentEntry.getEventCodeList().add(createMetaDataCodeFromClassification(event, classification));
         }
      }

      for (ExternalIdentifierType externalIdentifier : extrinsicObject.getExternalIdentifier())
      {
         String identificationScheme = externalIdentifier.getIdentificationScheme();

         if (RimExternalIdentifierConstants.DOCUMENT_ENTRY_UNIQUE_ID.equals(identificationScheme))
         {
            retrievedDocumentEntry.setUniqueId(externalIdentifier.getValue());
         }
         else if (RimExternalIdentifierConstants.DOCUMENT_ENTRY_PATIENT_ID.equals(identificationScheme))
         {
            retrievedDocumentEntry.setPatientId(externalIdentifier.getValue());
         }
      }

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);
      if (siXdocQueryPersonReltnId != null)
      {
         retrievedDocumentEntry.setSiXdocQueryPersonReltnId(siXdocQueryPersonReltnId.longValue());
      }

      translateRetrievedDocumentEntryCodes(event, messageHeaders, retrievedDocumentEntry);

      return retrievedDocumentEntry;
   }

   private XDSCode createMetaDataCodeFromSlot(final OpenEngineEvent event, final SlotType1 slot)
   {
      final XDSCode metaDataCode = new XDSCode();
      metaDataCode.setCodeDisplayName(slot.getName());

      if (slot.getValueList().getValue().size() == 0)
      {
         return metaDataCode;
      }

      String slotValue = slot.getValueList().getValue().get(0);
      metaDataCode.setExternalCode(slotValue);

      return metaDataCode;
   }

   private XDSCode createMetaDataCodeFromClassification(final OpenEngineEvent event, final ClassificationType classification)
   {
      final XDSCode metaDataCode = new XDSCode();
      metaDataCode.setExternalCode(classification.getNodeRepresentation());
      metaDataCode.setCodeDisplayName(RimSchemaUtils.getInternationalStringValue(classification.getName()));

      for (final SlotType1 slot : classification.getSlot())
      {
         String name = slot.getName();
         List<String> values = slot.getValueList().getValue();

         if (values.size() == 0)
         {
            continue;
         }

         if (RimSlotConstants.CODING_SCHEME_NAME.equals(name))
         {
            metaDataCode.setExternalCodeScheme(values.get(0));
         }
      }

      return metaDataCode;
   }

   private static XDSCode createEmptyMetaDataCode()
   {
      XDSCode metaDataCode = new XDSCode();
      return metaDataCode;
   }

   private static XDSAuthor createAuthor(ClassificationType classification)
   {
      final XDSAuthor author = new XDSAuthor();

      for (final SlotType1 slot : classification.getSlot())
      {
         final String name = slot.getName();
         final List<String> values = slot.getValueList().getValue();

         if (values.size() == 0)
         {
            continue;
         }

         if (RimSlotConstants.AUTHOR_PERSON_NAME.equals(name))
         {
            author.setAuthorPerson(values.get(0));
         }
         else if (RimSlotConstants.AUTHOR_INSTITUTION_NAME.equals(name))
         {
            author.setAuthorInstitutions(values);
         }
         else if (RimSlotConstants.AUTHOR_SPECIALITY_NAME.equals(name))
         {
            author.setAuthorSpecialties(values);
         }
         else if (RimSlotConstants.AUTHOR_ROLE_NAME.equals(name))
         {
            author.setAuthorRoles(values);
         }
      }

      return author;
   }

   private void translateRetrievedDocumentEntryCodes(OpenEngineEvent event, MessageHeaders messageHeaders,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      XDSMetadataCodeTranslator xdsMetadataCodeTranslator = getXdsMetadataCodeTranslator(event, messageHeaders);
      xdsMetadataCodeTranslator.translateRetrievedDocumentEntry(retrievedDocumentEntry);

      if (retrievedDocumentEntry.getTypeCode().getInternalCode() == null)
      {
         Number defaultTypeCode = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_DEFAULT_TYPE_CODE);
         if (defaultTypeCode != null)
         {
            retrievedDocumentEntry.getTypeCode().setInternalCode(
                  CodeUIDAssistant.newCodeUID(millenniumSupport.getDomain(event.getOenContext()), defaultTypeCode.doubleValue()));
         }
      }

      if (log.isWarnEnabled())
      {
         warnInboundAliasNotFound(retrievedDocumentEntry.getTypeCode());
         warnInboundAliasNotFound(retrievedDocumentEntry.getFormatCode());
      }

      // If there is no type code display name, get the internal, de-aliased type code display name.
      // The TypeCode display name is used to construct the metadata title.
      if (retrievedDocumentEntry.getTypeCode() != null
            && StringUtils.isBlank(retrievedDocumentEntry.getTypeCode().getCodeDisplayName()))
      {
         if (retrievedDocumentEntry.getTypeCode().getInternalCode() != null)
         {
            Code internalTypeCode = millenniumSupport.getCodeSystem(event.getOenContext()).getCode(
                  retrievedDocumentEntry.getTypeCode().getInternalCode().getValue());

            if (!StringUtils.isBlank(internalTypeCode.getDisplay()))
            {
               retrievedDocumentEntry.getTypeCode().setCodeDisplayName(internalTypeCode.getDisplay());
            }
         }

         // Use a blank display name if still no display found to serve as metadata title.
         if (StringUtils.isBlank(retrievedDocumentEntry.getTypeCode().getCodeDisplayName()))
         {
            retrievedDocumentEntry.getTypeCode().setCodeDisplayName("");
         }
      }
   }

   private void warnInboundAliasNotFound(XDSCode xdsCode)
   {
      // No attempt to find inbound aliases was made if external code not defined.
      if (xdsCode == null)
      {
         return;
      }

      assert xdsCode.getCodeType() != null : "XDS Code must have a code type defined.";

      if (xdsCode.getInternalCode() == null)
      {
         final long codeSet = xdsCode.getCodeType().codeSet.getCodeSet();

         log.warn(OenXdsStepI18n.get("oen.step.xds.translate_metadata.err.code_not_found", xdsCode.getExternalCode(),
               xdsCode.getExternalCodeScheme(), codeSet));
      }
   }

   private List<XDSRetrievedDocumentEntry> filterRetrievedDocumentEntries(OpenEngineEvent event, MessageHeaders messageHeaders,
         List<XDSRetrievedDocumentEntry> retrievedDocumentEntries)
   {
      List<XDSRetrievedDocumentEntry> filteredRetrievedDocumentEntries = new ArrayList<XDSRetrievedDocumentEntry>(
            retrievedDocumentEntries.size());

      Collection<CodeUID> filterCodeUIDs = getFilterOuputContentTypeCodeUids(event);
      boolean filterDocumentsFromSendingOrg = isFilterDocumentsFromSendingOrg();

      if (log.isTraceEnabled())
      {
         log.trace("[filterCodeUIDS = " + filterCodeUIDs + "], [filterDocumentsFromSendingOrg = " + filterDocumentsFromSendingOrg
               + "]");
      }

      for (XDSRetrievedDocumentEntry retrievedDocumentEntry : retrievedDocumentEntries)
      {
         // Filter by output content types.
         XDSCode formatCode = retrievedDocumentEntry.getFormatCode();
         if (formatCode != null && formatCode.getInternalCode() != null && filterCodeUIDs.contains(formatCode.getInternalCode()))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenXdsStepI18n.get("oen.step.xds.translate_metadata.filtering_by_format_code", formatCode,
                     retrievedDocumentEntry.getEntryUUID()));
            }

            filteredRetrievedDocumentEntries.add(retrievedDocumentEntry);
         }

         // Filter by author institution matching the sending org.
         if (filterDocumentsFromSendingOrg)
         {
            String sendingOrgOid = (String) messageHeaders.get(MESSAGE_HEADER_XDS_SENDING_ORG_OID);
            if (sendingOrgOid != null)
            {
               AUTHOR: for (XDSAuthor author : retrievedDocumentEntry.getAuthors())
               {
                  for (String authorInstitution : author.getAuthorInstitutions())
                  {
                     String[] xon = HL7v2ParseUtility.splitHl7v2Components(authorInstitution, 10);
                     if (sendingOrgOid.equals(xon[9]))
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenXdsStepI18n.get("oen.step.xds.translate_metadata.filtering_by_author_institution", xon[9],
                                 retrievedDocumentEntry.getEntryUUID()));
                        }

                        filteredRetrievedDocumentEntries.add(retrievedDocumentEntry);
                        break AUTHOR;
                     }
                  }
               }
            }
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[filteredRetrievedDocumentEntries = " + filteredRetrievedDocumentEntries + "]");
      }

      return filteredRetrievedDocumentEntries;
   }

   private synchronized SiContributorSystemDataAccessManager getSiContributorSystemDataAccessManager(OpenEngineEvent event)
   {
      if (siContributorSystemDataAccessManager == null)
      {
         siContributorSystemDataAccessManager = SiContributorSystemDataAccessManager.getManager(millenniumSupport.getDomain(event.getOenContext()));
      }
      return siContributorSystemDataAccessManager;
   }

   private synchronized XDSMetadataCodeTranslator getXdsMetadataCodeTranslator(OpenEngineEvent event, MessageHeaders messageHeaders)
   {
      final String affinityDomainOid = (String) messageHeaders.getRequired(MESSAGE_HEADER_XDS_AFFINITY_DOMAIN_OID);
      final Number contributorSystemCd = (Number) messageHeaders.getRequired(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE);

      XDSMetadataCodeTranslator xdsMetadataCodeTranslator = xdsMetadataCodeTranslators.get(affinityDomainOid);
      if (xdsMetadataCodeTranslator == null)
      {
         if (xdsMetadataCodeTranslatorFactory == null)
         {
            xdsMetadataCodeTranslatorFactory = event.getOenContext().getObject(XDSMetadataCodeTranslatorFactory.class,
                  XDS_METADATA_CODE_TRANSLATOR_FACTORY_NAME);
            if (xdsMetadataCodeTranslatorFactory == null)
            {
               throw new IllegalStateException("xdsMetadataCodeTranslatorFactory not set");
            }
         }

         Code affinityDomainContributorSource;

         SiContributorSystemDataAccessManager siContributorSystemDataAccessManager = getSiContributorSystemDataAccessManager(event);
         SiContributorSystem contributorSystem = siContributorSystemDataAccessManager.getContributorSystem(ContributorSystemMID.create(
               millenniumSupport.getDomain(event.getOenContext()), contributorSystemCd.longValue()));
         if (contributorSystem != null)
         {
            affinityDomainContributorSource = Codes.getCode(contributorSystem.getContributorSourceCd().getId());
         }
         else
         {
            affinityDomainContributorSource = null;
         }

         xdsMetadataCodeTranslator = xdsMetadataCodeTranslatorFactory.createXDSMetadataCodeTranslator(affinityDomainContributorSource);
         xdsMetadataCodeTranslators.put(affinityDomainOid, xdsMetadataCodeTranslator);
      }

      return xdsMetadataCodeTranslator;
   }

   private synchronized Collection<CodeUID> getFilterOuputContentTypeCodeUids(OpenEngineEvent event)
   {
      if (filterOuputContentTypeCodeUids == null)
      {
         filterOuputContentTypeCodeUids = new ArrayList<CodeUID>();

         List<String> filterFormatCodes = getFilterOuputContentTypes();
         if (filterFormatCodes != null)
         {
            for (String codeCdfMeaning : filterFormatCodes)
            {
               Code code = millenniumSupport.getCodeSet(event.getOenContext(), SiCodeSetEnum.OutputContentType_4002390.getCodeSet())
                     .getCode(codeCdfMeaning);
               if (code == null)
               {
                  if (log.isErrorEnabled())
                  {
                     log.error(OenXdsStepI18n.get("oen.step.xds.translate_metadata.err.unknown_output_content_type_code",
                           codeCdfMeaning));
                  }
               }
               else
               {
                  filterOuputContentTypeCodeUids.add(CodeUIDAssistant.newCodeUID(
                        millenniumSupport.getDomain(event.getOenContext()), code.getValueAsLong()));
               }
            }
         }
      }

      return filterOuputContentTypeCodeUids;
   }

   public List<String> getFilterOuputContentTypes()
   {
      return filterOutputContentTypes;
   }

   public void setFilterOutputContentTypes(List<String> filterOutputContentTypes)
   {
      this.filterOutputContentTypes = filterOutputContentTypes;
   }

   public boolean isFilterDocumentsFromSendingOrg()
   {
      return filterDocumentsFromSendingOrg;
   }

   public void setFilterDocumentsFromSendingOrg(boolean filterDocumentsFromSendingOrg)
   {
      this.filterDocumentsFromSendingOrg = filterDocumentsFromSendingOrg;
   }
}
