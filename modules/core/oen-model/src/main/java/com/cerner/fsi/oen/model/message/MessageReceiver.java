package com.cerner.fsi.oen.model.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.DisconnectException;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.OpenConversationException;
import com.cerner.fsi.oen.model.connection.conversation.PushBasedConversation;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.connection.transaction.TransactionContext;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.subscription.SubscribableEventHandler;

public abstract class MessageReceiver extends OenWork implements EndpointLevelObject, SubscribableEventHandler<OpenEngineEvent>
{
   public static final long DEFAULT_RECEIVE_ACK_WAIT_TIME = 2000;

   private static final Logger log = LoggerFactory.getLogger(MessageReceiver.class);

   private final String name;

   private final Conversation<?> conversation;

   private final Connection<?> connection;

   private final SourceEndpoint endpoint;

   private volatile long acknowledgmentTimeout;

   private volatile long acknowledgmentRemainingTimeout;

   private volatile long elapsedTimeStart;

   private volatile long elapsedTimeEnd;

   public MessageReceiver(Conversation<?> conversation)
   {
      super(conversation.getEndpoint());

      this.conversation = conversation;

      connection = conversation.getConnection();
      endpoint = (SourceEndpoint) conversation.getEndpoint();
      acknowledgmentTimeout = endpoint.getAcknowledgmentTimeout();

      name = "{MsgReceiver:" + conversation.getName() + "}";
   }

   public synchronized void startReceiver()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_receiver.starting", name));
      }

      resetAcknowledgmentRemainingTimeout();

      if (conversation instanceof PushBasedConversation)
      {
         ((PushBasedConversation<?>) conversation).setReceiveWork(this);
      }

      try
      {
         conversation.open();
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return;
      }
      catch (OpenConversationException e)
      {
         handleException(e);
      }

      if (!ConnectionAdapterProfile.ThreadPolicy.MANAGED_THREADS.equals(connection.getConnectionAdapter().getThreadPolicy()))
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.started", name));
         }

         return;
      }

      // Multi-connection connection adapters should spawn a dedicated blocking i/o thread for the receiver.
      if (connection.getConnectionAdapter().isMultiConnection())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.submitting_work", name, OenWorkManager.RECEIVER_POOL));
         }

         oenContext.getWorkManager().getWorkPool(OenWorkManager.RECEIVER_POOL).getExecutor().execute(this);

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.started", name));
         }
      }
      // Single-connection connection adapters can block in the connector's thread.
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.started", name));
         }

         run();
      }
   }

   @Override
   public synchronized void doRun()
   {
      final boolean isMultiplexed = ConnectionAdapterProfile.ThreadPolicy.MULTIPLEXED.equals(connection.getConnectionAdapter()
            .getThreadPolicy());
      final boolean isManaged = ConnectionAdapterProfile.ThreadPolicy.MANAGED_THREADS.equals(connection.getConnectionAdapter()
            .getThreadPolicy());

      try
      {
         boolean received = false;
         boolean acknowledged = false;

         while (!conversation.isEnd())
         {
            final boolean conversationIsError = conversation.isError();
            final boolean conversationIsOpen = conversation.isOpen();

            if (log.isTraceEnabled())
            {
               log.trace("[conversationIsError = " + conversationIsError + "], [conversationIsOpen = " + conversationIsOpen + "]");
               log.trace("[received = " + received + "], [acknowledged = " + acknowledged + "]");
            }

            if (!conversationIsError && conversationIsOpen)
            {
               try
               {
                  acknowledged = acknowledged();
                  if (acknowledged)
                  {
                     if (!received)
                     {
                        received = receive();
                        acknowledged = acknowledged();
                     }
                  }
               }
               catch (WaitForAcknowledgmentSentTimeoutException e)
               {
                  acknowledged = false;
                  handleException(e);
               }

               if (log.isTraceEnabled())
               {
                  log.trace("[received = " + received + "], [acknowledged = " + acknowledged + "]");
               }

               final boolean completeCycle = received && acknowledged;

               if (completeCycle)
               {
                  received = acknowledged = false;
               }

               // Receiver does not manage this thread, so it must be returned to its external framework.
               if (isMultiplexed || (!isManaged && completeCycle))
               {
                  break;
               }

               Thread.yield();
            }
            else
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenModelI18n.get("oen.message_receiver.err.suspend", name, Thread.currentThread().getName()));
               }

               conversation.pauseUntilReady(-1);
            }
         }

         checkForEnd();
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return;
      }
      finally
      {
         if (connection.getConnectionAdapter().isMultiConnection())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.message_receiver.release_thread", name, Thread.currentThread().getName(),
                     OenWorkManager.RECEIVER_POOL));
            }
         }
      }
   }

   private boolean receive() throws InterruptedException
   {
      final SourceMessageContext message;

      try
      {
         message = (SourceMessageContext) conversation.read();
      }
      catch (ReadException e)
      {
         handleException(e);
         return false;
      }

      // A read without errors indicates that the receiver is functioning.
      endpoint.getErrorNotifier().notifyErrorRecovery(this);

      if (message == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.null_message", name));
         }

         return false;
      }

      if (!message.isSealed())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.incomplete_message", name));
         }

         return false;
      }

      try
      {
         handleMessage(message);
      }
      catch (TransactionException e)
      {
         handleException(e);
         return false;
      }

      return true;
   }

   private boolean acknowledged() throws WaitForAcknowledgmentSentTimeoutException, InterruptedException
   {
      if (!endpoint.isAcknowledgmentDriven())
      {
         return true;
      }

      final boolean isMultiplexed = ConnectionAdapterProfile.ThreadPolicy.MULTIPLEXED.equals(connection.getConnectionAdapter()
            .getThreadPolicy());

      final boolean checkTimeout;

      if (conversation.isAwaitingWriteAcknowledgment() && !conversation.isWriteAcknowledged())
      {
         // Non-multiplexing threads should pause and wait for an acknowledgment.
         if (!isMultiplexed)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.message_receiver.wait_for_ack", name, acknowledgmentRemainingTimeout));
            }

            elapsedTimeStart = System.currentTimeMillis();

            conversation.pauseUntilAcknowledged(acknowledgmentRemainingTimeout);

            checkTimeout = !conversation.isWriteAcknowledged();
         }
         else
         {
            checkTimeout = true;
         }
      }
      else
      {
         checkTimeout = false;
      }

      if (checkTimeout)
      {
         // Must be a non-infinite (not set or -1) timeout.
         if (acknowledgmentTimeout != -1)
         {
            elapsedTimeEnd = System.currentTimeMillis();
            elapsedTimeStart = elapsedTimeStart == 0 ? elapsedTimeEnd : elapsedTimeStart;
            acknowledgmentRemainingTimeout -= (elapsedTimeEnd - elapsedTimeStart);

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.message_receiver.check_ack_timeout", conversation, acknowledgmentRemainingTimeout));
            }

            if (acknowledgmentRemainingTimeout <= 0)
            {
               resetAcknowledgmentRemainingTimeout();
               throw new WaitForAcknowledgmentSentTimeoutException(OenModelI18n.get("oen.message_receiver.err.ack_timed_out", name,
                       acknowledgmentTimeout), conversation);
            }

            // Multiplexing threads should continue multiplexing, making note of the elapsed time between calls to the receiver to
            // check for the acknowledgment.
            if (isMultiplexed)
            {
               elapsedTimeStart = System.currentTimeMillis();
            }
         }
      }
      else
      {
         resetAcknowledgmentRemainingTimeout();
         conversation.clearAcknowledgmentFlags();

         // Ack indicates that the receiver is functioning.
         endpoint.getErrorNotifier().notifyErrorRecovery(this);
      }

      return !checkTimeout;
   }

   private void resetAcknowledgmentRemainingTimeout()
   {
      acknowledgmentRemainingTimeout = acknowledgmentTimeout;
      elapsedTimeStart = 0;
      elapsedTimeEnd = 0;
   }

   private void checkForEnd() throws InterruptedException
   {
      if (conversation.isEnd())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_receiver.conversation_is_end", name));
         }

         if (conversation.isOpen())
         {
            try
            {
               conversation.close(false);
            }
            catch (CloseConversationException e)
            {
               handleException(e);
            }
            catch (DisconnectException e)
            {
               handleException(e);
            }
         }

         // Ending the receiver indicates error-recovery.
         endpoint.getErrorNotifier().notifyErrorRecovery(this);

         endReceiver();
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.message_receiver.conversation_not_end", conversation.getName()));
         }
      }
   }

   protected abstract void endReceiver();

   protected void handleMessage(SourceMessageContext message) throws TransactionException, InterruptedException
   {
      handle(new MessageReceivedEvent(message));

      for (ComChannel comChannel : endpoint.getRegisteredComChannels())
      {
         if (comChannel.getSourceEndpoints().contains(endpoint))
         {
            FlowMessageContext dispatchMessage = message.dispatch(comChannel);

            // The connection will participate in a transaction that may or may not begin. Since the transaction is beginning after
            // the message was already read, go ahead and mark the resulting context for this connection as complete.
            TransactionContext<?> transactionContext = connection.participate(dispatchMessage.getTransaction());
            if (transactionContext != null)
            {
               transactionContext.complete();
            }

            comChannel.process(dispatchMessage);
         }
      }
   }

   @Override
   public void handleException(Exception e)
   {
      endpoint.getErrorNotifier().notifyError(this);

      super.handleException(e);
   }

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }
}