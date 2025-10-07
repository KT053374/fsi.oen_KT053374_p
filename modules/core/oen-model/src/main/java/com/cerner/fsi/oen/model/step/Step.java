package com.cerner.fsi.oen.model.step;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.cerner.fsi.oen.common.state.Describable;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.plugin.OenPluginProperties;
import com.cerner.fsi.oen.plugin.OenPluginType;
import com.cerner.fsi.oen.subscription.EventSubscriber;
import com.cerner.fsi.oen.subscription.SubscribableEventHandler;

public interface Step extends OenPluginType, OenPluginProperties, SubscribableEventHandler<OpenEngineEvent>, EventSubscriber,
      Nameable, Describable, Identifiable
{
   void handle(OpenEngineEvent event) throws OpenEngineException, InterruptedException;

   int getHandledEventsCount();

   /**
    * Valid classes or interfaces or super-classes or super-interfaces of {@link OpenEngineEvent}s that can be handled by the Step.
    */
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   @Inherited
   public @interface HandledEventTypes
   {
      Class<?>[] value() default {};
   }
}
