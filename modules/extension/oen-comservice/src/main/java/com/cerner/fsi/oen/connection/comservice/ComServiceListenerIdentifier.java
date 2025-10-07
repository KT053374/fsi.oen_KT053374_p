package com.cerner.fsi.oen.connection.comservice;

/**
 * The {@code ComServiceListenerIdentifier} contains the service class, type, and sub type, that
 * identifies the transaction class, for the resolved COM channel.
 * 
 * @author [System Integration]
 */
public class ComServiceListenerIdentifier
{
   private String serviceClass;
   private String serviceType;
   private String serviceSubType;

   /**
    * Default constructor
    */
   public ComServiceListenerIdentifier()
   {
      super();
   }

   /**
    * Get the service class identifies the transaction class, for the resolved COM channel.
    * 
    * @return The service class identifies the transaction class, for the resolved COM channel.
    */
   public String getServiceClass()
   {
      return serviceClass;
   }

   /**
    * Set the service class identifies the transaction class, for the resolved COM channel.
    * 
    * @param serviceClass
    *           The service class identifies the transaction class, for the resolved COM channel.
    */
   public void setServiceClass(String serviceClass)
   {
      this.serviceClass = serviceClass;
   }

   /**
    * Get the service type identifies the transaction type, for the resolved COM channel.
    * 
    * @return The service type identifies the transaction type, for the resolved COM channel.
    */
   public String getServiceType()
   {
      return serviceType;
   }

   /**
    * Set the service type identifies the transaction type, for the resolved COM channel.
    * 
    * @param serviceType
    *           The service type identifies the transaction type, for the resolved COM channel.
    */
   public void setServiceType(String serviceType)
   {
      this.serviceType = serviceType;
   }

   /**
    * Get the service sub-type identifies the transaction sub-type, for the resolved COM channel.
    * 
    * @return The service sub-type identifies the transaction sub-type, for the resolved COM
    *         channel.
    */
   public String getServiceSubType()
   {
      return serviceSubType;
   }

   /**
    * Set the service sub-type identifies the transaction sub-type, for the resolved COM channel.
    * 
    * @param serviceSubType
    *           The service sub-type identifies the transaction sub-type, for the resolved COM
    *           channel.
    */
   public void setServiceSubType(String serviceSubType)
   {
      this.serviceSubType = serviceSubType;
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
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
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      ComServiceListenerIdentifier other = (ComServiceListenerIdentifier) obj;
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
      return "ComServiceIdentifier [serviceClass=" + serviceClass + ", serviceSubType=" + serviceSubType + ", serviceType="
            + serviceType + "]";
   }

}
