package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.queue.connection.ManagedQueueMessageHeaderConstants;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentManager;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentManagerFactory;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentStatus;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ XdsProcessEvent.class, XdsDocumentEvent.class, MessageLevelEvent.class })
public class XdsUpdateDocumentRetrievalStatusStep extends BaseStep implements XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsUpdateDocumentRetrievalStatusStep.class);

   private volatile XDSDocumentManager xdsDocumentManager;

   @Property
   private volatile boolean clearError = false;

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsProcessEvent)
      {
         XdsProcessEvent processEvent = (XdsProcessEvent) event;
         FlowMessageContext messageContext = event.getMessageContext();

         if (processEvent.getValueObject() instanceof XDSRetrieveDocumentSet)
         {
            XDSRetrieveDocumentSet retrieveDocumentSet;
            try
            {
               retrieveDocumentSet = getRetrieveDocumentSet(messageContext);
            }
            catch (UnsupportedTypeConversionException e)
            {
               throw new GeneralProcessLevelTypeConversionException(e, messageContext);
            }

            if (retrieveDocumentSet != processEvent.getValueObject())
            {
               if(log.isTraceEnabled())
               {
                  log.trace("Retrieve document set does not match original value object. Message may have been split.");
               }
            }

            for (XDSDocument document : retrieveDocumentSet.getDocumentSet())
            {
               updateRetrievalStatus(processEvent, document, processEvent.getMessageContext());
            }
         }
      }
      else if (event instanceof XdsProcessLevelDocumentEvent)
      {
         XdsProcessLevelDocumentEvent xdsProcessLevelDocumentEvent = (XdsProcessLevelDocumentEvent) event;
         updateRetrievalStatus(event, xdsProcessLevelDocumentEvent.getDocument(), xdsProcessLevelDocumentEvent.getMessageContext());
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private static XDSRetrieveDocumentSet getRetrieveDocumentSet(MessageContext messageContext)
         throws UnsupportedTypeConversionException
   {
      XDSRetrieveDocumentSet retrieveDocumentSet = (XDSRetrieveDocumentSet) MessageContextUtils.getFlowMessage(messageContext)
            .getMessagePayload()
            .getContent(XDSValueObject.class);
      return retrieveDocumentSet;
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      MessageContext messageContext = event.getMessageContext();

      if (event instanceof XdsMessageLevelDocumentEvent)
      {
         updateRetrievalStatus(event, ((XdsDocumentEvent) event).getDocument(), messageContext);
      }
      else
      {
         XDSRetrieveDocumentSet retrieveDocumentSet;
         try
         {
            retrieveDocumentSet = getRetrieveDocumentSet(messageContext);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralMessageLevelTypeConversionException(e, messageContext);
         }

         for (XDSDocument document : retrieveDocumentSet.getDocumentSet())
         {
            updateRetrievalStatus(event, document, messageContext);
         }
      }
   }

   private void updateRetrievalStatus(OpenEngineEvent event, XDSDocument document, MessageContext messageContext)
   {
      final MessageHeaders messageHeaders;
      final MessageHeaders ackMessageHeaders;

      final AckMessageContext ackMessageContext = getAck(messageContext);
      if (ackMessageContext != null)
      {
         messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
         ackMessageHeaders = ackMessageContext.getMessageHeaders();
      }
      else
      {
         messageHeaders = messageContext.getMessageHeaders();
         ackMessageHeaders = null;
      }

      final Number siMessageLogId = (Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
      final Number siAckMessageLogId = ackMessageHeaders != null ? (Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)
            : null;
      final Number queueId = (Number) messageHeaders.get(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_QUEUE_ID);

      document.setSiMessageLogId(siMessageLogId != null ? siMessageLogId.longValue() : 0);
      document.setSiAckMessageLogId(siAckMessageLogId != null ? siAckMessageLogId.longValue() : 0);
      document.setQueueId(queueId != null ? queueId.longValue() : 0);

      XDSDocumentStatus status = new XDSDocumentStatus();
      status.setDocument(document);

      if (isClearError())
      {
         status.setError(false);
      }
      else if (event instanceof OpenEngineException)
      {
         status.setError(true);
      }

      XDSDocumentManager xdsDocumentManager = getXDSDocumentManager(event);
      xdsDocumentManager.refreshStatus(status);
   }

   private synchronized XDSDocumentManager getXDSDocumentManager(OpenEngineEvent event)
   {
      if (xdsDocumentManager == null)
      {
         XDSDocumentManagerFactory factory = event.getOenContext().getObject(XDSDocumentManagerFactory.class,
               "xdsDocumentManagerFactory");

         if (factory == null)
         {
            throw new NullPointerException("[factory = null]");
         }

         xdsDocumentManager = factory.createXDSDocumentManager();
      }
      return xdsDocumentManager;
   }

   private static AckMessageContext getAck(MessageContext messageContext)
   {
      AckMessageContext ack = null;

      if (messageContext instanceof AckMessageContext)
      {
         ack = (AckMessageContext) messageContext;
      }
      else if (messageContext instanceof DestinationMessageContext)
      {
         ack = ((DestinationMessageContext) messageContext).getAckMessageContext();
      }

      return ack;
   }

   public void setClearError(boolean clearError)
   {
      this.clearError = clearError;
   }

   public boolean isClearError()
   {
      return clearError;
   }
}