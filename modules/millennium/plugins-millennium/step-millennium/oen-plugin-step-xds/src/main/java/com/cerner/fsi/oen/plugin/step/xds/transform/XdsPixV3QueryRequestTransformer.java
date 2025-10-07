/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3MessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryMessageHeaderConstants;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;

public class XdsPixV3QueryRequestTransformer extends BaseXdsQueryTransformer<XDSPIXV3QueryRequest> implements
      Hl7v3MessageHeaderConstants, Hl7v3QueryMessageHeaderConstants
{
   public XdsPixV3QueryRequestTransformer(XDSPIXV3QueryRequest pixV3QueryRequest)
   {
      super(pixV3QueryRequest);
   }

   @Override
   protected void setQueryHeaders(MessageContextTemplate messageContextTemplate, XDSPIXV3QueryRequest query)
         throws XdsTransformException
   {
      final MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      messageHeaders.set(MESSAGE_HEADER_HL7V3_TRANSMISSION_SENDER_DEVICE_ROOT, query.getSenderDeviceOid());
      messageHeaders.set(MESSAGE_HEADER_HL7V3_TRANSMISSION_SENDER_DEVICE_AGENT_ROOT, query.getSenderDeviceAgentOid());

      messageHeaders.set(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_DATA_SOURCE_ROOTS,
            new String[] { query.getAffinityDomainAssigningAuthorityOid() });
      messageHeaders.set(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_PATIENT_IDENTIFIER_ROOTS,
            new String[] { query.getLocalAssigningAuthorityOid() });
      messageHeaders.set(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_PATIENT_IDENTIFIER_EXTENSIONS,
            new String[] { query.getLocalPatientIdentifier() });

      if (!messageHeaders.isHeaderSet(MESSAGE_HEADER_PERSON_ID))
      {
         messageHeaders.set(MESSAGE_HEADER_PERSON_ID, query.getPersonId());
      }
   }

}
