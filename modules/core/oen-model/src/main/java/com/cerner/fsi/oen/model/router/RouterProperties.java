package com.cerner.fsi.oen.model.router;

import java.io.Serializable;

import com.cerner.fsi.oen.plugin.OenPluginProperties;

public interface RouterProperties extends OenPluginProperties, RouterDescriptor, Serializable, Cloneable
{
   void setDefaultRouteScript(String defaultRouteScript);

   void setAllowPartialRouting(boolean allowPartialRouting);

   RouterProperties clone();
}
