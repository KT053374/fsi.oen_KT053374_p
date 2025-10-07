package com.cerner.fsi.oen.plugin.step.core.transaction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.Transaction.TransactionPhase;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
public class TransactionStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(TransactionStep.class);

   @Property
   private volatile String tag;

   @Property
   private volatile String phase;

   @Property
   private volatile boolean root;

   public TransactionStep()
   {
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      transaction(event, event.getMessageContext());
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      transaction(event, event.getMessageContext());
   }

   private void transaction(OpenEngineEvent event, MessageContext messageContext) throws TransactionException, InterruptedException
   {
      String phase = getPhase();
      TransactionPhase transactionPhase = phase != null ? TransactionPhase.valueOf(phase.toUpperCase()) : TransactionPhase.READY;

      FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext);
      if (flowMessage == null)
      {
         throw new IllegalStateException();
      }

      // Cannot begin a new transaction for a skipped message, can only rollback or commit an existing one.
      if (TransactionPhase.BEGIN.equals(transactionPhase) && flowMessage.isSkipped())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.transaction.skip", event.getName(), messageContext.getName()));
         }

         return;
      }

      String tag = getTag();

      Transaction transaction;
      switch (transactionPhase)
      {
         case BEGIN:
            // Get (or create) the current transaction.  
            transaction = getTransaction(flowMessage);

            // Transaction is already begun, so begin a new nested one.
            if (transaction.isBegin())
            {
               transaction = flowMessage.newTransaction(tag);
            }
            // Otherwise just tag the current transaction.
            else if (tag != null)
            {
               if (!transaction.isTagged(tag))
               {
                  if (!transaction.tagLabel(tag))
                  {
                     throw new IllegalStateException(tag + " not in " + transaction.getName());
                  }
               }
            }

            if (!flowMessage.isSkipped())
            {
               transaction.begin();
            }
            else
            {
               transaction.cancel();
            }
            break;

         case COMMIT:
            // Find an existing tagged transaction.  
            transaction = findTransaction(flowMessage, tag);

            // The transaction doesn't exist.
            if (transaction == null && !flowMessage.isSkipped())
            {
               throw new IllegalStateException("Transaction with tag " + tag + " not found.");
            }
            else if (transaction != null)
            {
               transaction.commit();
            }
            break;

         case ROLLBACK:
            // Find an existing tagged transaction.  
            transaction = findTransaction(flowMessage, tag);

            // The transaction doesn't exist.
            if (transaction == null && !flowMessage.isSkipped())
            {
               throw new IllegalStateException("Transaction with tag " + tag + " not found.");
            }
            else if (transaction != null)
            {
               transaction.rollback();
               transaction.cancel();
            }
            break;

         default:
            break;
      }
   }

   private Transaction getTransaction(FlowMessageContext flowMessage) throws TransactionException, InterruptedException
   {
      Transaction transaction;
      if (isRoot())
      {
         transaction = flowMessage.getRootParentTransaction();
      }
      else
      {
         transaction = flowMessage.getTransaction();
      }
      return transaction;
   }

   private Transaction findTransaction(FlowMessageContext flowMessage, String tag) throws TransactionException,
         InterruptedException
   {
      Transaction transaction;

      if (isRoot())
      {
         // The root is always the root.
         transaction = flowMessage.getRootParentTransaction();

         // Check the assumed tag is correct.
         if (!transaction.tagLabel(tag))
         {
            throw new IllegalStateException(tag + " not in " + transaction.getName());
         }
      }
      else
      {
         transaction = flowMessage.findTransaction(tag);
      }

      return transaction;
   }

   public String getTag()
   {
      return tag;
   }

   public void setTag(String tag)
   {
      this.tag = tag;
   }

   public String getPhase()
   {
      return phase;
   }

   public void setPhase(String phase)
   {
      this.phase = phase;
   }

   public boolean isRoot()
   {
      return root;
   }

   public void setRoot(boolean root)
   {
      this.root = root;
   }
}
