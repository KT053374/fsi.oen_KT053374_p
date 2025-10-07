package com.cerner.fsi.oen.plugin.connection.socket;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;

import javax.net.ssl.SSLContext;

import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.security.ssl.SslSecurityUtils;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

public abstract class BaseSocketConnectionAdapter<F, P extends BaseSocketConnectionProperties> extends BaseConnectionAdapter<P>
      implements BaseSocketConnectionAdapterDescriptor, PersistentConnectionAdapter<P>
{
   protected F socketFactory;

   public BaseSocketConnectionAdapter()
   {
   }

   public BaseSocketConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected void doActivate(BaseSocketConnectionProperties activeConnectionProperties) throws Exception
   {
      String localHostName = activeConnectionProperties.getLocalHostName();
      localHostName = activeHostName(localHostName);
      activeConnectionProperties.setLocalHostName(localHostName);

      int localPort = activeConnectionProperties.getLocalPort();
      if (localPort < 0)
      {
         localPort = 0;
      }
      activeConnectionProperties.setLocalPort(localPort);

      if (activeConnectionProperties.isSslEnabled())
      {
         if (activeConnectionProperties.isUseKeystoreAsTruststore())
         {
            activeConnectionProperties.setTruststore(activeConnectionProperties.getKeystore());
            activeConnectionProperties.setTrustPassword(activeConnectionProperties.getKeystorePassword() != null ? activeConnectionProperties.getKeystorePassword()
                  : activeConnectionProperties.getKeyPassword());
         }
      }

      socketFactory = initSocketFactory(activeConnectionProperties);
   }

   protected static String activeHostName(String hostName) throws UnknownHostException
   {
      hostName = hostName != null ? hostName.trim() : null;
      if (hostName == null || hostName.length() == 0 || hostName.equalsIgnoreCase("localhost"))
      {
         hostName = WILDCARD_ADDRESS;
      }
      return InetAddress.getByName(hostName).getCanonicalHostName();
   }

   private F initSocketFactory(BaseSocketConnectionProperties activeConnectionProperties) throws ActivateConnectionAdapterException
   {
      final F socketFactory;

      if (!activeConnectionProperties.isSslEnabled())
      {
         socketFactory = createDefaultFactory();
      }
      else
      {
         SSLContext sslContext;
         try
         {
            sslContext = SslSecurityUtils.createSslContext(this);
         }
         catch (IOException e)
         {
            throw new ActivateConnectionAdapterException(e, endpoint);
         }
         catch (Exception e)
         {
            ActivateConnectionAdapterException exception = new ActivateConnectionAdapterException(e, endpoint);
            exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
            throw exception;
         }

         socketFactory = createSecureFactory(sslContext);
      }

      return socketFactory;
   }

   protected abstract F createDefaultFactory();

   protected abstract F createSecureFactory(SSLContext sslContext);

   @Override
   protected void doInactivate() throws Exception
   {
      socketFactory = null;
   }

   @Override
   public String getLocalHostName()
   {
      return getDescriptor().getLocalHostName();
   }

   @Override
   public int getLocalPort()
   {
      return getDescriptor().getLocalPort();
   }

   @Override
   public int getReceiveBufferSize()
   {
      return getDescriptor().getReceiveBufferSize();
   }

   @Override
   public boolean isReuseAddress()
   {
      return getDescriptor().isReuseAddress();
   }

   @Override
   public int getSoTimeout()
   {
      return getDescriptor().getSoTimeout();
   }

   @Override
   public int getSendBufferSize()
   {
      return getDescriptor().getSendBufferSize();
   }

   @Override
   public int getSoLinger()
   {
      return getDescriptor().getSoLinger();
   }

   @Override
   public boolean isKeepAlive()
   {
      return getDescriptor().isKeepAlive();
   }

   @Override
   public boolean isTcpNoDelay()
   {
      return getDescriptor().isTcpNoDelay();
   }

   @Override
   public boolean isSslEnabled()
   {
      return getDescriptor().isSslEnabled();
   }

   @Override
   public String getSslProtocol()
   {
      return getDescriptor().getSslProtocol();
   }

   @Override
   public String getKeystore()
   {
      return getDescriptor().getKeystore();
   }

   @Override
   public String getKeystorePassword()
   {
      return getDescriptor().getKeystorePassword();
   }

   @Override
   public String getKeyPassword()
   {
      return getDescriptor().getKeyPassword();
   }

   @Override
   public String getTruststore()
   {
      return getDescriptor().getTruststore();
   }

   @Override
   public String getTrustPassword()
   {
      return getDescriptor().getTrustPassword();
   }

   @Override
   public boolean isLoadCaCerts()
   {
      return getDescriptor().isLoadCaCerts();
   }

   @Override
   public List<String> getIncludeCypherFilters()
   {
      return getDescriptor().getIncludeCypherFilters();
   }

   @Override
   public List<String> getExcludeCypherFilters()
   {
      return getDescriptor().getExcludeCypherFilters();
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return getDescriptor().isPersistentEnabled();
   }

   @Override
   protected BaseSocketConnectionAdapterDescriptor getDescriptor()
   {
      return (BaseSocketConnectionAdapterDescriptor) super.getDescriptor();
   }
}
