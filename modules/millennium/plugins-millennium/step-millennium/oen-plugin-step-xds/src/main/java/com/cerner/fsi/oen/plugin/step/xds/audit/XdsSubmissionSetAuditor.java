/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
import com.cerner.security.auditing.data.AuditParticipantHelper;
import com.cerner.security.auditing.data.AuditSourceHelper;
import com.cerner.security.auditing.data.hl7.ParticipantRole;
import com.cerner.security.auditing.data.hl7.ParticipantType;
import com.cerner.services.security.auditing.AuditManager;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsSubmissionSetAuditor extends BaseXdsAuditor<XDSSubmissionSet>
{
   public XdsSubmissionSetAuditor(XDSSubmissionSet submissionSet, AccessAuditLog accessAuditLog)
   {
      super(submissionSet, accessAuditLog);
   }

   /**
    * @see com.cerner.fsi.oen.plugin.step.xds.audit.BaseXdsAuditor#createAuditEvents(com.cerner.fsi.oen.model.message.MessageContext)
    */
   @Override
   protected List<AuditEvent> createAuditEvents(MessageContext messageContext)
   {
      final List<AuditEvent> auditEvents = new LinkedList<AuditEvent>();

      final XDSSubmissionSet submissionSet = (XDSSubmissionSet) valueObject;

      for (XDSDocumentEntry documentEntry : submissionSet.getDocumentSet())
      {
         final String eventType;
         switch (submissionSet.getAction())
         {
            case DOCUMENT_REGISTER:
               eventType = "Register Document Set-b";
               break;
            case DOCUMENT_REGISTER_ON_DEMAND:
               eventType = "Register On-Demand Document Entry";
               break;
            case DOCUMENT_PROVIDE_AND_REGISTER:
               eventType = "Provide and Register Document Set-b";
               break;
            default:
               continue;
         }

         final AuditEvent auditEvent = accessAuditLog.createAuditEvent(messageContext, "Export", eventType);

         final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
         final Number contributorSystemCd = (Number) messageHeaders.get(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE);
         final Number organizationId = (Number) messageHeaders.get(MESSAGE_HEADER_ORGANIZATION_ID);

         auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
         auditEvent.addAuditData(ParticipantRole.PROVIDER);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("ORGANIZATION"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(organizationId)));

         auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
         auditEvent.addAuditData(ParticipantRole.DATA_DESTINATION);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("CODE"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(contributorSystemCd)));

         auditEvent.addAuditData(AuditParticipantHelper.createParticipantType("Person"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantRoleCode("Patient"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("Patient"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(documentEntry.getPatientId()));

         auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantRoleCode("Job"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantName("submission set classificationNode: " + submissionSet.getUniqueId()));
         
         String domain = new MillenniumSupport().getDomain(messageContext.getOenContext());
         AuditManager.getLog(domain);
         auditEvent.addAuditData(AuditSourceHelper.createAuditSource(AuditManager.getDomain().getCanonicalName()));
         
         auditEvents.add(auditEvent);
      }

      return auditEvents;
   }

}
