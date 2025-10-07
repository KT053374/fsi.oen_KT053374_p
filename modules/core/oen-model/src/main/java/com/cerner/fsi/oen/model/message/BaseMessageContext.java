package com.cerner.fsi.oen.model.message;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.util.FrozenCapacityRollingList;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;

public abstract class BaseMessageContext implements MessageContext
{
   protected static final Logger log = LoggerFactory.getLogger(MessageContext.class);

   private final UUID messageUUID;

   protected final MessageRole messageRole;

   protected final MessageExchange messageExchange;

   protected final MessageDirection messageDirection;

   protected final MessageHeaders messageHeaders;

   protected final OenLock messageLock = new OenLock(this);

   private final Condition sealedCondition = messageLock.newCondition();

   // Message state

   // all
   protected static final int MESSAGE_STATE_FLAG_UNSEALED = 0x0000; // 0000 0000 0000
   protected static final int MESSAGE_STATE_FLAG_SEALED = 0x0001; // 0000 0000 0001

   // source
   protected static final int MESSAGE_STATE_FLAG_FAILED = 0x0002; // 0000 0000 0010
   protected static final int MESSAGE_STATE_FLAG_DEFERRED = 0x0020; // 000 0010 0000

   // flow
   protected static final int MESSAGE_STATE_FLAG_SKIPPED = 0x0004; // 0000 0000 0100
   protected static final int MESSAGE_STATE_FLAG_PROCESSED = 0x0008; // 0000 0000 1000

   // ack
   protected static final int MESSAGE_STATE_FLAG_NACKED = 0x0010; // 0000 0001 0000

   protected volatile int messageState = MESSAGE_STATE_FLAG_UNSEALED;

   private final FrozenCapacityRollingList<MessagePayload<?>> messagePayloadTransforms = new FrozenCapacityRollingList<MessagePayload<?>>(
         3, 0);

   protected final Collection<MessageContextCallback> messageContextCallbacks = Collections.synchronizedCollection(new LinkedList<MessageContextCallback>());

   public BaseMessageContext(MessageRole messageRole, MessageDirection messageDirection, MessageExchange messageExchange,
         MessageHeaders messageHeaders)
   {
      this.messageRole = messageRole;
      this.messageDirection = messageDirection;
      this.messageExchange = messageExchange;
      this.messageHeaders = messageHeaders;

      messageUUID = UUID.randomUUID();
   }

   protected abstract String initName();

   @Override
   public void seal()
   {
      messageLock.lock();
      try
      {
         if (getMessagePayload() == null)
         {
            throw new IllegalStateException();
         }

         if (isSealed())
         {
            return;
         }

         doSeal();

         messageState |= MESSAGE_STATE_FLAG_SEALED;

         sealedCondition.signalAll();
      }
      finally
      {
         messageLock.unlock();
      }
   }

   protected abstract void doSeal();

   @Override
   public MessageRole getMessageRole()
   {
      return messageRole;
   }

   @Override
   public MessageDirection getMessageDirection()
   {
      return messageDirection;
   }

   @Override
   public MessageExchange getMessageExchange()
   {
      return messageExchange;
   }

   @Override
   public MessageHeaders getMessageHeaders()
   {
      return messageHeaders;
   }

   @Override
   public MessagePayload<?> getMessagePayload()
   {
      messageLock.lock();
      try
      {
         return messagePayloadTransforms.size() > 0 ? messagePayloadTransforms.getLast() : null;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   @Override
   public List<MessagePayload<?>> getMessagePayloadHistory()
   {
      messageLock.lock();
      try
      {
         return new LinkedList<MessagePayload<?>>(messagePayloadTransforms);
      }
      finally
      {
         messageLock.unlock();
      }
   }

   @Override
   public MessagePayload<?> getOriginalMessagePayload()
   {
      messageLock.lock();
      try
      {
         return messagePayloadTransforms.size() > 0 ? messagePayloadTransforms.getFirst() : null;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   @Override
   public void transformMessagePayload(MessagePayload<?> messagePayload)
   {
      if (messagePayload == null)
      {
         throw new NullPointerException("messagePayload");
      }

      messageLock.lock();
      try
      {
         messagePayloadTransforms.add(messagePayload);
      }
      finally
      {
         messageLock.unlock();
      }
   }

   @Override
   public UUID getId()
   {
      return messageUUID;
   }

   public Integer getMessageSequence()
   {
      return (Integer) messageHeaders.get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_SEQUENCE);
   }

   @Override
   public boolean isSealed()
   {
      return (messageState & MESSAGE_STATE_FLAG_SEALED) > 0;
   }

   @Override
   public boolean pauseUntilSealed(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(messageLock, sealedCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isSealed();
         }
      }.pause(timeout);
   }

   @Override
   public int hashCode()
   {
      return messageUUID.hashCode();
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof MessageContext)
      {
         return this.messageUUID.equals(((MessageContext) obj).getId());
      }

      return false;
   }

   @Override
   public OenContext getOenContext()
   {
      return messageExchange.getOenContext();
   }

   @Override
   public void addMessageContextCallback(MessageContextCallback callback)
   {
      messageContextCallbacks.add(callback);
   }

   @Override
   public void removeMessageContextCallback(MessageContextCallback callback)
   {
      messageContextCallbacks.remove(callback);
   }

   protected static String abrev(MessageRole role)
   {
      switch (role)
      {
         case SOURCE:
            return "Src";
         case ACK:
            return "Ack";
         case FLOW:
            return "Flw";
         case DESTINATION:
            return "Dst";
         default:
            return "";
      }
   }

   protected static String abrev(MessageDirection direction)
   {
      switch (direction)
      {
         case RECEIVING:
            return "Rcv";
         case SENDING:
            return "Snd";
         default:
            return "";
      }
   }
}
