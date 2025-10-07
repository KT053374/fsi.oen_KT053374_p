package com.cerner.fsi.oen.model.router.nullrouter;

import com.cerner.fsi.oen.model.router.BaseRouterProperties;

public class NullRouterProperties extends BaseRouterProperties
{
   private static final long serialVersionUID = -8912498508799139433L;

   public NullRouterProperties()
   {
   }

   public NullRouterProperties(String defaultRouteScript, boolean allowPartialRouting)
   {
      super(defaultRouteScript, allowPartialRouting);
   }

   @Override
   public NullRouterProperties clone()
   {
      return new NullRouterProperties(defaultRouteScript, allowPartialRouting);
   }
}
