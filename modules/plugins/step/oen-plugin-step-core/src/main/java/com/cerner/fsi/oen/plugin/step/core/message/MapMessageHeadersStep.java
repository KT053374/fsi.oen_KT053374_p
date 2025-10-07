package com.cerner.fsi.oen.plugin.step.core.message;

import java.lang.reflect.Array;
import java.text.NumberFormat;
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
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.setexchangemessageheadersstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.setexchangemessageheadersstep.description")
public class MapMessageHeadersStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.fromheaders.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.fromheaders.description")
   @PropertyRequired(false)
   private List<String> fromHeaders;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.toheaders.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.toheaders.description")
   @PropertyRequired(false)
   private List<String> toHeaders;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.exchange.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.exchange.description")
   @PropertyRequired(false)
   private boolean exchange;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.overwrite.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.overwrite.description")
   @PropertyRequired(false)
   private boolean overwrite = true;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.overwritenull.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.overwritenull.description")
   @PropertyRequired(false)
   private boolean overwriteNull = true;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.arrayindex.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.arrayindex.description")
   @PropertyRequired(false)
   private int arrayIndex = -1;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.castto.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapmessageheaders.castto.description")
   @PropertyRequired(false)
   private String castTo;

   @Override
   protected void handleEvent(MessageLevelEvent event)
   {
      mapMessageHeaders(event, event.getMessageContext());
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event)
   {
      mapMessageHeaders(event, event.getMessageContext());
   }

   private void mapMessageHeaders(OpenEngineEvent event, MessageContext messageContext)
   {
      if (messageContext == null)
      {
         return;
      }

      MessageHeaders fromMessageHeaders = messageContext.getMessageHeaders();

      MessageHeaders toMessageHeaders;
      if (isExchange())
      {
         toMessageHeaders = messageContext.getMessageExchange().getMessageHeaders();
      }
      else
      {
         toMessageHeaders = messageContext.getMessageHeaders();
      }

      List<String> fromHeaders = getFromHeaders();
      List<String> toHeaders = getToHeaders();

      if ((fromHeaders != null && toHeaders != null) && fromHeaders.size() != toHeaders.size())
      {
         throw new IllegalStateException();
      }

      boolean overwrite = isOverwrite();
      boolean overwriteNull = isOverwriteNull();

      if (fromHeaders != null)
      {
         for (int i = 0, sz = fromHeaders.size(); i < sz; i++)
         {
            String fromHeader = fromHeaders.get(i);
            Object fromValue = fromMessageHeaders.get(fromHeader);

            String toHeader = toHeaders != null ? toHeaders.get(i) : fromHeader;

            if (overwrite)
            {
               setHeader(toMessageHeaders, toHeader, fromValue);
            }
            else
            {
               Object toValue = toMessageHeaders.get(toHeader);

               if (overwriteNull || toValue != null || !toMessageHeaders.isHeaderSet(toHeader))
               {
                  setHeader(toMessageHeaders, toHeader, fromValue);
               }
            }
         }
      }
   }

   private void setHeader(final MessageHeaders messageHeaders, final String headerKey, Object value)
   {
      if (value != null)
      {
         final int arrayIndex = getArrayIndex();
         if (arrayIndex >= 0)
         {
            if (value.getClass().isArray())
            {
               if (Array.getLength(value) < arrayIndex)
               {
                  // array index out of bounds; do not set header value.
                  return;
               }
               else
               {
                  value = Array.get(value, arrayIndex);
               }
            }
            else if (value instanceof List)
            {
               if (((List<?>) value).size() < arrayIndex)
               {
                  // list index out of bounds; do not set header value.
                  return;
               }
               else
               {
                  value = ((List<?>) value).get(arrayIndex);
               }
            }
         }
      }

      String castTo = getCastTo();
      if ("String".equals(castTo))
      {
         if (value instanceof Number)
         {
            NumberFormat nf = NumberFormat.getInstance();
            nf.setGroupingUsed(false);
            value = nf.format(value);
         }
         else
         {
            value = String.valueOf(value);
         }
      }

      messageHeaders.set(headerKey, value);
   }

   public List<String> getFromHeaders()
   {
      return fromHeaders;
   }

   public void setFromHeaders(List<String> fromHeaders)
   {
      this.fromHeaders = fromHeaders;
   }

   public List<String> getToHeaders()
   {
      return toHeaders;
   }

   public void setToHeaders(List<String> toHeaders)
   {
      this.toHeaders = toHeaders;
   }

   public boolean isExchange()
   {
      return exchange;
   }

   public void setExchange(boolean exchange)
   {
      this.exchange = exchange;
   }

   public boolean isOverwrite()
   {
      return overwrite;
   }

   public void setOverwrite(boolean overwrite)
   {
      this.overwrite = overwrite;
   }

   public boolean isOverwriteNull()
   {
      return overwriteNull;
   }

   public void setOverwriteNull(boolean overwriteNull)
   {
      this.overwriteNull = overwriteNull;
   }

   public int getArrayIndex()
   {
      return arrayIndex;
   }

   public void setArrayIndex(int arrayIndex)
   {
      this.arrayIndex = arrayIndex;
   }

   public String getCastTo()
   {
      return castTo;
   }

   public void setCastTo(String castTo)
   {
      this.castTo = castTo;
   }
}
