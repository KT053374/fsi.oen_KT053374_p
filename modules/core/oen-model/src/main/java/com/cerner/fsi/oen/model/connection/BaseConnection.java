package com.cerner.fsi.oen.model.connection;

import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.OenModuleBoundary;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.ConversationReference;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.TransactionContext;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class BaseConnection<C extends ConnectionAdapter<?>> implements Connection<C>, Acquirable
{
   protected final Logger log = LoggerFactory.getLogger(getClass());

   private final UUID connectionId;

   protected final String name;

   private volatile ConnectionState connectionState = ConnectionState.CONNECT_READY;

   private volatile boolean init;

   private volatile boolean error;

   private volatile boolean interrupt;

   private volatile boolean acquired;

   private final int connectionInstance;

   private volatile Conversation<C> conversation;

   protected final OenLock connectionLock = new OenLock(this);

   private final Condition canConnectCondition = connectionLock.newCondition();

   private final Condition interruptClearCondition = connectionLock.newCondition();

   private final Condition disconnectedCondition = connectionLock.newCondition();

   protected final C connectionAdapter;

   protected final Endpoint endpoint;

   private final ClassLoader classLoader;

   public BaseConnection(C connectionAdapter)
   {
      this.connectionAdapter = connectionAdapter;
      this.endpoint = connectionAdapter.getEndpoint();
      this.classLoader = connectionAdapter.getClass().getClassLoader();

      this.connectionId = UUID.randomUUID();
      this.connectionInstance = 1 + connectionAdapter.getConnectionTotalCount();

      name = "{Conn-#" + connectionInstance + ":" + endpoint.getName() + "}";
   }

   @Override
   public void init()
   {
      connectionLock.lock();
      try
      {
         if (isInit())
         {
            return;
         }

         conversation = initConversation(connectionLock);

         init = true;
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   protected abstract Conversation<C> initConversation(OenLock connectionLock);

   @Override
   public boolean isInit()
   {
      return init;
   }

   @Override
   public Conversation<C> connect() throws ConnectException, InterruptedException
   {
      assertState();

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection.connect", name, conversation.getName()));
      }

      connectionLock.lock();
      try
      {
         if (!isError() && isConnected())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection.connect.reusing_existing", name, conversation.getName()));
            }

            return conversation;
         }

         if (isError() || !isConnectReady())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection.err.invalid_state", name,
                     OenModelI18n.get("oen.connection.state." + connectionState.name())));
            }

            return null;
         }

         changeState(ConnectionState.CONNECTING);
      }
      finally
      {
         connectionLock.unlock();
      }

      boolean connected = false;
      ConnectException exception = null;
      try
      {
         connected = OenModuleBoundary.execute(new Callable<Boolean>()
         {
            @Override
            public Boolean call() throws Exception
            {
               return doConnect();
            }
         }, classLoader);
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (ConnectException e)
      {
         exception = e;
      }
      catch (Exception e)
      {
         exception = new ConnectException(e, this);
      }

      connectionLock.lock();
      try
      {
         if (isInterrupt())
         {
            if (exception != null)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection.interrupt_exception", name), exception);
               }
            }

            interrupt = false;
            interruptClearCondition.signalAll();

            return null;
         }

         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.connection.err.connect_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[conversation = " + conversation + "]");
         }

         // A push-based connection adapter is not guaranteed to be ready to connect yet. Revert back to connect ready state and
         // return early.
         if (!connected)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection.connect_deferred", name));
            }

            changeState(ConnectionState.CONNECT_READY);

            return null;
         }

         changeState(ConnectionState.CONNECTED);
      }
      finally
      {
         connectionLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection.connect.established_new", name, conversation.getName()));
      }

      return conversation;
   }

   protected abstract boolean doConnect() throws Exception;

   @Override
   public TransactionContext<?> participate(Transaction transaction) throws TransactionException, InterruptedException
   {
      assertState();

      @SuppressWarnings("unchecked")
      TransactionAdapter<C> transactionAdapter = (TransactionAdapter<C>) connectionAdapter.getTransactionAdapter();
      return transactionAdapter.participate(this, transaction);
   }

   @Override
   public boolean isTransacted()
   {
      @SuppressWarnings("unchecked")
      TransactionAdapter<C> transactionAdapter = (TransactionAdapter<C>) connectionAdapter.getTransactionAdapter();
      return transactionAdapter.isTransacted(this);
   }

   @Override
   public boolean markAcquired()
   {
      assertState();

      connectionLock.lock();
      try
      {
         if (isAcquired())
         {
            return false;
         }
         else
         {
            return acquired = true;
         }
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   public void release() throws ReleaseConnectionException, CloseConversationException, DisconnectException, InterruptedException
   {
      assertState();

      connectionLock.lock();
      try
      {
         if (!isAcquired())
         {
            return;
         }

         // Set acquired to false up-front so that release connection can be used as an alternative entry point that calls this
         // method instead.
         acquired = false;

         // Release the connection back to the pool only if the conversation hasn't ended.
         if (!conversation.isEnd())
         {
            try
            {
               connectionAdapter.releaseConnection(this);
            }
            catch (ReleaseConnectionException e)
            {
               acquired = true;
               throw e;
            }
            catch (RuntimeException e)
            {
               acquired = true;
               throw e;
            }
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      // Instead of releasing, an ended conversation should be closed, which in turn will disconnect this connection and remove it
      // from all connections in the connection adapter.
      if (conversation.isEnd())
      {
         conversation.close(false);
      }
   }

   @Override
   public void disconnect(final boolean force) throws DisconnectException, InterruptedException
   {
      assertState();

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection.disconnect", name));
      }

      connectionLock.lock();
      try
      {
         if (isDisconnected() || (isDisconnecting() && !isError()))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection.err.invalid_state", name,
                     OenModelI18n.get("oen.connection.state." + connectionState.name())));
            }

            return;
         }

         // Disconnect interrupting connect.
         if (isConnecting() && !isError())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection.disconnect.interrupting", name));
            }

            interrupt = true;

            // Pause disconnect until the interrupt is cleared.
            while (isInterrupt())
            {
               interruptClearCondition.await();
            }
         }

         changeState(ConnectionState.DISCONNECTING);
      }
      finally
      {
         connectionLock.unlock();
      }

      DisconnectException exception = null;
      try
      {
         closeConversation(force);

         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Object call() throws Exception
            {
               doDisconnect();
               return null;
            }
         }, classLoader);
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (DisconnectException e)
      {
         exception = e;
      }
      catch (Exception e)
      {
         exception = new DisconnectException(e, this);
      }

      connectionLock.lock();
      try
      {
         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.connection.err.disconnect_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         setError(false);

         changeState(ConnectionState.DISCONNECTED);

         disconnectedCondition.signalAll();

         ((BaseConnectionAdapter<?>) connectionAdapter).removeConnection(this);
      }
      finally
      {
         connectionLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection.disconnect.success", name));
      }
   }

   protected abstract void doDisconnect() throws Exception;

   private void closeConversation(final boolean force) throws DisconnectException, InterruptedException
   {
      if (log.isTraceEnabled())
      {
         log.trace("[conversation = " + conversation + "]");
      }

      if (conversation.isOpen() && !conversation.isClosing())
      {
         try
         {
            conversation.close(force);
         }
         catch (CloseConversationException e)
         {
            DisconnectException disconnectException = new DisconnectException(OenModelI18n.get(
                  "oen.connection.err.close_conversation.exception", name), this);

            disconnectException.getExceptionCascade().add(e);
            throw disconnectException;
         }
      }
   }

   @Override
   public boolean isAcquired()
   {
      return acquired;
   }

   private boolean isInterrupt()
   {
      return interrupt;
   }

   @Override
   public boolean isConnectReady()
   {
      return ConnectionState.CONNECT_READY.equals(connectionState);
   }

   @Override
   public boolean isConnecting()
   {
      return ConnectionState.CONNECTING.equals(connectionState);
   }

   @Override
   public boolean isConnected()
   {
      return ConnectionState.CONNECTED.equals(connectionState);
   }

   @Override
   public boolean isDisconnecting()
   {
      return ConnectionState.DISCONNECTING.equals(connectionState);
   }

   @Override
   public boolean isDisconnected()
   {
      return ConnectionState.DISCONNECTED.equals(connectionState);
   }

   @Override
   public boolean isError()
   {
      return error;
   }

   private void setError(boolean error)
   {
      assert connectionLock.isHeldByCurrentThread() : "Calling thread must hold the connection lock.";

      // Not changing the error state.
      if (this.error == error)
      {
         return;
      }

      this.error = error;

      if (isError())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.connection.is_error", name));
         }

         endpoint.getErrorNotifier().notifyError(this);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.connection.not_error", name));
         }

         endpoint.getErrorNotifier().notifyErrorRecovery(this);

         if (isConnectReady())
         {
            canConnectCondition.signalAll();
         }
      }
   }

   @Override
   public UUID getId()
   {
      return connectionId;
   }

   public int getInstance()
   {
      return connectionInstance;
   }

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public ConversationReference getConversation()
   {
      assertState();

      return conversation;
   }

   @Override
   public C getConnectionAdapter()
   {
      return connectionAdapter;
   }

   @Override
   public boolean pauseUntilReady(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(connectionLock, canConnectCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return (!isError() && isConnectReady()) || isDisconnected();
         }
      }.pause(timeout);
   }

   @Override
   public boolean pauseUntilDisconnected(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(connectionLock, disconnectedCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isDisconnected();
         }
      }.pause(timeout);
   }

   private void changeState(ConnectionState newState)
   {
      ConnectionState oldState = connectionState;

      assert oldState != newState : "Cannot change to a new state that is the same as the old state.";

      connectionState = newState;

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection.state_change", name,
               OenModelI18n.get("oen.connection.state." + oldState.name()),
               OenModelI18n.get("oen.connection.state." + newState.name())));
      }
   }

   private void assertState()
   {
      if (!isInit())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.connection.err.not_init", name));
      }
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   @Override
   public OenContext getOenContext()
   {
      return endpoint.getOenContext();
   }

   @Override
   public boolean equals(Object obj)
   {
      if (obj == this)
      {
         return true;
      }

      if (obj instanceof Connection)
      {
         Connection<?> that = (Connection<?>) obj;
         return name.equals(that.getName());
      }

      return false;
   }

   @Override
   public int hashCode()
   {
      return name.hashCode();
   }

   @Override
   public String toString()
   {
      return "Connection [connectionId=" + connectionId + ", name=" + name + ", connectionState=" + connectionState + ", error="
            + error + ", interrupt=" + interrupt + ", acquired=" + acquired + ", connectionInstance=" + connectionInstance
            + ", conversation=" + conversation + ", connectionLock=" + connectionLock + ", connectionAdapter="
            + connectionAdapter.getName() + ", endpoint=" + endpoint.getName() + ", classLoader=" + classLoader + "]";
   }

}
