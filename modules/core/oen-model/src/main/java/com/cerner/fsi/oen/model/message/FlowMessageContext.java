package com.cerner.fsi.oen.model.message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.model.ChannelLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.connection.transaction.TransactionListener;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.router.RouteList;
import com.cerner.fsi.oen.model.step.StepManager.EventProcessingContext.EventContext;

public class FlowMessageContext extends BaseMessageContext implements ChannelLevelObject
{
   private final SourceMessageContext sourceMessage;

   private final ComChannel comChannel;

   private final String name;

   private final List<Transaction> allTransactions = new LinkedList<Transaction>();

   private final LinkedHashMap<EventContext, List<Transaction>> transactionsByEventContext = new LinkedHashMap<EventContext, List<Transaction>>();

   private volatile RouteList routeList;

   private final FlowMessageContext splitParentMessage;

   private volatile int splitCount;

   private final int splitIndex;

   private final int splitDepth;

   private final String splitLabel;

   private final List<FlowMessageContext> splitChildren = new LinkedList<FlowMessageContext>();

   FlowMessageContext(SourceMessageContext sourceMessage, MessageHeaders messageHeaders, ComChannel comChannel)
   {
      super(MessageRole.FLOW, MessageDirection.SENDING, sourceMessage.getMessageExchange(), messageHeaders);

      this.sourceMessage = sourceMessage;
      this.comChannel = comChannel;
      this.splitParentMessage = null;

      splitIndex = 0;
      splitDepth = 0;
      splitLabel = null;

      name = initName();
   }

   FlowMessageContext(FlowMessageContext splitParentMessage, MessageHeaders messageHeaders, MessagePayload<?> messagePayload)
   {
      this(splitParentMessage, messageHeaders, messagePayload, null);
   }

   FlowMessageContext(FlowMessageContext splitParentMessage, MessageHeaders messageHeaders, MessagePayload<?> messagePayload,
         String splitLabel)
   {
      super(MessageRole.FLOW, MessageDirection.SENDING, splitParentMessage.sourceMessage.getMessageExchange(), messageHeaders);

      this.sourceMessage = splitParentMessage.sourceMessage;
      this.comChannel = splitParentMessage.comChannel;
      this.splitParentMessage = splitParentMessage;

      if (messagePayload != null)
      {
         transformMessagePayload(messagePayload);
      }

      splitIndex = splitParentMessage.splitCount;
      splitDepth = splitParentMessage.splitDepth + 1;
      this.splitLabel = splitLabel;

      name = initName();
   }

   @Override
   protected String initName()
   {
      return "{MsgCtx-" + abrev(messageRole) + "-" + abrev(messageDirection) + "-[" + getSplitDepth() + "|" + getSplitIndex()
            + (splitLabel != null ? "|" + splitLabel : "") + "]:" + comChannel.getName() + "<" + getMessageExchange().getName()
            + ">}";
   }

   @Override
   public String getName()
   {
      return name;
   }

   public SourceMessageContext getSourceMessage()
   {
      return sourceMessage;
   }

   @Override
   public ComChannel getComChannel()
   {
      return comChannel;
   }

   @Override
   public Conversation<?> getConversation()
   {
      return messageExchange.getSourceConversation();
   }

   @Override
   public Connection<?> getConnection()
   {
      return messageExchange.getSourceConversation().getConnection();
   }

   @Override
   public SourceEndpoint getEndpoint()
   {
      return messageExchange.getSourceEndpoint();
   }

   public Transaction getTransaction() throws TransactionException, InterruptedException
   {
      Transaction currentTransaction;

      messageLock.lock();
      try
      {
         currentTransaction = getExistingCurrentTransaction();
         if (currentTransaction == null)
         {
            Transaction nestedTransaction = splitParentMessage != null ? splitParentMessage.getTransaction()
                  .createNestedTransaction(this) : null;
            currentTransaction = nestedTransaction != null ? nestedTransaction : new Transaction(this);
            addTransaction(currentTransaction);
         }
      }
      finally
      {
         messageLock.unlock();
      }

      return currentTransaction;
   }

   private Transaction getExistingCurrentTransaction()
   {
      assert messageLock.isHeldByCurrentThread() : "Calling thread must hold the message lock.";

      return findTransaction(null);
   }

   public Transaction newTransaction(String tag) throws TransactionException, InterruptedException
   {
      Transaction newTransaction;

      messageLock.lock();
      try
      {
         Transaction currentTransaction = getExistingCurrentTransaction();
         if (currentTransaction != null)
         {
            newTransaction = currentTransaction.createNestedTransaction(this, tag);
         }
         else
         {
            Transaction nestedTransaction = splitParentMessage != null ? splitParentMessage.getTransaction()
                  .createNestedTransaction(this, tag) : null;
            newTransaction = nestedTransaction != null ? nestedTransaction : new Transaction(this, tag);
         }
         
         addTransaction(newTransaction);
      }
      finally
      {
         messageLock.unlock();
      }

      return newTransaction;
   }

   public Transaction findTransaction(String tag)
   {
      Transaction transaction = null;

      messageLock.lock();
      try
      {
         // Try the current event context, if it exists.
         EventContext currentEventContext = getOenContext().getStepManager().getCurrentEventContext();
         if (currentEventContext != null)
         {
            transaction = findTransaction(tag, currentEventContext);
         }
         // Try the event context stack, if it exists.
         if (transaction == null)
         {
            List<EventContext> eventContextStack = getOenContext().getStepManager().getCurrentEventContextStack();
            if (eventContextStack != null)
            {
               for (EventContext eventContext : eventContextStack)
               {
                  transaction = findTransaction(tag, eventContext);
                  if (transaction != null)
                  {
                     break;
                  }
               }
            }
         }
         // Try the most recently added transaction, if the tag matches (or no tag is given).
         if (transaction == null)
         {
            Transaction existingTransaction = allTransactions.size() > 0 ? allTransactions.get(0) : null;
            if (existingTransaction != null && (tag == null || existingTransaction.isTagged(tag)))
            {
               transaction = existingTransaction;
            }
         }
      }
      finally
      {
         messageLock.unlock();
      }

      return transaction;
   }

   private Transaction findTransaction(String tag, EventContext eventContext)
   {
      assert messageLock.isHeldByCurrentThread() : "Calling thread must hold the message lock.";

      List<Transaction> transactions = transactionsByEventContext.get(eventContext);
      if (transactions != null)
      {
         // Find the tagged transaction.
         for (Transaction transaction : transactions)
         {
            if (tag == null || transaction.isTagged(tag))
            {
               return transaction;
            }
         }
      }
      return null;
   }

   private void addTransaction(final Transaction transaction) throws TransactionException, InterruptedException
   {
      assert messageLock.isHeldByCurrentThread() : "Calling thread must hold the message lock.";

      transaction.addListener(new TransactionListener()
      {
         @Override
         public void notifyBegin()
         {
         }

         @Override
         public void notifyRollback()
         {
         }

         @Override
         public void notifyCommit(boolean finalPhase)
         {
            if (finalPhase)
               removeTransaction(transaction);
         }

         @Override
         public void notifyCancel()
         {
            removeTransaction(transaction);
         }
      });

      allTransactions.add(0, transaction);
      List<Transaction> transactions = getEventContextTransactions();
      transactions.add(0, transaction);

      if (log.isTraceEnabled())
      {
         log.trace("[transactionsByEventContext = " + transactionsByEventContext + "]");
         log.trace("[allTransactions = " + allTransactions + "]");
      }
   }

   private List<Transaction> getEventContextTransactions()
   {
      EventContext eventContext = getOenContext().getStepManager().getCurrentEventContext();
      List<Transaction> transactions = transactionsByEventContext.get(eventContext);
      if (transactions == null)
      {
         transactions = new LinkedList<Transaction>();
         transactionsByEventContext.put(eventContext, transactions);
      }
      return transactions;
   }

   private void removeTransaction(Transaction transaction)
   {
      messageLock.lock();
      try
      {
         if (allTransactions.remove(transaction))
         {
            for (Map.Entry<EventContext, List<Transaction>> transactions : new ArrayList<Map.Entry<EventContext, List<Transaction>>>(
                  transactionsByEventContext.entrySet()))
            {
               if (transactions.getValue().remove(transaction))
               {
                  if (transactions.getValue().isEmpty())
                  {
                     transactionsByEventContext.remove(transactions.getKey());
                  }
                  break;
               }
            }
         }

         if (log.isTraceEnabled())
         {
            log.trace("[transactionsByEventContext = " + transactionsByEventContext + "]");
            log.trace("[allTransactions = " + allTransactions + "]");
         }
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public Transaction getRootParentTransaction() throws TransactionException, InterruptedException
   {
      FlowMessageContext rootSplitParentMessage = getRootSplitParentMessage();
      return rootSplitParentMessage != null ? rootSplitParentMessage.getRootParentTransaction()
            : getTransaction().getRootParentTransaction();
   }

   public RouteList getRouteList()
   {
      messageLock.lock();
      try
      {
         if (routeList == null)
         {
            routeList = new RouteList(this);
         }
         return routeList;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public FlowMessageContext getSplitParentMessage()
   {
      return splitParentMessage;
   }

   public FlowMessageContext getRootSplitParentMessage()
   {
      FlowMessageContext splitParentMessage = this;
      while (splitParentMessage.splitParentMessage != null)
      {
         splitParentMessage = splitParentMessage.splitParentMessage;
      }
      return splitParentMessage;
   }

   public boolean skip()
   {
      final List<FlowMessageContext> splitChildren;

      messageLock.lock();
      try
      {
         if (isSkipped())
         {
            return false;
         }

         List<Transaction> transactions = getAllTransactions();

         // Cancel all transactions as able.
         for (Transaction transaction : new ArrayList<Transaction>(transactions))
         {
            transaction.cancel();
         }

         messageState |= MESSAGE_STATE_FLAG_SKIPPED;

         // Get a snapshot of current split children to skip; further splits will
         // automatically be marked skipped when they are split.
         splitChildren = new ArrayList<FlowMessageContext>(this.splitChildren);
      }
      finally
      {
         messageLock.unlock();
      }

      for (FlowMessageContext splitChild : splitChildren)
      {
         splitChild.skip();
      }

      return true;
   }

   private List<Transaction> getAllTransactions()
   {
      assert messageLock.isHeldByCurrentThread() : "Calling thread must hold the message lock.";

      return Collections.unmodifiableList(allTransactions);
   }

   public boolean isSkipped()
   {
      return (messageState & MESSAGE_STATE_FLAG_SKIPPED) > 0;
   }

   public void markProcessed()
   {
      final List<FlowMessageContext> splitChildren;

      messageLock.lock();
      try
      {
         if (isProcessed())
         {
            return;
         }

         messageState |= MESSAGE_STATE_FLAG_PROCESSED;

         // Get a snapshot of current split children to mark processed; further splits will
         // automatically be marked processed when they are split.
         splitChildren = new ArrayList<FlowMessageContext>(this.splitChildren);
      }
      finally
      {
         messageLock.unlock();
      }

      for (MessageContextCallback callback : messageContextCallbacks)
      {
         callback.onProcessed();
      }

      for (FlowMessageContext splitChild : splitChildren)
      {
         splitChild.markProcessed();
      }
   }

   public boolean isProcessed()
   {
      return (messageState & MESSAGE_STATE_FLAG_PROCESSED) > 0;
   }

   public FlowMessageContext split()
   {
      return split(null, null);
   }

   public FlowMessageContext split(String label)
   {
      return split(null, null, label);
   }

   public FlowMessageContext split(Map<String, Object> headers, MessagePayload<?> messagePayload)
   {
      return split(headers, messagePayload, null);
   }

   public FlowMessageContext split(Map<String, Object> headers, MessagePayload<?> messagePayload, String label)
   {
      messageLock.lock();
      try
      {
         if (messagePayload == null && isSealed())
         {
            messagePayload = getMessagePayload();
         }

         FlowMessageContext splitMessage = messageExchange.createFlowMessage(this, headers, messagePayload, label);

         if (isSealed())
         {
            splitMessage.seal();
         }
         if (isSkipped())
         {
            splitMessage.skip();
         }
         if (isProcessed())
         {
            splitMessage.markProcessed();
         }

         splitCount++;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.flow_message.split", name, splitMessage.getName(), splitCount));
         }

         splitChildren.add(splitMessage);

         return splitMessage;
      }
      finally
      {
         messageLock.unlock();
      }
   }

   public int getSplitCount()
   {
      return splitCount;
   }

   public int getSplitIndex()
   {
      return splitIndex;
   }

   public int getSplitDepth()
   {
      return splitDepth;
   }

   public String getSplitLabel()
   {
      return splitLabel;
   }

   @Override
   protected void doSeal()
   {
   }

   public DestinationMessageContext dispatch(Conversation<?> conversation)
   {
      messageLock.lock();
      try
      {
         DestinationMessageContext dispatchMessage = messageExchange.createDestinationMessage(this, conversation);

         dispatchMessage.transformMessagePayload(getMessagePayload());
         dispatchMessage.seal();

         return dispatchMessage;
      }
      finally
      {
         messageLock.unlock();
      }
   }
}
