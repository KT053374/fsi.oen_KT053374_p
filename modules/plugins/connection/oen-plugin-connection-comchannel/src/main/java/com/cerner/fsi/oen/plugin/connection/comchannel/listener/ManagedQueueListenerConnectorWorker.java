package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;

public class ManagedQueueListenerConnectorWorker extends OenWork
{
   private static final Logger log = LoggerFactory.getLogger(ManagedQueueListenerConnectorWorker.class);

   private static final long THROTTLE_TIME = 200;

   private final ComChannelListenerConnectionAdapter connectionAdapter;

   private final ManagedQueueListener managedQueueListener;

   private final OenWork connectWork;

   private final Map<String, ContributorContext> contributorContexts = new ConcurrentHashMap<String, ContributorContext>(1);

   private final ThreadLocal<String> currentContributorContext = new ThreadLocal<String>();

   private volatile boolean started;

   private volatile int pollPos;

   public ManagedQueueListenerConnectorWorker(ComChannelListenerConnectionAdapter connectionAdapter, OenWork connectWork)
   {
      super(connectionAdapter.getEndpoint());
      this.connectionAdapter = connectionAdapter;
      this.managedQueueListener = connectionAdapter.getManagedQueueListener();
      this.connectWork = connectWork;
   }

   public synchronized void start()
   {
      if (started)
      {
         return;
      }

      started = true;
      oenContext.getWorkManager().getWorkPool(OenWorkManager.CONNECTOR_POOL).getExecutor().execute(this);
   }

   public synchronized void stop()
   {
      if (!started)
      {
         return;
      }

      this.started = false;
   }

   @Override
   public void doRun()
   {
      do
      {
         QueueEntry queueEntry = null;
         boolean dequeue = true; // managedQueueListener.dequeueCheck();

         String contributorContextKey;
         ContributorContext contributorContext;

         try
         {
            try
            {
               if (dequeue)
               {
                  queueEntry = managedQueueListener.dequeuePeek(-1);

                  // TODO what to do if dequeueing same queue entry over and over since this is for a multiplexed connection
                  // adapter (message receiver returns immediately), too much spin.
               }
            }
            catch (QueueException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", e);
               }

               handleException(new PrepareConnectionException(e, connectionAdapter.getEndpoint()));
               continue;
            }

            synchronized (this)
            {
               // A new queue entry was dequeued; create a new contributor context and delegate work.
               if (dequeue)
               {
                  if (!started || queueEntry == null)
                  {
                     started = false;
                     break;
                  }

                  contributorContextKey = getContributorContext(queueEntry);

                  // Set the contributor of the peeked queue entry as the current contributor context
                  // name. This will work as a thread local because this worker will call the connect
                  // work set via the PushBasedConnectionAdapter api. The connect work will call connect()
                  // and create a conversation, which will get the current contributor context and use it
                  // when setting the receive work.
                  contributorContext = contributorContexts.get(contributorContextKey);
                  if (contributorContext == null)
                  {
                     contributorContext = new ContributorContext();

                     // The queue entry is a new contributor context, which will result in a new
                     // conversation being generated, since there should be one conversation per
                     // contributor context for this multi-session connection.
                     contributorContexts.put(contributorContextKey, contributorContext);
                  }
               }
               // Nothing dequeued; poll existing contributor contexts for relevant work.
               else
               {
                  // Poll for contributor contexts that need to be checked for ack timeouts.
                  contributorContext = pollContributorContexts();
                  if (contributorContext == null)
                  {
                     // No contributor contexts require any action at this time.
                     Thread.sleep(THROTTLE_TIME);
                     continue;
                  }
                  else
                  {
                     contributorContextKey = contributorContext.conversation.getContributorContext();
                  }
               }
            }
         }
         catch (InterruptedException e)
         {
            Thread.currentThread().interrupt();
            break;
         }

         currentContributorContext.set(contributorContextKey);
         try
         {
            if (log.isTraceEnabled())
            {
               log.trace("[currentContributorContext = " + currentContributorContext.get() + "]");
            }

            // Delegate to the receive work for this contributor context to nuke the peeked
            // queue entry.
            ComChannelListenerConversation conversation = contributorContext.conversation;

            if (log.isTraceEnabled())
            {
               log.trace("[conversation = " + conversation + "]");
            }

            // The contributor context was left null to indicate it was newly-created and needs
            // to be opened by delegating to the connect work.
            if (conversation == null)
            {
               connectWork.run();
            }
            else
            {
               conversation.getReceiveWork().run();
            }

            if (Thread.interrupted())
            {
               break;
            }
         }
         finally
         {
            currentContributorContext.set(null);
         }

      } while (started);
   }

   public synchronized void openContributorContext(ComChannelListenerConversation conversation)
   {
      String contributorContextName = getCurrentContributorContext();

      ContributorContext contributorContext = contributorContexts.get(contributorContextName);
      if (contributorContext == null)
      {
         throw new IllegalStateException();
      }

      contributorContext.conversation = conversation;
      notify();
   }

   public void closeContributorContext(String contributorContext)
   {
      // Conversation lock allows for closing and reading/writing operations to occur
      // simultaneously, which could result in deadlock if method is synchronized here.
      assert !Thread.holdsLock(this);

      // Contributor contexts are a ConcurrentHashMap so synchronization not necessary anyways based
      // on how it is being used.
      contributorContexts.remove(contributorContext);
   }

   public String getCurrentContributorContext()
   {
      return currentContributorContext.get();
   }

   private ContributorContext pollContributorContexts()
   {
      assert Thread.holdsLock(this);

      ContributorContext[] contributorContexts = this.contributorContexts.values().toArray(new ContributorContext[0]);

      if (pollPos >= contributorContexts.length)
      {
         // Reset the poll position.
         pollPos = 0;
         return null;
      }

      do
      {
         if (contributorContexts.length > 0)
         {
            ContributorContext contributorContext = contributorContexts[pollPos++];

            if (contributorContext.conversation != null && contributorContext.conversation.isAwaitingWriteAcknowledgment()
                  && !contributorContext.conversation.isWriteAcknowledged())
            {
               return contributorContext;
            }
         }
      } while (pollPos < contributorContexts.length);

      return null;
   }

   private class ContributorContext
   {
      volatile ComChannelListenerConversation conversation;
   }

   private static String getContributorContext(QueueEntry queueEntry)
   {
      String contributorContext = (String) queueEntry.getHeaders().get(
            ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_CONTRIBUTOR_CONTEXT);

      if (contributorContext == null)
         contributorContext = queueEntry.getContributorName();

      return contributorContext;
   }
}
