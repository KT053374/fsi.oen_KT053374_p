
package com.cerner.fsi.oen.visualization.xml.wrapper;

import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.template.PropertiesTemplateType;

public class PropertyWrapper
{
   private final String name;
   private final String value;
   
   public PropertyWrapper(String name, String value)
   {
      this.name = name;
      this.value = value;
   }
   
   public PropertyWrapper clone()
   {
      return new PropertyWrapper(name, value);
   }
   
   public String getName()
   {
      return name;
   }
   
   public String getValue()
   {
      return value;
   }
   
   public static String getProperty(List<PropertyWrapper> properties, String name)
   {
      if(properties != null)
      {
         for(PropertyWrapper wrapper : properties)
         {
            if(wrapper.getName().equals(name))
            {
               return wrapper.getValue();
            }
         }
      }
      
      return null;
   }
   
   public static class Template extends PropertyWrapper
   {
      public Template(PropertiesTemplateType.Property property)
      {
         super(property.getName(), property.getValue());
      }
      
      public static List<PropertyWrapper> wrapProperties(PropertiesTemplateType properties)
      {
         List<PropertyWrapper> wrappedProperties = null;
         
         if(properties != null)
         {
            wrappedProperties = new ArrayList<PropertyWrapper>(properties.getProperty().size());
         
            for(PropertiesTemplateType.Property property : properties.getProperty())
            {
               wrappedProperties.add(new PropertyWrapper.Template(property));
            }
         }
         
         return wrappedProperties;
      }
   }
   
   public static class Default extends PropertyWrapper
   {
      public Default(PropertiesType.Property property)
      {
         super(property.getName(), property.getValue());
      }

      
      public static List<PropertyWrapper> wrapProperties(PropertiesType properties)
      {
         List<PropertyWrapper> wrappedProperties = null;
         
         if(properties != null)
         {
            wrappedProperties = new ArrayList<PropertyWrapper>(properties.getProperty().size());
         
            for(PropertiesType.Property property : properties.getProperty())
            {
               wrappedProperties.add(new PropertyWrapper.Default(property));
            }
         }
         
         return wrappedProperties;
      }
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((name == null) ? 0 : name.hashCode());
      result = prime * result + ((value == null) ? 0 : value.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      PropertyWrapper other = (PropertyWrapper) obj;
      if (name == null)
      {
         if (other.name != null)
            return false;
      }
      else if (!name.equals(other.name))
         return false;
      if (value == null)
      {
         if (other.value != null)
            return false;
      }
      else if (!value.equals(other.value))
         return false;
      return true;
   }
}
