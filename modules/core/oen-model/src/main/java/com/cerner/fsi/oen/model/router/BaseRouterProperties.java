package com.cerner.fsi.oen.model.router;

import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class BaseRouterProperties implements RouterProperties
{
   private static final long serialVersionUID = 7896017755067131391L;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.base.default_route_script.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.base.default_route_script.description")
   @PropertyRequired(false)
   protected String defaultRouteScript;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.base.allow_partial_routing.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.base.allow_partial_routing.description")
   @PropertyHidden
   protected boolean allowPartialRouting;

   public BaseRouterProperties()
   {
   }

   public BaseRouterProperties(String defaultRouteScript, boolean allowPartialRouting)
   {
      this.defaultRouteScript = defaultRouteScript;
      this.allowPartialRouting = allowPartialRouting;
   }

   public String getDefaultRouteScript()
   {
      return defaultRouteScript;
   }

   public void setDefaultRouteScript(String defaultRouteScript)
   {
      this.defaultRouteScript = defaultRouteScript;
   }

   public boolean isAllowPartialRouting()
   {
      return allowPartialRouting;
   }

   public void setAllowPartialRouting(boolean allowPartialRouting)
   {
      this.allowPartialRouting = allowPartialRouting;
   }

   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public abstract RouterProperties clone();

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + (allowPartialRouting ? 1231 : 1237);
      result = prime * result + ((defaultRouteScript == null) ? 0 : defaultRouteScript.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (obj == null)
      {
         return false;
      }
      if (!(obj instanceof BaseRouterProperties))
      {
         return false;
      }
      BaseRouterProperties other = (BaseRouterProperties) obj;
      if (allowPartialRouting != other.allowPartialRouting)
      {
         return false;
      }
      if (defaultRouteScript == null)
      {
         if (other.defaultRouteScript != null)
         {
            return false;
         }
      }
      else if (!defaultRouteScript.equals(other.defaultRouteScript))
      {
         return false;
      }
      return true;
   }

}
