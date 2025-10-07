package com.cerner.fsi.oen.model.router.broadcast;

import com.cerner.fsi.oen.model.router.BaseRouterProperties;
import com.cerner.fsi.oen.model.router.RouterProperties;

public class BroadcastRouterProperties extends BaseRouterProperties
{
   private static final long serialVersionUID = -5762781596004509389L;

   public BroadcastRouterProperties()
   {
   }

   public BroadcastRouterProperties(String defaultRouteScript, boolean allowPartialRouting)
   {
      super(defaultRouteScript, allowPartialRouting);
   }

   @Override
   public RouterProperties clone()
   {
      return new BroadcastRouterProperties(defaultRouteScript, allowPartialRouting);
   }

   @Override
   public String toString()
   {
      return "BroadcastRouterProperties [defaultRouteScript=" + defaultRouteScript + ", allowPartialRouting=" + allowPartialRouting
            + "]";
   }

}
