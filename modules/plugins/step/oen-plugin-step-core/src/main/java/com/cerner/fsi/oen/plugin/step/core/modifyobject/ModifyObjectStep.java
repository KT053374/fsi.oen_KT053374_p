package com.cerner.fsi.oen.plugin.step.core.modifyobject;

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
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.modifyobject.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.modifyobject.description")
public class ModifyObjectStep extends BaseModifyMultipleScriptsStep
{
   public ModifyObjectStep()
   {
   }

   public ModifyObjectStep(List<String> scriptNames)
   {
      super(scriptNames);
   }

   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException
   {
      Message payload = (Message) runScripts(event);

      // Set the payload containing the modified message object.
      event.getMessageContext().transformMessagePayload(MessagePayloadBuilder.createMessageObjectPayload(payload));
   }

   protected OenRequest createOenRequest(MessageContext messageContext)
   {
      return null;
   }

   protected OenReply createOenReply(MessageContext messageContext) throws UnsupportedTypeConversionException
   {
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      OenReply reply = new OenReply();
      reply.headers = messageContext.getMessageHeaders();
      reply.org_msg = messagePayload.getContent(String.class);
      reply.out_msg = messagePayload.getContent(Message.class);

      return reply;
   }

   private static final class OenReply extends BaseModifyScriptStep.OenReply
   {
      public String org_msg;

      public Message out_msg;

      protected String getOriginalMessage()
      {
         return org_msg;
      }

      protected void setOriginalMessage(String origMessage)
      {
         org_msg = origMessage;
      }

      protected Object getPayload()
      {
         return out_msg;
      }

      protected void setPayload(Object payload)
      {
         out_msg = (Message) payload;
      }
   }
}
