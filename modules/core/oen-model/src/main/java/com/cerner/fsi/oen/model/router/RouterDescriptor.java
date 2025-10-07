package com.cerner.fsi.oen.model.router;

public interface RouterDescriptor
{
   String getDefaultRouteScript();

   boolean isAllowPartialRouting();
}
