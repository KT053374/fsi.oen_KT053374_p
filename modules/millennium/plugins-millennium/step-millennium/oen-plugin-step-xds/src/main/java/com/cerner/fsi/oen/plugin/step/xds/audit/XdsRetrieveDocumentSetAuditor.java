/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import com.cerner.security.auditing.data.AuditParticipantHelper;
import com.cerner.security.auditing.data.AuditSourceHelper;
import com.cerner.security.auditing.data.hl7.ParticipantRole;
import com.cerner.security.auditing.data.hl7.ParticipantType;
import com.cerner.services.security.auditing.AuditManager;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsRetrieveDocumentSetAuditor extends BaseXdsAuditor<XDSRetrieveDocumentSet>
{
   private static final String EVENT_TYPE = "Retrieve Document Set";

   public XdsRetrieveDocumentSetAuditor(XDSRetrieveDocumentSet retrieveDocumentSet, AccessAuditLog accessAuditLog)
   {
      super(retrieveDocumentSet, accessAuditLog);
   }

   /**
    * @see com.cerner.fsi.oen.plugin.step.xds.audit.BaseXdsAuditor#createAuditEvents(com.cerner.fsi.oen.model.message.MessageContext)
    */
   @Override
   protected List<AuditEvent> createAuditEvents(MessageContext messageContext)
   {
      // Get the split content rather than use the xds value object, which has every document.
      final XDSRetrieveDocumentSet xdsRetrieveDocumentSet;
      try
      {
         xdsRetrieveDocumentSet = (XDSRetrieveDocumentSet) messageContext.getMessagePayload().getContent(
               XDSValueObject.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new IllegalStateException(e);
      }

      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final Number contributorSystemCd = (Number) messageHeaders.get(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE);
      final Number organizationId = (Number) messageHeaders.get(MESSAGE_HEADER_ORGANIZATION_ID);
      final Number personId = (Number) messageHeaders.get(MESSAGE_HEADER_PERSON_ID);

      final AuditEvent auditEvent = accessAuditLog.createAuditEvent(messageContext, "Import", EVENT_TYPE);

      auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
      auditEvent.addAuditData(ParticipantRole.DATA_DESTINATION);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("ORGANIZATION"));
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(organizationId)));

      auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
      auditEvent.addAuditData(ParticipantRole.PROVIDER);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("CODE"));
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(contributorSystemCd)));
      for (XDSDocument xdsDocument : xdsRetrieveDocumentSet.getDocumentSet())
      {
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(xdsDocument.getRepositoryUniqueId()));
      }

      auditEvent.addAuditData(ParticipantType.PERSON);
      auditEvent.addAuditData(ParticipantRole.PATIENT);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("PATIENT"));
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(personId)));

      for (XDSDocument xdsDocument : xdsRetrieveDocumentSet.getDocumentSet())
      {
         auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
         auditEvent.addAuditData(ParticipantRole.REPORT);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("Report Number"));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(xdsDocument.getUniqueId()));
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantName(xdsDocument.getHomeCommunityId()));
      }
      
      
      String domain = new MillenniumSupport().getDomain(messageContext.getOenContext());
      AuditManager.getLog(domain);
      auditEvent.addAuditData(AuditSourceHelper.createAuditSource(AuditManager.getDomain().getCanonicalName()));
      
      return new ArrayList<AuditEvent>(Collections.singletonList(auditEvent));
   }
}
