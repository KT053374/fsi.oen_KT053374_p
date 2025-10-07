package com.cerner.fsi.oen.plugin.step.xds.schema;

import ihe.iti.xds_b._2007.RetrieveDocumentSetRequestType;
import ihe.iti.xds_b._2007.RetrieveDocumentSetRequestType.DocumentRequest;

import java.util.ArrayList;
import java.util.List;

import oasis.names.tc.ebxml_regrep.xsd.rim._3.ClassificationType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExternalIdentifierType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.ExtrinsicObjectType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.RegistryObjectType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.RegistryPackageType;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.xds.common.metadata.XDSAction;
import com.cerner.fsi.xds.common.metadata.XDSAuthor;
import com.cerner.fsi.xds.common.metadata.XDSCode;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSPatientInfo;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import com.cerner.fsi.oen.external.schema.common.util.RimSchemaUtils;

public class XdsSchemaUtils implements XdsEbXmlSchemaConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsSchemaUtils.class);

   public static RegistryPackageType createRegistryPackageType(final XDSSubmissionSet submissionSet)
   {
      if (log.isDebugEnabled())
      {
         log.debug("[submissionSet = " + submissionSet + "]");
      }

      final String submissionEntryUuid = submissionSet.getEntryUUID();
      final String submissionTime = submissionSet.getSubmissionTime();
      final String uniqueId = submissionSet.getUniqueId();
      final String sourceId = submissionSet.getSourceId();
      final String patientId = submissionSet.getPatientId();
      final List<XDSAuthor> authors = submissionSet.getAuthors();
      final XDSCode contentTypeCode = submissionSet.getContentTypeCode();

      //
      // Build rim:RegistryPackage
      //

      final RegistryPackageType registryPackage = new RegistryPackageType();

      if (submissionEntryUuid != null)
      {
         registryPackage.setId(submissionEntryUuid);
      }

      //
      // Build rim:Slot's
      //

      if (submissionTime != null)
      {
         registryPackage.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.SUBMISSION_SET_SUBMISSION_TIME_NAME, submissionTime));
      }

      //
      // Build rim:Classifications's
      //

      // Used in construction of classification rim node ids.
      final String classificationIdPart = "rpcl_";
      int classificationIndex = 0;

      for (XDSAuthor author : authors)
      {
         setAuthorClassification(registryPackage, author, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.SUBMISSION_SET_AUTHOR);
      }

      if (contentTypeCode != null)
      {
         setMetaDataCodeClassification(registryPackage, contentTypeCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.SUBMISSION_SET_CONTENT_TYPE_CODE);
      }

      //
      // Build rim:ExternalIdentifier's
      //

      // Used in construction of external identifier rim node ids.
      final String externalIdentifierIdPart = "rpei_";
      int externalIdentifierIndex = 0;

      if (uniqueId != null)
      {
         setExternalIdentifier(registryPackage, uniqueId, externalIdentifierIdPart + externalIdentifierIndex++,
               RimExternalIdentifierConstants.SUBMISSION_SET_UNIQUE_ID,
               RimExternalIdentifierConstants.SUBMISSION_SET_UNIQUE_ID_DISPLAY_NAME);
      }

      if (sourceId != null)
      {
         setExternalIdentifier(registryPackage, sourceId, externalIdentifierIdPart + externalIdentifierIndex++,
               RimExternalIdentifierConstants.SUBMISSION_SET_SOURCE_ID,
               RimExternalIdentifierConstants.SUBMISSION_SET_SOURCE_ID_DISPLAY_NAME);
      }

      if (patientId != null)
      {
         setExternalIdentifier(registryPackage, patientId, externalIdentifierIdPart + externalIdentifierIndex++,
               RimExternalIdentifierConstants.SUBMISSION_SET_PATIENT_ID,
               RimExternalIdentifierConstants.SUBMISSION_SET_PATIENT_ID_DISPLAY_NAME);
      }

      return registryPackage;
   }

   public static ExtrinsicObjectType createExtrinsicObjectType(final int documentEntryIndex, final XDSDocumentEntry documentEntry,
         final XDSAction action)
   {
      if (log.isDebugEnabled())
      {
         log.debug("[documentEntry = " + documentEntry + "]");
      }

      final String documentEntryUuid = documentEntry.getEntryUUID();
      final String mimeType = documentEntry.getMimeType();
      final String documentTitle = documentEntry.getDocumentTitle();
      final String documentComments = documentEntry.getDocumentComments();
      final String creationTime = documentEntry.getCreationTime();
      final String language = documentEntry.getLanguageCode() != null ? documentEntry.getLanguageCode().getExternalCode() : null;
      final String serviceStartTime = documentEntry.getServiceStartTime();
      final String serviceStopTime = documentEntry.getServiceStopTime();
      final String sourcePatientId = documentEntry.getSourcePatientId();
      final String patientId = documentEntry.getPatientId();
      final XDSPatientInfo sourcePatientInfo = documentEntry.getSourcePatientInfo();
      final String repositoryUniqueId = documentEntry.getRepositoryUniqueId();
      final List<XDSAuthor> authors = documentEntry.getAuthors();
      final XDSCode classCode = documentEntry.getClassCode();
      final List<XDSCode> confidentialityCodes = documentEntry.getConfidentialityCodes();
      final XDSCode formatCode = documentEntry.getFormatCode();
      final XDSCode healthCareFacilityTypeCode = documentEntry.getHealthCareFacilityTypeCode();
      final XDSCode practiceSettingCode = documentEntry.getPracticeSettingCode();
      final XDSCode typeCode = documentEntry.getTypeCode();
      final String documentEntryUniqueId = documentEntry.getUniqueId();
      final String legalAuthenticator = documentEntry.getLegalAuthenticator();
      final String hash = documentEntry.getHash();
      final long size = documentEntry.getSize();

      //
      // Build rim:ExtrinsicObject
      //

      final ExtrinsicObjectType extrinsicObject = new ExtrinsicObjectType();

      if (documentEntryUuid != null)
      {
         extrinsicObject.setId(documentEntryUuid);
      }

      if (mimeType != null)
      {
         extrinsicObject.setMimeType(mimeType);
      }

      if (documentTitle != null)
      {
         extrinsicObject.setName(RimSchemaUtils.toInternationalStringType(documentTitle, language));
      }

      if (documentComments != null)
      {
         extrinsicObject.setDescription(RimSchemaUtils.toInternationalStringType(documentComments, language));
      }

      if (XDSAction.DOCUMENT_REGISTER_ON_DEMAND.equals(action))
      {
         extrinsicObject.setObjectType(OBJECT_TYPE_ON_DEMAND);
      }
      else
      {
         extrinsicObject.setObjectType(OBJECT_TYPE_STABLE);
      }

      //
      // Build rim:Slot's
      //

      if (creationTime != null)
      {
         extrinsicObject.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_CREATION_TIME_NAME, creationTime));
      }

      if (language != null)
      {
         extrinsicObject.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_LANGUAGE_CODE_NAME, language));
      }

      if (serviceStartTime != null)
      {
         extrinsicObject.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_SERVICE_START_TIME_NAME, serviceStartTime));
      }

      if (serviceStopTime != null)
      {
         extrinsicObject.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_SERVICE_STOP_TIME_NAME, serviceStopTime));
      }

      if (sourcePatientId != null)
      {
         extrinsicObject.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_SOURCE_PATIENT_ID_NAME, sourcePatientId));
      }

      if (sourcePatientInfo != null)
      {
         List<String> slotValues = new ArrayList<String>();

         slotValues.add(sourcePatientInfo.getPatientId());
         slotValues.add(sourcePatientInfo.getPatientName());
         slotValues.add(sourcePatientInfo.getPatientBirthDate());
         slotValues.add(sourcePatientInfo.getPatientGender());

         slotValues.add(sourcePatientInfo.getPatientAddress());
         
         if (StringUtils.isNotBlank(sourcePatientInfo.getPatientTelecommunication()))
         {
            slotValues.add(sourcePatientInfo.getPatientTelecommunication());
         }
         else
         {
            // For complete passivity this is broken fall back in the case when comserver is cycled but 508 is not. 
            for (String phone : sourcePatientInfo.getPatientPhoneNumbers())
            {
               slotValues.add(phone);
            }
            for (String email : sourcePatientInfo.getPatientEmailAddresses())
            {
               slotValues.add(email);
            }
         }

         extrinsicObject.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_SOURCE_PATIENT_INFO_NAME, slotValues));
      }

      if (repositoryUniqueId != null)
      {
         extrinsicObject.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_REPOSITORY_UNIQUE_ID_NAME, repositoryUniqueId));
      }

      if (legalAuthenticator != null)
      {
         extrinsicObject.getSlot().add(
               RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_LEGAL_AUTHENTICATOR_NAME, legalAuthenticator));
      }

      if (hash != null)
      {
         extrinsicObject.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_HASH_NAME, hash));
      }

      if (size > -1)
      {
         extrinsicObject.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.DOCUMENT_ENTRY_SIZE_NAME, String.valueOf(size)));
      }

      //
      // Build rim:Classification's
      //

      // Used in construction of classification rim node ids.
      final String classificationIdPart = "excl_";
      int classificationIndex = documentEntryIndex;

      for (XDSAuthor author : authors)
      {
         setAuthorClassification(extrinsicObject, author, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_AUTHOR);
      }

      if (classCode != null)
      {
         setMetaDataCodeClassification(extrinsicObject, classCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_CLASS_CODE);
      }

      for (XDSCode confidentialityCode : confidentialityCodes)
      {
         setMetaDataCodeClassification(extrinsicObject, confidentialityCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_CONFIDENTIALITY_CODE);
      }

      if (formatCode != null)
      {
         setMetaDataCodeClassification(extrinsicObject, formatCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_FORMAT_CODE);
      }

      if (healthCareFacilityTypeCode != null)
      {
         setMetaDataCodeClassification(extrinsicObject, healthCareFacilityTypeCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_HEALTH_CARE_FACILITY_TYPE_CODE);
      }

      if (practiceSettingCode != null)
      {
         setMetaDataCodeClassification(extrinsicObject, practiceSettingCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_PRACTICE_SETTING_CODE);
      }

      if (typeCode != null)
      {
         setMetaDataCodeClassification(extrinsicObject, typeCode, classificationIdPart + classificationIndex++,
               RimExternalClassificationSchemeConstants.DOCUMENT_ENTRY_TYPE_CODE);
      }

      //
      // Build rim:ExternalIdentifier's
      //

      // Used in construction of external identifier rim node ids.
      final String externalIdentifierIdPart = "exei_";
      int externalIdentifierIndex = documentEntryIndex;

      if (patientId != null)
      {
         setExternalIdentifier(extrinsicObject, patientId, externalIdentifierIdPart + externalIdentifierIndex++,
               RimExternalIdentifierConstants.DOCUMENT_ENTRY_PATIENT_ID,
               RimExternalIdentifierConstants.DOCUMENT_ENTRY_PATIENT_ID_DISPLAY_NAME);
      }

      if (documentEntryUniqueId != null)
      {
         setExternalIdentifier(extrinsicObject, documentEntryUniqueId, externalIdentifierIdPart + externalIdentifierIndex++,
               RimExternalIdentifierConstants.DOCUMENT_ENTRY_UNIQUE_ID,
               RimExternalIdentifierConstants.DOCUMENT_ENTRY_UNIQUE_ID_DISPLAY_NAME);
      }

      return extrinsicObject;
   }

   public static void setAuthorClassification(final RegistryObjectType registryObject, final XDSAuthor author,
         final String classificationId, final String classificationScheme)
   {
      final String authorPerson = author.getAuthorPerson();
      final List<String> authorInstitutions = author.getAuthorInstitutions();
      final List<String> authorSpecialties = author.getAuthorSpecialties();
      final List<String> authorRoles = author.getAuthorRoles();

      //as per XDS standard the author classification needs to always have the attribute blank, instead of not existing
      ClassificationType classification = RimSchemaUtils.createClassificationType(classificationId, classificationScheme,
            registryObject.getId(), "");
      registryObject.getClassification().add(classification);

      if (authorPerson != null)
      {
         classification.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.AUTHOR_PERSON_NAME, authorPerson));
      }

      if (authorInstitutions.size() > 0)
      {
         classification.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.AUTHOR_INSTITUTION_NAME, authorInstitutions));
      }

      if (authorSpecialties.size() > 0)
      {
         classification.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.AUTHOR_SPECIALITY_NAME, authorSpecialties));
      }

      if (authorRoles.size() > 0)
      {
         classification.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.AUTHOR_ROLE_NAME, authorRoles));
      }
   }

   public static void setMetaDataCodeClassification(final RegistryObjectType registryObject, final XDSCode metaDataCode,
         final String classificationId, final String classificationScheme)
   {
      final String externalCode = metaDataCode != null ? metaDataCode.getExternalCode() : null;
      final String externalCodeScheme = metaDataCode != null ? metaDataCode.getExternalCodeScheme() : null;
      final String codeDisplayName = metaDataCode != null ? metaDataCode.getCodeDisplayName() : null;

      ClassificationType classification = RimSchemaUtils.createClassificationType(classificationId, classificationScheme,
            registryObject.getId(), externalCode);
      registryObject.getClassification().add(classification);

      if (externalCodeScheme != null)
      {
         classification.getSlot().add(RimSchemaUtils.createSlot(RimSlotConstants.CODING_SCHEME_NAME, externalCodeScheme));
      }

      if (codeDisplayName != null)
      {
         classification.setName(RimSchemaUtils.toInternationalStringType(codeDisplayName));
      }
   }

   public static void setExternalIdentifier(final RegistryObjectType registryObject, final String externalIdentifierValue,
         final String externalIdentifierId, final String externalIdentifierScheme, final String displayName)
   {
      ExternalIdentifierType externalIdentifier = RimSchemaUtils.createExternalIdentifierType(externalIdentifierId,
            externalIdentifierScheme, registryObject.getId(), externalIdentifierValue);
      registryObject.getExternalIdentifier().add(externalIdentifier);

      if (displayName != null)
      {
         externalIdentifier.setName(RimSchemaUtils.toInternationalStringType(displayName));
      }
   }

   public static RetrieveDocumentSetRequestType createRetrieveDocumentSetRequestType(XDSRetrieveDocumentSet retrieveDocumentSet)
   {
      RetrieveDocumentSetRequestType retrieveDocumentSetRequest = new RetrieveDocumentSetRequestType();

      for (XDSDocument document : retrieveDocumentSet.getDocumentSet())
      {
         DocumentRequest documentRequest = new DocumentRequest();
         documentRequest.setDocumentUniqueId(document.getUniqueId());
         documentRequest.setRepositoryUniqueId(document.getRepositoryUniqueId());
         documentRequest.setHomeCommunityId(document.getHomeCommunityId());

         retrieveDocumentSetRequest.getDocumentRequest().add(documentRequest);
      }

      return retrieveDocumentSetRequest;
   }
}
