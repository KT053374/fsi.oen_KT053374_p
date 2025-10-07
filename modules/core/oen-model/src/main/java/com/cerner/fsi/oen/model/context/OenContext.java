package com.cerner.fsi.oen.model.context;

import java.util.Map;

import com.cerner.fsi.oen.common.performance.OenProfiler;
import com.cerner.fsi.oen.common.state.Describable;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistryFactory;
import com.cerner.fsi.oen.model.message.MessageProcessorFactory;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.model.work.OenWorkManager;

public interface OenContext extends Nameable, Describable, Identifiable
{
   void activate();

   void inactivate();

   boolean isActive();

   String getResourceGroup();

   String getServiceUrl();

   String getLaunchParameters();

   Map<String, String> getLaunchParametersMap();

   int getRemotePort();

   OenEventSubscriptionRegistry getDefaultSubscriptionRegistry();

   OenEventSubscriptionRegistryFactory getSubscriptionRegistryFactory();

   StepManager getStepManager();

   OenWorkManager getWorkManager();

   MessageProcessorFactory getDefaultMessageProcessorFactory();

   ClassMappings getClassMappings();

   OenProfiler getProfiler();

   <T> T getObject(Class<T> expectedClass);

   <T> T getObject(Class<T> expectedClass, String name);

   void setObject(String name, Object object);
}
