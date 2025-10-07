package com.cerner.fsi.oen.plugin.step.audit.model;

import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.util.CompressionAssistant;
import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContext.MessageDirection;
import com.cerner.fsi.oen.model.message.SequencedMessageContext;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.audit.dao.MessageLogDao;
import com.cerner.fsi.oen.plugin.step.audit.dao.data.MessageLogDo;
import com.cerner.fsi.oen.plugin.step.audit.model.identifierextractor.MessageIdentifierExtractor;

public class DaoMessageLogger implements MessageLogger
{
   private static final Logger log = LoggerFactory.getLogger(MessageLogger.class);

   private static final String APPLICATION_NAME = "OE";

   private static final String LOG_ENCODING = "UTF-8";

   private volatile MessageLogDao messageLoggerDao;

   private volatile TimeZoneRetriever timeZoneRetriever;

   private volatile TimeZone timeZone;

   private final Map<String, MessageIdentifierExtractor> messageIdentifierExtractors = new ConcurrentHashMap<String, MessageIdentifierExtractor>();

   @Override
   public void init()
   {
      timeZone = timeZoneRetriever.getTimeZone();
   }

   @Override
   public void log(Endpoint endpoint, MessageContext messageContext, boolean compress, int compressionChunkSize,
         int compressionLevel)
   {
      final Long endpointId;
      final String applicationProtocolName;

      try
      {
         synchronized (endpoint)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCommonI18n.get("oen.endpoint.in_endpoint_lock", endpoint));
            }

            if (!endpoint.isActive())
            {
               return;
            }

            endpointId = endpoint.getId();
            applicationProtocolName = endpoint.getActiveProtocol().getApplicationProtocolName();
         }
      }
      finally
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.endpoint.out_endpoint_lock", endpoint));
         }
      }

      final MessagePayload<?> messagePayload;

      if (MessageDirection.SENDING.equals(messageContext.getMessageDirection()))
      {
         if (messageContext instanceof WritableMessageContext)
         {
            messagePayload = ((WritableMessageContext) messageContext).getWrittenMessagePayload();
         }
         else
         {
            messagePayload = ((FlowMessageContext) messageContext).getMessagePayload();
         }
      }
      else
      {
         messagePayload = messageContext.getMessagePayload();
      }

      final String internalMessageIdentifier = messageContext.getId().toString();

      final MessageIdentifierExtractor identifierExtractor = applicationProtocolName != null ? messageIdentifierExtractors.get(applicationProtocolName)
            : null;

      String messageIdentifier = null;
      if (identifierExtractor != null)
      {
         try
         {
            messageIdentifier = identifierExtractor.extractIdentifier(messagePayload);
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
      }

      if (messageIdentifier == null || messageIdentifier.trim().length() == 0)
      {
         messageIdentifier = internalMessageIdentifier;
      }

      String message;
      try
      {
         message = messagePayload.getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         message = "";
      }

      byte[] payloadBytes;
      try
      {
         payloadBytes = message.getBytes(LOG_ENCODING);
      }
      catch (UnsupportedEncodingException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
         payloadBytes = new byte[0];
      }

      final int messageSize = payloadBytes.length;

      if (compress && messageSize > 0)
      {
         payloadBytes = CompressionAssistant.compress(payloadBytes, compressionChunkSize, compressionLevel);
      }

      final short directionFlag = (short) (MessageDirection.RECEIVING.equals(messageContext.getMessageDirection()) ? 1 : 2);

      MessageLogDo messageLogDo = new MessageLogDo();
      messageLogDo.setInterfaceid(endpointId != null ? endpointId : 0);
      messageLogDo.setInternalMessageIdent(internalMessageIdentifier);
      messageLogDo.setMessageIdent(messageIdentifier);
      messageLogDo.setMessageDirectionFlag(directionFlag);
      messageLogDo.setMessageSequence(messageContext instanceof SequencedMessageContext ? ((SequencedMessageContext) messageContext).getMessageSequence()
            : -1);
      messageLogDo.setMessageSize(messageSize);
      messageLogDo.setMessageText(payloadBytes);
      messageLogDo.setCompressingInd((short) (compress ? 1 : 0));
      messageLogDo.setUpdtID(0);
      messageLogDo.setUpdtDtTm(Calendar.getInstance(timeZone));
      messageLogDo.setUpdtTask(0);
      messageLogDo.setUpdtApplctx(0);
      messageLogDo.setUpdtCnt(0);
      messageLogDo.setApplicationName(APPLICATION_NAME);

      if (endpointId != null)
      {
         try
         {
            messageLogDo.setEndpointUri(endpoint.getConnectionAdapter().getConnectionURI().toString());
         }
         catch (URISyntaxException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }

            messageLogDo.setEndpointUri(" ");
         }
      }

      if (messageContext instanceof AckMessageContext)
      {
         messageLogDo.setAckSequence(((AckMessageContext) messageContext).getAckSubjectMessage().getMessageSequence());
      }
      else
      {
         messageLogDo.setAckSequence(-1);
      }

      Number messageLogId = messageLoggerDao.add(messageLogDo);

      if (log.isDebugEnabled())
      {
         log.debug("[messageLogId = " + messageLogId + "]");
      }

      messageContext.getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, messageLogId);
   }

   public void setMessageLoggerDao(MessageLogDao messageLoggerDao)
   {
      this.messageLoggerDao = messageLoggerDao;
   }

   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }

   public void setMessageIdentifierExtractors(Map<String, MessageIdentifierExtractor> messageIdentifierExtractors)
   {
      this.messageIdentifierExtractors.putAll(messageIdentifierExtractors);
   }
}
