/**
 * 
 */
package com.cerner.fsi.oen.plugin.connection.socket;

import java.util.List;

import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;

public class ServerSocketConnectionProperties extends BaseSocketConnectionProperties implements
      MultiConnectionConnectionProperties, ServerSocketConnectionAdapterDescriptor
{
   private static final long serialVersionUID = -3208920899185217274L;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_host_name.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_host_name.description")
   @PropertyRequired(false)
   protected String localHostName = DEFAULT_LOCAL_HOST_NAME;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_port.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_port.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected int localPort = DEFAULT_LOCAL_PORT;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.server_socket.max_connections.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.server_socket.max_connections.description")
   @PropertyRequired(false)
   protected int maxConnections = DEFAULT_MAX_CONNECTIONS;

   public ServerSocketConnectionProperties()
   {
   }

   public ServerSocketConnectionProperties(String localHostName, int localPort, int receiveBufferSize, boolean reuseAddress,
         int soTimeout, int sendBufferSize, int soLinger, boolean keepAlive, boolean tcpNoDelay, boolean sslEnabled,
         String sslProtocol, String keystore, String keystorePassword, String keyPassword, boolean useKeystoreAsTruststore,
         String truststore, String trustPassword, boolean loadCaCerts, List<String> includeCypherFilters,
         List<String> excludeCypherFilters, boolean persistentEnabled, long prepareConnectionTimeout,
         long closeConversationTimeout, int maxConnections)
   {
      super(receiveBufferSize, reuseAddress, soTimeout, sendBufferSize, soLinger, keepAlive, tcpNoDelay, sslEnabled, sslProtocol,
            keystore, keystorePassword, keyPassword, useKeystoreAsTruststore, truststore, trustPassword, loadCaCerts,
            includeCypherFilters, excludeCypherFilters, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);

      this.localHostName = localHostName;
      this.localPort = localPort;
      this.maxConnections = maxConnections;
   }

   public String getLocalHostName()
   {
      return localHostName;
   }

   public void setLocalHostName(String localHostName)
   {
      this.localHostName = localHostName;
   }

   public int getLocalPort()
   {
      return localPort;
   }

   public void setLocalPort(int localPort)
   {
      this.localPort = localPort;
   }

   @Override
   public int getMaxConnections()
   {
      return maxConnections;
   }

   @Override
   public void setMaxConnections(int maxConnections)
   {
      this.maxConnections = maxConnections;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new ServerSocketConnectionProperties(localHostName, localPort, receiveBufferSize, reuseAddress, soTimeout,
            sendBufferSize, soLinger, keepAlive, tcpNoDelay, sslEnabled, sslProtocol, keystore, keystorePassword, keyPassword,
            useKeystoreAsTruststore, truststore, trustPassword, loadCaCerts, includeCypherFilters, excludeCypherFilters,
            persistentEnabled, prepareConnectionTimeout, closeConversationTimeout, maxConnections);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((localHostName == null) ? 0 : localHostName.hashCode());
      result = prime * result + localPort;
      result = prime * result + maxConnections;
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
      ServerSocketConnectionProperties other = (ServerSocketConnectionProperties) obj;
      if (localHostName == null)
      {
         if (other.localHostName != null)
            return false;
      }
      else if (!localHostName.equals(other.localHostName))
         return false;
      if (localPort != other.localPort)
         return false;
      if (maxConnections != other.maxConnections)
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "ServerSocketConnectionProperties [localHostName=" + localHostName + ", localPort=" + localPort + ", maxConnections="
            + maxConnections + ", receiveBufferSize=" + receiveBufferSize + ", reuseAddress=" + reuseAddress + ", soTimeout="
            + soTimeout + ", sendBufferSize=" + sendBufferSize + ", soLinger=" + soLinger + ", keepAlive=" + keepAlive
            + ", tcpNoDelay=" + tcpNoDelay + ", sslEnabled=" + sslEnabled + ", sslProtocol=" + sslProtocol + ", keystore="
            + keystore + ", keystorePassword=" + "*****" + ", keyPassword=" + "*****" + ", useKeystoreAsTruststore="
            + useKeystoreAsTruststore + ", truststore=" + truststore + ", trustPassword=" + "*****" + ", loadCaCerts="
            + loadCaCerts + ", includeCypherFilters=" + includeCypherFilters + ", excludeCypherFilters=" + excludeCypherFilters
            + ", persistentEnabled=" + persistentEnabled + ", prepareConnectionTimeout=" + prepareConnectionTimeout
            + ", closeConversationTimeout=" + closeConversationTimeout + "]";
   }

}