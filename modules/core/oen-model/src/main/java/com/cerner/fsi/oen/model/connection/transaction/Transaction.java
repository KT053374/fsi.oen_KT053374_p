package com.cerner.fsi.oen.model.connection.transaction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.concurrent.locks.Condition;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.ProcessLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public class Transaction implements ProcessLevelObject, Nameable
{
   public static enum TransactionPhase
   {
      READY,
      BEGIN,
      COMMIT,
      ROLLBACK,
      CANCEL
   }

   private static final Logger log = LoggerFactory.getLogger(Transaction.class);

   private static final char TAG_SEPARATOR = '#';

   private static final String NO_TAGS_LABEL = "?";

   private volatile String name;

   private volatile String[] tags;

   private final FlowMessageContext messageContext;

   private final Collection<TransactionListener> listeners = new LinkedList<TransactionListener>();

   private final Transaction parentTransaction;

   private final Collection<Transaction> nestedTransactions = Collections.synchronizedCollection(new LinkedList<Transaction>());

   private final OenLock transactionLock = new OenLock(this);

   private final Condition transactionAvailableCondition;

   private final Condition transactionCompleteCondition;

   private final Condition transactionInterruptCondition;

   private final Condition transactionInterruptClearCondition;

   private volatile TransactionPhase transactionPhase = TransactionPhase.READY;

   private volatile boolean isCurrentPhaseComplete = true;

   private volatile boolean lockedCommit;

   private volatile boolean interrupt;

   private volatile boolean pause;

   private volatile short commitPhase;

   private volatile boolean isError;

   private volatile long currentPhaseTime;

   private final int nestedTransactionDepth;

   public Transaction(FlowMessageContext messageContext)
   {
      this(null, messageContext, null);
   }

   public Transaction(FlowMessageContext messageContext, String tag)
   {
      this(tag, messageContext, null);
   }

   private Transaction(String tag, FlowMessageContext messageContext, Transaction parentTransaction)
   {
      this.messageContext = messageContext;
      this.parentTransaction = parentTransaction;

      this.nestedTransactionDepth = parentTransaction != null ? parentTransaction.nestedTransactionDepth + 1 : 0;

      this.transactionAvailableCondition = transactionLock.newCondition();
      this.transactionCompleteCondition = transactionLock.newCondition();
      this.transactionInterruptCondition = transactionLock.newCondition();
      this.transactionInterruptClearCondition = transactionLock.newCondition();

      if (tag != null)
      {
         tags = new String[] { tag };
      }
      generateName();
   }

   private void generateName()
   {
      transactionLock.lock();
      try
      {
         String old = name;

         name = "{Tx-" + buildParentLabels() + getLabel() + ":" + messageContext.getName() + "}";

         if (old != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.renamed", name, old));
            }
         }
      }
      finally
      {
         transactionLock.unlock();
      }
   }

   private String buildParentLabels()
   {
      String[] parentLabels = new String[nestedTransactionDepth];
      Transaction parentTransaction = this.parentTransaction;
      for (int i = 0; i < parentLabels.length; i++)
      {
         parentLabels[i] = parentTransaction.getLabel();
         parentTransaction = parentTransaction.parentTransaction;
      }

      StringBuilder sb = new StringBuilder();
      for (int i = parentLabels.length - 1; i >= 0; i--)
      {
         sb.append(parentLabels[i]);
         sb.append("->");
      }
      return sb.toString();
   }

   public boolean tagLabel(String tag)
   {
      if (tag == null)
      {
         return true;
      }

      transactionLock.lock();
      try
      {
         if (!isTagged(tag))
         {
            if (isBegin())
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.transaction.err.no_tag_label", name, getLabel(), tag));
               }

               return false;
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.tag_label", name, getLabel(), tag));
            }

            if (tags != null)
            {
               String[] oldTags = tags;
               tags = new String[oldTags.length + 1];
               System.arraycopy(oldTags, 0, tags, 0, oldTags.length);
               tags[oldTags.length] = tag;
            }
            else
            {
               tags = new String[] { tag };
            }

            generateName();
         }

         return true;
      }
      finally
      {
         transactionLock.unlock();
      }
   }

   public boolean isTagged(String tag)
   {
      if (tag == null)
      {
         return true;
      }

      transactionLock.lock();
      try
      {
         return tags != null && ArrayUtils.contains(tags, tag);
      }
      finally
      {
         transactionLock.unlock();
      }
   }

   public boolean addListener(final TransactionListener listener) throws TransactionException, InterruptedException
   {
      return addListeners(Collections.singletonList(listener));
   }

   public boolean addListeners(final Collection<TransactionListener> listeners) throws TransactionException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.add_listeners", name, listeners.size()));
      }

      final boolean notifyListeners;

      synchronized (this.listeners)
      {
         transactionLock.lock();
         try
         {
            // Listeners may only be added during the ready or begin phases.
            if (!(isReady() || isBegin()))
            {
               return false;
            }

            this.listeners.addAll(listeners);

            if (log.isTraceEnabled())
            {
               log.trace("[listeners = " + listeners + "]");
            }

            notifyListeners = isBegin() && isCurrentPhaseComplete();

            if (notifyListeners)
            {
               // Pause transaction so that the begin phases of the listeners added on-the-fly can be notified.
               pause = true;
            }
         }
         finally
         {
            transactionLock.unlock();
         }
      }

      if (notifyListeners)
      {
         TransactionException exception = null;
         try
         {
            notifyListeners(listeners);
         }
         catch (TransactionException te)
         {
            exception = te;
         }

         transactionLock.lock();
         try
         {
            pause = false;
            transactionAvailableCondition.signalAll();

            if (exception != null)
            {
               isError = true;
               throw exception;
            }
         }
         finally
         {
            transactionLock.unlock();
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.add_listeners.success", name, listeners.size()));
      }

      return true;
   }

   public boolean removeListener(final TransactionListener listener) throws TransactionException, InterruptedException
   {
      synchronized (this.listeners)
      {
         transactionLock.lock();
         try
         {
            boolean removed = listeners.remove(listener);

            if (log.isTraceEnabled())
            {
               log.trace("[listeners = " + listeners + "]");
            }

            return removed;
         }
         finally
         {
            transactionLock.unlock();
         }
      }
   }

   public void begin() throws TransactionException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.begin", name));
      }

      if (parentTransaction != null)
      {
         final boolean parentBegun = parentTransaction.isBegin() && parentTransaction.isCurrentPhaseComplete;
         final boolean parentCommiting = parentTransaction.isCommit();

         if (log.isTraceEnabled())
         {
            log.trace("[parentBegun = " + parentBegun + "], [parentCommitting = " + parentCommiting + "]");
         }

         // Parent transaction must have begun (or is committing) in order to begin child.
         if (!(parentBegun || parentCommiting))
         {
            throw new IllegalStateException(OenModelI18n.get("oen.transaction.err.parent_not_begin", name,
                  parentTransaction.getName()));
         }
      }

      transactionLock.lock();
      try
      {
         waitForCurrentPhaseComplete();

         if (isBegin())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.err.already_begin", name));
            }

            return;
         }

         if (!(isReady() || isRollback()))
         {
            throw new InterruptedTransactionException(OenModelI18n.get("oen.transaction.err.interrupted", name,
                  OenModelI18n.get("oen.transaction.phase." + TransactionPhase.READY.name())), this);
         }

         transactionPhase = TransactionPhase.BEGIN;
         isCurrentPhaseComplete = false;
         currentPhaseTime = System.currentTimeMillis();
      }
      finally
      {
         transactionLock.unlock();
      }

      TransactionException exception = null;

      synchronized (listeners)
      {
         try
         {
            notifyListeners(listeners);
         }
         catch (TransactionException te)
         {
            exception = te;
         }

         transactionLock.lock();
         try
         {
            if (exception != null)
            {
               isError = true;
               throw exception;
            }

            isCurrentPhaseComplete = true;
            assert isBegin() && isCurrentPhaseComplete();

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.begin.complete", name));
            }

            transactionAvailableCondition.signalAll();
         }
         finally
         {
            transactionLock.unlock();
         }
      }
   }

   public Transaction createNestedTransaction(FlowMessageContext messageContext)
   {
      return createNestedTransaction(messageContext, null);
   }

   public Transaction createNestedTransaction(FlowMessageContext messageContext, String label)
   {
      transactionLock.lock();
      try
      {
         Transaction nestedTransaction = new Transaction(label, messageContext, this);
         nestedTransactions.add(nestedTransaction);

         if (log.isTraceEnabled())
         {
            log.trace("[nestedTransactions = " + listTxInfo(nestedTransactions, true) + "]");
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction.new_nested_transaction", name, nestedTransaction.getName()));
         }

         return nestedTransaction;
      }
      finally
      {
         transactionLock.unlock();
      }
   }

   public boolean commit() throws TransactionException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.commit", name));
      }

      final Collection<Transaction> nestedTransactions;

      transactionLock.lock();
      try
      {
         waitForCurrentPhaseComplete();

         if (isCommit())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.err.already_commit", name));
            }

            return true;
         }
         else if (isRollback() || isCancel())
         {
            throw new InterruptedTransactionException(OenModelI18n.get("oen.transaction.err.interrupted", name,
                  OenModelI18n.get("oen.transaction.phase." + TransactionPhase.COMMIT.name())), this);
         }
         else if (!isBegin())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.err.not_begin_commit", name));
            }

            return false;
         }

         transactionPhase = TransactionPhase.COMMIT;
         isCurrentPhaseComplete = false;
         currentPhaseTime = System.currentTimeMillis();

         // Copy nested transaction list since cancellations will modify the original list.
         nestedTransactions = new ArrayList<Transaction>(this.nestedTransactions);

         if (log.isTraceEnabled())
         {
            log.trace("[nestedTransactions = " + listTxInfo(nestedTransactions, true) + "]");
         }
      }
      finally
      {
         transactionLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.commit_wait_for_nested", name, nestedTransactions.size()));
      }

      for (Transaction nestedTransaction : nestedTransactions)
      {
         // Rollback may have interrupted the commit.
         if (isInterrupt())
         {
            break;
         }

         if (!nestedTransaction.isComplete())
         {
            try
            {
               nestedTransaction.pauseUntilComplete(getComChannel().getTransactionTimeout());
            }
            catch (TransactionTimeoutException tte)
            {
               throw new TransactionTimeoutException(tte, this);
            }
         }
      }

      TransactionException exception = null;

      // Commit in two phases.

      for (int i = 0; i < 2; i++)
      {
         final Collection<TransactionListener> listeners;

         transactionLock.lock();
         try
         {
            // If the commit was interrupted by a rollback, clear interrupt and signal for the rollback to resume before throwing.
            if (isInterrupt())
            {
               interrupt = false;
               transactionInterruptClearCondition.signalAll();

               throw new InterruptedTransactionException(OenModelI18n.get("oen.transaction.err.interrupted", name,
                     OenModelI18n.get("oen.transaction.phase." + TransactionPhase.COMMIT.name())), this);
            }

            commitPhase++;
            currentPhaseTime = System.currentTimeMillis();

            // Commit can't be interrupted on second phase.
            lockedCommit = (commitPhase == 2);
            if (lockedCommit)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.transaction.commit_locked", name));
               }
            }

            listeners = this.listeners;
         }
         finally
         {
            transactionLock.unlock();
         }

         try
         {
            notifyListeners(listeners);
         }
         catch (TransactionException te)
         {
            exception = te;
            break;
         }
      }

      transactionLock.lock();
      try
      {
         if (exception != null)
         {
            isError = true;
            throw exception;
         }

         isCurrentPhaseComplete = true;
         assert isCommit() && isCurrentPhaseComplete() && isComplete();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction.commit.complete", name));
         }

         transactionCompleteCondition.signalAll();
         transactionAvailableCondition.signalAll();
      }
      finally
      {
         transactionLock.unlock();
      }

      return true;
   }

   public boolean rollback() throws TransactionException, InterruptedException
   {
      return rollback(false);
   }

   private boolean rollback(final boolean otherPhaseError) throws TransactionException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.rollback", name));
      }

      final Collection<TransactionListener> listeners;
      final Collection<Transaction> nestedTransactions;

      transactionLock.lock();
      try
      {
         // Wait for a valid phase to rollback. May only rollback for errors on any phase, or when the current phase is
         // begin-completed, rollback-completed-with-error, or non-locked commits (which can be interrupted). Throw an exception if
         // timed out while waiting for a valid phase but transaction is not completed.
         if (!otherPhaseError)
         {
            final long timeout = getComChannel().getTransactionTimeout();

            if (!new LockThreadPauser(transactionLock, transactionAvailableCondition)
            {
               @Override
               protected boolean wakeupCondition()
               {
                  return isComplete()
                        || (!isPause() && ((isBegin() || (isRollback() && isError())) && isCurrentPhaseComplete()) || isCommit());
               }
            }.pause(timeout))
            {
               throw new TransactionTimeoutException(OenModelI18n.get("oen.transaction.err.timeout", name, timeout,
                     OenModelI18n.get("oen.transaction.phase." + getPhase().name())), this);
            }

            if ((isRollback() && !isError()) || (isCommit() && isLockedCommit()))
            {
               boolean rolledBack = !isCommit();

               if (log.isDebugEnabled())
               {
                  log.debug(rolledBack ? OenModelI18n.get("oen.transaction.err.already_rollback", name) : OenModelI18n.get(
                        "oen.transaction.err.no_rollback_already_commit", name));
               }

               return rolledBack;
            }

            // Rollback may be interrupting a commit that is not yet locked-in. However, an error rollback during a failed commit
            // may be occurring, so don't mark interrupted for that case.
            if (isCommit())
            {
               interrupt = true;
               transactionInterruptCondition.signalAll();
            }
         }

         // Clear the locked commit in case it was set and an error rollback is resulting from a failed commit.
         lockedCommit = false;

         // Reset commit phase.
         commitPhase = 0;

         // Take a snapshot of the listeners in case others are added while rolling back.
         listeners = new ArrayList<TransactionListener>(this.listeners);

         // Copy nested transaction list since cancellations will modify the original list.
         nestedTransactions = new ArrayList<Transaction>(this.nestedTransactions);

         if (log.isTraceEnabled())
         {
            log.trace("[nestedTransactions = " + listTxInfo(nestedTransactions, true) + "]");
         }
      }
      finally
      {
         transactionLock.unlock();
      }

      TransactionException exception = null;
      Collection<Transaction> rollbackTransactions;

      boolean retry;
      do
      {
         rollbackTransactions = new ArrayList<Transaction>(nestedTransactions.size());

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction.rollback_cancel_nested", name, nestedTransactions.size()));
         }

         // Attempt to cancel each incomplete nested transaction; for each that can't be cancelled, add to a list to try and
         // rollback first.
         for (Transaction nestedTransaction : nestedTransactions)
         {
            if (!nestedTransaction.isComplete() && !nestedTransaction.cancel())
            {
               rollbackTransactions.add(nestedTransaction);
            }
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction.rollback_nested", name, rollbackTransactions.size()));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[rollbackTransactions = " + rollbackTransactions + "]");
         }

         for (Transaction rollbackTransaction : rollbackTransactions)
         {
            try
            {
               rollbackTransaction.rollback();
            }
            catch (RollbackTransactionException rte)
            {
               if (exception == null)
               {
                  exception = rte;
               }
               else
               {
                  exception.getExceptionCascade().add(rte);
               }
            }
         }

         retry = rollbackTransactions.size() > 0;
      } while (retry);

      transactionLock.lock();
      try
      {
         // Pause rollback until the interrupt is cleared.
         while (isInterrupt())
         {
            transactionInterruptClearCondition.await();
         }

         transactionPhase = TransactionPhase.ROLLBACK;
         isCurrentPhaseComplete = false;
         currentPhaseTime = System.currentTimeMillis();
      }
      finally
      {
         transactionLock.unlock();
      }

      try
      {
         notifyListeners(listeners);
      }
      catch (TransactionException te)
      {
         if (exception == null)
         {
            exception = te;
         }
         else
         {
            exception.getExceptionCascade().add(te);
         }
      }

      transactionLock.lock();
      try
      {
         isCurrentPhaseComplete = true;
         assert isRollback() && isCurrentPhaseComplete();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction.rollback.complete", name));
         }

         // May now begin a new transaction or attempt to rollback again as long as it wasn't an error rollback.
         if (!otherPhaseError)
         {
            transactionAvailableCondition.signalAll();
         }

         // Exception is thrown after rollback completes.
         if (exception != null)
         {
            isError = true;
            throw exception;
         }
      }
      finally
      {
         transactionLock.unlock();
      }

      return true;
   }

   public boolean cancel()
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.cancel", name));
      }

      transactionLock.lock();
      try
      {
         // If already cancelled, re-canceling is always successful.
         if (isCancel())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.err.already_cancel", name));
            }

            return true;
         }

         // May cancel only when the transaction is ready or rolled back.
         if (!(isReady() || (isRollback() && isCurrentPhaseComplete())))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.transaction.err.no_cancel", name,
                     OenModelI18n.get("oen.transaction.phase." + getPhase().name())));
            }

            return false;
         }

         if (parentTransaction != null)
         {
            // Prune this transaction from its parent's list of nested transactions.
            parentTransaction.nestedTransactions.remove(this);

            if (log.isTraceEnabled())
            {
               log.trace("[parentTransaction.nestedTransactions = " + listTxInfo(parentTransaction.nestedTransactions, true) + "]");
            }
         }

         for (TransactionListener listener : listeners)
         {
            listener.notifyCancel();
         }

         listeners.clear();
         nestedTransactions.clear();
         isError = false;

         transactionPhase = TransactionPhase.CANCEL;
         isCurrentPhaseComplete = true;
         assert isCancel() && isCurrentPhaseComplete() && isComplete();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.transaction.cancel.complete", name));
         }

         transactionCompleteCondition.signalAll();
         transactionAvailableCondition.signalAll();
      }
      finally
      {
         transactionLock.unlock();
      }

      return true;
   }

   @Override
   public String getName()
   {
      return name;
   }

   public String getLabel()
   {
      return tags == null ? NO_TAGS_LABEL : StringUtils.join(tags, TAG_SEPARATOR);
   }

   private void notifyListeners(final Collection<TransactionListener> listeners) throws TransactionException, InterruptedException
   {
      TransactionException exception = null;

      for (TransactionListener listener : listeners)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[listener = " + listener + ", phase = " + getPhase() + "]");
         }

         try
         {
            try
            {
               switch (getPhase())
               {
                  case BEGIN:
                     listener.notifyBegin();
                     break;
                  case COMMIT:
                     listener.notifyCommit(2 == getCommitPhase());
                     break;
                  case ROLLBACK:
                     listener.notifyRollback();
                     break;
                  default:
                     break;
               }
            }
            catch (TransactionException te)
            {
               throw te;
            }
            catch (Exception e)
            {
               throw new TransactionException(e, this);
            }
         }
         catch (TransactionException te)
         {
            // Compose multiple rollback errors under a single cascading rollback exception and continue notifying listeners.
            if (isRollback())
            {
               if (!(exception instanceof RollbackTransactionException))
               {
                  exception = new RollbackTransactionException(this);
               }

               exception.getExceptionCascade().add(te);
            }
            // Break immediately for non-rollback errors.
            else
            {
               exception = te;
               break;
            }
         }
      }

      if (exception != null)
      {
         // If there was a problem with either the begin or commit listener notify, rollback now.
         if (isBegin() || isCommit())
         {
            if (log.isDebugEnabled())
            {
               log.debug(
                     OenModelI18n.get("oen.transaction.err.notify_listeners_exception_rollback", name,
                           OenModelI18n.get("oen.transaction.phase." + getPhase().name())), exception);
            }

            try
            {
               rollback(true);
            }
            catch (TransactionException te)
            {
               exception.getExceptionCascade().add(te);
            }
         }

         throw exception;
      }
   }

   public boolean isReady()
   {
      return transactionPhase.equals(TransactionPhase.READY);
   }

   public boolean isBegin()
   {
      return transactionPhase.equals(TransactionPhase.BEGIN);
   }

   public boolean isCommit()
   {
      return transactionPhase.equals(TransactionPhase.COMMIT);
   }

   public boolean isRollback()
   {
      return transactionPhase.equals(TransactionPhase.ROLLBACK);
   }

   public boolean isCancel()
   {
      return transactionPhase.equals(TransactionPhase.CANCEL);
   }

   public boolean isComplete()
   {
      return isCurrentPhaseComplete() && (isCommit() || isCancel());
   }

   public TransactionPhase getPhase()
   {
      return transactionPhase;
   }

   public boolean isCurrentPhaseComplete()
   {
      return isCurrentPhaseComplete;
   }

   public boolean isError()
   {
      return isError;
   }

   boolean isLockedCommit()
   {
      return lockedCommit;
   }

   boolean isInterrupt()
   {
      return interrupt;
   }

   boolean isPause()
   {
      return pause;
   }

   short getCommitPhase()
   {
      return commitPhase;
   }

   public long getCurrentPhaseTime()
   {
      return currentPhaseTime;
   }

   public Transaction getParentTransaction()
   {
      return parentTransaction;
   }

   public Transaction getRootParentTransaction()
   {
      Transaction parentTransaction = this;
      while (parentTransaction.parentTransaction != null)
      {
         parentTransaction = parentTransaction.parentTransaction;
      }
      return parentTransaction;
   }

   public void pauseUntilComplete(long timeout) throws InterruptedException, TransactionTimeoutException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.transaction.pause_until_complete", name, timeout));
      }

      if (!new LockThreadPauser(transactionLock, transactionCompleteCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isComplete();
         }
      }.pause(timeout))
      {
         throw new TransactionTimeoutException(OenModelI18n.get("oen.transaction.err.timeout", name, timeout,
               OenModelI18n.get("oen.transaction.phase." + getPhase().name())), this);
      }
   }

   OenLock getLock()
   {
      return transactionLock;
   }

   Condition getTransactionInterruptCondition()
   {
      return transactionInterruptCondition;
   }

   @Override
   public final FlowMessageContext getMessageContext()
   {
      return messageContext;
   }

   @Override
   public ComChannel getComChannel()
   {
      return messageContext.getComChannel();
   }

   private void waitForCurrentPhaseComplete() throws TransactionTimeoutException, InterruptedException
   {
      assert transactionLock.isHeldByCurrentThread() : "Calling thread must hold the transaction lock.";

      if (!isCurrentPhaseComplete())
      {
         final long timeout = getComChannel().getTransactionTimeout();

         if (!new LockThreadPauser(transactionLock, transactionAvailableCondition)
         {
            @Override
            protected boolean wakeupCondition()
            {
               return isCurrentPhaseComplete();
            }
         }.pause(timeout))
         {
            throw new TransactionTimeoutException(OenModelI18n.get("oen.transaction.err.timeout", name, timeout,
                  OenModelI18n.get("oen.transaction.phase." + getPhase().name())), this);
         }
      }
   }

   @Override
   public String toString()
   {
      return "Transaction [name=" + name + ", messageContext=" + messageContext.getName() + ", listeners=" + listeners
            + ", parentTransaction=" + (parentTransaction != null ? parentTransaction.getName() : null) + ", nestedTransactions="
            + NameableUtils.listNames(nestedTransactions) + ", transactionLock=" + transactionLock + ", transactionPhase="
            + transactionPhase + ", isCurrentPhaseComplete=" + isCurrentPhaseComplete + ", lockedCommit=" + lockedCommit
            + ", interrupt=" + interrupt + ", pause=" + pause + ", commitPhase=" + commitPhase + ", isError=" + isError
            + ", currentPhaseTime=" + currentPhaseTime + ", nestedTransactionDepth=" + nestedTransactionDepth + "]";
   }

   private static String listTxInfo(Collection<Transaction> ts, boolean nested)
   {
      StringBuilder list = new StringBuilder(200 * ts.size());
      for (Transaction t : ts)
      {
         list.append(txInfo(t, nested));
         list.append(", ");
      }
      return list.toString();
   }

   private static String txInfo(Transaction t, boolean nested)
   {
      return t.getName() + ":" + t.getPhase() + (nested ? "{ nested-> " + listTxInfo(t.nestedTransactions, true) + "}" : "");
   }

}
