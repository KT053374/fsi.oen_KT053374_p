package com.cerner.fsi.oen.common.jmx;

import java.util.List;

import javax.management.MBeanServer;
import javax.management.MBeanServerFactory;
import javax.management.MalformedObjectNameException;
import javax.management.ObjectName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MBeanServerInvoker
{
   private static final Logger log = LoggerFactory.getLogger(MBeanServerInvoker.class);

   private MBeanServer mbeanServer;

   private String agentId;

   public MBeanServerInvoker()
   {
   }

   public Object invokeMBean(String name, String type, String methodOrAttributeName, Object[] paramObjects, String[] signature)
         throws MBeanServerInvokerException
   {
      try
      {
         return getMBeanServer().invoke(constructObjectName(name, type), methodOrAttributeName, paramObjects, signature);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new MBeanServerInvokerException(e);
      }
   }

   private MBeanServer getMBeanServer()
   {
      if (mbeanServer == null)
      {
         @SuppressWarnings("unchecked")
         List<MBeanServer> mbeanServers = (List<MBeanServer>) MBeanServerFactory.findMBeanServer(agentId);

         if (agentId != null)
         {
            if (mbeanServers.size() != 1)
            {
               throw new IllegalStateException("agentId = " + agentId);
            }
         }

         mbeanServer = mbeanServers.get(0);
      }
      
      return mbeanServer;
   }

   private ObjectName constructObjectName(String name, String type) throws MalformedObjectNameException
   {
      return new ObjectName("oen:name=" + ObjectNameUtils.escapeName(name) + type != null ? ",type=" + type : "");
   }

   public String getAgentId()
   {
      return agentId;
   }

   public void setAgentId(String agentId)
   {
      this.agentId = agentId;
   }

   public static class MBeanServerInvokerException extends Exception
   {
      private static final long serialVersionUID = -7514067512486657940L;

      public MBeanServerInvokerException(Throwable cause)
      {
         super(cause);
      }
   }
}
