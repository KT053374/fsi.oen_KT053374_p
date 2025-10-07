package com.cerner.fsi.oen.plugin.step.core.receiveack;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.script.BaseScriptStep;
import com.cerner.fsi.oen.plugin.step.core.script.GeneralMessageLevelScriptException;
import com.cerner.fsi.oen.script.ScriptException;
import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

@HandledEventTypes({ MessageSentEvent.class, ReceiveAcknowledgmentException.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.receiveacknowledgmentstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.receiveacknowledgmentstep.description")
public class ReceiveAcknowledgmentStep extends BaseScriptStep
{
   private static final Logger log = LoggerFactory.getLogger(ReceiveAcknowledgmentStep.class);

   private static final String REQUEST_PARAM_NAME = "oen_ack";

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.display")
   @PropertyDisplayType(ValidDisplayType.SCRIPT)
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.description")
   @PropertyRequired(true)
   private String scriptName;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.verify.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.verify.description")
   @PropertyRequired(true)
   private boolean verify;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.disposition.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.disposition.description")
   @PropertyRequired(false)
   private String disposition;

   public ReceiveAcknowledgmentStep()
   {
   }

   public ReceiveAcknowledgmentStep(String scriptName)
   {
      this.scriptName = scriptName;
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      DestinationMessageContext messageContext;

      if (event instanceof MessageSentEvent)
      {
         messageContext = ((MessageSentEvent) event).getMessageContext();
      }
      else if (event instanceof ReceiveAcknowledgmentException)
      {
         messageContext = ((ReceiveAcknowledgmentException) event).getMessageContext();
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }

      receiveAck(event, messageContext);
   }

   private void receiveAck(OpenEngineEvent event, DestinationMessageContext sentMessage) throws OpenEngineException,
         InterruptedException
   {
      final DestinationEndpoint destinationEndpoint = sentMessage.getEndpoint();
      final Conversation<?> conversation = sentMessage.getConversation();

      if (!destinationEndpoint.isAcknowledgmentDriven())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCoreStepI18n.get("oen.step.receive_ack.err.not_ack_driven", event, destinationEndpoint));
         }

         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenCoreStepI18n.get("oen.step.receive_ack.receiving", event.getName(), sentMessage.getName(),
               conversation.getName()));
      }

      final AckMessageContext ackMessage;
      try
      {
         ackMessage = (AckMessageContext) conversation.readComplete(destinationEndpoint.getAcknowledgmentTimeout());
      }
      catch (ReadException re)
      {
         ReceiveAcknowledgmentException receiveAcknowledgmentException = new ReceiveAcknowledgmentException(re, sentMessage);
         receiveAcknowledgmentException.getExceptionCascade().add(re);
         throw receiveAcknowledgmentException;
      }

      if (ackMessage == null)
      {
         // The conversation was prematurely ended.
         if (conversation.isEnd())
         {
            // It might have been ended abruptly by the user.
            FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(sentMessage);
            if (flowMessage.isSkipped())
            {
               return;
            }

            ReceiveAcknowledgmentException exception = new ReceiveAcknowledgmentException(OenCoreStepI18n.get(
                  "oen.step.receive_ack.err.end_conversation", event.getName(), conversation.getName()), sentMessage);
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_HIGH);
            throw exception;
         }
         // Otherwise assume a timeout.
         else
         {
            throw new ReceiveAcknowledgmentTimeoutException(OenCoreStepI18n.get("oen.step.receive_ack.err.timeout",
                  event.getName(), conversation.getName()), sentMessage);
         }
      }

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
         log.debug(OenCoreStepI18n.get("oen.step.receive_ack.received", event.getName(), ackMessage.getName(),
               conversation.getName(), payload));
      }

      boolean success = true;

      if (scriptName != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.receive_ack.ack_script", event, conversation, scriptName));
         }

         MessagePayload<?> scriptedAck = MessagePayloadBuilder.copy(ackMessage.getMessagePayload());

         OenAck oenAck = new OenAck();
         oenAck.msg = scriptedAck.getContent();
         oenAck.success = !ackMessage.isNacked();
         oenAck.disposition = disposition;

         Map<String, Object> parameters = new HashMap<String, Object>(1);
         parameters.put(REQUEST_PARAM_NAME, oenAck);

         try
         {
            Script script = getScriptLoader(event.getOenContext()).loadScript(scriptName);
            script.run(parameters);
         }
         catch (ScriptException sme)
         {
            throw new GeneralMessageLevelScriptException(ackMessage);
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.receive_ack.ack_script_applied", event, oenAck.msg, scriptName));
         }

         Object acknowledgment = oenAck.msg;
         ackMessage.transformMessagePayload(MessagePayloadBuilder.copyUnchecked(scriptedAck, acknowledgment));

         if (oenAck.error)
         {
            throw new MalformedAcknowledgmentReceivedException(OenCoreStepI18n.get("oen.step.receive_ack.err.malformed_ack", event,
                  conversation, acknowledgment), ackMessage);
         }

         success = oenAck.success;
         disposition = oenAck.disposition;
      }

      if (success && verify)
      {
         final String ackString;
         try
         {
            ackString = ackMessage.getMessagePayload().getContent(String.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralMessageLevelTypeConversionException(e, sentMessage);
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.receive_ack.ack_check", event.getName(), conversation.getName(), ackString));
         }

         String expectedAck = destinationEndpoint.getAcknowledgment();
         String expectedNack = destinationEndpoint.getNegativeAcknowledgment();

         if (!ackMessage.isNacked() && ackString.contains(expectedAck))
         {
            // success = true;
         }
         else if (ackMessage.isNacked() || ackString.contains(expectedNack))
         {
            success = false;
         }
         else
         {
            throw new MalformedAcknowledgmentReceivedException(OenCoreStepI18n.get("oen.step.receive_ack.err.malformed_ack",
                  event.getName(), conversation.getName()), ackMessage);
         }
      }

      if (ackMessage.isNacked())
      {
         success = false;
      }

      if (success)
      {
         getStepManager(event).submitEvent(new AcknowledgmentReceivedEvent(ackMessage));
      }
      else
      {
         if (!ackMessage.isNacked())
         {
            ackMessage.nack();
         }

         throw new NonacknowledgmentReceivedException(ackMessage);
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

   public boolean isVerify()
   {
      return verify;
   }

   public void setVerify(boolean verify)
   {
      this.verify = verify;
   }

   private static final class OenAck
   {
      public Object msg;

      public boolean success = false;

      public boolean error = false;

      public String disposition;
   }
}
