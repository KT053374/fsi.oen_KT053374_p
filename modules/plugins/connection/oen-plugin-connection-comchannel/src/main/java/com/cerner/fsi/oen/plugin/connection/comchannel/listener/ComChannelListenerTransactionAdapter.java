package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.BaseTransactionAdapter.TransactionAdapterContext;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.plugin.connection.comchannel.listener.ComChannelListenerTransactionAdapter.ComChannelListenerTransactionAdapterContext;
import com.cerner.fsi.oen.queue.connection.ManagedQueueMessageHeaderConstants;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueStatus;

public class ComChannelListenerTransactionAdapter extends
      BaseTransactionAdapter<ComChannelListenerConnectionAdapter, ComChannelListenerTransactionAdapterContext>
{
   private volatile ManagedQueueListener managedQueueListener;

   public ComChannelListenerTransactionAdapter(ComChannelListenerConnectionAdapter connectionAdapter, OenLock connectionAdapterLock)
   {
      super(connectionAdapter, connectionAdapterLock);
   }

   @Override
   protected void doInit()
   {
      managedQueueListener = connectionAdapter.getManagedQueueListener();
   }

   @Override
   protected void doActivate() throws Exception
   {
   }

   @Override
   protected ComChannelListenerTransactionAdapterContext createTransactionAdapterContext(
         TransactionAdapter<ComChannelListenerConnectionAdapter> transactionAdapter, Transaction transaction,
         Connection<ComChannelListenerConnectionAdapter> connection)
   {
      return new ComChannelListenerTransactionAdapterContext(transactionAdapter, transaction, connection);
   }

   @Override
   protected void doBeginTransaction(ComChannelListenerTransactionAdapterContext transactionContext) throws Exception
   {
   }

   @Override
   protected void doPrepareTransaction(ComChannelListenerTransactionAdapterContext transactionContext) throws Exception
   {
      Number triggerId = (Number) transactionContext.getTransaction()
            .getMessageContext()
            .getMessageHeaders()
            .get(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_TRIGGER_ID);

      transactionContext.setTriggerId(triggerId);
   }

   @Override
   protected void doPerformTransaction(ComChannelListenerTransactionAdapterContext transactionContext) throws Exception
   {
      if (transactionContext.getTransaction().getMessageContext().isSkipped())
      {
         managedQueueListener.commitNuked(transactionContext.getTriggerId().longValue(), ManagedQueueStatus.SKIPPED);
      }
      else if(transactionContext.getTransaction().getMessageContext().getSourceMessage().isDeferred())
      {
         final long updateStartDateTime = System.currentTimeMillis();
         final long scheduledTime = System.currentTimeMillis() + transactionContext.getTransaction().getMessageContext().getSourceMessage().getDeferTime();
         managedQueueListener.deferNuked(transactionContext.getTriggerId().longValue(), scheduledTime, updateStartDateTime);
      }
      else
      {
         managedQueueListener.commitNuked(transactionContext.getTriggerId().longValue(), ManagedQueueStatus.PROCESSED);
      }
   }

   @Override
   protected void doRollbackTransaction(ComChannelListenerTransactionAdapterContext transactionContext) throws Exception
   {

   }

   @Override
   protected void doInactivate() throws Exception
   {
   }

   public static class ComChannelListenerTransactionAdapterContext extends
         TransactionAdapterContext<ComChannelListenerConnectionAdapter, ComChannelListenerTransactionAdapterContext>
   {
      private volatile Number triggerId;

      public ComChannelListenerTransactionAdapterContext(
            TransactionAdapter<ComChannelListenerConnectionAdapter> transactionAdapter, Transaction transaction,
            Connection<ComChannelListenerConnectionAdapter> connection)
      {
         super(transactionAdapter, transaction, connection);
      }

      public Number getTriggerId()
      {
         return triggerId;
      }

      public void setTriggerId(Number triggerId)
      {
         this.triggerId = triggerId;
      }
   }
}
