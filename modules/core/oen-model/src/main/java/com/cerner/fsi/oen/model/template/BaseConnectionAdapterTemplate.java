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
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@Properties(describeAll = false)
public abstract class BaseConnectionAdapterTemplate implements DescribedType, DescribedProperties
{
   @Property
   private ConnectionAdapter connectionAdapter;

   public BaseConnectionAdapterTemplate()
   {
   }

   /**
    * @return the connectionAdapter
    */
   public ConnectionAdapter getConnectionAdapter()
   {
      return connectionAdapter;
   }

   /**
    * @param connectionAdapter
    *           the connectionAdapter to set
    */
   public void setConnectionAdapter(ConnectionAdapter connectionAdapter)
   {
      this.connectionAdapter = connectionAdapter;
   }

   /**
    * @see com.cerner.fsi.oen.common.property.DescribedProperties#getDescribedPropertiesStringMap(MappingRule...)
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
