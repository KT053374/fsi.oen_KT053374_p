package com.cerner.fsi.oen.model.router;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.ChannelLevelObject;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.router.filter.RouteFilter;
import com.cerner.fsi.oen.plugin.OenPluginType;
import com.cerner.fsi.oen.subscription.SubscribableEventHandler;

public interface Router<P extends RouterProperties> extends ChannelLevelObject, OenPluginType, Nameable,
      SubscribableEventHandler<RouteEvent>
{
   public enum RouterState
   {
      INACTIVE(false),
      IDLE(true),
      ROUTING(true),
      INACTIVATING(false);

      boolean active;

      RouterState(boolean active)
      {
         this.active = active;
      }
   }

   void activate();

   void inactivate();

   boolean route(FlowMessageContext messageContext, RouteFilter... routeFilters) throws RouteException, InterruptedException;

   RouterState getState();

   boolean isActive();

   boolean isIdle();

   boolean isRouting();

   boolean isInactivating();

   boolean isInactive();

   int getActiveRoutingCount();

   P getRouterProperties();

   void setRouterProperties(RouterProperties routerProperties);

   String getDefaultRouteScript();

   boolean isAllowPartialRouting();

   Class<? extends Router<P>> getType();
}
