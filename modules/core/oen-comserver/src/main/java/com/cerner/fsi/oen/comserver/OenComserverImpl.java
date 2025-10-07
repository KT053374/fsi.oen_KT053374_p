package com.cerner.fsi.oen.comserver;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.comserver.i18n.OenComserverI18n;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.kernel.OenKernel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.remote.RemotingManager;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.SubscriptionObject;
import com.cerner.fsi.oen.work.WorkManager;

public class OenComserverImpl implements OenComserver
{
   private static final Logger log = LoggerFactory.getLogger(OenComserverImpl.class);

   private enum ComserverState
   {
      UNLOADED,
      LOADING,
      LOADED,
      STARTING,
      STARTED,
      STOPPING,
      STOPPED
   }

   private final OenContext oenContext;

   private final OenKernel oenKernel;

   private final RemotingManager oenRemotingManager;

   private final OenConfig oenConfig;

   private final OenDefaultConfig oenDefaultConfig;

   private volatile ComserverState state = ComserverState.UNLOADED;

   private volatile boolean isError;

   private volatile boolean remotingEnabled;

   public OenComserverImpl(OenKernel oenKernel, RemotingManager oenRemotingManager, OenConfig oenConfig,
         OenDefaultConfig oenDefaultConfig)
   {
      this.oenContext = oenKernel.getOenContext();
      this.oenKernel = oenKernel;
      this.oenRemotingManager = oenRemotingManager;
      this.oenConfig = oenConfig;
      this.oenDefaultConfig = oenDefaultConfig;
   }

   @Override
   public synchronized void load() throws Exception
   {
      if (isLoaded())
      {
         return;
      }

      state = ComserverState.LOADING;

      if (log.isDebugEnabled())
      {
         log.debug(OenComserverI18n.get("oen.loading"));
      }

      try
      {
         String contextName = oenContext.getName();

         oenDefaultConfig.load(oenContext);
         oenConfig.load(contextName);
         oenConfig.migrateStandardTemplateComChannels(contextName);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenComserverI18n.get("oen.err.load"), e);
         }

         isError = true;

         // Clear memory as it might be partially loaded or incorrect.
         clear();

         throw e;
      }

      isError = false;
      state = ComserverState.LOADED;

      if (log.isDebugEnabled())
      {
         log.debug(OenComserverI18n.get("oen.loaded"));
      }
   }

   @Override
   public synchronized void start() throws Exception
   {
      if (isStarted())
      {
         return;
      }

      // Load core services memory
      load();

      state = ComserverState.STARTING;

      if (log.isInfoEnabled())
      {
         log.info(OenComserverI18n.get("oen.starting"));
      }

      try
      {
         // Add the loaded comserver channels to the core services.
         oenKernel.addComChannels(oenConfig.getComChannelConfig().get(oenContext.getName()).getAllRegistered());

         // Connect remoting manager.
         try
         {
            if (oenRemotingManager.connect())
            {
               remotingEnabled = true;
            }
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenComserverI18n.get("oen.err.start.remoting"), e);
            }

            oenRemotingManager.disconnect();
         }

         // Start core services.
         oenKernel.start();
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenComserverI18n.get("oen.err.start"), e);
         }

         isError = true;

         // Stop core services
         stop();

         throw e;
      }

      isError = false;
      state = ComserverState.STARTED;

      if (log.isInfoEnabled())
      {
         log.info(OenComserverI18n.get("oen.started"));
      }
   }

   @Override
   public synchronized void stop() throws Exception
   {
      if (!isStarted() && !(isError() && isStarting()))
      {
         return;
      }

      state = ComserverState.STOPPING;

      if (log.isInfoEnabled())
      {
         log.info(OenComserverI18n.get("oen.stopping"));
      }

      try
      {
         oenKernel.stop();
         oenKernel.clearComChannels();

         oenRemotingManager.disconnect();
         remotingEnabled = false;
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenComserverI18n.get("oen.err.stop"), e);
         }

         isError = true;

         // Revert to started state
         state = ComserverState.STARTED;

         throw e;
      }

      state = ComserverState.STOPPED;

      if (log.isInfoEnabled())
      {
         log.info(OenComserverI18n.get("oen.stopped"));
      }
   }

   @Override
   public synchronized void clear()
   {
      if (isStarted())
      {
         throw new IllegalStateException(OenComserverI18n.get("oen.err.clear.is_started"));
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenComserverI18n.get("oen.clearing"));
      }

      oenKernel.getOenWorkManager().clear();
      oenKernel.clearComChannels();
      oenConfig.clear(oenContext.getName());
      clearSubscriptions();

      state = ComserverState.UNLOADED;

      if (log.isDebugEnabled())
      {
         log.debug(OenComserverI18n.get("oen.cleared"));
      }
   }

   @Override
   public void clearSubscriptions()
   {
      oenContext.getSubscriptionRegistryFactory().clear();
      oenDefaultConfig.clear(oenContext);
   }

   @Override
   public boolean isSubscribable(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().isSubscribable(subscription);
   }

   @Override
   public synchronized boolean subscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      if (isStarted())
      {
         throw new IllegalStateException();
      }

      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().subscribe(subscription);
   }

   @Override
   public boolean subscribe(EventSubscriptionFacet<Step, OpenEngineEvent> facet, boolean insert)
   {
      if (isStarted())
      {
         throw new IllegalStateException();
      }

      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().subscribe(facet, insert);
   }

   @Override
   public synchronized boolean unsubscribe(SubscriptionObject<Step, OpenEngineEvent> subscription)
   {
      if (isStarted())
      {
         throw new IllegalStateException();
      }

      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().unsubscribe(subscription);
   }

   @Override
   public synchronized EventSubscription<Step, OpenEngineEvent> getSubscription(OpenEngineEvent event)
   {
      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().getSubscription(event);
   }

   @Override
   public synchronized Collection<EventSubscription<Step, OpenEngineEvent>> getAllSubscriptions(boolean includeParents)
   {
      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().getAllSubscriptions(includeParents);
   }

   @Override
   public Class<? extends OpenEngineEvent> getEventClass()
   {
      if (!isLoaded())
      {
         throw new IllegalStateException();
      }

      return oenContext.getDefaultSubscriptionRegistry().getEventClass();
   }

   @Override
   public String getName()
   {
      return oenContext.getName();
   }

   @Override
   public String getDescription()
   {
      return oenContext.getDescription();
   }

   public OenConfig getOenConfig()
   {
      return oenConfig;
   }

   @Override
   public WorkManager<OenWork> getWorkManager()
   {
      return oenKernel.getOenWorkManager();
   }

   @Override
   public boolean isStopped()
   {
      return ComserverState.STOPPED.equals(state) || ComserverState.UNLOADED.equals(state) || ComserverState.LOADED.equals(state);
   }

   @Override
   public boolean isStopping()
   {
      return ComserverState.STOPPING.equals(state);
   }

   @Override
   public boolean isLoading()
   {
      return ComserverState.LOADING.equals(state);
   }

   @Override
   public boolean isLoaded()
   {
      return !(ComserverState.UNLOADED.equals(state) || ComserverState.LOADING.equals(state));
   }

   @Override
   public boolean isStarting()
   {
      return ComserverState.STARTING.equals(state);
   }

   @Override
   public boolean isStarted()
   {
      return ComserverState.STARTED.equals(state);
   }

   @Override
   public boolean isError()
   {
      return isError;
   }

   @Override
   public boolean isRemotingEnabled()
   {
      return remotingEnabled;
   }

   @Override
   public OenContext getOenContext()
   {
      return oenContext;
   }
}
