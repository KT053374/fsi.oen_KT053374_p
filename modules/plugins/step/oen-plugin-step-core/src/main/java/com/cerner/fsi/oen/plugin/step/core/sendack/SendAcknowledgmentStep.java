package com.cerner.fsi.oen.plugin.step.core.sendack;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageReceivedEvent;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.script.BaseScriptStep;
import com.cerner.fsi.oen.plugin.step.core.script.GeneralMessageLevelScriptException;
import com.cerner.fsi.oen.script.ScriptException;
import com.cerner.fsi.oen.script.compiler.Script;

@HandledEventTypes({ MessageReceivedEvent.class, SendAcknowledgmentException.class, ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.sendacknowledgmentstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.sendacknowledgmentstep.description")
public class SendAcknowledgmentStep extends BaseScriptStep
{
   private static final String REQUEST_PARAM_NAME = "oen_ack";

   private static final Logger log = LoggerFactory.getLogger(SendAcknowledgmentStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.display")
   @PropertyDisplayType(ValidDisplayType.SCRIPT)
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.description")
   @PropertyRequired(true)
   private String scriptName;

   public SendAcknowledgmentStep()
   {
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof MessageReceivedEvent)
      {
         sendAck(event, ((MessageReceivedEvent) event).getMessageContext());
      }
      else if (event instanceof SendAcknowledgmentException)
      {
         sendAck(event, ((SendAcknowledgmentException) event).getAckSubjectMessage());
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      sendAck(event, event.getMessageContext().getSourceMessage());
   }

   private void sendAck(OpenEngineEvent event, SourceMessageContext messageContext) throws OpenEngineException,
         InterruptedException
   {
      SourceEndpoint endpoint = messageContext.getEndpoint();

      if (!endpoint.isAcknowledgmentDriven())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCoreStepI18n.get("oen.step.send_ack.err.not_ack_driven", event, endpoint));
         }

         return;
      }

      boolean success = !messageContext.isFailed();

      Object acknowledgment;
      MessagePayload<?> ackMessagePayload = messageContext.getAckMessagePayload();
      if (ackMessagePayload != null)
      {
         acknowledgment = ackMessagePayload.getContent();
      }
      else
      {
         acknowledgment = success ? endpoint.getAcknowledgment() : endpoint.getNegativeAcknowledgment();
         ackMessagePayload = MessagePayloadBuilder.createStringPayload((String) acknowledgment);
      }

      final Conversation<?> conversation = messageContext.getConversation();

      final AckMessageContext ackMessage = messageContext.getMessageExchange().createAckMessage(messageContext,
            new HashMap<String, Object>());

      if (!success)
      {
         ackMessage.nack();
      }

      // Script the acknowledgment content if a script is defined.
      if (scriptName != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.send_ack.ack_script", event, conversation, scriptName, acknowledgment));
         }

         OenAck oenAck = new OenAck();
         oenAck.msg = acknowledgment;

         Map<String, Object> parameters = new HashMap<String, Object>(1);
         parameters.put(REQUEST_PARAM_NAME, oenAck);

         try
         {
            Script script = getScriptLoader(event.getOenContext()).loadScript(scriptName);
            script.run(parameters);
         }
         catch (ScriptException sme)
         {
            throw new GeneralMessageLevelScriptException(sme, ackMessage);
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.send_ack.ack_script_applied", event, oenAck.msg));
         }

         if (oenAck.error)
         {
            throw new SendAcknowledgmentException(OenCoreStepI18n.get("oen.step.send_ack.err.cannot_create_ack", event,
                  conversation), ackMessage);
         }

         acknowledgment = oenAck.msg;

         ackMessagePayload = MessagePayloadBuilder.copyUnchecked(ackMessagePayload, acknowledgment);

         messageContext.transformAckMessagePayload(ackMessagePayload);
      }

      ackMessage.transformMessagePayload(ackMessagePayload);

      if (log.isDebugEnabled())
      {
         String payload = null;
         if (ackMessage.getMessagePayload() != null)
         {
            try
            {
               payload = ackMessage.getMessagePayload().getContent(String.class);
            }
            catch (UnsupportedTypeConversionException e)
            {
            }
         }
         log.debug(OenCoreStepI18n.get("oen.step.send_ack.sending", event.getName(), messageContext.getName(), payload));
      }

      boolean sent;

      try
      {
         sent = conversation.write(ackMessage);
         if (sent)
         {
            sent = conversation.flush();
         }
      }
      catch (WriteException we)
      {
         SendAcknowledgmentException sendAckException = new SendAcknowledgmentException(we, ackMessage);
         sendAckException.getExceptionCascade().add(we);
         throw sendAckException;
      }

      if (sent)
      {
         if (!conversation.isFlushed())
         {
            conversation.pauseUntilFlushed(endpoint.getAcknowledgmentTimeout());

            if (!conversation.isFlushed())
            {
               throw new SendAcknowledgmentTimeoutException(ackMessage);
            }
         }

         conversation.confirmAcknowledgment();

         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.send_ack.sent", event, messageContext, success ? "ACK" : "NACK"));
         }

         getStepManager(event).submitEvent(new AcknowledgmentSentEvent(ackMessage));
      }
   }

   public String getScriptName()
   {
      return scriptName;
   }

   public void setScriptName(String scriptName)
   {
      this.scriptName = scriptName;
   }

   private static final class OenAck
   {
      public Object msg;

      public boolean error = false;
   }
}