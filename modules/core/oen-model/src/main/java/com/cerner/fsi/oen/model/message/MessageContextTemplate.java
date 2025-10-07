package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public class MessageContextTemplate
{
   private final FlowMessageContext messageContext;

   private MessageHeaders messageHeaders;

   private MessagePayload<?> messagePayload;

   public MessageContextTemplate(FlowMessageContext messageContext)
   {
      this.messageContext = messageContext;
      reset();
   }

   public FlowMessageContext getMessageContext()
   {
      return messageContext;
   }

   public MessageHeaders getMessageHeaders()
   {
      return messageHeaders;
   }

   public MessagePayload<?> getMessagePayload()
   {
      return messagePayload;
   }

   public void setMessagePayload(MessagePayload<?> messagePayload)
   {
      this.messagePayload = messagePayload;
   }

   public FlowMessageContext split()
   {
      return messageContext.split(messageHeaders.getAll(false), messagePayload);
   }

   public FlowMessageContext apply()
   {
      messageContext.getMessageHeaders().setAll(messageHeaders.getAll(false));

      if (messagePayload != null)
      {
         messageContext.transformMessagePayload(messagePayload);
      }

      reset();

      return messageContext;
   }

   public void reset()
   {
      messageHeaders = new MessageHeaders(messageContext.getMessageHeaders().getAll(false));
      messageHeaders.setParent(messageContext.getMessageExchange().getMessageHeaders());
      messagePayload = null;
   }

}
