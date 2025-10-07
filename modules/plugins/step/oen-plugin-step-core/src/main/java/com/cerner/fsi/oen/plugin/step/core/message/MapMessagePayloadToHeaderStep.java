package com.cerner.fsi.oen.plugin.step.core.message;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;

@HandledEventTypes({ MessageLevelEvent.class, ProcessLevelEvent.class })
public class MapMessagePayloadToHeaderStep extends BaseStep
{
   @Property
   protected volatile boolean move;

   @Property
   protected volatile boolean exchange;

   @Property
   protected volatile String toHeader;

   @Property
   protected boolean overwrite = true;

   @Property
   protected boolean overwriteNull = true;

   public MapMessagePayloadToHeaderStep()
   {
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      mapMessagePayloadToHeader(event, event.getMessageContext());
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      mapMessagePayloadToHeader(event, event.getMessageContext());
   }

   private void mapMessagePayloadToHeader(OpenEngineEvent event, MessageContext messageContext)
   {
      final String toHeader = getToHeader();

      if (toHeader == null)
      {
         return;
      }

      final Object content = messageContext.getMessagePayload().getContent();

      final MessageHeaders toMessageHeaders;
      if (isExchange())
      {
         toMessageHeaders = messageContext.getMessageExchange().getMessageHeaders();
      }
      else
      {
         toMessageHeaders = messageContext.getMessageHeaders();
      }

      final boolean overwrite = isOverwrite();
      final boolean overwriteNull = isOverwriteNull();

      if (overwrite)
      {
         setHeader(toMessageHeaders, toHeader, content);
      }
      else
      {
         Object toValue = toMessageHeaders.get(toHeader);

         if (overwriteNull || toValue != null || !toMessageHeaders.isHeaderSet(toHeader))
         {
            setHeader(toMessageHeaders, toHeader, content);
         }
      }

      if (isMove())
      {
         messageContext.transformMessagePayload(MessagePayloadBuilder.createNullPayload());
      }
   }

   private void setHeader(MessageHeaders messageHeaders, String headerKey, Object value)
   {
      messageHeaders.set(headerKey, value);
   }

   public boolean isMove()
   {
      return move;
   }

   public void setMove(boolean move)
   {
      this.move = move;
   }

   public boolean isExchange()
   {
      return exchange;
   }

   public void setExchange(boolean exchange)
   {
      this.exchange = exchange;
   }

   public String getToHeader()
   {
      return toHeader;
   }

   public void setToHeader(String toHeader)
   {
      this.toHeader = toHeader;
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

}
