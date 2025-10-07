package com.cerner.fsi.oen.plugin.step.core.modifyraw;

import java.util.List;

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
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.modifyrawstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.modifyrawstep.description")
public class ModifyRawStep extends BaseModifyMultipleScriptsStep
{
   public ModifyRawStep()
   {
   }

   public ModifyRawStep(List<String> scriptNames)
   {
      super(scriptNames);
   }

   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException
   {
      MessageContext messageContext = event.getMessageContext();

      String payload = (String) runScripts(event);

      // Set the modified flat text message. The original message is considered permanently modified now and will become the new
      // "original" message in subsequent modify script steps.
      messageContext.transformMessagePayload(MessagePayloadBuilder.createStringPayload(payload));
   }

   protected OenRequest createOenRequest(MessageContext messageContext) throws UnsupportedTypeConversionException
   {
      MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      OenRequest request = new OenRequest();
      request.org_msg = messagePayload.getContent(String.class);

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

      protected Object getPayload()
      {
         return org_msg;
      }

      protected void setPayload(Object payload)
      {
         org_msg = (String) payload;
      }

      protected String getOriginalMessage()
      {
         return org_msg;
      }

      protected void setOriginalMessage(String originalMessage)
      {
         org_msg = originalMessage;
      }
   }

   private static final class OenReply extends BaseModifyScriptStep.OenReply
   {
      public String out_msg;

      protected String getOriginalMessage()
      {
         return null;
      }

      protected void setOriginalMessage(String origMessage)
      {
         // Do nothing
      }

      protected Object getPayload()
      {
         return out_msg;
      }

      protected void setPayload(Object payload)
      {
         out_msg = (String) payload;
      }
   }
}
