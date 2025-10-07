/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template;

import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@Properties(describeAll = false)
public abstract class BaseRouterTemplate implements DescribedType, DescribedProperties
{
   @Property
   private Router router;

   public BaseRouterTemplate()
   {
   }

   /**
    * @return the router
    */
   public Router getRouter()
   {
      return router;
   }

   /**
    * @param router
    *           the router to set
    */
   public void setRouter(Router router)
   {
      this.router = router;
   }

   /**
    * @see com.cerner.fsi.oen.common.property.DescribedProperties#getDescribedPropertiesStringMap(com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule[])
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
