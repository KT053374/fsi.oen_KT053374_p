package com.cerner.fsi.oen.plugin.step.millennium.common.xdoc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.common.dataaccess.SiQueryPersonReltnAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiQueryPersonReltn;
import com.cerner.fsi.oen.common.header.millennium.MillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.common.header.millennium.MillenniumXdocMessageHeaderConstants;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.AcknowledgableMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.millennium.common.i18n.OenMillStepI18n;

/**
 * Update a child <tt>SI_XDOC_QUERY_PERSON_RELTN</tt> with the query and acknowledgment
 * <tt>SI_MESSAGE_LOG</tt> identifier.
 * 
 * @author [System Integration]
 */
@HandledEventTypes( { ProcessLevelEvent.class, MessageLevelEvent.class })
public class UpdateXdocQueryStatusStep extends BaseStep implements MillenniumRoutingMessageHeaderConstants,
      MillenniumXdocMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(UpdateXdocQueryStatusStep.class);

   private final MillenniumSupport millenniumSupport = new MillenniumSupport();

   private volatile SiQueryPersonReltnAccessManager siQueryPersonReltnAccessManager;

   /**
    * Default constructor.
    */
   public UpdateXdocQueryStatusStep()
   {

   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateQueryStatus(event, event.getMessageContext());
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)
    */
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateQueryStatus(event, event.getMessageContext());
   }

   /**
    * Update a <tt>SI_XDOC_QUERY_PERSON_RELTN</tt> entry, based on the <code>OpenEngineEvent</code>
    * and <code>MessageContext</code>.
    * 
    * @param event
    *           The event that triggered the status update.
    * @param messageContext
    *           The message context of the event.
    */
   private void updateQueryStatus(final OpenEngineEvent event, final MessageContext messageContext)
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      Number childXDocQueryPersonReltnId = (Number) messageHeaders.get(MESSAGE_HEADER_CHILD_XDOC_QUERY_PERSON_RELTN_ID);

      //Do not continue if the childXDocQueryPersonReltnId is not valued.
      if (childXDocQueryPersonReltnId == null || childXDocQueryPersonReltnId.longValue() <= 0)
      {
         if (log.isTraceEnabled())
         {
            if (childXDocQueryPersonReltnId == null)
            {
               log.trace("[Unable to update XDOC_QUERY_PERSON_RELTN, childXDocQueryPersonReltnId == null]");
            }
            else
            {
               log.trace("[Unable to update XDOC_QUERY_PERSON_RELTN, childXDocQueryPersonReltnId == 0]");
            }
         }
      }
      else
      {
         //Each message identifier must be obtained from the specific message context.
         Number messageLogId = null;
         Number ackMessageLogId = null;

         //If the MessageContext is the AcknowledgableMessageContext or FlowMessageContext, get 
         //the sent message log identifier.
         if (messageContext instanceof AcknowledgableMessageContext || messageContext instanceof FlowMessageContext)
         {
            messageLogId = (Number) messageContext.getMessageHeaders().get(
                  AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
         }

         //Get the AckMessageContext from the AcknowledgableMessageContext.AckMessageContext, 
         //or the AckMessageContext directly.
         AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(messageContext);

         //If AckMessageContext exists, get the acknowledgment message log identifier.
         if (ackMessageContext != null)
         {
            if ((messageLogId == null || messageLogId.longValue() <= 0))
            {
               MessageHeaders ackSubjectMessageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();

               messageLogId = (Number) ackSubjectMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
            }

            ackMessageLogId = (Number) ackMessageContext.getMessageHeaders().get(
                  AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
         }

         if (log.isDebugEnabled())
         {
            log.debug("[childXDocQueryPersonReltnId = " + childXDocQueryPersonReltnId + "], [messageLogId = " + messageLogId
                  + "], [ackMessageLogId = " + ackMessageLogId + "]");
         }

         //If either message log or acknowledgment log identifier are valued, update the si_xdoc_query_person_reltn entry.
         if ((messageLogId != null && messageLogId.longValue() > 0) || (ackMessageLogId != null && ackMessageLogId.longValue() > 0))
         {
            SiQueryPersonReltn siQueryPersonReltn = new SiQueryPersonReltn(null, null);
            siQueryPersonReltn.setSiXDocQueryPersonReltnId(childXDocQueryPersonReltnId.longValue());
            siQueryPersonReltn.setDirty();

            if (messageLogId != null && messageLogId.longValue() > 0)
            {
               siQueryPersonReltn.setSiMessageLogId(messageLogId.longValue());
            }

            if (ackMessageLogId != null && ackMessageLogId.longValue() > 0)
            {
               siQueryPersonReltn.setSiAckMessageLogId(ackMessageLogId.longValue());
            }

            try
            {
               final SiQueryPersonReltnAccessManager siQueryPersonReltnAccessManager = getSiQueryPersonReltnAccessManager(event);
               Long id = siQueryPersonReltnAccessManager.updateSiQueryPersonReltn(siQueryPersonReltn);

               if (id == 0)
               {
                  log.error(OenMillStepI18n.get("oen.step.millennium.common.xdoc.err.failed_update", childXDocQueryPersonReltnId,
                        messageLogId, ackMessageLogId));
               }
            }
            catch (Exception e)
            {
               log.error(OenMillStepI18n.get("oen.step.millennium.common.xdoc.err.update_exception", childXDocQueryPersonReltnId),
                     e);
            }
         }
      }
   }

   private synchronized SiQueryPersonReltnAccessManager getSiQueryPersonReltnAccessManager(OpenEngineEvent event)
   {
      if (siQueryPersonReltnAccessManager == null)
      {
         siQueryPersonReltnAccessManager = getSiQueryPersonReltnAccessManager(millenniumSupport.getDomain(event.getOenContext()));
      }
      return siQueryPersonReltnAccessManager;
   }

   protected SiQueryPersonReltnAccessManager getSiQueryPersonReltnAccessManager(String domain)
   {
      return SiQueryPersonReltnAccessManager.getManager(domain);
   }

}
