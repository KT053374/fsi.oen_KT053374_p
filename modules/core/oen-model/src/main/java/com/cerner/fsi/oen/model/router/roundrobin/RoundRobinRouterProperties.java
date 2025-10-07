package com.cerner.fsi.oen.model.router.roundrobin;

import com.cerner.fsi.oen.model.router.BaseRouterProperties;
import com.cerner.fsi.oen.model.router.RouterProperties;

public class RoundRobinRouterProperties extends BaseRouterProperties
{
   private static final long serialVersionUID = 3502340703519568875L;

   public RoundRobinRouterProperties()
   {
   }

   public RoundRobinRouterProperties(String defaultRouteScript, boolean allowPartialRouting)
   {
      super(defaultRouteScript, allowPartialRouting);
   }

   @Override
   public RouterProperties clone()
   {
      return new RoundRobinRouterProperties(defaultRouteScript, allowPartialRouting);
   }

   @Override
   public String toString()
   {
      return "RoundRobinRouterProperties [defaultRouteScript=" + defaultRouteScript + ", allowPartialRouting="
            + allowPartialRouting + "]";
   }

}
