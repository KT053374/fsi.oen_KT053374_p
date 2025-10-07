package com.cerner.fsi.oen.plugin.connection.socket;

import java.util.List;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.PersistentConnectionProperties;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
import com.cerner.fsi.oen.security.i18n.OenSecurityI18n;

public abstract class BaseSocketConnectionProperties extends BaseConnectionProperties implements
      BaseSocketConnectionAdapterDescriptor, PersistentConnectionProperties
{
   private static final long serialVersionUID = -4714126219152020302L;

   public static final String DEFAULT_LOCAL_HOST_NAME = WILDCARD_ADDRESS;

   public static final int DEFAULT_LOCAL_PORT = EPHEMERAL_PORT;

   public static final int DEFAULT_CONNECTION_TIMEOUT = 10000;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.receive_buffer_size.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.receive_buffer_size.description")
   @PropertyRequired(false)
   protected int receiveBufferSize;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.reuse_address.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.reuse_address.description")
   @PropertyRequired(false)
   protected boolean reuseAddress;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.so_timeout.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.so_timeout.description")
   @PropertyRequired(false)
   protected int soTimeout;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.send_buffer_size.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.send_buffer_size.description")
   @PropertyRequired(false)
   protected int sendBufferSize;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.so_linger.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.so_linger.description")
   @PropertyRequired(false)
   protected int soLinger;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.keep_alive.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.keep_alive.description")
   @PropertyRequired(false)
   protected boolean keepAlive;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.tcpNoDelay.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.tcpNoDelay.description")
   @PropertyRequired(false)
   protected boolean tcpNoDelay;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_enabled.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_enabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean sslEnabled;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_protocol.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.ssl_protocol.description")
   @PropertyRequired(false)
   protected String sslProtocol = DEFAULT_SSL_PROTOCOL;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String keystore;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.keystore_password.description")
   @PropertyRequired(false)
   protected String keystorePassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.key_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.key_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String keyPassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.use_keystore_as_truststore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.use_keystore_as_truststore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean useKeystoreAsTruststore = DEFAULT_USE_KEYSTORE_AS_TRUSTSTORE;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.truststore.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.truststore.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String truststore;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.trust_password.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.trust_password.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String trustPassword;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.load_ca_certs.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.load_ca_certs.description")
   @PropertyRequired(false)
   protected boolean loadCaCerts;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.include_cypher_filters.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.include_cypher_filters.description")
   @PropertyRequired(false)
   protected List<String> includeCypherFilters;

   @PropertyDisplay(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.exclude_cypher_filters.display")
   @PropertyDescription(i18nClass = OenSecurityI18n.class, i18nKey = "oen.connection.properties.security.exclude_cypher_filters.description")
   @PropertyRequired(false)
   protected List<String> excludeCypherFilters;

   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.persistent_enabled.display")
   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.base_socket.persistent_enabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean persistentEnabled = DEFAULT_PERSISTENT_ENABLED;

   public BaseSocketConnectionProperties()
   {
   }

   public BaseSocketConnectionProperties(int receiveBufferSize, boolean reuseAddress, int soTimeout, int sendBufferSize,
         int soLinger, boolean keepAlive, boolean tcpNoDelay, boolean sslEnabled, String sslProtocol, String keystore,
         String keystorePassword, String keyPassword, boolean useKeystoreAsTruststore, String truststore, String trustPassword,
         boolean loadCaCerts, List<String> includeCypherFilters, List<String> excludeCypherFilters, boolean persistentEnabled,
         long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);

      this.receiveBufferSize = receiveBufferSize;
      this.reuseAddress = reuseAddress;
      this.soTimeout = soTimeout;
      this.sendBufferSize = sendBufferSize;
      this.soLinger = soLinger;
      this.keepAlive = keepAlive;
      this.tcpNoDelay = tcpNoDelay;
      this.sslEnabled = sslEnabled;
      this.sslProtocol = sslProtocol;
      this.keystore = keystore;
      this.keystorePassword = keystorePassword;
      this.keyPassword = keyPassword;
      this.useKeystoreAsTruststore = useKeystoreAsTruststore;
      this.truststore = truststore;
      this.trustPassword = trustPassword;
      this.loadCaCerts = loadCaCerts;
      this.includeCypherFilters = includeCypherFilters;
      this.excludeCypherFilters = excludeCypherFilters;
      this.persistentEnabled = persistentEnabled;
   }

   public abstract String getLocalHostName();

   public abstract void setLocalHostName(String localHostName);

   public abstract int getLocalPort();

   public abstract void setLocalPort(int localPort);

   @Override
   public int getReceiveBufferSize()
   {
      return receiveBufferSize;
   }

   public void setReceiveBufferSize(int receiveBufferSize)
   {
      this.receiveBufferSize = receiveBufferSize;
   }

   @Override
   public boolean isReuseAddress()
   {
      return reuseAddress;
   }

   public void setReuseAddress(boolean reuseAddress)
   {
      this.reuseAddress = reuseAddress;
   }

   @Override
   public int getSoTimeout()
   {
      return soTimeout;
   }

   public void setSoTimeout(int soTimeout)
   {
      this.soTimeout = soTimeout;
   }

   @Override
   public int getSendBufferSize()
   {
      return sendBufferSize;
   }

   public void setSendBufferSize(int sendBufferSize)
   {
      this.sendBufferSize = sendBufferSize;
   }

   @Override
   public int getSoLinger()
   {
      return soLinger;
   }

   public void setSoLinger(int soLinger)
   {
      this.soLinger = soLinger;
   }

   @Override
   public boolean isKeepAlive()
   {
      return keepAlive;
   }

   public void setKeepAlive(boolean keepAlive)
   {
      this.keepAlive = keepAlive;
   }

   @Override
   public boolean isTcpNoDelay()
   {
      return tcpNoDelay;
   }

   public void setTcpNoDelay(boolean tcpNoDelay)
   {
      this.tcpNoDelay = tcpNoDelay;
   }

   @Override
   public boolean isSslEnabled()
   {
      return sslEnabled;
   }

   public void setSslEnabled(boolean sslEnabled)
   {
      this.sslEnabled = sslEnabled;
   }

   @Override
   public String getSslProtocol()
   {
      return sslProtocol;
   }

   public void setSslProtocol(String sslProtocol)
   {
      this.sslProtocol = sslProtocol;
   }

   @Override
   public String getKeystore()
   {
      return keystore;
   }

   public void setKeystore(String keystore)
   {
      this.keystore = keystore;
   }

   @Override
   public String getKeystorePassword()
   {
      return keystorePassword;
   }

   public void setKeystorePassword(String keystorePassword)
   {
      this.keystorePassword = keystorePassword;
   }

   @Override
   public String getKeyPassword()
   {
      return keyPassword;
   }

   public void setKeyPassword(String keyPassword)
   {
      this.keyPassword = keyPassword;
   }

   public boolean isUseKeystoreAsTruststore()
   {
      return useKeystoreAsTruststore;
   }

   public void setUseKeystoreAsTruststore(boolean useKeystoreAsTruststore)
   {
      this.useKeystoreAsTruststore = useKeystoreAsTruststore;
   }

   @Override
   public String getTruststore()
   {
      return truststore;
   }

   public void setTruststore(String truststore)
   {
      this.truststore = truststore;
   }

   @Override
   public String getTrustPassword()
   {
      return trustPassword;
   }

   public void setTrustPassword(String trustPassword)
   {
      this.trustPassword = trustPassword;
   }

   @Override
   public boolean isLoadCaCerts()
   {
      return loadCaCerts;
   }

   public void setLoadCaCerts(boolean loadCaCerts)
   {
      this.loadCaCerts = loadCaCerts;
   }

   @Override
   public List<String> getIncludeCypherFilters()
   {
      return includeCypherFilters;
   }

   public void setIncludeCypherFilters(List<String> includeCypherFilters)
   {
      this.includeCypherFilters = includeCypherFilters;
   }

   @Override
   public List<String> getExcludeCypherFilters()
   {
      return excludeCypherFilters;
   }

   public void setExcludeCypherFilters(List<String> excludeCypherFilters)
   {
      this.excludeCypherFilters = excludeCypherFilters;
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return persistentEnabled;
   }

   @Override
   public void setPersistentEnabled(boolean persistentEnabled)
   {
      this.persistentEnabled = persistentEnabled;
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + ((excludeCypherFilters == null) ? 0 : excludeCypherFilters.hashCode());
      result = prime * result + ((includeCypherFilters == null) ? 0 : includeCypherFilters.hashCode());
      result = prime * result + (keepAlive ? 1231 : 1237);
      result = prime * result + ((keyPassword == null) ? 0 : keyPassword.hashCode());
      result = prime * result + ((keystore == null) ? 0 : keystore.hashCode());
      result = prime * result + ((keystorePassword == null) ? 0 : keystorePassword.hashCode());
      result = prime * result + (loadCaCerts ? 1231 : 1237);
      result = prime * result + (persistentEnabled ? 1231 : 1237);
      result = prime * result + receiveBufferSize;
      result = prime * result + (reuseAddress ? 1231 : 1237);
      result = prime * result + sendBufferSize;
      result = prime * result + soLinger;
      result = prime * result + soTimeout;
      result = prime * result + (sslEnabled ? 1231 : 1237);
      result = prime * result + ((sslProtocol == null) ? 0 : sslProtocol.hashCode());
      result = prime * result + (tcpNoDelay ? 1231 : 1237);
      result = prime * result + ((trustPassword == null) ? 0 : trustPassword.hashCode());
      result = prime * result + ((truststore == null) ? 0 : truststore.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (!super.equals(obj))
      {
         return false;
      }
      if (!(obj instanceof BaseSocketConnectionProperties))
      {
         return false;
      }
      BaseSocketConnectionProperties other = (BaseSocketConnectionProperties) obj;
      if (excludeCypherFilters == null)
      {
         if (other.excludeCypherFilters != null)
         {
            return false;
         }
      }
      else if (!excludeCypherFilters.equals(other.excludeCypherFilters))
      {
         return false;
      }
      if (includeCypherFilters == null)
      {
         if (other.includeCypherFilters != null)
         {
            return false;
         }
      }
      else if (!includeCypherFilters.equals(other.includeCypherFilters))
      {
         return false;
      }
      if (keepAlive != other.keepAlive)
      {
         return false;
      }
      if (keyPassword == null)
      {
         if (other.keyPassword != null)
         {
            return false;
         }
      }
      else if (!keyPassword.equals(other.keyPassword))
      {
         return false;
      }
      if (keystore == null)
      {
         if (other.keystore != null)
         {
            return false;
         }
      }
      else if (!keystore.equals(other.keystore))
      {
         return false;
      }
      if (keystorePassword == null)
      {
         if (other.keystorePassword != null)
         {
            return false;
         }
      }
      else if (!keystorePassword.equals(other.keystorePassword))
      {
         return false;
      }
      if (loadCaCerts != other.loadCaCerts)
      {
         return false;
      }
      if (persistentEnabled != other.persistentEnabled)
      {
         return false;
      }
      if (receiveBufferSize != other.receiveBufferSize)
      {
         return false;
      }
      if (reuseAddress != other.reuseAddress)
      {
         return false;
      }
      if (sendBufferSize != other.sendBufferSize)
      {
         return false;
      }
      if (soLinger != other.soLinger)
      {
         return false;
      }
      if (soTimeout != other.soTimeout)
      {
         return false;
      }
      if (sslEnabled != other.sslEnabled)
      {
         return false;
      }
      if (sslProtocol == null)
      {
         if (other.sslProtocol != null)
         {
            return false;
         }
      }
      else if (!sslProtocol.equals(other.sslProtocol))
      {
         return false;
      }
      if (tcpNoDelay != other.tcpNoDelay)
      {
         return false;
      }
      if (trustPassword == null)
      {
         if (other.trustPassword != null)
         {
            return false;
         }
      }
      else if (!trustPassword.equals(other.trustPassword))
      {
         return false;
      }
      if (truststore == null)
      {
         if (other.truststore != null)
         {
            return false;
         }
      }
      else if (!truststore.equals(other.truststore))
      {
         return false;
      }
      return true;
   }

}
