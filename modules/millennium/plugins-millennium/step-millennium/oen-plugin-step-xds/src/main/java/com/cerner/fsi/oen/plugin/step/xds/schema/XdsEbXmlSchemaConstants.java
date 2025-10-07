package com.cerner.fsi.oen.plugin.step.xds.schema;

import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3Constants;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlSchemaConstants;

public interface XdsEbXmlSchemaConstants extends EbXmlSchemaConstants
{
   String[] JAXB_CONTEXT_PATH_XDS_ALL = new String[] { XdsEbXmlSchemaConstants.JAXB_CONTEXT_PATH_XDS,
         EbXmlSchemaConstants.JAXB_CONTEXT_PATH_LCM, EbXmlSchemaConstants.JAXB_CONTEXT_PATH_RIM,
         EbXmlSchemaConstants.JAXB_CONTEXT_PATH_RS, Hl7v3Constants.JAXB_CONTEXT_PATH };

   String JAXB_CONTEXT_PATH_XDS = "ihe.iti.xds_b._2007";

   String XDS_CODING_SYSTEM_OID = "1.3.6.1.4.1.19376.1.2.3";

   String RESPONSE_STATUS_TYPE_PARTIAL_SUCCESS = "urn:ihe:iti:2007:ResponseStatusType:PartialSuccess";

   String OBJECT_TYPE_STABLE = "urn:uuid:7edca82f-054d-47f2-a032-9b2a5b5186c1";

   String OBJECT_TYPE_ON_DEMAND = "urn:uuid:34268e47-fdf5-41a6-ba33-82133c465248";

   interface RimSlotConstants
   {
      /*
       * XDSSubmissionSet rim:Slot names
       */

      String SUBMISSION_SET_STATUS_NAME = "SubmissionSetStatus";

      String SUBMISSION_SET_STATUS_VALUE_ORIGINAL = "Original";

      String SUBMISSION_SET_SUBMISSION_TIME_NAME = "submissionTime";

      /*
       * XDSDocumentEntry rim:Slot names
       */

      String DOCUMENT_ENTRY_CREATION_TIME_NAME = "creationTime";

      String DOCUMENT_ENTRY_LANGUAGE_CODE_NAME = "languageCode";

      String DOCUMENT_ENTRY_SERVICE_START_TIME_NAME = "serviceStartTime";

      String DOCUMENT_ENTRY_SERVICE_STOP_TIME_NAME = "serviceStopTime";

      String DOCUMENT_ENTRY_SOURCE_PATIENT_ID_NAME = "sourcePatientId";

      String DOCUMENT_ENTRY_SOURCE_PATIENT_INFO_NAME = "sourcePatientInfo";

      String DOCUMENT_ENTRY_REPOSITORY_UNIQUE_ID_NAME = "repositoryUniqueId";

      String DOCUMENT_ENTRY_HASH_NAME = "hash";

      String DOCUMENT_ENTRY_SIZE_NAME = "size";

      String DOCUMENT_ENTRY_LEGAL_AUTHENTICATOR_NAME = "legalAuthenticator";

      /*
       * rim:Slot names that can exist on either object
       */

      String AUTHOR_PERSON_NAME = "authorPerson";

      String AUTHOR_INSTITUTION_NAME = "authorInstitution";

      String AUTHOR_SPECIALITY_NAME = "authorSpecialty";

      String AUTHOR_ROLE_NAME = "authorRole";

      String CODING_SCHEME_NAME = "codingScheme";
   }

   interface RimExternalClassificationSchemeConstants
   {
      String SUBMISSION_SET_AUTHOR = "urn:uuid:a7058bb9-b4e4-4307-ba5b-e3f0ab85e12d";

      String SUBMISSION_SET_AUTHOR_DISPLAY_NAME = "XDSSubmissionSet.author";

      String SUBMISSION_SET_CONTENT_TYPE_CODE = "urn:uuid:aa543740-bdda-424e-8c96-df4873be8500";

      String SUBMISSION_SET_CONTENT_TYPE_CODE_DISPLAY_NAME = "XDSSubmissionSet.contentTypeCode";

      String DOCUMENT_ENTRY_AUTHOR = "urn:uuid:93606bcf-9494-43ec-9b4e-a7748d1a838d";

      String DOCUMENT_ENTRY_AUTHOR_DISPLAY_NAME = "XDSDocumentEntry.author";

      String DOCUMENT_ENTRY_CLASS_CODE = "urn:uuid:41a5887f-8865-4c09-adf7-e362475b143a";

      String DOCUMENT_ENTRY_CLASS_CODE_DISPLAY_NAME = "XDSDocumentEntry.classCode";

      String DOCUMENT_ENTRY_CONFIDENTIALITY_CODE = "urn:uuid:f4f85eac-e6cb-4883-b524-f2705394840f";

      String DOCUMENT_ENTRY_CONFIDENTIALITY_CODE_DISPLAY_NAME = "XDSDocumentEntry.confidentialityCode";

      String DOCUMENT_ENTRY_EVENT_CODE_LIST = "urn:uuid:2c6b8cb7-8b2a-4051-b291-b1ae6a575ef4";

      String DOCUMENT_ENTRY_EVENT_CODE_LIST_DISPLAY_NAME = "XDSDocumentEntry.eventCodeList";

      String DOCUMENT_ENTRY_FORMAT_CODE = "urn:uuid:a09d5840-386c-46f2-b5ad-9c3699a4309d";

      String DOCUMENT_ENTRY_FORMAT_CODE_DISPLAY_NAME = "XDSDocumentEntry.formatCode";

      String DOCUMENT_ENTRY_HEALTH_CARE_FACILITY_TYPE_CODE = "urn:uuid:f33fb8ac-18af-42cc-ae0e-ed0b0bdb91e1";

      String DOCUMENT_ENTRY_HEALTH_CARE_FACILITY_TYPE_CODE_DISPLAY_NAME = "XDSDocumentEntry.healthCareFacilityTypeCode";

      String DOCUMENT_ENTRY_PRACTICE_SETTING_CODE = "urn:uuid:cccf5598-8b07-4b77-a05e-ae952c785ead";

      String DOCUMENT_ENTRY_PRACTICE_SETTING_CODE_DISPLAY_NAME = "XDSDocumentEntry.practiceSettingCode";

      String DOCUMENT_ENTRY_TYPE_CODE = "urn:uuid:f0306f51-975f-434e-a61c-c59651d33983";

      String DOCUMENT_ENTRY_TYPE_CODE_DISPLAY_NAME = "XDSDocumentEntry.typeCode";
   }

   interface RimClassificationNodeConstants
   {
      String SUBMISSION_SET = "urn:uuid:a54d6aa5-d40d-43f9-88c5-b4633d873bdd";

      String SUBMISSION_SET_DISPLAY_NAME = "XDSSubmissionSet";

      String DOCUMENT_ENTRY = "urn:uuid:7edca82f-054d-47f2-a032-9b2a5b5186c1";

      String DOCUMENT_ENTRY_DISPLAY_NAME = "XDSDocumentEntry";
   }

   interface RimExternalIdentifierConstants
   {
      String SUBMISSION_SET_PATIENT_ID = "urn:uuid:6b5aea1a-874d-4603-a4bc-96a0a7b38446";

      String SUBMISSION_SET_PATIENT_ID_DISPLAY_NAME = "XDSSubmissionSet.patientId";

      String SUBMISSION_SET_SOURCE_ID = "urn:uuid:554ac39e-e3fe-47fe-b233-965d2a147832";

      String SUBMISSION_SET_SOURCE_ID_DISPLAY_NAME = "XDSSubmissionSet.sourceId";

      String SUBMISSION_SET_UNIQUE_ID = "urn:uuid:96fdda7c-d067-4183-912e-bf5ee74998a8";

      String SUBMISSION_SET_UNIQUE_ID_DISPLAY_NAME = "XDSSubmissionSet.uniqueId";

      String DOCUMENT_ENTRY_PATIENT_ID = "urn:uuid:58a6f841-87b3-4a3e-92fd-a8ffeff98427";

      String DOCUMENT_ENTRY_PATIENT_ID_DISPLAY_NAME = "XDSDocumentEntry.patientId";

      String DOCUMENT_ENTRY_UNIQUE_ID = "urn:uuid:2e82c1f6-a085-4c72-9da3-8640a32e42ab";

      String DOCUMENT_ENTRY_UNIQUE_ID_DISPLAY_NAME = "XDSDocumentEntry.uniqueId";
   }
}
