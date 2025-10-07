/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface Hl7v3Constants
{
   String JAXB_CONTEXT_PATH = "org.hl7.v3";

   String HL7V3_CODE_SYSTEM_OID = "2.16.840.1.113883.1.6";

   String NAMESPACE_HL7V3 = "urn:hl7-org:v3";

   String ENDPOINT_METADATA_RECEIVER_OID = "oen.hl7v3.receiver_oid";

   String ACKNOWLEDGMENT_TYPE_CODE_AA = "AA";

   String ACKNOWLEDGMENT_TYPE_CODE_AE = "AE";
}
