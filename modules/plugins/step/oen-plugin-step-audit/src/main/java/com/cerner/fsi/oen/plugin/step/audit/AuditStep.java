package com.cerner.fsi.oen.plugin.step.audit;

import java.util.zip.Deflater;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.common.util.CompressionAssistant;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageReceivedEvent;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.audit.i18n.OenAuditStepI18n;
import com.cerner.fsi.oen.plugin.step.audit.model.MessageLogger;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.core.receiveack.NonacknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.core.sendack.AcknowledgmentSentEvent;

@HandledEventTypes({ MessageSentEvent.class, AcknowledgmentSentEvent.class, MessageReceivedEvent.class,
      AcknowledgmentReceivedEvent.class, NonacknowledgmentReceivedException.class, ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenAuditStepI18n.class, i18nKey = "oen.step.auditstep.display")
@TypeDescription(i18nClass = OenAuditStepI18n.class, i18nKey = "oen.step.auditstep.description")
public class AuditStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(AuditStep.class);

   @Property
   @PropertyRequired(false)
   @PropertyHidden()
   private boolean compressionEnabled = true;

   @Property
   @PropertyRequired(false)
   @PropertyHidden()
   private int compressionChunkSize = CompressionAssistant.DEFAULT_MAX_CHUNK_SIZE;

   @Property
   @PropertyRequired(false)
   @PropertyHidden()
   private int compressionLevel = Deflater.BEST_COMPRESSION;

   private MessageLogger messageLogger;

   public AuditStep()
   {
   }

   @Override
   protected void handleEvent(final MessageLevelEvent event) throws OpenEngineException
   {
      Endpoint endpoint = event.getEndpoint();
      MessageContext messageContext = event.getMessageContext();

      logAuditMessage(endpoint, event, messageContext);
   }

   @Override
   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Endpoint endpoint = event.getSourceEndpoint();
      MessageContext messageContext = event.getMessageContext();

      logAuditMessage(endpoint, event, messageContext);
   }

   private void logAuditMessage(final Endpoint endpoint, final OpenEngineEvent event, final MessageContext messageContext)
         throws OpenEngineException
   {
      // If id is null the endpoint is not saved in the database and therefore can't be audited.
      if (endpoint.getId() == null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenAuditStepI18n.get("oen.step.audit.err.endpoint_not_saved", event, endpoint.getName()));
         }

         return;
      }

      try
      {
         getMessageLogger(event).log(endpoint, messageContext, compressionEnabled, compressionChunkSize, compressionLevel);
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenAuditStepI18n.get("oen.step.audit.err.exception", event), e);
         }

         throw new AuditException(e, messageContext);
      }
   }

   private synchronized MessageLogger getMessageLogger(OpenEngineEvent event)
   {
      if (messageLogger == null)
      {
         messageLogger = event.getOenContext().getObject(MessageLogger.class, MessageLogger.MESSAGE_LOGGER_NAME);
         messageLogger.init();
      }

      return messageLogger;
   }

   public boolean isCompressionEnabled()
   {
      return compressionEnabled;
   }

   public void setCompressionEnabled(boolean compressionEnabled)
   {
      this.compressionEnabled = compressionEnabled;
   }

   public int getCompressionChunkSize()
   {
      return compressionChunkSize;
   }

   public void setCompressionChunkSize(int compressionChunkSize)
   {
      this.compressionChunkSize = compressionChunkSize;
   }

   public int getCompressionLevel()
   {
      return compressionLevel;
   }

   public void setCompressionLevel(int compressionLevel)
   {
      this.compressionLevel = compressionLevel;
   }
}
