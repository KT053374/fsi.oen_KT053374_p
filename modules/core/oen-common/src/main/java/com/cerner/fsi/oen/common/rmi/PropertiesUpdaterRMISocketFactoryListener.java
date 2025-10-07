package com.cerner.fsi.oen.common.rmi;

import java.net.ServerSocket;
import java.net.URI;
import java.net.URISyntaxException;
import java.rmi.server.RMISocketFactory;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;

import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.common.net.NetUtils;

public class PropertiesUpdaterRMISocketFactoryListener extends RMISocketFactoryListener
{
   protected Properties properties;

   protected List<String> portPropNames = new LinkedList<String>();

   protected List<String> serviceUrlPropNames = new LinkedList<String>();

   protected boolean verify = true;

   @Override
   public void notifyServerSocketBindSuccess(RMISocketFactory socketFactory, int port, ServerSocket serverSocket)
   {
      Properties properties = getProperties();

      int serverSocketPort = serverSocket.getLocalPort();

      for (String portPropName : portPropNames)
      {
         setPortProp(properties, portPropName, serverSocketPort);
      }

      String serverSocketHost = serverSocket.getInetAddress().getCanonicalHostName();

      for (String serviceUrlPropName : serviceUrlPropNames)
      {
         setServiceUrlProp(properties, serviceUrlPropName, serverSocketHost, serverSocketPort);
      }
   }

   private void setPortProp(Properties systemProperties, String propName, int serverSocketPort)
   {
      String oldPortProp = (String) systemProperties.setProperty(propName, String.valueOf(serverSocketPort));

      if (verify)
      {
         if (NetUtils.isValuedPort(oldPortProp) && NumberUtils.toInt(oldPortProp) != serverSocketPort)
         {
            throw new IllegalStateException("Defined Port (" + propName + ") " + oldPortProp
                  + " not equal to dynamically determined remote port " + serverSocketPort);
         }
      }
   }

   private void setServiceUrlProp(Properties systemProperties, String propName, String serverSocketHost, int serverSocketPort)
   {
      String existingServiceUrlProp = systemProperties.getProperty(propName);
      String existingHost = "0.0.0.0";
      String existingPath = "/";

      if (!JmxUtils.isBlankServiceUrl(existingServiceUrlProp))
      {
         existingHost = JmxUtils.getServiceUrlHost(existingServiceUrlProp);

         existingPath = JmxUtils.getServiceUrlPath(existingServiceUrlProp);
         if (!StringUtils.isBlank(existingPath))
         {
            try
            {
               existingPath = new URI(existingPath.replaceFirst("/jndi/", "")).getPath();
            }
            catch (URISyntaxException e)
            {
            }
         }
      }

      String host = JmxUtils.isBlankHost(serverSocketHost) ? existingHost : serverSocketHost;
      String serviceUrl = JmxUtils.buildServiceUrl(host, serverSocketPort, existingPath);

      String oldServiceUrlProp = (String) systemProperties.setProperty(propName, serviceUrl);

      if (verify)
      {
         if (!JmxUtils.isEqualServiceUrlHosts(serviceUrl.toString(), oldServiceUrlProp))
         {
            throw new IllegalStateException(
                  "Statically defined service URL ["
                        + String.valueOf(serviceUrl)
                        + "] host does not resolve to an IP address that identifies the same host as the dynamically determined service URL ["
                        + String.valueOf(oldServiceUrlProp) + "] host.");
         }
      }
   }

   public Properties getProperties()
   {
      return properties == null ? System.getProperties() : properties;
   }

   public void setProperties(Properties properties)
   {
      this.properties = properties;
   }

   public void setPortPropNames(List<String> portPropNames)
   {
      this.portPropNames.clear();
      this.portPropNames.addAll(portPropNames);
   }

   public void setServiceUrlPropNames(List<String> serviceUrlPropNames)
   {
      this.serviceUrlPropNames.clear();
      this.serviceUrlPropNames.addAll(serviceUrlPropNames);
   }

   public void setVerify(boolean verify)
   {
      this.verify = verify;
   }
}
