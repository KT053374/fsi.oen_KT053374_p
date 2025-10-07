package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DirtyProperties;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.plugin.OenPluginProperties;
import com.cerner.fsi.oen.plugin.OenPluginType;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public interface OpenEngineEvent extends SubscribableEvent, Nameable, OenContextual, OenPluginType, OenPluginProperties,
      DirtyProperties
{
   boolean isCompleted();

   void complete();

   void addEventCompletionListener(EventCompletionListener eventCompletionListener);

   void removeEventCompletionListener(EventCompletionListener eventCompletionListener);

   Nameable getLevelObject();

   public interface EventCompletionListener
   {
      void notifyEventCompletion(OpenEngineEvent event);
   }
}
