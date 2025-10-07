package com.cerner.fsi.oen.model.message;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionContext;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.connection.transaction.TransactionListener;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.subscription.SubscribableEventHandler;

public class MessageSender implements EndpointLevelObject, SubscribableEventHandler<OpenEngineEvent>, Disposable
{
   public static final String PROPERTY_ACTIVE_SENDING_COUNT = "activeSendingCount";

   public static final String PROPERTY_LAST_SENT_TIMESTAMP = "lastSentTimestamp";

   private static final Logger log = LoggerFactory.getLogger(MessageSender.class);

   private final String name;

   private volatile boolean disposed;

   private volatile int activeSendingCount;

   private volatile long lastSentTimestamp;

   private final OenLock endpointLock;

   private final Condition noActiveSending;

   private final DestinationEndpoint endpoint;

   private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

   public MessageSender(DestinationEndpoint endpoint)
   {
      this.endpoint = endpoint;
      this.endpointLock = endpoint.getLock();
      this.noActiveSending = endpointLock.newCondition();

      name = "{MsgSender:" + endpoint.getName() + "}";
   }

   public void send(final FlowMessageContext messageContext) throws SendException, MessageNotSentException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.message_sender.prepare_send", name, messageContext.getName()));
      }

      if (messageContext.isSkipped())
      {
         return;
      }

      endpointLock.lock();
      try
      {
         if (isDisposed())
         {
            return;
         }

         if (messageContext.isSkipped())
         {
            return;
         }

         if (!endpoint.isActive())
         {
            throw new MessageNotSentException(OenModelI18n.get("oen.message_sender.err.not_sent", name, messageContext.getName()),
                  endpoint, messageContext);
         }

         incrementActiveSendingCount(1);
      }
      finally
      {
         endpointLock.unlock();
      }

      DestinationMessageContext destinationMessage = null;
      SendException exception = null;
      boolean sent = false;
      Connection<?> connection = null;
      TransactionContext<?> transactionContext = null;
      Conversation<?> conversation = null;

      try
      {
         connection = endpoint.getConnectionAdapter().acquireConnection();
         if (connection != null)
         {
            conversation = connection.connect();
            if (conversation != null)
            {
               conversation.open();

               transactionContext = setupTransaction(connection, conversation, messageContext.getTransaction());

               destinationMessage = messageContext.dispatch(conversation);

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.message_sender.sending", name, destinationMessage.getName(),
                        getMessageString(destinationMessage, false)));
               }

               if (conversation.write(destinationMessage))
               {
                  sent = conversation.flush();
               }
            }
         }
      }
      catch (BaseEndpointLevelException e)
      {
         exception = new SendException(e, endpoint, messageContext);
         exception.getExceptionCascade().add(e);
      }
      catch (TransactionException e)
      {
         exception = new SendException(e, endpoint, messageContext);
         exception.getExceptionCascade().add(e);
      }

      // Allow the write to be committed if the connection is participating in a transaction.
      if (transactionContext != null)
      {
         transactionContext.complete();
      }
      // A connection was made without an error, but it is not participating in a transaction. If
      // there is no acknowledgment to
      // read, release the connection now.
      else if (connection != null && exception == null)
      {
         try
         {
            if (conversation == null || !conversation.isAwaitingAcknowledgment())
            {
               connection.release();
            }
         }
         catch (BaseEndpointLevelException e)
         {
            handle(e);
         }
      }

      endpointLock.lock();
      try
      {
         incrementActiveSendingCount(-1);

         if (activeSendingCount == 0)
         {
            noActiveSending.signalAll();
         }

         if (exception != null)
         {
            throw exception;
         }
      }
      finally
      {
         endpointLock.unlock();
      }

      if (sent)
      {
         setLastSentTimestamp(System.currentTimeMillis());

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.message_sender.sent", name, destinationMessage.getName(),
                  getMessageString(destinationMessage, true)));
         }

         handle(new MessageSentEvent(destinationMessage));
      }
      else
      {
         throw new MessageNotSentException(OenModelI18n.get("oen.message_sender.err.not_sent", name, messageContext.getName()),
               endpoint, messageContext);
      }
   }

   private TransactionContext<?> setupTransaction(final Connection<?> connection, final Conversation<?> conversation,
         final Transaction transaction) throws TransactionException, InterruptedException
   {
      TransactionContext<?> transactionContext = null;

      if (transaction.isBegin())
      {
         transactionContext = connection.participate(transaction);
         if (transactionContext != null)
         {
            transaction.addListener(new TransactionListener()
            {
               @Override
               public void notifyBegin() throws Exception
               {
               }

               @Override
               public void notifyRollback() throws Exception
               {
                  if (conversation == null || !conversation.isAwaitingAcknowledgment())
                  {
                     connection.release();
                  }
               }

               @Override
               public void notifyCommit(boolean finalPhase) throws Exception
               {
                  if (conversation == null || !conversation.isAwaitingAcknowledgment())
                  {
                     connection.release();
                  }
               }

               @Override
               public void notifyCancel()
               {
               }
            });
         }
      }

      return transactionContext;
   }

   @Override
   public void handle(OpenEngineEvent event) throws InterruptedException
   {
      endpoint.getOenContext().getStepManager().submitEvent(event);
   }

   public boolean pauseUntilNotSending(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(endpointLock, noActiveSending)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return activeSendingCount == 0;
         }
      }.pause(timeout);
   }

   @Override
   public void dispose()
   {
      endpointLock.lock();
      try
      {
         pauseUntilNotSending(-1);
         disposed = true;
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return;
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   @Override
   public boolean isDisposed()
   {
      return disposed;
   }

   @Override
   public String getName()
   {
      return name;
   }

   public int getActiveSendingCount()
   {
      return activeSendingCount;
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   private String getMessageString(DestinationMessageContext messageContext, boolean sent)
   {
      String messageString = null;
      MessagePayload<?> messagePayload = sent ? messageContext.getWrittenMessagePayload() : messageContext.getMessagePayload();
      if (messagePayload != null)
      {
         try
         {
            messageString = messagePayload.getContent(String.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            if (log.isTraceEnabled())
            {
               log.trace(e.getMessage());
            }
         }
      }
      return messageString;
   }

   public int getActiveReceivingCount()
   {
      return activeSendingCount;
   }

   private void incrementActiveSendingCount(int delta)
   {
      endpointLock.lock();
      try
      {
         propertyChangeSupport.firePropertyChange(PROPERTY_ACTIVE_SENDING_COUNT, this.activeSendingCount,
               this.activeSendingCount += delta);

         if (log.isTraceEnabled())
         {
            log.trace("[activeSendingCount = " + activeSendingCount + "]");
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   public long getLastSentTimestamp()
   {
      return lastSentTimestamp;
   }

   public void setLastSentTimestamp(long lastSentTimestamp)
   {
      endpointLock.lock();
      try
      {
         propertyChangeSupport.firePropertyChange(PROPERTY_LAST_SENT_TIMESTAMP, this.lastSentTimestamp,
               this.lastSentTimestamp = lastSentTimestamp);

         if (log.isTraceEnabled())
         {
            log.trace("[lastSentTimestamp = " + lastSentTimestamp + "]");
         }
      }
      finally
      {
         endpointLock.unlock();
      }
   }

   public void addPropertyChangeListener(String propertyName, PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyName, propertyChangeListener);
   }

   public void removePropertyChangeListener(String propertyName, PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyName, propertyChangeListener);
   }

   public void addPropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyChangeListener);
   }

   public void removePropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyChangeListener);
   }
}
