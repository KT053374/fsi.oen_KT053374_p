package com.cerner.fsi.oen.plugin.connection.socket.async;

import java.io.IOException;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.spi.SelectorProvider;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
import com.cerner.fsi.oen.work.ExceptionHandler;
import com.cerner.fsi.oen.work.WorkPool;

public class SelectorWorker extends OenWork
{
   // TODO configurable
   private final int QUEUE_SIZE = 100;

   private static final Logger log = LoggerFactory.getLogger(SelectorWorker.class);

   private final WorkPool selectorPool = oenContext.getWorkManager().getWorkPool(OenWorkManager.SELECTOR_POOL);

   private volatile boolean isStarted;

   private final Selector selector;

   private Thread selectorThread;

   private final Set<SelectorAsynchronousConnectionAdapter> ownerConnections = new HashSet<SelectorAsynchronousConnectionAdapter>();

   private final BlockingQueue<SelectorChange> queue = new ArrayBlockingQueue<SelectorChange>(QUEUE_SIZE);

   public SelectorWorker(SelectorAsynchronousConnectionAdapter connectionAdapter) throws IOException
   {
      super(connectionAdapter.getEndpoint());
      selector = SelectorProvider.provider().openSelector();
   }

   public void addOwnerEndpoint(Endpoint endpoint)
   {
      final ConnectionAdapter connectionAdapter = endpoint.getConnectionAdapter();

      if (!(connectionAdapter instanceof SelectorAsynchronousConnectionAdapter))
      {
         throw new IllegalArgumentException();
      }

      ownerConnections.add((SelectorAsynchronousConnectionAdapter) connectionAdapter);
   }

   public synchronized void start()
   {
      if (isStarted)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenSocketConnI18n.get("oen.selector.err.start.is_started"));
         }

         return;
      }

      isStarted = true;

      selectorPool.getExecutor().execute(this);

      if (log.isDebugEnabled())
      {
         log.debug(OenSocketConnI18n.get("oen.selector.start.started"));
      }
   }

   public SelectionKeyWrapper register(SelectableChannel selectableChannel,
         SelectorAsynchronousConnectionAdapter connectionAdapter, int ops, OenWork work)
   {
      assert ownerConnections.contains(connectionAdapter) : "Attempting to register a selectable channel associated with an endpoint that has no connections owning this selector worker.";

      return submitChange(SelectorChange.TYPE_REGISTER, selectableChannel, null, connectionAdapter, ops, work, work);
   }

   @Override
   public void doRun()
   {
      selectorThread = Thread.currentThread();

      while (isStarted)
      {
         applySelectorChanges();

         int selected = 0;

         try
         {
            selected = selector.select();
         }
         catch (IOException ioe)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenSocketConnI18n.get("oen.selector.err.select_exception", ownerConnections), ioe);
            }

            for (SelectorAsynchronousConnectionAdapter connection : ownerConnections)
            {
               connection.notifyError();
            }

            handleException(new SelectorException(ioe, this));
         }

         if (selected == 0)
         {
            Thread.yield();
            continue;
         }

         for (Iterator<SelectionKey> selectionKeyIt = selector.selectedKeys().iterator(); selectionKeyIt.hasNext();)
         {
            SelectionKey selectionKey = selectionKeyIt.next();
            selectionKeyIt.remove();

            if (!selectionKey.isValid())
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenSocketConnI18n.get("oen.selector.err.invalid_key"));
               }

               continue;
            }

            final OenWork attachment = (OenWork) selectionKey.attachment();

            if (attachment != null)
            {
               if (log.isTraceEnabled())
               {
                  if (attachment instanceof EndpointLevelObject)
                  {
                     if (selectionKey.isAcceptable())
                     {
                        log.trace(OenSocketConnI18n.get("oen.selector.accept", ((EndpointLevelObject) attachment).getEndpoint()));
                     }
                     else if (selectionKey.isConnectable())
                     {
                        log.trace(OenSocketConnI18n.get("oen.selector.connect", ((EndpointLevelObject) attachment).getEndpoint()));
                     }
                     else if (selectionKey.isReadable())
                     {
                        log.trace(OenSocketConnI18n.get("oen.selector.read", ((EndpointLevelObject) attachment).getEndpoint()));
                     }
                     else if (selectionKey.isWritable())
                     {
                        log.trace(OenSocketConnI18n.get("oen.selector.write", ((EndpointLevelObject) attachment).getEndpoint()));
                     }
                  }
               }

               attachment.run();
            }
         }
      }
   }

   private SelectionKeyWrapper submitChange(int type, SelectableChannel selectableChannel, SelectionKey selectionKey,
         SelectorAsynchronousConnectionAdapter connectionAdapter, int ops, OenWork work, ExceptionHandler exceptionHandler)
   {
      SelectorChange change = new SelectorChange();
      change.selectionKey = new SelectionKeyWrapper(connectionAdapter, (type == SelectorChange.TYPE_REGISTER ? null : selectionKey));
      change.type = type;
      change.selectableChannel = selectableChannel;
      change.ops = ops;
      change.work = work;
      change.exceptionHandler = exceptionHandler;

      if (Thread.currentThread() == selectorThread)
      {
         applySelectorChange(change);
      }
      else
      {
         try
         {
            queue.put(change);
         }
         catch (InterruptedException ie)
         {
            Thread.interrupted();
            throw new IllegalStateException(OenSocketConnI18n.get("oen.selector.err.submit_change.interrupted",
                  connectionAdapter.getEndpoint(), change));
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.selector.submit_change.submitted", connectionAdapter.getEndpoint(), change));
         }

         selector.wakeup();
      }

      return change.selectionKey;
   }

   private void applySelectorChanges()
   {
      SelectorChange change;
      while ((change = queue.poll()) != null)
      {
         applySelectorChange(change);
      }
   }

   private void applySelectorChange(SelectorChange change)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenSocketConnI18n.get("oen.selector.apply_selector_change.applying", change.selectionKey.conn.getEndpoint(),
               change));
      }

      SelectionKey selectionKey = null;

      boolean success = false;

      switch (change.type)
      {
         case SelectorChange.TYPE_OPS:

            selectionKey = change.selectionKey.key;

            try
            {
               selectionKey.interestOps(change.ops);
               selectionKey.attach(change.work);
               success = true;
            }
            catch (CancelledKeyException cce)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenSocketConnI18n.get("oen.selector.err.apply_selector_change.canceled_key_exception",
                        change.selectionKey.conn.getEndpoint()), cce);
               }

               handleException(change, cce);
            }

            break;

         case SelectorChange.TYPE_REGISTER:

            try
            {
               selectionKey = change.selectableChannel.register(selector, change.ops, change.work);

               synchronized (change.selectionKey)
               {
                  change.selectionKey.key = selectionKey;
                  change.selectionKey.notifyAll();
               }

               success = true;
            }
            catch (ClosedChannelException cce)
            {
               if (log.isErrorEnabled())
               {
                  log.error(
                        OenSocketConnI18n.get("oen.selector.err.apply_selector_change.register_exception",
                              change.selectionKey.conn.getEndpoint()), cce);
               }

               handleException(change, cce);
            }

            break;

         case SelectorChange.TYPE_CANCEL_AND_CLOSE:

            selectionKey = change.selectionKey.key;

            selectionKey.cancel();

            if (selectionKey.channel().isOpen())
            {
               try
               {
                  selectionKey.channel().close();
               }
               catch (IOException ioe)
               {
                  handleException(change, ioe);
               }
            }

            break;
      }

      if (success)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.selector.apply_selector_change.success", change.selectionKey.conn.getEndpoint(),
                  change, selectionKey.interestOps()));
         }
      }
   }

   private void handleException(SelectorChange change, Exception e)
   {
      change.selectionKey.conn.notifyError();

      try
      {
         change.exceptionHandler.handleException(new SelectorException(e, this));
      }
      catch (Exception e2)
      {
         super.handleException(e2);
      }
   }

   public class SelectionKeyWrapper
   {
      private SelectionKey key;

      private final SelectorAsynchronousConnectionAdapter conn;

      public SelectionKeyWrapper(SelectorAsynchronousConnectionAdapter connectionAdapter, SelectionKey key)
      {
         this.conn = connectionAdapter;
         this.key = key;
      }

      public void changeOps(int ops, OenWork work)
      {
         waitForKey();
         submitChange(SelectorChange.TYPE_OPS, key.channel(), key, conn, ops, work, work);
      }

      public void removeOps(ExceptionHandler exceptionHandler)
      {
         waitForKey();
         submitChange(SelectorChange.TYPE_OPS, key.channel(), key, conn, 0, null, exceptionHandler);
      }

      public void cancel(ExceptionHandler exceptionHandler)
      {
         waitForKey();
         submitChange(SelectorChange.TYPE_CANCEL_AND_CLOSE, key.channel(), key, conn, 0, null, exceptionHandler);
      }

      public boolean isCanceled()
      {
         waitForKey();
         return !key.isValid() && !key.channel().isOpen();
      }

      private void waitForKey()
      {
         synchronized (this)
         {
            while (key == null)
            {
               try
               {
                  this.wait();
               }
               catch (InterruptedException ie)
               {
                  Thread.interrupted();
                  return;
               }
            }
         }
      }
   }

   private static class SelectorChange
   {
      static final int TYPE_REGISTER = 1;

      static final int TYPE_OPS = 2;

      static final int TYPE_CANCEL_AND_CLOSE = 3;

      int type;

      int ops;

      SelectableChannel selectableChannel;

      OenWork work;

      ExceptionHandler exceptionHandler;

      SelectionKeyWrapper selectionKey;

      @Override
      public String toString()
      {
         StringBuffer vars = new StringBuffer(50);

         vars.append("endpoint = ");
         vars.append(selectionKey.conn.getEndpoint());
         vars.append("\n");

         vars.append("type = ");
         vars.append(type == 1 ? "register" : type == 2 ? "ops" : type == 3 ? "cancel" : "?");
         vars.append("\n");

         vars.append("ops = ");
         vars.append(ops);
         vars.append("\n");

         vars.append("work = ");
         vars.append(work);
         vars.append("\n");

         return vars.toString();
      }
   }
}