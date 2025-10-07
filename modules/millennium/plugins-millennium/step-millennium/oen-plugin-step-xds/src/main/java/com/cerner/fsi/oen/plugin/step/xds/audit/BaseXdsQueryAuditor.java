/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.codec.binary.Base64;

import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.xml.message.payload.SourceToStringTypeConverter;
import com.cerner.fsi.xds.common.metadata.query.XDSQuery;
import com.cerner.security.auditing.data.AuditParticipantHelper;
import com.cerner.security.auditing.data.AuditSourceHelper;
import com.cerner.security.auditing.data.hl7.ParticipantRole;
import com.cerner.security.auditing.data.hl7.ParticipantType;
import com.cerner.security.auditing.data.legacy.ClinicalDataHelper;
import com.cerner.services.security.auditing.AuditManager;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseXdsQueryAuditor<V extends XDSQuery> extends BaseXdsAuditor<V>
{
   private static final String BASE_64_ENCODED_CHARSET = "UTF-8";

   public BaseXdsQueryAuditor(V valueObject, AccessAuditLog accessAuditLog)
   {
      super(valueObject, accessAuditLog);
   }

   /**
    * @see com.cerner.fsi.oen.plugin.step.xds.audit.BaseXdsAuditor#createAuditEvents(com.cerner.fsi.oen.model.message.MessageContext)
    */
   @Override
   protected List<AuditEvent> createAuditEvents(MessageContext messageContext)
   {
      final XDSQuery query = (XDSQuery) valueObject;

      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final Number contributorSystemCd = (Number) messageHeaders.get(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE);
      final Number organizationId = (Number) messageHeaders.get(MESSAGE_HEADER_ORGANIZATION_ID);
      final Number personId = (Number) messageHeaders.get(MESSAGE_HEADER_PERSON_ID);

      final String eventType;
      switch (query.getAction())
      {
         case REGISTRY_STORED_QUERY:
            eventType = "Registry Stored Query";
            break;

         case PIXV3_QUERY:
            eventType = "PIXV3 Query";
            break;

         default:
            throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.err.query_action_unknown", query.getAction()));
      }

      final AuditEvent auditEvent = accessAuditLog.createAuditEvent(messageContext, "Query", eventType);

      auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
      auditEvent.addAuditData(ParticipantRole.PROVIDER);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("ORGANIZATION"));
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(organizationId)));

      auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
      auditEvent.addAuditData(ParticipantRole.DATA_DESTINATION);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("CODE"));
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(contributorSystemCd)));

      auditEvent.addAuditData(ParticipantType.PERSON);
      auditEvent.addAuditData(ParticipantRole.PATIENT);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType("PATIENT"));
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(personId)));

      auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
      auditEvent.addAuditData(ParticipantRole.QUERY);
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantIdType(eventType));

      String message;
      try
      {
         message = messageContext.getMessagePayload().getContent(String.class,
               new SourceToStringTypeConverter(BASE_64_ENCODED_CHARSET));
      }
      catch (UnsupportedTypeConversionException e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenXdsStepI18n.get("oen.step.xds.audit.query.err.no_content", messageContext), e);
         }

         message = null;
      }

      String base64message = "";

      if (message != null)
      {
         try
         {
            base64message = new String(Base64.encodeBase64(message.getBytes(BASE_64_ENCODED_CHARSET)), BASE_64_ENCODED_CHARSET);
         }
         catch (UnsupportedEncodingException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenXdsStepI18n.get("oen.step.xds.audit.query.err.utf8_encoding_not_supported", messageContext), e);
            }
         }
      }

      auditEvent.addAuditData(ClinicalDataHelper.createParticipantQuery(base64message));
      

      String domain = new MillenniumSupport().getDomain(messageContext.getOenContext());
      AuditManager.getLog(domain);
      auditEvent.addAuditData(AuditSourceHelper.createAuditSource(AuditManager.getDomain().getCanonicalName()));

      addQueryAuditData(auditEvent, messageContext);

      return new ArrayList<AuditEvent>(Collections.singletonList(auditEvent));
   }

   protected abstract void addQueryAuditData(AuditEvent auditEvent, MessageContext messageContext);
}
