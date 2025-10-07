/**
 * Created: Oct 22, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Oct 22, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.util;

import java.io.IOException;

import javax.management.MBeanServerConnection;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;

/**
 * JmxResource class that maintains the JMX connection to MBean Server for given JMX connection String.
 * This class try to re-establish a broken connection if necessary and sets the flag to register for notification
 * at the JMX server running at the JMX service URL.
 * @author [System Integration]
 *
 */
public class JmxResource
{
   private static final Logger log = LoggerFactory.getLogger(JmxResource.class);

   private final String jmxUrl;

   private volatile MBeanServerConnection mbeanServerConnection;

   private volatile JMXConnector jmxc;

   private volatile boolean isOnline;

   private volatile boolean doNeedToRegisterForNotification = false;

   /**
    * JmxResource should only be created using following {@code JMXConnector jmxc = JMXConnectorFactory.connect(jmxUrl, null);} This will
    * guarantee that connection was established using the {@link JMXConnectorFactory} and that getting {@link MBeanServerConnection} from the
    * JMXConnector will not fail during constructor. If JMXConnector cannot be created, at time of construction of this object, a null can be passed.
    * JmxResource will attempt to create JMXConnector base
    * @param jmxUrl Service URL for JMX server connection
    * @param jmxc already established JMXConnector or null if connection failed.
    */
   public JmxResource(String jmxUrl, JMXConnector jmxc)
   {
      this.jmxUrl = jmxUrl;
      if (jmxc != null)
      {
         try
         {
            this.mbeanServerConnection = jmxc.getMBeanServerConnection();
            isOnline = true;
         }
         catch (IOException e)
         {
            if (log.isDebugEnabled())
            {
               log.debug("", e);
            }
            
            //Failed to get the mbeanServerConnection from JMXConnector, hence resource is off line.
            setOnlineFalse();
         }
         this.jmxc = jmxc;
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace("[jmxUrl == null]");
         }
         
         //JMX connector is null so the resource is off line.
         setOnlineFalse();
      }
   }

   public String getJmxUrl()
   {
      return jmxUrl;
   }

   public void setMBeanServerConnection(MBeanServerConnection mbeanServerConnection)
   {
      this.mbeanServerConnection = mbeanServerConnection;
   }

   /**
    * Get {@link MBeanServerConnection} for {@link JMXConnector} that was passed during the constructor of the object. If connection was broken
    * during the life of the object this method will try to reconnect before returning and set the doNeedToRegisterForNotification flag.
    * However if the reconnection fails it return a null MBeanServeConnection and user of this method should guard against {@link NullPointerException}.
    * User of this method can also check if MBeanServerConnection returned by this method is good by checking {@code isOnline}.
    * 
    * @return MBeanServerConnection
    */
   public synchronized MBeanServerConnection getMbeanServer()
   {
      //If jmxc is null to begin with try to create one using the service URL
      if (jmxc == null)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[jmxUrl = " + jmxUrl + "]");
         }
         
         try
         {
            jmxc = JMXConnectorFactory.connect(new JMXServiceURL(jmxUrl));
            mbeanServerConnection = jmxc.getMBeanServerConnection();
            isOnline = true;
            //We just established the connection so let the user know that they might need to register for
            //Notification if they want to.
            doNeedToRegisterForNotification = true;
            return mbeanServerConnection;
         }
         catch (IOException ioe)
         {
            if (log.isDebugEnabled())
            {
               log.debug("", ioe.getMessage());
            }
            
            setOnlineFalse();
            return null;
         }
      }

      try
      {
         //Check if existing connection is good.
         jmxc.getConnectionId();
         isOnline = true;
      }
      catch (IOException e)
      {
         // getConnectionId will throw IOException if connection is broken or not established, hence try to make
         // connection again before returning mbeanServerConnection.

         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.util.JmxResource.re-establishing_connection", jmxUrl));
         }
         try
         {
            jmxc = JMXConnectorFactory.connect(new JMXServiceURL(jmxUrl));
            mbeanServerConnection = jmxc.getMBeanServerConnection();
            doNeedToRegisterForNotification = true;
            isOnline = true;
         }
         catch (IOException e1)
         {
            // Failed to connect, return broken connection. Proxy will switch to off line when communication will
            // fail.
            if (log.isWarnEnabled())
            {
               log.warn(OenControllerI18n.get("com.cerner.fsi.oen.controller.util.JmxResource.re-establishing_connection_failed", jmxUrl));
            }
            
            setOnlineFalse();
            
            return null;
         }
      }
      return mbeanServerConnection;
   }
   
   /**
    * Public method to indicate if JmxResource is online and can make JMX calls or not. If connection is
    * broken or cannot be reestablished this method will return null. Should be called after calling {@code getMbeanServer()}
    * @return true if resource can make JMX calls else returns false.
    */
   public boolean isOnline()
   {
      return isOnline;
   }

   public synchronized void setOnlineFalse()
   {
      if (log.isDebugEnabled())
      {
         if (log.isDebugEnabled())
         {
            log.debug("[jmxUrl = " + jmxUrl + "], [isOnline = false]");
         }
      }
      isOnline = false;
   }

   public boolean doNeedToRegisterForJMXNotification()
   {
      return doNeedToRegisterForNotification;
   }

   /**
    * Call this method to clear the flag that identifies if registration to JMX notification should be done or not. 
    * This method should be called after the registration is completed.
    */
   public synchronized void reSetDoNeedToRegisterForJMXNotification()
   {
      doNeedToRegisterForNotification = false;
   }

}
