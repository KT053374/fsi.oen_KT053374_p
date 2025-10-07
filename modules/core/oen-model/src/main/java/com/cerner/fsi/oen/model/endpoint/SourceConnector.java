package com.cerner.fsi.oen.model.endpoint;

import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageReceiver;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.model.work.OenWorkManager;

/**
 * Drives the {@link ConnectionAdapter} interface lifecycle for {@link SourceEndpoint}s: from disconnected to prepared connection to
 * connecting and connected, pausing for error states, and disconnecting when the connector is stopped. Abstracts the difference
 * away between connection adapter implementations that require a thread for a managed policy, and non-managed implementations that
 * externally drive the connector and make separate calls to it when appropriate. Delegates to the {@link StepManager} for handling
 * exceptions.
 * 
 * @author JW010956
 * @author Foreign System Interfaces
 */
public class SourceConnector extends BaseConnector
{
   public static final long CONNECTOR_SUSPEND_TIME = 2000;

   public static final String PROPERTY_ACTIVE_RECEIVING_COUNT = "activeReceivingCount";

   public static final String PROPERTY_LAST_RECEIVED_TIMESTAMP = "lastReceivedTimestamp";

   private volatile int activeReceivingCount;

   private volatile long lastReceivedTimestamp;

   public SourceConnector(SourceEndpoint sourceEndpoint)
   {
      super(sourceEndpoint);
   }

   @Override
   protected void doActivate()
   {
      ThreadPolicy threadPolicy = connectionAdapter.getThreadPolicy();

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.source_connector.thread_policy", name, threadPolicy.name()));
      }

      if (ThreadPolicy.MANAGED_THREADS.equals(threadPolicy))
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.source_connector.submitting_work", name, OenWorkManager.CONNECTOR_POOL));
         }

         oenContext.getWorkManager().getWorkPool(OenWorkManager.CONNECTOR_POOL).getExecutor().execute(this);
      }
   }

   @Override
   public void doRun()
   {
      try
      {
         while (active)
         {
            if (!connectionAdapter.isActive())
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.source_connector.suspend_thread", name, Thread.currentThread().getName(),
                        CONNECTOR_SUSPEND_TIME));
               }

               Thread.sleep(CONNECTOR_SUSPEND_TIME);
               continue;
            }

            final Conversation<?> conversation = connect();

            if (conversation != null)
            {
               handleConversation(conversation);
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.source_connector.err.null_conversation", name));
               }
            }

            if (!ThreadPolicy.MANAGED_THREADS.equals(connectionAdapter.getThreadPolicy()))
            {
               break;
            }
         }
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.source_connector.work_done", name, Thread.currentThread().getName(),
               OenWorkManager.CONNECTOR_POOL));
      }
   }

   private void handleConversation(Conversation<?> conversation)
   {
      incrementActiveReceivingCount(1);

      final Connection<?> connection = conversation.getConnection();

      MessageReceiver messageReceiver = new MessageReceiver(conversation)
      {
         @Override
         protected void handleMessage(SourceMessageContext message) throws TransactionException, InterruptedException
         {
            setLastReceivedTimestamp(System.currentTimeMillis());

            super.handleMessage(message);
         }

         @Override
         protected void endReceiver()
         {
            try
            {
               releaseConnection(connection);
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               return;
            }

            incrementActiveReceivingCount(-1);
         }
      };

      messageReceiver.startReceiver();
   }

   public int getActiveReceivingCount()
   {
      return activeReceivingCount;
   }

   private synchronized void incrementActiveReceivingCount(int delta)
   {
      propertyChangeSupport.firePropertyChange(PROPERTY_ACTIVE_RECEIVING_COUNT, this.activeReceivingCount,
            this.activeReceivingCount += delta);

      if (log.isTraceEnabled())
      {
         log.trace("[activeReceivingCount = " + activeReceivingCount + "]");
      }
   }

   public long getLastReceivedTimestamp()
   {
      return lastReceivedTimestamp;
   }

   public synchronized void setLastReceivedTimestamp(long lastReceivedTimestamp)
   {
      propertyChangeSupport.firePropertyChange(PROPERTY_LAST_RECEIVED_TIMESTAMP, this.lastReceivedTimestamp,
            this.lastReceivedTimestamp = lastReceivedTimestamp);

      if (log.isTraceEnabled())
      {
         log.trace("[lastReceivedTimestamp = " + lastReceivedTimestamp + "]");
      }
   }

}
