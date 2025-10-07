package com.cerner.fsi.oen.plugin.connection.comservice;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.comservice.i18n.OenComServiceConnI18n;

public class ComServiceListenerConnectionProperties extends BaseConnectionProperties implements
      ComServiceListenerConnectionAdapterDescriptor
{
   private static final long serialVersionUID = -1568961420880676671L;

   @PropertyDisplay(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.properties.comservice.service_class.display")
   @PropertyDescription(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.properties.comservice.service_class.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String serviceClass;

   @PropertyDisplay(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.properties.comservice.service_type.display")
   @PropertyDescription(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.properties.comservice.service_type.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String serviceType;

   @PropertyDisplay(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.properties.comservice.service_subtype.display")
   @PropertyDescription(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.properties.comservice.service_subtype.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String serviceSubType;

   public ComServiceListenerConnectionProperties()
   {
      super();
   }

   public ComServiceListenerConnectionProperties(String serviceClass, String serviceType, String serviceSubType,
         long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);

      this.serviceClass = serviceClass;
      this.serviceType = serviceType;
      this.serviceSubType = serviceSubType;
   }

   public String getServiceClass()
   {
      return serviceClass;
   }

   public void setServiceClass(String serviceClass)
   {
      this.serviceClass = serviceClass;
   }

   public String getServiceType()
   {
      return serviceType;
   }

   public void setServiceType(String serviceType)
   {
      this.serviceType = serviceType;
   }

   public String getServiceSubType()
   {
      return serviceSubType;
   }

   public void setServiceSubType(String serviceSubType)
   {
      this.serviceSubType = serviceSubType;
   }

   @Override
   public ComServiceListenerConnectionProperties clone()
   {
      return new ComServiceListenerConnectionProperties(serviceClass, serviceType, serviceSubType, prepareConnectionTimeout,
            closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((serviceClass == null) ? 0 : serviceClass.hashCode());
      result = prime * result + ((serviceSubType == null) ? 0 : serviceSubType.hashCode());
      result = prime * result + ((serviceType == null) ? 0 : serviceType.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (!super.equals(obj))
         return false;
      if (getClass() != obj.getClass())
         return false;
      ComServiceListenerConnectionProperties other = (ComServiceListenerConnectionProperties) obj;
      if (serviceClass == null)
      {
         if (other.serviceClass != null)
            return false;
      }
      else if (!serviceClass.equals(other.serviceClass))
         return false;
      if (serviceSubType == null)
      {
         if (other.serviceSubType != null)
            return false;
      }
      else if (!serviceSubType.equals(other.serviceSubType))
         return false;
      if (serviceType == null)
      {
         if (other.serviceType != null)
            return false;
      }
      else if (!serviceType.equals(other.serviceType))
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "ComServiceListenerConnectionProperties [serviceClass=" + serviceClass + ", serviceSubType=" + serviceSubType
            + ", serviceType=" + serviceType + ", closeConversationTimeout=" + closeConversationTimeout
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + "]";
   }

}
