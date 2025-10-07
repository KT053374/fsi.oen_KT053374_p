package com.cerner.fsi.oen.config.dao.data.property;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.BatchSize;

@Entity(name = "PropertyEntry")
@DiscriminatorValue("entry")
@BatchSize(size = 1000)
public class PropertyEntryDo extends PropertyDo
{
   private static final long serialVersionUID = -1277809753726827976L;

   @Column(name = "property_name")
   private String name;

   @Column(name = "property_value_txt")
   private String value;

   @ManyToOne(cascade = { CascadeType.REFRESH }, fetch = FetchType.LAZY)
   @JoinColumn(name = "property_set_id")
   private PropertySetDo propertySet;

   public PropertyEntryDo()
   {
   }

   public PropertyEntryDo(String name, Object value)
   {
      this(name, String.valueOf(value));
   }

   public PropertyEntryDo(String name, String value)
   {
      this.name = name;
      this.value = value;
   }

   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof PropertyDo)
         {
            PropertyEntryDo that = (PropertyEntryDo) obj;

            if (this.name.equals(that.name)
                  && ((this.value == null && that.value == null) || (this.value != null && this.value.equals(that.value))))
            {
               return true;
            }
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + name.hashCode();
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public String getValue()
   {
      return value;
   }

   public void setValue(Object value)
   {
      setValue(String.valueOf(value));
   }

   public void setValue(String value)
   {
      this.value = value;
   }

   public PropertySetDo getPropertySet()
   {
      return propertySet;
   }

   public void setPropertySet(PropertySetDo propertySet)
   {
      this.propertySet = propertySet;
   }

   public String toString()
   {
      return "PropertyEntryDo[name=" + name + ", value=" + value + ", id=" + id + "]";
   }

}
