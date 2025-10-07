package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;
import java.util.concurrent.Callable;

import javax.management.Attribute;
import javax.management.InstanceNotFoundException;
import javax.management.MBeanServerConnection;
import javax.management.ObjectInstance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.util.JmxResource;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.controller.util.OenControllerUtil;

public class ProxyMBeanSupport
{
   private static final Logger log = LoggerFactory.getLogger(ProxyMBeanSupport.class);

   private ProxyMbean proxyMbean;

   private boolean isOnlineOverride; // acting as offline when true

   public static final Callable<Object> NULL_CALLABLE = new Callable<Object>()
   {
      public Object call() throws Exception
      {
         return null;
      }
   };

   private Class<?> supportToClass;

   private String name;

   private MBeanConnectionResource connectionResource;

   private JmxResource jmxResource;

   private ObjectInstance objInstance;

   public ProxyMBeanSupport(Class<?> supportToClass, String name, ProxyMbean proxyMbean)
   {
      this.proxyMbean = proxyMbean;
      this.supportToClass = supportToClass;
      this.name = name;
      isOnlineOverride = false;
   }

   public Object doRemoteMethodCall(String methodName, String[] signature, Object[] paramObjects) throws IOException
   {
      return doRemoteMethodCall(methodName, signature, paramObjects, null);
   }

   public Object doRemoteMethodCall(String methodName, String[] signature, Object[] paramObjects, Callable<?> offlineCallback)
         throws IOException
   {
      return doRemoteCall(methodName, signature, paramObjects, offlineCallback, false);
   }

   public Object doRemoteGetAttributeCall(String attributeName) throws IOException
   {
      return doRemoteAttributeCall(attributeName, null, null);
   }

   public Object doRemoteGetAttributeCall(String attributeName, Callable<?> offlineCallback) throws IOException
   {
      return doRemoteAttributeCall(attributeName, null, offlineCallback);
   }

   public Object doRemoteSetAttributeCall(String attributeName, Object attributeValue) throws IOException
   {
      return doRemoteAttributeCall(attributeName, attributeValue, null);
   }

   public Object doRemoteSetAttributeCall(String attributeName, Object attributeValue, Callable<?> offlineCallback)
         throws IOException
   {
      return doRemoteAttributeCall(attributeName, attributeValue, offlineCallback);
   }

   private Object doRemoteAttributeCall(String attributeName, Object attributeValue, Callable<?> offlineCallback)
         throws IOException
   {
      return doRemoteCall(attributeName, null, attributeValue != null ? new Object[] { attributeValue } : null, offlineCallback,
            true);
   }

   private Object doRemoteCall(String methodOrAttributeName, String[] signature, Object[] paramObjects,
         Callable<?> offlineCallback, boolean isAttribute) throws IOException
   {
      Object object = null;
      MBeanServerConnection mbeanServerConnection = jmxResource.getMbeanServer();

      if (!isOnlineOverride && jmxResource.isOnline())
      {
         // If object instance was null when creating ProxyMBeanSupport try to create the object
         // instance for this support object.
         if (objInstance == null)
         {
            objInstance = createObjectInstance();

            if (objInstance != null)
            {
               connectionResource.setInstance(objInstance);
            }
         }

         if (objInstance != null)
         {
            try
            {
               if (isAttribute)
               {
                  if (paramObjects == null)
                  {
                     object = mbeanServerConnection.getAttribute(objInstance.getObjectName(), methodOrAttributeName);
                  }
                  else
                  {
                     assert paramObjects.length == 1;

                     mbeanServerConnection.setAttribute(objInstance.getObjectName(), new Attribute(methodOrAttributeName,
                           paramObjects[0]));
                  }
               }
               else
               {
                  object = jmxResource.getMbeanServer().invoke(objInstance.getObjectName(), methodOrAttributeName, paramObjects,
                        signature);
               }
            }
            catch (IOException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", e);
               }

               jmxResource.setOnlineFalse();
            }
            catch (InstanceNotFoundException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", e);
               }

               jmxResource.setOnlineFalse();
            }
            catch (Throwable e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.proxy.JMXException", methodOrAttributeName), e);
               }

               throw new IOException(e.getMessage());
            }
         }
      }

      final boolean offlineMode = !jmxResource.isOnline() || objInstance == null;
      final boolean isOnlineOverride = this.isOnlineOverride;

      if (log.isTraceEnabled())
      {
         log.trace("[methodOrAttributeName = " + methodOrAttributeName + "], [offlineMode = " + offlineMode
               + "], [isOnlineOverride = " + isOnlineOverride + "], [objInstance = " + objInstance + "]");
      }

      if (isOnlineOverride || offlineMode)
      {
         if (offlineCallback != null)
         {
            try
            {
               object = offlineCallback.call();
            }
            catch (Throwable e)
            {
               if (log.isErrorEnabled())
               {
                  log.error("", e);
               }
               
               throw new IOException(e.getMessage());
            }
         }
      }

      // Make sure that JMX resource did not reestablished connection and that controller doesn't need to re-register
      // for notifications for proxy Mbean this class is support to.
      // TODO is this necessary?  only comserver mbean needs mbean notification registrations
      if (jmxResource.doNeedToRegisterForJMXNotification())
      {
         proxyMbean.reRegisterForNotification();
         // Registration is done so lets reset the flag.
         jmxResource.reSetDoNeedToRegisterForJMXNotification();
      }

      return object;
   }

   public boolean isOnline()
   {
      if (!isOnlineOverride)
      {
         return jmxResource.isOnline();
      }

      return false;
   }

   public JmxResource getJmxResource()
   {
      return jmxResource;
   }

   public void setJmxResource(JmxResource jmxResource)
   {
      this.jmxResource = jmxResource;
   }

   public ObjectInstance getObjInstance()
   {
      return objInstance;
   }

   public void setConnectionResource(MBeanConnectionResource connectionResource)
   {
      this.connectionResource = connectionResource;
   }

   public void setObjInstance(ObjectInstance objInstance)
   {
      this.objInstance = objInstance;
   }

   private ObjectInstance createObjectInstance()
   {
      return OenControllerUtil.createObjectInstance(supportToClass, name, jmxResource);
   }

   public void setOnlineOverride(boolean isOnlineOverride)
   {
      this.isOnlineOverride = isOnlineOverride;
   }

   public boolean isOnlineOverride()
   {
      return isOnlineOverride;
   }
}
