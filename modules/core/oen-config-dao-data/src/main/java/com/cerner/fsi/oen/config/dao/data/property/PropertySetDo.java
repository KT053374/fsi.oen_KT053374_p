package com.cerner.fsi.oen.config.dao.data.property;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.CascadeType;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.MapKey;
import javax.persistence.OneToMany;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity(name = "PropertySet")
@DiscriminatorValue("set")
@BatchSize(size = 1000)
public class PropertySetDo extends PropertyDo
{
   private static final long serialVersionUID = -8643691667656208566L;

   @OneToMany(mappedBy = "propertySet", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @MapKey(name = "name")
   @BatchSize(size = 1000)
   private Map<String, PropertyEntryDo> properties;

   public PropertySetDo()
   {
   }

   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof PropertySetDo)
         {
            PropertySetDo that = (PropertySetDo) obj;

            if (((this.properties == null || this.properties.size() == 0) && (that.properties == null || that.properties.size() == 0))
                  || (this.properties != null && this.properties.equals(that.properties)))
            {
               return true;
            }
         }
      }

      return false;
   }

   public Map<String, String> propertiesToMap()
   {
      if (properties != null)
      {
         Map<String, String> propertiesMap = new HashMap<String, String>(properties.size());
         for (Entry<String, PropertyEntryDo> prop : properties.entrySet())
         {
            propertiesMap.put(prop.getKey(), prop.getValue().getValue());
         }
         return propertiesMap;
      }

      return new HashMap<String, String>(0);
   }

   public Map<String, PropertyEntryDo> getProperties()
   {
      return properties;
   }

   public void setProperties(Map<String, PropertyEntryDo> properties)
   {
      this.properties = properties;
   }

   public String toString()
   {
      return "PropertySetDo[properties=" + properties + ", id=" + id + "]";
   }
}
