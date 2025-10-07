package com.cerner.fsi.oen.plugin.connection.socket;

import java.util.List;

import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;

public class SocketConnectionProperties extends BaseSocketConnectionProperties implements SocketConnectionAdapterDescriptor
{
   private static final long serialVersionUID = 3452478187638692746L;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_host_name.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_host_name.description")
   @PropertyRequired(false)
   protected String localHostName = DEFAULT_LOCAL_HOST_NAME;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_port.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.local_port.description")
   @PropertyRequired(false)
   protected int localPort = DEFAULT_LOCAL_PORT;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.socket.remote_host_.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.socket.remote_host.description")
   @PropertyRequired(true)
   protected String remoteHostName;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.socket.remote_port.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.socket.remote_port.description")
   @PropertyRequired(true)
   protected int remotePort;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.socket.connect_timeout.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.socket.connect_timeout.description")
   @PropertyRecommended(true)
   protected int connectTimeout = DEFAULT_CONNECTION_TIMEOUT;

   public SocketConnectionProperties()
   {
   }

   public SocketConnectionProperties(String localHost, int localPort, String remoteHostName, int remotePort, int connectTimeout,
         int receiveBufferSize, boolean reuseAddress, int soTimeout, int sendBufferSize, int soLinger, boolean keepAlive,
         boolean tcpNoDelay, boolean sslEnabled, String sslProtocol, String keystore, String keystorePassword, String keyPassword,
         boolean useKeystoreAsTruststore, String truststore, String trustPassword, boolean loadCaCerts,
         List<String> includeCypherFilters, List<String> excludeCypherFilters, boolean persistentEnabled,
         long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(receiveBufferSize, reuseAddress, soTimeout, sendBufferSize, soLinger, keepAlive, tcpNoDelay, sslEnabled, sslProtocol,
            keystore, keystorePassword, keyPassword, useKeystoreAsTruststore, truststore, trustPassword, loadCaCerts,
            includeCypherFilters, excludeCypherFilters, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);

      this.localHostName = localHost;
      this.localPort = localPort;
      this.remoteHostName = remoteHostName;
      this.remotePort = remotePort;
      this.connectTimeout = connectTimeout;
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
   public String getRemoteHostName()
   {
      return remoteHostName;
   }

   public void setRemoteHostName(String remoteHostName)
   {
      this.remoteHostName = remoteHostName;
   }

   @Override
   public int getRemotePort()
   {
      return remotePort;
   }

   public void setRemotePort(int remotePort)
   {
      this.remotePort = remotePort;
   }

   @Override
   public int getConnectTimeout()
   {
      return connectTimeout;
   }

   public void setConnectTimeout(int connectTimeout)
   {
      this.connectTimeout = connectTimeout;
   }

   @Override
   public int getSendBufferSize()
   {
      return sendBufferSize;
   }

   @Override
   public void setSendBufferSize(int sendBufferSize)
   {
      this.sendBufferSize = sendBufferSize;
   }

   @Override
   public int getSoLinger()
   {
      return soLinger;
   }

   @Override
   public void setSoLinger(int soLinger)
   {
      this.soLinger = soLinger;
   }

   @Override
   public boolean isKeepAlive()
   {
      return keepAlive;
   }

   @Override
   public void setKeepAlive(boolean keepAlive)
   {
      this.keepAlive = keepAlive;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new SocketConnectionProperties(localHostName, localPort, remoteHostName, remotePort, connectTimeout,
            receiveBufferSize, reuseAddress, soTimeout, sendBufferSize, soLinger, keepAlive, tcpNoDelay, sslEnabled, sslProtocol,
            keystore, keystorePassword, keyPassword, useKeystoreAsTruststore, truststore, trustPassword, loadCaCerts,
            includeCypherFilters, excludeCypherFilters, persistentEnabled, prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + connectTimeout;
      result = prime * result + ((localHostName == null) ? 0 : localHostName.hashCode());
      result = prime * result + localPort;
      result = prime * result + ((remoteHostName == null) ? 0 : remoteHostName.hashCode());
      result = prime * result + remotePort;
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
      SocketConnectionProperties other = (SocketConnectionProperties) obj;
      if (connectTimeout != other.connectTimeout)
         return false;
      if (localHostName == null)
      {
         if (other.localHostName != null)
            return false;
      }
      else if (!localHostName.equals(other.localHostName))
         return false;
      if (localPort != other.localPort)
         return false;
      if (remoteHostName == null)
      {
         if (other.remoteHostName != null)
            return false;
      }
      else if (!remoteHostName.equals(other.remoteHostName))
         return false;
      if (remotePort != other.remotePort)
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "SocketConnectionProperties [localHostName=" + localHostName + ", localPort=" + localPort + ", remoteHostName="
            + remoteHostName + ", remotePort=" + remotePort + ", connectTimeout=" + connectTimeout + ", receiveBufferSize="
            + receiveBufferSize + ", reuseAddress=" + reuseAddress + ", soTimeout=" + soTimeout + ", sendBufferSize="
            + sendBufferSize + ", soLinger=" + soLinger + ", keepAlive=" + keepAlive + ", tcpNoDelay=" + tcpNoDelay
            + ", sslEnabled=" + sslEnabled + ", sslProtocol=" + sslProtocol + ", keystore=" + keystore + ", keystorePassword="
            + keystorePassword + ", keyPassword=" + keyPassword + ", useKeystoreAsTruststore=" + useKeystoreAsTruststore
            + ", truststore=" + truststore + ", trustPassword=" + trustPassword + ", loadCaCerts=" + loadCaCerts
            + ", includeCypherFilters=" + includeCypherFilters + ", excludeCypherFilters=" + excludeCypherFilters
            + ", persistentEnabled=" + persistentEnabled + ", prepareConnectionTimeout=" + prepareConnectionTimeout
            + ", closeConversationTimeout=" + closeConversationTimeout + "]";
   }

}