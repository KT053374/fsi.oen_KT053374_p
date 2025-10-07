package com.cerner.fsi.oen.model.context;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.common.performance.OenProfiler;
import com.cerner.fsi.oen.common.performance.noop.NoOpOenProfiler;
import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.SetIdentity;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.LaunchParametersUtil;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistryFactory;
import com.cerner.fsi.oen.model.message.MessageProcessorFactory;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.model.work.OenWorkManager;

public abstract class BaseOenContext implements OenContext, Disposable, SetIdentity
{
   private static final String LAUNCH_PARAM_REMOTE_PORT = "rmiPort";

   private final String name;

   protected volatile String description;

   protected volatile String resourceGroup;

   protected volatile String serviceUrl;

   protected volatile String launchParameters;

   protected volatile String launchEntry;

   protected volatile Long id;

   protected volatile boolean isActive;

   protected volatile OenEventSubscriptionRegistryFactory subscriptionRegistryFactory = new OenEventSubscriptionRegistryFactory();

   protected volatile OenEventSubscriptionRegistry defaultSubscriptionRegistry;

   protected volatile StepManager stepManager;

   protected volatile OenWorkManager workManager;

   protected volatile MessageProcessorFactory defaultMessageProcessorFactory;

   protected volatile ClassMappings classMappings;

   protected volatile OenProfiler profiler = new NoOpOenProfiler();

   private final Map<String, Object> contextObjects = new HashMap<String, Object>();

   private final Map<String, String> launchParametersMap = new HashMap<String, String>();

   public BaseOenContext(String name)
   {
      this.name = name;
   }

   public synchronized void activate()
   {
      if (subscriptionRegistryFactory == null)
      {
         throw new IllegalStateException();
      }

      if (stepManager == null)
      {
         throw new IllegalStateException();
      }

      if (workManager == null)
      {
         throw new IllegalStateException();
      }

      if (defaultMessageProcessorFactory == null)
      {
         throw new IllegalStateException();
      }

      if (!this.equals(workManager.getOenContext()))
      {
         throw new IllegalStateException();
      }

      if (!this.equals(stepManager.getOenContext()))
      {
         throw new IllegalStateException();
      }

      isActive = true;
   }

   public synchronized void inactivate()
   {
      isActive = false;
   }

   public synchronized void dispose()
   {
   }

   public boolean isDisposed()
   {
      // A context is never considered permanently disposed.
      return false;
   }

   public boolean isActive()
   {
      return isActive;
   }

   public OenEventSubscriptionRegistryFactory getSubscriptionRegistryFactory()
   {
      return subscriptionRegistryFactory;
   }

   public OenEventSubscriptionRegistry getDefaultSubscriptionRegistry()
   {
      return defaultSubscriptionRegistry;
   }

   public synchronized void setDefaultSubscriptionRegistry(OenEventSubscriptionRegistry defaultSubscriptionRegistry)
   {
      if (isActive)
      {
         throw new IllegalStateException();
      }

      this.defaultSubscriptionRegistry = defaultSubscriptionRegistry;
      this.subscriptionRegistryFactory.setDefaultSubscriptionRegistry(defaultSubscriptionRegistry);
   }

   public StepManager getStepManager()
   {
      return stepManager;
   }

   public synchronized void setStepManager(StepManager stepManager)
   {
      if (isActive)
      {
         throw new IllegalStateException();
      }

      this.stepManager = stepManager;
   }

   public OenWorkManager getWorkManager()
   {
      return workManager;
   }

   public synchronized void setWorkManager(OenWorkManager workManager)
   {
      if (isActive)
      {
         throw new IllegalStateException();
      }

      this.workManager = workManager;
   }

   public MessageProcessorFactory getDefaultMessageProcessorFactory()
   {
      return defaultMessageProcessorFactory;
   }

   public synchronized void setDefaultMessageProcessorFactory(MessageProcessorFactory defaultMessageProcessorFactory)
   {
      if (isActive)
      {
         throw new IllegalStateException();
      }

      this.defaultMessageProcessorFactory = defaultMessageProcessorFactory;
   }

   public ClassMappings getClassMappings()
   {
      return classMappings;
   }

   public synchronized void setClassMappings(ClassMappings classMappings)
   {
      if (isActive)
      {
         throw new IllegalStateException();
      }

      this.classMappings = classMappings;
   }

   public OenProfiler getProfiler()
   {
      return profiler;
   }

   public void setProfiler(OenProfiler profiler)
   {
      this.profiler = profiler;
   }

   public String getName()
   {
      return name;
   }

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   public String getResourceGroup()
   {
      return resourceGroup;
   }

   public void setResourceGroup(String resourceGroup)
   {
      this.resourceGroup = resourceGroup;
   }

   public void setServiceUrl(String serviceUrl)
   {
      this.serviceUrl = serviceUrl;
   }

   public String getServiceUrl()
   {
      return serviceUrl;
   }

   public String getLaunchParameters()
   {
      return launchParameters;
   }

   public Map<String, String> getLaunchParametersMap()
   {
      return new HashMap<String, String>(launchParametersMap);
   }

   public void setLaunchParameters(String launchParameters)
   {
      this.launchParameters = launchParameters;
      this.launchParametersMap.clear();

      if (launchParameters != null)
      {
         this.launchParametersMap.putAll(LaunchParametersUtil.toMap(launchParameters));
      }
   }

   public void setLaunchParameters(Map<String, String> launchParametersMap)
   {
      this.launchParametersMap.clear();

      if (launchParametersMap != null)
      {
         this.launchParametersMap.putAll(launchParametersMap);
      }

      this.launchParameters = LaunchParametersUtil.toString(launchParametersMap);
   }

   public int getRemotePort()
   {
      try
      {
         return Integer.parseInt(launchParametersMap.get(LAUNCH_PARAM_REMOTE_PORT));
      }
      catch (NumberFormatException e)
      {
         return -1;
      }
   }

   public void setRemotePort(int remotePort)
   {
      launchParametersMap.put(LAUNCH_PARAM_REMOTE_PORT, String.valueOf(remotePort));
      launchParameters = LaunchParametersUtil.toString(launchParametersMap);
   }

   public synchronized <T> T getObject(Class<T> expectedClass)
   {
      return getObject(expectedClass, StringUtils.uncapitalize(expectedClass.getSimpleName()));
   }

   public synchronized <T> T getObject(Class<T> expectedClass, String name)
   {
      T object = expectedClass.cast(contextObjects.get(name));

      if (object == null)
      {
         object = doGetContextObject(expectedClass, name);
      }

      if (object == null)
      {
         object = OenGlobalContext.get().getObject(expectedClass, name);
      }

      return object;
   }

   public synchronized void setObject(String name, Object object)
   {
      if (isActive)
      {
         throw new IllegalStateException();
      }

      contextObjects.put(name, object);
   }

   protected abstract <T> T doGetContextObject(Class<T> expectedClass, String name);

   public boolean equals(Object obj)
   {
      if (obj instanceof OenContext)
      {
         return ((OenContext) obj).getName().equals(this.name);
      }

      return false;
   }

   public int hashCode()
   {
      return name.hashCode();
   }

   public String toString()
   {
      return name;
   }
}
