package com.cerner.fsi.oen.plugin.step.core.objecttoobject;

import java.util.List;

import com.cerner.fsi.message.model.Message;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.script.BaseModifyMultipleScriptsStep;
import com.cerner.fsi.oen.plugin.step.core.script.BaseModifyScriptStep;

@HandledEventTypes(ProcessLevelEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.objecttoobject.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.objecttoobject.description")
public class ObjectToObjectStep extends BaseModifyMultipleScriptsStep
{
   public ObjectToObjectStep()
   {
   }

   public ObjectToObjectStep(List<String> scriptNames)
   {
      super(scriptNames);
   }

   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException
   {
      MessageContext messageContext = event.getMessageContext();

      Message payload = (Message) runScripts(event);

      // Set the payload containing the modified message object.
      messageContext.transformMessagePayload(MessagePayloadBuilder.createMessageObjectPayload(payload));
   }

   protected OenRequest createOenRequest(MessageContext messageContext) throws UnsupportedTypeConversionException
   {
      MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      OenRequest request = new OenRequest();
      request.org_msg = messagePayload.getContent(String.class);
      request.in_msg = messagePayload.getContent(Message.class);

      return request;
   }

   protected OenReply createOenReply(MessageContext messageContext)
   {
      OenReply reply = new OenReply();
      reply.headers = messageContext.getMessageHeaders();

      return reply;
   }

   private static final class OenRequest extends BaseModifyScriptStep.OenRequest
   {
      public String org_msg;

      public Message in_msg;

      protected String getOriginalMessage()
      {
         return org_msg;
      }

      protected void setOriginalMessage(String originalMessage)
      {
         org_msg = originalMessage;
      }

      protected Object getPayload()
      {
         return in_msg;
      }

      protected void setPayload(Object payload)
      {
         in_msg = (Message) payload;
      }
   }

   private static class OenReply extends BaseModifyScriptStep.OenReply
   {
      public Message out_msg;

      protected String getOriginalMessage()
      {
         return null;
      }

      protected void setOriginalMessage(String originalMessage)
      {
         // Do nothing
      }

      public Object getPayload()
      {
         return out_msg;
      }

      public void setPayload(Object payload)
      {
         out_msg = (Message) payload;
      }
   }
}
