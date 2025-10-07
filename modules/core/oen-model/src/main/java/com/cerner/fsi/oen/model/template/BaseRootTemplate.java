package com.cerner.fsi.oen.model.template;

import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@Properties(describeAll = false)
public abstract class BaseRootTemplate<C extends BaseComChannelTemplate<?, ?, ?>> implements DescribedType, DescribedProperties,
      Nameable
{
   private String name;

   @Property
   private C comChannelTemplate;

   public BaseRootTemplate()
   {
   }

   public BaseRootTemplate(String name)
   {
      this.name = name;
   }

   /**
    * @return the comChannelTemplate
    */
   public C getComChannelTemplate()
   {
      return comChannelTemplate;
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   /**
    * @param comChannelTemplate
    *           the comChannelTemplate to set
    */
   public void setComChannelTemplate(C comChannelTemplate)
   {
      this.comChannelTemplate = comChannelTemplate;
   }

   /**
    * @see com.cerner.fsi.oen.common.property.DescribedProperties#getDescribedPropertiesStringMap(com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule[])
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
