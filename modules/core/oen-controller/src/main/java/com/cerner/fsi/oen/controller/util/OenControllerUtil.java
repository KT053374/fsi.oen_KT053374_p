/**
 * Created: Nov 19, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 19, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.util;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Set;

import javax.management.AttributeValueExp;
import javax.management.MalformedObjectNameException;
import javax.management.ObjectInstance;
import javax.management.ObjectName;
import javax.management.Query;
import javax.management.QueryExp;
import javax.management.ValueExp;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.jmx.impl.OenController;
import com.cerner.fsi.oen.model.jmx.impl.BaseOenMBeanRegistrar;


/**
 * @author [System Integration]
 *
 */
public class OenControllerUtil
{
   private static final Logger    log          = LoggerFactory.getLogger(OenControllerUtil.class);
   
   
   /**
    * Use the provided urlString and create the <code>JMXResource</code> the MBean server of <code>ComServer</code> identified by
    * comServerName.
    * 
    * @param urlString
    * @param comServerName
    * @return JMXResource that represent MBean Client Connection for ComServer comServerName.
    * @throws MalformedURLException 
    */
   public static JmxResource createJMXResource(final String urlString, final String comServerName, OenController oenController) throws MalformedURLException
   {
      JMXServiceURL jmxUrl = null;
      try
      {
         jmxUrl = new JMXServiceURL(urlString);
         
         //Make sure we were able to connect before creating JmxResource.
         JMXConnector jmxc = JMXConnectorFactory.connect(jmxUrl, null);

         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.jmxresource_created",
                  urlString, comServerName));
         }

         return new JmxResource(urlString, jmxc);
         

      }
      catch (IOException ioe)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.jmxurlconnect_fail",
                  urlString, comServerName));
         }
         
            return new JmxResource(urlString, null);
      }
   }
   
   @SuppressWarnings("unchecked")
   public static ObjectInstance createObjectInstance(Class<?> clazz, String name, JmxResource jmxResource)
   {
      ObjectName objectName;
      try
      {
         objectName = BaseOenMBeanRegistrar.createObjectName(clazz, name);
      }
      catch (MalformedObjectNameException e1)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_ObjectName",
                  name, e1.getMessage()));
         }
         return null;
      }

      Set<ObjectInstance> objectInstanceSet = null;

      try
      {
         if(jmxResource.getMbeanServer() != null)
         {
            objectInstanceSet = (Set<ObjectInstance>)jmxResource.getMbeanServer().queryMBeans(objectName, null);
         }
      }
      catch (IOException e1)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.queryMBean_fail", e1.getMessage()));
         }
      }
      
      if (objectInstanceSet == null || objectInstanceSet.size() == 0)
      {
         return null;
      }
      
      return objectInstanceSet.iterator().next();
      
   }
   
   public static MBeanConnectionResource createMBeanConnectionResource(JmxResource jmxResource, Class<?> clazz, String name)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "createMBeanConnectionResourceFromRaw(JmxResource jmxResource, String type, String objectNameString)"));
      }
      
      ObjectInstance instance = jmxResource.isOnline() ? createObjectInstance(clazz, name, jmxResource) : null;

      if (instance == null)
      {
         return new MBeanConnectionResource(jmxResource, null);
      }

      return new MBeanConnectionResource(jmxResource, instance);
   }
   
   protected static QueryExp generateJMXQuery(final String attribute, final String value)
   {
      final AttributeValueExp at1 = Query.attr(attribute.trim());
      final ValueExp v1 = Query.value(value.trim());
      return Query.eq(at1, v1);
   }
   
}
