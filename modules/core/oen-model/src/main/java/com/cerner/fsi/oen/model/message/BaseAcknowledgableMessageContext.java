package com.cerner.fsi.oen.model.message;

import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.common.util.FrozenCapacityRollingList;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public abstract class BaseAcknowledgableMessageContext extends BaseMessageContext implements AcknowledgableMessageContext
{
   protected final FrozenCapacityRollingList<MessagePayload<?>> ackMessagePayloadTransforms = new FrozenCapacityRollingList<MessagePayload<?>>(
         3, 0);

   protected volatile AckMessageContext ackMessageContext;

   protected BaseAcknowledgableMessageContext(MessageRole messageRole, MessageDirection messageDirection,
         MessageExchange messageExchange, MessageHeaders messageHeaders)
   {
      super(messageRole, messageDirection, messageExchange, messageHeaders);
   }

   /**
    * @see com.cerner.fsi.oen.model.message.AcknowledgableMessageContext#getAckMessagePayload()
    */
   public MessagePayload<?> getAckMessagePayload()
   {
      messageLock.lock();
      try
      {

         return ackMessagePayloadTransforms.size() > 0 ? ackMessagePayloadTransforms.getLast() : null;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   /**
    * @see com.cerner.fsi.oen.model.message.AcknowledgableMessageContext#getAckMessagePayloadHistory()
    */
   public List<MessagePayload<?>> getAckMessagePayloadHistory()
   {
      messageLock.lock();
      try
      {
         return new LinkedList<MessagePayload<?>>(ackMessagePayloadTransforms);
      }
      finally
      {
         messageLock.unlock();
      }
   }

   /**
    * @see com.cerner.fsi.oen.model.message.AcknowledgableMessageContext#getOriginalAckMessagePayload()
    */
   public MessagePayload<?> getOriginalAckMessagePayload()
   {
      messageLock.lock();
      try
      {
         return ackMessagePayloadTransforms.size() > 0 ? ackMessagePayloadTransforms.getFirst() : null;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   /**
    * @see com.cerner.fsi.oen.model.message.AcknowledgableMessageContext#transformAckMessagePayload(com.cerner.fsi.oen.model.message.payload.MessagePayload)
    */
   public void transformAckMessagePayload(MessagePayload<?> ackMessagePayload)
   {
      messageLock.lock();
      try
      {
         ackMessagePayloadTransforms.add(ackMessagePayload);
      }
      finally
      {
         messageLock.unlock();
      }
   }

   /**
    * @see com.cerner.fsi.oen.model.message.AcknowledgableMessageContext#getAckMessageContext()
    */
   public AckMessageContext getAckMessageContext()
   {
      return ackMessageContext;
   }

   void setAckMessageContext(AckMessageContext ackMessageContext)
   {
      this.ackMessageContext = ackMessageContext;
   }

}
