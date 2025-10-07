package com.cerner.fsi.oen.model.jmx.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.management.JMException;
import javax.management.MBeanServer;
import javax.management.MalformedObjectNameException;
import javax.management.ObjectName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.jmx.NameableMBean;
import com.cerner.fsi.oen.common.jmx.ObjectNameUtils;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.work.WorkPool;

public abstract class BaseOenMBeanRegistrar implements OenMBeanRegistrar
{
   private static final Logger log = LoggerFactory.getLogger(OenMBeanRegistrar.class);

   public static final String OEN_DOMAIN = "oen";

   public static final String MBEAN_TYPE_COM_CHANNEL = "ComChannel";

   public static final String MBEAN_TYPE_ENDPOINT = "Endpoint";

   public static final String MBEAN_TYPE_STEP = "Step";

   public static final String MBEAN_TYPE_WORK_POOL = "WorkPool";

   public static final String MBEAN_TYPE_COMSERVER = "Comserver";

   protected static final Map<Class<?>, String> CLASS_MBEAN_TYPE_MAP;

   static
   {
      CLASS_MBEAN_TYPE_MAP = new HashMap<Class<?>, String>(5);
      CLASS_MBEAN_TYPE_MAP.put(ComChannel.class, MBEAN_TYPE_COM_CHANNEL);
      CLASS_MBEAN_TYPE_MAP.put(Endpoint.class, MBEAN_TYPE_ENDPOINT);
      CLASS_MBEAN_TYPE_MAP.put(Step.class, MBEAN_TYPE_STEP);
      CLASS_MBEAN_TYPE_MAP.put(WorkPool.class, MBEAN_TYPE_WORK_POOL);
      CLASS_MBEAN_TYPE_MAP.put(OenContext.class, MBEAN_TYPE_COMSERVER);
   }

   protected final MBeanServer server;

   protected final Map<ObjectNameMapKey, ObjectName> objectNameMap = new ConcurrentHashMap<ObjectNameMapKey, ObjectName>();

   protected final Map<ObjectName, NameableMBean> mBeanMap = new ConcurrentHashMap<ObjectName, NameableMBean>();

   public BaseOenMBeanRegistrar(MBeanServer server)
   {
      this.server = server;
   }

   protected synchronized Object registerMBean(Nameable nameable, Class<? extends Nameable> nameableClass,
         Class<? extends NameableMBean> mBeanFacadeClass, Class<?>[] mBeanFacadeConstructorParamTypes,
         Object[] mBeanFacadeConstructorParams) throws JMException
   {
      final String name = nameable.getName();
      ObjectName on;

      NameableMBean mBeanFacade;
      try
      {
         mBeanFacade = mBeanFacadeClass.getConstructor(mBeanFacadeConstructorParamTypes).newInstance(mBeanFacadeConstructorParams);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e);
      }

      try
      {
         on = getObjectName(nameableClass, name);
         if (on != null)
         {
            server.unregisterMBean(on);
         }
         else
         {
            on = createObjectName(nameableClass, name);
         }

         server.registerMBean(mBeanFacade, on);
      }
      catch (JMException jme)
      {
         if (log.isErrorEnabled())
         {
            log.error("", jme);
         }

         throw jme;
      }

      ObjectNameMapKey key = new ObjectNameMapKey(nameableClass, name);

      objectNameMap.put(key, on);
      mBeanMap.put(on, mBeanFacade);

      return mBeanFacade;
   }

   protected synchronized ObjectName unregisterMBean(Class<? extends Nameable> nameableClass, String name) throws JMException
   {
      ObjectNameMapKey key = new ObjectNameMapKey(nameableClass, name);
      ObjectName on = null;
      try
      {
         on = objectNameMap.get(key);
         if (on != null)
         {
            server.unregisterMBean(on);
         }
      }
      catch (JMException jme)
      {
         if (log.isErrorEnabled())
         {
            log.error("", jme);
         }

         throw jme;
      }

      objectNameMap.remove(key);

      if (on != null)
      {
         mBeanMap.remove(on);
      }

      return on;
   }

   public synchronized void clear()
   {
      for (ObjectName on : objectNameMap.values())
      {
         try
         {
            server.unregisterMBean(on);
         }
         catch (JMException jme)
         {
            log.error("", jme);
         }
      }

      objectNameMap.clear();
      mBeanMap.clear();
   }

   public ObjectName getObjectName(Class<? extends Nameable> nameableClass, String name)
   {
      return objectNameMap.get(new ObjectNameMapKey(nameableClass, name));
   }

   public <M extends NameableMBean> M getRegisteredMBean(Class<M> nameableMBeanClass, ObjectName objectName)
   {
      NameableMBean nameableMBean = mBeanMap.get(objectName);
      return nameableMBean != null ? nameableMBeanClass.cast(nameableMBean) : null;
   }

   public static ObjectName createObjectName(Class<?> clazz, String name) throws MalformedObjectNameException
   {
      final String type = CLASS_MBEAN_TYPE_MAP.get(clazz);

      if (type == null)
      {
         throw new IllegalArgumentException("clazz = " + clazz.getName());
      }

      ObjectName objectName = ObjectNameUtils.createObjectName(OEN_DOMAIN, type, name);
      return objectName;
   }

   protected static class ObjectNameMapKey
   {
      Class<?> clazz;

      String name;

      public ObjectNameMapKey(Class<?> clazz, String name)
      {
         this.clazz = clazz;
         this.name = name;
      }

      public boolean equals(Object obj)
      {
         if (obj instanceof ObjectNameMapKey)
         {
            ObjectNameMapKey that = (ObjectNameMapKey) obj;
            return this.clazz.getName().equals(that.clazz.getName()) && this.name.equals(that.name);
         }

         return false;
      }

      public int hashCode()
      {
         return clazz.hashCode();
      }
   }
}
