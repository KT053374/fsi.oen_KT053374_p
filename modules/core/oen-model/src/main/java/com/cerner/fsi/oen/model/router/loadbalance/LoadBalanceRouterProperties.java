package com.cerner.fsi.oen.model.router.loadbalance;

import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.router.BaseRouterProperties;
import com.cerner.fsi.oen.model.router.RouterProperties;

public class LoadBalanceRouterProperties extends BaseRouterProperties implements LoadBalanceRouterDescriptor
{
   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.segmentname.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.segmentname.description")
   @PropertyRequired(true)
   protected String segmentName;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.fieldnumber.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.fieldnumber.description")
   @PropertyRequired(true)
   protected int fieldNumber;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.fieldcomponent.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.fieldcomponent.description")
   @PropertyRequired(false)
   protected int fieldComponent;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.fieldsubcomponent.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.properties.loadbalance.fieldsubcomponent.description")
   @PropertyRequired(false)
   protected int fieldSubcomponent;

   private static final long serialVersionUID = 3271382751607162338L;

   public LoadBalanceRouterProperties()
   {
   }

   public LoadBalanceRouterProperties(String segmentName, int fieldNumber, int fieldComponent, int fieldSubcomponent,
         String defaultRouteScript, boolean allowPartialRouting)
   {
      super(defaultRouteScript, allowPartialRouting);

      this.segmentName = segmentName;
      this.fieldNumber = fieldNumber;
      this.fieldComponent = fieldComponent;
      this.fieldSubcomponent = fieldSubcomponent;
   }

   public String getSegmentName()
   {
      return segmentName;
   }

   public void setSegmentName(String segmentName)
   {
      this.segmentName = segmentName;
   }

   public int getFieldNumber()
   {
      return fieldNumber;
   }

   public void setFieldNumber(int fieldNumber)
   {
      this.fieldNumber = fieldNumber;
   }

   public int getFieldComponent()
   {
      return fieldComponent;
   }

   public void setFieldComponent(int fieldComponent)
   {
      this.fieldComponent = fieldComponent;
   }

   public int getFieldSubcomponent()
   {
      return fieldSubcomponent;
   }

   public void setFieldSubcomponent(int fieldSubcomponent)
   {
      this.fieldSubcomponent = fieldSubcomponent;
   }

   @Override
   public RouterProperties clone()
   {
      return new LoadBalanceRouterProperties(segmentName, fieldNumber, fieldComponent, fieldSubcomponent, defaultRouteScript,
            allowPartialRouting);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + fieldComponent;
      result = prime * result + fieldNumber;
      result = prime * result + fieldSubcomponent;
      result = prime * result + ((segmentName == null) ? 0 : segmentName.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (!super.equals(obj))
      {
         return false;
      }
      if (!(obj instanceof LoadBalanceRouterProperties))
      {
         return false;
      }
      LoadBalanceRouterProperties other = (LoadBalanceRouterProperties) obj;
      if (fieldComponent != other.fieldComponent)
      {
         return false;
      }
      if (fieldNumber != other.fieldNumber)
      {
         return false;
      }
      if (fieldSubcomponent != other.fieldSubcomponent)
      {
         return false;
      }
      if (segmentName == null)
      {
         if (other.segmentName != null)
         {
            return false;
         }
      }
      else if (!segmentName.equals(other.segmentName))
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "LoadBalanceRouterProperties [segmentName=" + segmentName + ", fieldNumber=" + fieldNumber + ", fieldComponent="
            + fieldComponent + ", fieldSubcomponent=" + fieldSubcomponent + ", defaultRouteScript=" + defaultRouteScript
            + ", allowPartialRouting=" + allowPartialRouting + "]";
   }

}
