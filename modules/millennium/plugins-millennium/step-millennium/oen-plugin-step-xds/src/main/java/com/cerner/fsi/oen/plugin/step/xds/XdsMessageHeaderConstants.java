package com.cerner.fsi.oen.plugin.step.xds;

import com.cerner.fsi.oen.millennium.common.OenMillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlMessageHeaderConstants;

public interface XdsMessageHeaderConstants extends OenMillenniumRoutingMessageHeaderConstants, EbXmlMessageHeaderConstants
{
   String MESSAGE_HEADER_XDS_VALUE_OBJECT = "oen.xds.value_object";

   String MESSAGE_HEADER_XDS_INTERRUPT = "oen.xds.interrupt";

   String MESSAGE_HEADER_XDS_SI_DOCUMENT_INFO_IDS = "oen.xds.si_document_info_ids";

   String MESSAGE_HEADER_XDS_SENDING_ORG_OID = "oen.xds.sending_org_oid";

   String MESSAGE_HEADER_XDS_AFFINITY_DOMAIN_OID = "oen.xds.affinity_domain_oid";

   String MESSAGE_HEADER_XDS_RETRIEVED_DOCUMENT_ENTRIES = "oen.xds.retrieved_document_entries";

   String MESSAGE_HEADER_XDS_RETRIEVE_BATCH_SIZE = "oen.xds.retrieve_split_count";

   String MESSAGE_HEADER_XDS_REPROCESS_ATTEMPTS = "oen.xds.reprocess_attempts";

   interface XdsQueryMessageHeaderConstants extends EbXmlMessageHeaderConstants.EbXmlQueryMessageHeaderConstants
   {
      String MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID = "oen.xds.si_xdoc_query_person_reltn_id";

      String MESSAGE_HEADER_XDS_CHILD_SI_XDOC_QUERY_PERSON_RELTN_ID = "oen.xds.child_si_xdoc_query_person_reltn_id";

      String MESSAGE_HEADER_XDS_QUERY_NAME = "oen.xds.query_name";

      String MESSAGE_HEADER_XDS_QUERY_NEEDS_CHUNKED = "oen.xds.query_needs_chunked";

      String MESSAGE_HEADER_XDS_QUERY_CHUNK_SIZE = "oen.xds.query_chunk_size";

      String MESSAGE_HEADER_DEFAULT_TYPE_CODE = "oen.xds.default_type_code";
   }

   interface XdsPixManagerQueryMessageHeaderConstants
   {
      String MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_SOURCE_PATIENT_IDENTIFIER_HL7V2_CX = "oen.xds.pix.response.source_patient_identifier.hl7v2_cx";

      String MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_ROOTS = "oen.xds.pix.response.patient_identifier.roots";

      String MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_EXTENSIONS = "oen.xds.pix.response.patient_identifier.extensions";

      String MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_HL7V2_CX = "oen.xds.pix.response.patient_identifier.hl7v2_cx";
   }
}
