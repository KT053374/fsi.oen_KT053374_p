package com.cerner.fsi.oen.plugin.step.core.message;

import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ MessageLevelEvent.class, ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.clearmessageheadersstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.clearmessageheadersstep.description")
public class ClearMessageHeadersStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.clearmessageheaders.headers.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.clearmessageheaders.headers.description")
   @PropertyRequired(false)
   private List<String> headers;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.clearmessageheaders.exchange.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.clearmessageheaders.exchange.description")
   @PropertyRequired(false)
   private boolean exchange;

   protected void handleEvent(MessageLevelEvent event)
   {
      clearHeaders(event, event.getMessageContext());
   }

   protected void handleEvent(ProcessLevelEvent event)
   {
      clearHeaders(event, event.getMessageContext());
   }

   private void clearHeaders(OpenEngineEvent event, MessageContext messageContext)
   {
      if (messageContext == null)
      {
         return;
      }

      MessageHeaders messageHeaders;
      if (isExchange())
      {
         messageHeaders = messageContext.getMessageExchange().getMessageHeaders();
      }
      else
      {
         messageHeaders = messageContext.getMessageHeaders();
      }

      List<String> headers = getHeaders();

      if (headers != null)
      {
         for (String header : headers)
         {
            messageHeaders.clear(header);
         }
      }
   }

   public List<String> getHeaders()
   {
      return headers;
   }

   public void setHeaders(List<String> headers)
   {
      this.headers = headers;
   }

   public boolean isExchange()
   {
      return exchange;
   }

   public void setExchange(boolean exchange)
   {
      this.exchange = exchange;
   }
}
