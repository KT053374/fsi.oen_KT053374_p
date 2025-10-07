/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import ihe.iti.xds_b._2007.ProvideAndRegisterDocumentSetRequestType;
import ihe.iti.xds_b._2007.ProvideAndRegisterDocumentSetRequestType.Document;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;

import oasis.names.tc.ebxml_regrep.xsd.lcm._3.SubmitObjectsRequest;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.AssociationType1;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ClassificationType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExtrinsicObjectType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.IdentifiableType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.RegistryObjectListType;

import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsSchemaUtils;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;
import com.cerner.fsi.xds.common.metadata.XDSAction;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSParentDocRelation;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
import com.cerner.fsi.oen.external.schema.common.util.RimSchemaUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsSubmissionSetTransformer extends BaseXdsTransformer<XDSSubmissionSet> implements XdsEbXmlSchemaConstants
{
   private final oasis.names.tc.ebxml_regrep.xsd.rim._3.ObjectFactory rimObjectFactory = new oasis.names.tc.ebxml_regrep.xsd.rim._3.ObjectFactory();

   private final ihe.iti.xds_b._2007.ObjectFactory iheObjectFactory = new ihe.iti.xds_b._2007.ObjectFactory();

   private static final QName QNAME_SUBMIT_OBJECTS_REQUEST = new QName(NAMESPACE_LCM, "SubmitObjectsRequest");

   public XdsSubmissionSetTransformer(XDSSubmissionSet submissionSet)
   {
      super(submissionSet);
   }

   @Override
   protected void doTransform(MessageContextTemplate messageContextTemplate) throws XdsTransformException
   {
      XDSSubmissionSet submissionSet = valueObject;

      setDocumentInfoIdsMessageExchangeHeader(messageContextTemplate, submissionSet);

      setSourcePatientIdentifierHL7v2CXs(messageContextTemplate, submissionSet);
      setPatientIdentifierHL7v2CXs(messageContextTemplate, submissionSet);

      // Derive ebXml registry submit object request message from XDS object.
      SubmitObjectsRequest submitObjectsRequest = createSubmitObjectsRequest(submissionSet);

      // Potentially wrap the ebXml in an XDS-specific element.
      JAXBElement<?> ebXml = wrapEbXml(submissionSet, submitObjectsRequest);

      try
      {
         messageContextTemplate.setMessagePayload(XmlMessagePayloadBuilder.createJAXBElementPayload(ebXml, JaxbContextCache.get()
               .getOrCreateJaxbContext(Arrays.asList(JAXB_CONTEXT_PATH), getClass().getClassLoader(), true), "UTF-8"));
      }
      catch (JAXBException e)
      {
         throw new RuntimeException(e);
      }
   }

   private void setDocumentInfoIdsMessageExchangeHeader(MessageContextTemplate messageContextTemplate,
         XDSSubmissionSet submissionSet)
   {
      MessageHeaders messageExchangeHeaders = messageContextTemplate.getMessageContext().getMessageExchange().getMessageHeaders();

      int documentEntrySize = submissionSet.getDocumentSet().size();
      Number[] siDocumentInfoIds = new Number[documentEntrySize];
      for (int i = 0; i < documentEntrySize; i++)
      {
         long siDocumentInfoId = submissionSet.getDocumentSet().get(i).getSiDocumentInfoId();
         if (siDocumentInfoId == 0)
         {
            throw new IllegalStateException(OenXdsStepI18n.get("oen.step.xds.err.no_si_doc_info_ids", submissionSet));
         }

         siDocumentInfoIds[i] = siDocumentInfoId;
      }

      messageExchangeHeaders.set(MESSAGE_HEADER_XDS_SI_DOCUMENT_INFO_IDS, siDocumentInfoIds);
   }

   private void setSourcePatientIdentifierHL7v2CXs(MessageContextTemplate messageContextTemplate, XDSSubmissionSet submissionSet)
         throws XdsTransformException
   {
      MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      String sourcePatientIdentifierCX = (String) messageHeaders.get(XdsPixManagerQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_SOURCE_PATIENT_IDENTIFIER_HL7V2_CX);

      if (sourcePatientIdentifierCX != null)
      {
         for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
         {
            if (documentEntry.getSourcePatientId() == null)
            {
               documentEntry.setSourcePatientId(sourcePatientIdentifierCX);
            }

            if (documentEntry.getSourcePatientInfo() != null)
            {
               if (documentEntry.getSourcePatientInfo().getPatientId() == null)
               {
                  documentEntry.getSourcePatientInfo().setPatientId("PID-3|" + sourcePatientIdentifierCX);
               }
            }
         }
      }
      else
      {
         if (submissionSet.getPatientId() == null)
         {
            throw new XdsTransformException(XdsTransformException.ERROR_MNEMONIC_DOC_META_NOPID,
                  messageContextTemplate.getMessageContext(), submissionSet);
         }

         for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
         {
            if (documentEntry.getPatientId() == null)
            {
               throw new XdsTransformException(XdsTransformException.ERROR_MNEMONIC_DOC_META_NOPID,
                     messageContextTemplate.getMessageContext(), submissionSet);
            }
         }
      }
   }

   private void setPatientIdentifierHL7v2CXs(MessageContextTemplate messageContextTemplate, XDSSubmissionSet submissionSet)
         throws XdsTransformException
   {
      MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      String patientIdentifierCX = (String) messageHeaders.get(XdsPixManagerQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_HL7V2_CX);

      if (patientIdentifierCX != null)
      {
         if (submissionSet.getPatientId() == null)
         {
            submissionSet.setPatientId(patientIdentifierCX);
         }

         for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
         {
            if (documentEntry.getPatientId() == null)
            {
               documentEntry.setPatientId(patientIdentifierCX);
            }
         }
      }
      else
      {
         if (submissionSet.getPatientId() == null)
         {
            throw new XdsTransformException(XdsTransformException.ERROR_MNEMONIC_DOC_META_NOPID,
                  messageContextTemplate.getMessageContext(), submissionSet);
         }

         for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
         {
            if (documentEntry.getPatientId() == null)
            {
               throw new XdsTransformException(XdsTransformException.ERROR_MNEMONIC_DOC_META_NOPID,
                     messageContextTemplate.getMessageContext(), submissionSet);
            }
         }
      }
   }

   private SubmitObjectsRequest createSubmitObjectsRequest(XDSSubmissionSet submissionSet)
   {
      final SubmitObjectsRequest submitObjectsRequest = new SubmitObjectsRequest();
      submitObjectsRequest.setRegistryObjectList(new RegistryObjectListType());

      for (int i = 0; i < submissionSet.getDocumentSet().size(); i++)
      {
         XDSDocumentEntry documentEntry = submissionSet.getDocumentSet().get(i);
         documentEntry.setPersonId(submissionSet.getPersonId());

         ExtrinsicObjectType extrinsicObject = XdsSchemaUtils.createExtrinsicObjectType(i, documentEntry, submissionSet.getAction());

         submitObjectsRequest.getRegistryObjectList()
               .getIdentifiable()
               .add(rimObjectFactory.createExtrinsicObject(extrinsicObject));
      }

      submitObjectsRequest.getRegistryObjectList()
            .getIdentifiable()
            .add(rimObjectFactory.createRegistryPackage(XdsSchemaUtils.createRegistryPackageType(submissionSet)));

      final String associationIdPart = "roas_";
      int associationIndex = 0;

      final String submissionSetEntryUUID = submissionSet.getEntryUUID();

      if (submissionSetEntryUUID != null)
      {
         // Classify the registry object as an XDS Submission Set.
         ClassificationType classification = RimSchemaUtils.createClassificationType("rocl_0", null, submissionSetEntryUUID, null,
               RimClassificationNodeConstants.SUBMISSION_SET);
         submitObjectsRequest.getRegistryObjectList().getIdentifiable().add(rimObjectFactory.createClassification(classification));

         for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
         {
            final String documentEntryEntryUUID = documentEntry.getEntryUUID();

            if (documentEntryEntryUUID != null)
            {
               // Associate the XDS Submission Set to each XDS Document Entry.
               AssociationType1 association = RimSchemaUtils.createAssociationType(associationIdPart + associationIndex++,
                     ASSOCIATION_TYPE_HAS_MEMBER, submissionSetEntryUUID, documentEntryEntryUUID);
               association.getSlot().add(
                     RimSchemaUtils.createSlot(RimSlotConstants.SUBMISSION_SET_STATUS_NAME,
                           RimSlotConstants.SUBMISSION_SET_STATUS_VALUE_ORIGINAL));
               submitObjectsRequest.getRegistryObjectList().getIdentifiable().add(rimObjectFactory.createAssociation(association));
            }
         }
      }

      for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
      {
         final String documentEntryEntryUUID = documentEntry.getEntryUUID();
         final XDSParentDocRelation parentDocRelation = documentEntry.getParentDocumentRelationship();

         if (documentEntryEntryUUID != null && parentDocRelation != null && parentDocRelation.getParentDocId() != null
               && parentDocRelation.getRelationType() != null)
         {
            // Associate the XDS Document Entry to its parent XDS Document Entry.
            AssociationType1 association = RimSchemaUtils.createAssociationType(associationIdPart + associationIndex++,
                  parentDocRelation.getRelationType().getAssociationTypeUrn(), documentEntryEntryUUID,
                  parentDocRelation.getParentDocId());
            association.setObjectType(OBJECT_TYPE_ASSOCIATION);
            submitObjectsRequest.getRegistryObjectList().getIdentifiable().add(rimObjectFactory.createAssociation(association));
         }
      }

      return submitObjectsRequest;
   }

   private JAXBElement<?> wrapEbXml(XDSSubmissionSet submissionSet, SubmitObjectsRequest submitObjectsRequest)
   {
      final XDSAction action = submissionSet.getAction();

      // By default assume a generic submit objects request.
      JAXBElement<?> wrappedEbXml = new JAXBElement<SubmitObjectsRequest>(QNAME_SUBMIT_OBJECTS_REQUEST, SubmitObjectsRequest.class,
            submitObjectsRequest);

      // Wrap the message so that it becomes a request to a repository actor.
      if (XDSAction.DOCUMENT_PROVIDE_AND_REGISTER.equals(action))
      {
         final ProvideAndRegisterDocumentSetRequestType provideAndRegister = new ProvideAndRegisterDocumentSetRequestType();
         final List<XDSDocumentEntry> documentEntries = submissionSet.getDocumentSet();
         final List<JAXBElement<? extends IdentifiableType>> identifiables = submitObjectsRequest.getRegistryObjectList()
               .getIdentifiable();

         provideAndRegister.setSubmitObjectsRequest(submitObjectsRequest);

         final Iterator<XDSDocumentEntry> documentEntryIt = documentEntries.iterator();
         final Iterator<JAXBElement<? extends IdentifiableType>> identifiableIt = identifiables.iterator();
         while (identifiableIt.hasNext())
         {
            final IdentifiableType identifiable = identifiableIt.next().getValue();

            if (identifiable instanceof ExtrinsicObjectType)
            {
               ExtrinsicObjectType extrinsicObject = (ExtrinsicObjectType) identifiable;
               String id = extrinsicObject.getId();

               if (documentEntryIt.hasNext())
               {
                  Document document = new Document();
                  document.setId(id);
                  document.setValue(documentEntryIt.next().getDocument());

                  provideAndRegister.getDocument().add(document);
               }
            }
         }

         wrappedEbXml = iheObjectFactory.createProvideAndRegisterDocumentSetRequest(provideAndRegister);
      }

      return wrappedEbXml;
   }
}
