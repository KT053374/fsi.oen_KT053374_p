package com.cerner.fsi.oen.kernel;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Stateful.StateChangeEvent;
import com.cerner.fsi.oen.common.state.Stateful.StateChangeListener;
import com.cerner.fsi.oen.kernel.i18n.OenKernelI18n;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannel.ChannelState;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.script.loader.ScriptLoader;
import com.cerner.fsi.oen.script.loader.ScriptLoaderRegistry;

public class OenKernelImpl implements OenKernel
{
   private static final Logger log = LoggerFactory.getLogger(OenKernelImpl.class);

   private final OenContext oenContext;

   private final OenWorkManager oenWorkManager;

   private final StepManager stepManager;

   private final Set<ComChannel> comChannels = new HashSet<ComChannel>();

   private volatile boolean isStarted;

   private final StateChangeListener<ChannelState> comChannelStateChangeListener = new ComChannelStateChangeListener();

   private volatile ScriptLoaderRegistry scriptLoaderRegistry;

   public OenKernelImpl(OenContext oenContext)
   {
      this.oenContext = oenContext;
      this.oenWorkManager = oenContext.getWorkManager();
      this.stepManager = oenContext.getStepManager();
   }

   public synchronized void start() throws Exception
   {
      if (isStarted)
      {
         return;
      }

      if (log.isInfoEnabled())
      {
         log.info(OenKernelI18n.get("oen.kernel.starting"));
      }

      if (oenContext == null)
      {
         throw new IllegalStateException();
      }

      oenContext.activate();

      try
      {
         // Start thread pools
         oenWorkManager.startup();

         // Initialize step manager
         stepManager.init();

         for (ComChannel comChannel : comChannels)
         {
            // Open auto-starting channels
            if (comChannel.isAutoStart())
            {
               comChannel.open();
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenKernelI18n.get("oen.kernel.err.start"), e);
         }

         // Stop core services
         stop();

         throw e;
      }

      isStarted = true;

      if (log.isInfoEnabled())
      {
         log.info(OenKernelI18n.get("oen.kernel.started"));
      }
   }

   public synchronized void stop()
   {
      if (log.isInfoEnabled())
      {
         log.info(OenKernelI18n.get("oen.kernel.stopping"));
      }

      // Close all channels
      for (ComChannel comChannel : comChannels)
      {
         try
         {
            comChannel.close();
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
      }

      // Stop thread pools
      oenWorkManager.shutdown();

      oenContext.inactivate();

      isStarted = false;

      if (log.isInfoEnabled())
      {
         log.info(OenKernelI18n.get("oen.kernel.stopped"));
      }
   }

   public synchronized void addComChannels(Collection<ComChannel> comChannels)
   {
      for (ComChannel comChannel : comChannels)
      {
         addComChannel(comChannel);
      }
   }

   public synchronized void addComChannel(ComChannel comChannel)
   {
      if (isStarted)
      {
         throw new IllegalStateException();
      }

      synchronized (comChannel)
      {
         if (!oenContext.equals(comChannel.getOenContext()))
         {
            throw new IllegalArgumentException();
         }
      }

      comChannel.addStateChangeListener(comChannelStateChangeListener);

      comChannels.add(comChannel);
   }

   public synchronized void removeComChannels(Collection<ComChannel> comChannels)
   {
      for (ComChannel comChannel : comChannels)
      {
         removeComChannel(comChannel);
      }
   }

   public synchronized void removeComChannel(ComChannel comChannel)
   {
      if (isStarted)
      {
         throw new IllegalStateException();
      }

      if (!comChannels.remove(comChannel))
      {
         throw new IllegalArgumentException();
      }

      comChannel.removeStateChangeListener(comChannelStateChangeListener);
   }

   public synchronized void clearComChannels()
   {
      if (isStarted)
      {
         throw new IllegalStateException();
      }

      comChannels.clear();
   }

   public synchronized Collection<ComChannel> getComChannels()
   {
      return comChannels;
   }

   public boolean isStarted()
   {
      return isStarted;
   }

   public String getName()
   {
      return oenContext.getName();
   }

   public OenWorkManager getOenWorkManager()
   {
      return oenWorkManager;
   }

   public OenContext getOenContext()
   {
      return oenContext;
   }

   public void setScriptLoaderRegistry(ScriptLoaderRegistry scriptLoaderRegistry)
   {
      this.scriptLoaderRegistry = scriptLoaderRegistry;
   }

   private class ComChannelStateChangeListener implements StateChangeListener<ChannelState>
   {
      @Override
      public void stateChanged(StateChangeEvent<ChannelState> stateChangeEvent)
      {
         if (ChannelState.CLOSED.equals(stateChangeEvent.getNewState()))
         {
            ScriptLoaderRegistry scriptLoaderRegistry = OenKernelImpl.this.scriptLoaderRegistry;
            if (scriptLoaderRegistry != null)
            {
               for (ScriptLoader scriptLoader : scriptLoaderRegistry.getAllScriptLoaders())
               {
                  scriptLoader.clear(new String[] { ((ComChannel) stateChangeEvent.getSource()).getName(), null });
               }
            }
         }
      }
   }
}