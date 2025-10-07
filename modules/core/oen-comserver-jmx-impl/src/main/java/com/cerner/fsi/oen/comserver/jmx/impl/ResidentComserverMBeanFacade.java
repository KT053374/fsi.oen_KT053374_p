package com.cerner.fsi.oen.comserver.jmx.impl;

import java.io.IOException;

import javax.management.ListenerNotFoundException;
import javax.management.MBeanNotificationInfo;
import javax.management.NotCompliantMBeanException;
import javax.management.NotificationEmitter;
import javax.management.NotificationFilter;
import javax.management.NotificationListener;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.comserver.OenComserver;
import com.cerner.fsi.oen.comserver.jmx.ComserverMBean;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.controller.jmx.OenControllerMBean;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseComserverMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.work.WorkPool;
import com.cerner.fsi.oen.work.WorkPoolDescriptor;

public class ResidentComserverMBeanFacade extends BaseComserverMBeanFacade implements ComserverMBean, NotificationEmitter
{
   private final OenComserver oenComserver;

   private final JmxNotificationBroadcaster notificationBroadcaster;

   private volatile OenControllerMBean oenControllerMBean;

   private volatile boolean isRegisteredWithController;

   private volatile Thread registerWithControllerThread;

   public ResidentComserverMBeanFacade(OenComserver oenComserver, OenConfig oenConfig, ClassMappings classMappings,
         OenPluginRegistry oenPluginRegistry, OenMBeanRegistrar oenRegistrar, JmxNotificationBroadcaster notificationBroadcaster)
         throws NotCompliantMBeanException
   {
      super(oenConfig, classMappings, oenPluginRegistry, oenRegistrar);

      this.notificationBroadcaster = notificationBroadcaster;
      this.notificationBroadcaster.setSource(this);

      this.oenComserver = oenComserver;
   }

   protected OenContext getContext()
   {
      return oenComserver.getOenContext();
   }

   public synchronized void loadMemory() throws IOException
   {
      if (!oenComserver.isLoaded())
      {
         try
         {
            oenComserver.load();
            registerAllMBeans();
         }
         catch (Throwable e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }

            throw new IOException(e.getMessage());
         }
      }
   }

   public synchronized void startServices() throws IOException
   {
      loadMemory();
      registerWithController();

      try
      {
         oenComserver.start();
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   public synchronized void stopServices() throws IOException
   {
      try
      {
         oenComserver.stop();

         if (registerWithControllerThread != null)
         {
            registerWithControllerThread.interrupt();
            registerWithControllerThread = null;
         }
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   public synchronized void clearMemory()
   {
      oenMBeanRegistrar.clear();
      oenComserver.clear();
      isRegisteredWithController = false;
   }

   public synchronized void registerWithController() throws IOException
   {
      if (!isRegisteredWithController)
      {
         // Start in new thread to retry until connected and to avoid deadlock with the controller
         // pinging this comserver for stats.
         registerWithControllerThread = new Thread()
         {
            @Override
            public void run()
            {
               // No need to synchronize; if superfluous register occurs, no problem.
               while (!isRegisteredWithController)
               {
                  try
                  {
                     OenControllerMBean oenControllerMBean = ResidentComserverMBeanFacade.this.oenControllerMBean;
                     if (oenControllerMBean != null)
                     {
                        oenControllerMBean.registerComserver(oenComserver.getName(), oenComserver.getOenContext().getServiceUrl());
                        isRegisteredWithController = true;
                     }
                  }
                  catch (Throwable e)
                  {
                     if (log.isErrorEnabled())
                     {
                        log.error("", e);
                     }
                  }

                  try
                  {
                     Thread.sleep(5000);
                  }
                  catch (InterruptedException e)
                  {
                     Thread.currentThread().interrupt();
                     return;
                  }
               }
            }
         };
         registerWithControllerThread.setDaemon(true);
         registerWithControllerThread.start();
      }
   }

   public synchronized void importConfigXML(String configXml) throws IOException
   {
      super.importConfigXML(configXml);

      WorkPoolConfig workPoolConfig = oenConfig.getWorkPoolConfig();
      OenWorkManager workManager = getContext().getWorkManager();
      for (WorkPoolDescriptor workPoolDescriptor : workPoolConfig.get(getContext()).getAllRegistered())
      {
         if (!workManager.workPoolExists(workPoolDescriptor.getName()))
         {
            workManager.createWorkPool(workPoolDescriptor);
         }
      }
   }

   public synchronized void loadEndpoint(String name) throws IOException
   {
      try
      {
         Endpoint endpoint = oenConfig.getEndpointConfig().get(getContext()).get(name);
         oenMBeanRegistrar.registerEndpointMBean(endpoint);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   public synchronized void loadComChannel(String name) throws IOException
   {
      try
      {
         ComChannel comChannel = oenConfig.getComChannelConfig().get(getContext()).get(name);
         oenMBeanRegistrar.registerComChannelMBean(comChannel);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   public synchronized void loadStep(String name) throws IOException
   {
      try
      {
         // Refresh the step since it could have been loaded in the comserver and controller via
         // XML, then saved in the controller to the database.
         Step step = oenConfig.getStepConfig().get(name);
         oenConfig.getStepConfig().refresh(step);

         oenMBeanRegistrar.registerStepMBean(step);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   public synchronized void loadWorkPool(String name) throws IOException
   {
      try
      {
         // Refresh the work pool since it could have been loaded in the comserver and controller
         // via XML, then saved in the controller to the database.
         OenWorkPoolDescriptor descriptor = oenConfig.getWorkPoolConfig().get(getContext()).get(name);
         oenConfig.getWorkPoolConfig().get(getContext()).refresh(descriptor);

         WorkPool pool = getContext().getWorkManager().getWorkPool(name);
         if (pool == null)
         {
            pool = getContext().getWorkManager().createWorkPool(descriptor);
         }

         oenMBeanRegistrar.registerWorkPoolMBean(pool);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   public int getState() throws IOException
   {
      int state;

      if (oenComserver.isLoading())
      {
         state = ComserverState.LOADING.ordinal();
      }
      else if (oenComserver.isStarting())
      {
         state = ComserverState.STARTING.ordinal();
      }
      else if (oenComserver.isStopping())
      {
         state = ComserverState.STOPPING.ordinal();
      }
      else if (oenComserver.isStarted())
      {
         state = ComserverState.STARTED.ordinal();
      }
      else if (oenComserver.isLoaded())
      {
         state = ComserverState.LOADED.ordinal();
      }
      else if (oenComserver.isStopped())
      {
         state = ComserverState.STOPPED.ordinal();
      }
      else
      {
         throw new IllegalStateException();
      }

      return state;
   }

   public boolean isError()
   {
      return oenComserver.isError();
   }

   public boolean isRemotingEnabled()
   {
      return oenComserver.isRemotingEnabled();
   }

   public boolean isOnline()
   {
      return true;
   }

   public void removeNotificationListener(NotificationListener listener) throws ListenerNotFoundException
   {
      notificationBroadcaster.removeNotificationListener(listener);
   }

   public void removeNotificationListener(NotificationListener listener, NotificationFilter filter, Object handback)
         throws ListenerNotFoundException
   {
      notificationBroadcaster.removeNotificationListener(listener, filter, handback);
   }

   public void addNotificationListener(NotificationListener listener, NotificationFilter filter, Object handback)
         throws IllegalArgumentException
   {
      notificationBroadcaster.addNotificationListener(listener, filter, handback);
   }

   public MBeanNotificationInfo[] getNotificationInfo()
   {
      // Null check required on notificationBroadcaster even though it is final because
      // getNotificationInfo() is called in the
      // StandardMBean super constructor.
      return notificationBroadcaster != null ? notificationBroadcaster.getNotificationInfo() : new MBeanNotificationInfo[] {};
   }

   public void setOenControllerMBean(OenControllerMBean oenControllerMBean)
   {
      this.oenControllerMBean = oenControllerMBean;
   }

   public void pauseUntilStopped(long timeout)
   {

   }
}
