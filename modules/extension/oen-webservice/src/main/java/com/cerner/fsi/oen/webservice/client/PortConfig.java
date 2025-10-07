package com.cerner.fsi.oen.webservice.client;

import java.net.URL;
import java.util.Iterator;

import javax.xml.bind.JAXBContext;
import javax.xml.namespace.QName;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;
import javax.xml.ws.Service.Mode;
import javax.xml.ws.WebServiceFeature;

public class PortConfig
{
   private ObjectType<?> objectType;

   private BindingConfig<?> bindingConfig;

   private QName portName;

   private URL endpointAddress;

   public ObjectType<?> getObjectType()
   {
      return objectType;
   }

   public void setObjectType(ObjectType<?> objectType)
   {
      this.objectType = objectType;
   }

   public BindingConfig<?> getBindingConfig()
   {
      return bindingConfig;
   }

   public void setBindingConfig(BindingConfig<?> bindingConfig)
   {
      this.bindingConfig = bindingConfig;
   }

   public Dispatch<?> createDispatch(Service service)
   {
      final Dispatch<?> dispatch;

      if (objectType == null)
      {
         throw new NullPointerException("objectType");
      }
      if (bindingConfig == null)
      {
         throw new NullPointerException("bindingConfig");
      }
      if (portName == null)
      {
         throw new NullPointerException("portName");
      }

      // Verify that port exists, if not, then add the port.
      boolean portFound = false;
      for (Iterator<QName> portIt = service.getPorts(); portIt.hasNext();)
      {
         if (portIt.next().equals(portName))
         {
            portFound = true;
            break;
         }
      }
      if (!portFound)
      {
         if (endpointAddress == null)
         {
            throw new NullPointerException("endpointAddress");
         }

         service.addPort(portName, bindingConfig.getBindingId(), endpointAddress.toExternalForm());
      }

      if (objectType.getDataBinding() instanceof JAXBContext)
      {
         dispatch = service.createDispatch(portName, (JAXBContext) objectType.getDataBinding(), Mode.PAYLOAD,
               bindingConfig.getFeatures().toArray(new WebServiceFeature[0]));
      }
      else
      {
         dispatch = service.createDispatch(portName, (Class<?>) objectType.getDataBinding(), Mode.PAYLOAD,
               bindingConfig.getFeatures().toArray(new WebServiceFeature[0]));
      }

      return dispatch;
   }

   public QName getPortName()
   {
      return portName;
   }

   public void setPortName(QName portName)
   {
      this.portName = portName;
   }

   public URL getEndpointAddress()
   {
      return endpointAddress;
   }

   public void setEndpointAddress(URL endpointAddress)
   {
      if (endpointAddress != null)
      {
         if (portName == null)
         {
            this.portName = new QName(endpointAddress.toExternalForm());
         }
      }

      this.endpointAddress = endpointAddress;
   }

}
