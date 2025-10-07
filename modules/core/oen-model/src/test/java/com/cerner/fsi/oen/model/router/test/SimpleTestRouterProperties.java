package com.cerner.fsi.oen.model.router.test;

import com.cerner.fsi.oen.model.router.BaseRouterProperties;
import com.cerner.fsi.oen.model.router.RouterProperties;

public class SimpleTestRouterProperties extends BaseRouterProperties
{
   private static final long serialVersionUID = -5762781596004509389L;

   public SimpleTestRouterProperties()
   {
   }

   public SimpleTestRouterProperties(String defaultRouteScript, boolean allowPartialRouting)
   {
      super(defaultRouteScript, allowPartialRouting);
   }

   @Override
   public RouterProperties clone()
   {
      return new SimpleTestRouterProperties(defaultRouteScript, allowPartialRouting);
   }
}
