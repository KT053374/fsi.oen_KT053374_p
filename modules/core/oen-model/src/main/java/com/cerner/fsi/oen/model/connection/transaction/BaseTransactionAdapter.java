package com.cerner.fsi.oen.model.connection.transaction;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionReference;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter.TransactionAdapterContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class BaseTransactionAdapter<C extends ConnectionAdapter<?>, T extends TransactionAdapterContext<C, T>> implements
      TransactionAdapter<C>
{
   private static final Logger log = LoggerFactory.getLogger(TransactionAdapter.class);

   private final String name;

   private volatile boolean init;

   private volatile boolean error;

   private volatile TransactionAdapterState transactionAdapterState = TransactionAdapterState.INACTIVE;

   private final OenLock connectionAdapterLock;

   private final Condition noParticipationsCondition;

   protected final C connectionAdapter;

   private final Map<TransactionContextKey, T> transactionContexts = new HashMap<TransactionContextKey, T>();

   public BaseTransactionAdapter(C connectionAdapter, OenLock connectionAdapterLock)
   {
      this.connectionAdapter = connectionAdapter;
      this.connectionAdapterLock = connectionAdapterLock;
      this.noParticipationsCondition = connectionAdapterLock.newCondition();

      name = "{TxAdapter-" + getType().getSimpleName() + ":" + connectionAdapter.getName() + "}";
   }

   @Override
   public void init()
   {
      if (isInit())
      {
         return;
      }

      connectionAdapterLock.lock();
      try
      {
         if (isInit())
         {
            return;
         }

         doInit();
         init = true;
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   protected abstract void doInit();

   @Override
   public boolean isInit()
   {
      return init;
   }

   @Override
   public boolean activate() throws ActivateTransactionAdapterException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction_adapter.activate", name));
      }

      connectionAdapterLock.lock();
      try
      {
         if (!isInactive() || !connectionAdapter.isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction_adapter.err.invalid_state", name));
            }

            return false;
         }

         ActivateTransactionAdapterException exception = null;
         try
         {
            doActivate();
         }
         catch (InterruptedException e)
         {
            throw e;
         }
         catch (ActivateTransactionAdapterException e)
         {
            exception = e;
         }
         catch (Exception e)
         {
            exception = new ActivateTransactionAdapterException(e, connectionAdapter.getEndpoint());
         }

         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.transaction_adapter.err.activate_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         transactionAdapterState = TransactionAdapterState.ACTIVE;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction_adapter.state.active", name));
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction_adapter.activate.success", name));
      }

      return true;
   }

   protected abstract void doActivate() throws Exception;

   @Override
   public boolean inactivate(boolean force) throws InactivateTransactionAdapterException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction_adapter.inactivate", name));
      }
      if (log.isTraceEnabled())
      {
         log.trace("[force = " + force + "]");
      }

      final List<Transaction> transactions = new LinkedList<Transaction>();

      connectionAdapterLock.lock();
      try
      {
         if (isInactive() || (isInactivating() && !isError()))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction_adapter.err.invalid_state", name));
            }

            return false;
         }

         transactionAdapterState = TransactionAdapterState.INACTIVATING;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction_adapter.state.inactivating", name));
         }

         // Wait for current participations to end.
         if (!force)
         {
            new LockThreadPauser(connectionAdapterLock, noParticipationsCondition)
            {
               @Override
               protected boolean wakeupCondition()
               {
                  return transactionContexts.size() == 0;
               }
            }.pause(getInactivationTimeout());
         }

         for (TransactionContext<?> context : transactionContexts.values())
         {
            transactions.add(context.getTransaction());
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      InactivateTransactionAdapterException exception = null;
      try
      {
         rollbackAndCancelTransactions(transactions);

         doInactivate();
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (InactivateTransactionAdapterException e)
      {
         exception = e;
      }
      catch (Exception e)
      {
         exception = new InactivateTransactionAdapterException(e, connectionAdapter.getEndpoint());
      }

      connectionAdapterLock.lock();
      try
      {
         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.transaction_adapter.err.inactivate_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         setError(false);

         transactionAdapterState = TransactionAdapterState.INACTIVE;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction_adapter.state.inactive", name));
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction_adapter.inactivate.success", name));
      }

      return true;
   }

   private void rollbackAndCancelTransactions(List<Transaction> transactions) throws InactivateTransactionAdapterException,
         InterruptedException
   {
      final Collection<TransactionException> transactionExceptions = new LinkedList<TransactionException>();

      for (Transaction transaction : transactions)
      {
         if (!transaction.isComplete())
         {
            try
            {
               if (!transaction.cancel())
               {
                  if (transaction.rollback())
                  {
                     transaction.cancel();
                  }
               }
            }
            catch (TransactionException e)
            {
               transactionExceptions.add(e);
            }
         }
      }

      if (transactionExceptions.size() > 0)
      {
         InactivateTransactionAdapterException inactivateException = new InactivateTransactionAdapterException(
               connectionAdapter.getEndpoint());
         inactivateException.getExceptionCascade().addAll(transactionExceptions);
         throw inactivateException;
      }
   }

   protected abstract void doInactivate() throws Exception;

   public long getInactivationTimeout()
   {
      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         long highestTimeout = 0;

         for (T context : transactionContexts.values())
         {
            long timeout = context.getTransaction().getComChannel().getTransactionTimeout();
            if (timeout > highestTimeout)
            {
               highestTimeout = timeout;
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[highestTimeout = " + highestTimeout + "]");
         }

         return highestTimeout;
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   @Override
   public TransactionContext<?> participate(Connection<C> connection, Transaction transaction) throws TransactionException,
         InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction_adapter.participate", name, connection.getName(), transaction.getName()));
      }

      T transactionContext;

      connectionAdapterLock.lock();
      try
      {
         if (!isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction_adapter.err.invalid_state", name));
            }

            return null;
         }

         if (!connectionAdapter.isTransactionsEnabled())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction_adapter.err.not_enabled", name, connection.getName(),
                     transaction.getName()));
            }

            return null;
         }

         if (!connectionAdapter.getConnections().contains(connection))
         {
            throw new IllegalArgumentException(OenModelI18n.get("oen.transaction_adapter.err.unknown_connection", name,
                  connection.getName()));
         }

         transactionContext = transactionContexts.get(new TransactionContextKey(transaction, connection));
         if (transactionContext != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction_adapter.err.already_participating", name, connection.getName(),
                     transaction.getName()));
            }

            if (log.isTraceEnabled())
            {
               log.trace("[transactionContexts = " + transactionContexts + "]");
            }

            return transactionContext;
         }

         transactionContext = createTransactionAdapterContext(this, transaction, connection);

         if (transaction.addListener(new TransactionAdapterListener<C, T>(transactionContext)))
         {
            transactionContexts.put(new TransactionContextKey(transaction, connection), transactionContext);

            if (log.isTraceEnabled())
            {
               log.trace("[transactionContexts = " + transactionContexts + "]");
            }
         }
         else
         {
            transactionContext = null;
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction_adapter.participate.success", name, connection.getName(),
               transaction.getName()));
      }

      return transactionContext;
   }

   protected abstract T createTransactionAdapterContext(TransactionAdapter<C> transactionAdapter, Transaction transaction,
         Connection<C> connection);

   @Override
   public boolean isParticipating(ConnectionReference connectionRef, Transaction transaction)
   {
      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         return transactionContexts.containsKey(new TransactionContextKey(transaction, connectionRef));
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   @Override
   public boolean isParticipating(Transaction transaction)
   {
      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         for (Entry<TransactionContextKey, T> context : transactionContexts.entrySet())
         {
            if (context.getKey().transaction.equals(transaction))
            {
               return true;
            }
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      return false;
   }

   @Override
   public TransactionContext<?> getParticipation(ConnectionReference connectionRef, Transaction transaction)
   {
      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         return transactionContexts.get(new TransactionContextKey(transaction, connectionRef));
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   @Override
   public Set<TransactionContext<?>> getParticipations(Transaction transaction)
   {
      Set<TransactionContext<?>> participations;

      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         participations = new HashSet<TransactionContext<?>>(transactionContexts.size());

         for (Entry<TransactionContextKey, T> context : transactionContexts.entrySet())
         {
            if (context.getKey().transaction.equals(transaction))
            {
               participations.add(context.getValue());
            }
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      return participations;
   }

   @Override
   public boolean isTransacted(ConnectionReference connectionRef)
   {
      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         for (Entry<TransactionContextKey, T> context : transactionContexts.entrySet())
         {
            if (context.getKey().connectionRef.equals(connectionRef))
            {
               return true;
            }
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      return false;
   }

   protected void endParticipation(TransactionContext<?> transactionContext)
   {
      connectionAdapterLock.lock();
      try
      {
         transactionContexts.remove(new TransactionContextKey(transactionContext.getTransaction(),
               transactionContext.getConnection()));

         if (log.isTraceEnabled())
         {
            log.trace("[transactionContexts = " + transactionContexts + "]");
         }

         if (transactionContexts.size() == 0)
         {
            noParticipationsCondition.signalAll();
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   private void beginTransaction(T transactionContext) throws Exception
   {
      doBeginTransaction(transactionContext);
   }

   protected abstract void doBeginTransaction(T transactionContext) throws Exception;

   private void rollbackTransaction(T transactionContext) throws Exception
   {
      doRollbackTransaction(transactionContext);
   }

   protected abstract void doRollbackTransaction(T transactionContext) throws Exception;

   private void prepareCommitTransaction(T transactionContext) throws Exception
   {
      doPrepareTransaction(transactionContext);
   }

   protected abstract void doPrepareTransaction(T transactionContext) throws Exception;

   private void performCommitTransaction(T transactionContext) throws Exception
   {
      doPerformTransaction(transactionContext);
   }

   protected abstract void doPerformTransaction(T transactionContext) throws Exception;

   @Override
   public String getName()
   {
      return name;
   }

   private void setError(boolean error)
   {
      assert connectionAdapterLock.isHeldByCurrentThread() : "Calling thread must hold the connection adapter lock.";

      this.error = error;

      if (isError())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction_adapter.is_error", connectionAdapter.getEndpoint()));
         }

         connectionAdapter.getEndpoint().getErrorNotifier().notifyError(this);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction_adapter.not_error", connectionAdapter.getEndpoint()));
         }

         connectionAdapter.getEndpoint().getErrorNotifier().notifyErrorRecovery(this);
      }
   }

   @Override
   public boolean isError()
   {
      return error;
   }

   @Override
   public TransactionAdapterState getState()
   {
      return transactionAdapterState;
   }

   @Override
   public boolean isActive()
   {
      return transactionAdapterState.active;
   }

   public boolean isInactivating()
   {
      return TransactionAdapterState.INACTIVATING.equals(transactionAdapterState);
   }

   public boolean isInactive()
   {
      return TransactionAdapterState.INACTIVE.equals(transactionAdapterState);
   }

   @Override
   @SuppressWarnings("unchecked")
   public Class<? extends TransactionAdapter<?>> getType()
   {
      return (Class<? extends TransactionAdapter<?>>) getClass();
   }

   @Override
   public Endpoint getEndpoint()
   {
      return connectionAdapter.getEndpoint();
   }

   public abstract static class TransactionAdapterContext<C extends ConnectionAdapter<?>, T extends TransactionAdapterContext<C, T>>
         implements TransactionContext<C>
   {
      private final BaseTransactionAdapter<C, T> transactionAdapter;

      private final Transaction transaction;

      private final Connection<C> connection;

      private final OenLock transactionLock;

      private final Condition transactionInterruptCondition;

      private volatile boolean complete;

      @SuppressWarnings("unchecked")
      protected TransactionAdapterContext(TransactionAdapter<C> transactionAdapter, Transaction transaction,
            Connection<C> connection)
      {
         this.transactionAdapter = (BaseTransactionAdapter<C, T>) transactionAdapter;
         this.transaction = transaction;
         this.connection = connection;
         this.transactionLock = transaction.getLock();
         this.transactionInterruptCondition = transaction.getTransactionInterruptCondition();
      }

      @Override
      public void complete()
      {
         transactionLock.lock();
         try
         {
            if (complete)
            {
               return;
            }

            this.complete = true;
            transactionInterruptCondition.signalAll();
         }
         finally
         {
            transactionLock.unlock();
         }
      }

      @Override
      public boolean isComplete()
      {
         return complete;
      }

      @Override
      public Transaction getTransaction()
      {
         return transaction;
      }

      @Override
      public Connection<C> getConnection()
      {
         return connection;
      }

      BaseTransactionAdapter<C, T> getTransactionAdapter()
      {
         return transactionAdapter;
      }

      @Override
      public String toString()
      {
         return "TransactionAdapterContext [transactionAdapter=" + transactionAdapter.getName() + ", transaction="
               + transaction.getName() + ", connection=" + connection.getName() + ", transactionLock=" + transactionLock
               + ", transactionInterruptCondition=" + transactionInterruptCondition + ", complete=" + complete + "]";
      }
   }

   private static class TransactionAdapterListener<C extends ConnectionAdapter<?>, T extends TransactionAdapterContext<C, T>>
         implements TransactionListener
   {
      private final T transactionContext;

      private final OenLock transactionLock;

      private final Condition transactionInterruptCondition;

      protected TransactionAdapterListener(T transactionContext)
      {
         this.transactionContext = transactionContext;
         transactionLock = transactionContext.getTransaction().getLock();
         transactionInterruptCondition = transactionContext.getTransaction().getTransactionInterruptCondition();
      }

      @Override
      public void notifyBegin() throws Exception
      {
         transactionContext.getTransactionAdapter().beginTransaction(transactionContext);
      }

      @Override
      public void notifyRollback() throws Exception
      {
         transactionContext.getTransactionAdapter().rollbackTransaction(transactionContext);
      }

      @Override
      public void notifyCommit(final boolean finalPhase) throws Exception
      {
         if (!finalPhase)
         {
            if (pauseUntilComplete())
            {
               transactionContext.getTransactionAdapter().prepareCommitTransaction(transactionContext);
            }
         }
         else
         {
            transactionContext.getTransactionAdapter().performCommitTransaction(transactionContext);
            transactionContext.getTransactionAdapter().endParticipation(transactionContext);
         }
      }

      private boolean pauseUntilComplete() throws TransactionException
      {
         final Transaction transaction = transactionContext.getTransaction();

         final long timeout = transaction.getComChannel().getTransactionTimeout();
         final long currentPhaseTime = transaction.getCurrentPhaseTime();
         final long elapsedTimeStart = timeout > -1 ? System.currentTimeMillis() - currentPhaseTime : 0;
         final long remainingTimeout = timeout - elapsedTimeStart;

         transactionLock.lock();
         try
         {
            if (transaction.isInterrupt())
            {
               return false;
            }

            try
            {
               if (!(new LockThreadPauser(transactionLock, transactionInterruptCondition)
               {
                  @Override
                  protected boolean wakeupCondition()
                  {
                     return transactionContext.isComplete() || transaction.isInterrupt();
                  }
               }.pause(remainingTimeout)))
               {
                  throw new TransactionTimeoutException(transaction);
               }
            }
            catch (InterruptedException ie)
            {
               Thread.currentThread().interrupt();
               return false;
            }

            if (transaction.isInterrupt())
            {
               return false;
            }

            return transactionContext.isComplete();
         }
         finally
         {
            transactionLock.unlock();
         }
      }

      @Override
      public void notifyCancel()
      {
         transactionContext.getTransactionAdapter().endParticipation(transactionContext);
      }
   }

   private static class TransactionContextKey
   {
      Transaction transaction;

      ConnectionReference connectionRef;

      private TransactionContextKey(Transaction transaction, ConnectionReference connectionRef)
      {
         this.transaction = transaction;
         this.connectionRef = connectionRef;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((connectionRef == null) ? 0 : connectionRef.hashCode());
         result = prime * result + ((transaction == null) ? 0 : transaction.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
         {
            return true;
         }

         if (obj == null)
         {
            return false;
         }

         if (!(obj instanceof TransactionContextKey))
         {
            return false;
         }

         TransactionContextKey other = (TransactionContextKey) obj;
         if (connectionRef == null)
         {
            if (other.connectionRef != null)
            {
               return false;
            }
         }
         else if (!connectionRef.equals(other.connectionRef))
         {
            return false;
         }

         if (transaction == null)
         {
            if (other.transaction != null)
            {
               return false;
            }
         }
         else if (!transaction.equals(other.transaction))
         {
            return false;
         }

         return true;
      }

      @Override
      public String toString()
      {
         return "TransactionContextKey [transaction=" + transaction.getName() + ", connectionRef=" + connectionRef.getName() + "]";
      }

   }

   @Override
   public String toString()
   {
      return getType().getSimpleName() + " [name=" + name + ", init=" + init + ", error=" + error + ", transactionAdapterState="
            + transactionAdapterState + ", connectionAdapterLock=" + connectionAdapterLock + ", connectionAdapter="
            + connectionAdapter.getName() + ", transactionContexts=" + transactionContexts + "]";
   }

}