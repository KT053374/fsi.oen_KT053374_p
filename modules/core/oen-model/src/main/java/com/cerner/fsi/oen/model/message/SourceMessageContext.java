package com.cerner.fsi.oen.model.message;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;

public class SourceMessageContext extends BaseAcknowledgableMessageContext implements AcknowledgableMessageContext
{
   private final String name;

   private List<FlowMessageContext> dispatchedMessages = new LinkedList<FlowMessageContext>();

   private volatile Long deferTime;

   SourceMessageContext(MessageExchange messageExchange, MessageHeaders messageHeaders)
   {
      super(MessageRole.SOURCE, MessageDirection.RECEIVING, messageExchange, messageHeaders);

      name = initName();
   }

   @Override
   protected String initName()
   {
      return "{MsgCtx-" + abrev(messageRole) + "-" + abrev(messageDirection) + "-SEQ-" + getMessageSequence() + ":"
            + getMessageExchange().getName() + "}";
   }

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public Conversation<?> getConversation()
   {
      return messageExchange.getSourceConversation();
   }

   @Override
   public Connection<?> getConnection()
   {
      return messageExchange.getSourceConnection();
   }

   @Override
   public SourceEndpoint getEndpoint()
   {
      return messageExchange.getSourceEndpoint();
   }

   @Override
   protected void doSeal()
   {
      messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_SEQUENCE, messageExchange.getAndIncrementSequence());
   }

   public FlowMessageContext dispatch(ComChannel comChannel)
   {
      messageLock.lock();
      try
      {
         FlowMessageContext dispatchMessage = messageExchange.createFlowMessage(this, comChannel);
         dispatchMessage.transformMessagePayload(getMessagePayload());
         dispatchMessage.seal();

         dispatchedMessages.add(dispatchMessage);

         return dispatchMessage;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public List<FlowMessageContext> getDispatchedMessages()
   {
      messageLock.lock();
      try
      {
         return new ArrayList<FlowMessageContext>(dispatchedMessages);
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public boolean fail()
   {
      messageLock.lock();
      try
      {
         if (isFailed())
         {
            return false;
         }

         messageState |= MESSAGE_STATE_FLAG_FAILED;
         return true;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public boolean isFailed()
   {
      return (messageState & MESSAGE_STATE_FLAG_FAILED) > 0;
   }
   
   public boolean defer(long deferTime)
   {
      messageLock.lock();
      try
      {
         if (isDeferred())
         {
            return false;
         }

         messageState |= MESSAGE_STATE_FLAG_DEFERRED;
         
         this.deferTime = deferTime;
         
         return true;
      }
      finally
      {
         messageLock.unlock();
      }
   }
   
   public boolean isDeferred()
   {
      return(messageState & MESSAGE_STATE_FLAG_DEFERRED) > 0;
   }
   
   public Long getDeferTime()
   {
      return this.deferTime;
   }
}
