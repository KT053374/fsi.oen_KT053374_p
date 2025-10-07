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
import com.cerner.fsi.oen.model.protocol.Protocol;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@Properties(describeAll = false)
public abstract class BaseProtocolTemplate implements DescribedType, DescribedProperties
{
   @Property
   private Protocol protocol;

   public BaseProtocolTemplate()
   {
   }

   /**
    * @return the protocol
    */
   public Protocol getProtocol()
   {
      return protocol;
   }

   /**
    * @param protocol
    *           the protocol to set
    */
   public void setProtocol(Protocol protocol)
   {
      this.protocol = protocol;
   }

   /**
    * @see com.cerner.fsi.oen.common.property.DescribedProperties#getDescribedPropertiesStringMap(MappingRule...)
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
