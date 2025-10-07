package com.cerner.fsi.oen.plugin.connection.socket;

import java.net.InetSocketAddress;
import java.net.Socket;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.MllpProtocol;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
import org.apache.commons.io.IOUtils;

@TypeDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.plugin.socket.display")
@TypeDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.plugin.socket.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, defaultProtocol = MllpProtocol.class, protocolTypes = { MllpProtocol.class })
public class SocketConnectionAdapter extends BaseSocketConnectionAdapter<SocketFactory, SocketConnectionProperties> implements
      SocketConnectionAdapterDescriptor
{
   public SocketConnectionAdapter()
   {
   }

   public SocketConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected SocketConnectionProperties initConnectionProperties()
   {
      return new SocketConnectionProperties();
   }

   @Override
   protected SocketConnectionURIAssembler initConnectionURIAssembler()
   {
      return new SocketConnectionURIAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
   }

   @Override
   protected void doActivate(SocketConnectionProperties activeConnectionProperties) throws Exception
   {
      super.doActivate((BaseSocketConnectionProperties) activeConnectionProperties);

      String remoteHost = activeConnectionProperties.getRemoteHostName();
      remoteHost = activeHostName(remoteHost);
      activeConnectionProperties.setRemoteHostName(remoteHost);

      int remotePort = activeConnectionProperties.getRemotePort();
      if (remotePort <= 0)
      {
         throw new IllegalStateException(OenSocketConnI18n.get("oen.connection.socket.err.no_remote_port", name));
      }

      int connectTimeout = activeConnectionProperties.getConnectTimeout();
      if (connectTimeout <= INT_VALUE_UNDEFINED)
      {
         connectTimeout = 0;
      }
      activeConnectionProperties.setConnectTimeout(0);
   }

   @Override
   protected SocketFactory createDefaultFactory()
   {
      return SocketFactory.getDefault();
   }

   @Override
   protected SocketFactory createSecureFactory(SSLContext sslContext)
   {
      return sslContext.getSocketFactory();
   }

   @Override
   protected SocketConnection doPrepareConnection() throws Exception
   {
      Socket socket = null;

      connectionAdapterLock.lock();
      boolean socketWasCreated = false;
      try
      {
         if (!isActive())
         {
            return null;
         }

         assert socketFactory != null;

         socket = socketFactory.createSocket();
         SocketUtils.setSocketOptions(socket, this);
         socketWasCreated = true;
      }
      finally
      {
         if (!socketWasCreated)
         {
            IOUtils.closeQuietly(socket);
         }
         connectionAdapterLock.unlock();
      }

      final String localHostName = getLocalHostName();
      final int localPort = getLocalPort();

      if (localHostName != null)
      {
         if (localPort > 0)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenSocketConnI18n.get("oen.connection.socket.binding", name, localHostName, localPort));
            }

            socket.bind(new InetSocketAddress(localHostName, localPort));
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenSocketConnI18n.get("oen.connection.socket.binding_ephemeral", name, localHostName));
            }

            socket.bind(new InetSocketAddress(localHostName, 0));
         }
      }
      else if (localPort > 0)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.socket.binding_wildcard", name, localPort));
         }

         socket.bind(new InetSocketAddress(localPort));
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.socket.binding_wildcard_ephemeral", name));
         }

         socket.bind(null);
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenSocketConnI18n.get("oen.connection.socket.bound", name, socket.getLocalSocketAddress()));
      }

      return new SocketConnection(socket, this);
   }

   @Override
   protected Connection<SocketConnectionAdapter> doAcquireConnection() throws Exception
   {
      return null;
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
   }

   @Override
   protected void doInactivate() throws Exception
   {
      super.doInactivate();
   }

   @Override
   public SocketConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   public String getRemoteHostName()
   {
      return getDescriptor().getRemoteHostName();
   }

   @Override
   public int getRemotePort()
   {
      return getDescriptor().getRemotePort();
   }

   @Override
   public int getConnectTimeout()
   {
      return getDescriptor().getConnectTimeout();
   }

   @Override
   protected SocketConnectionAdapterDescriptor getDescriptor()
   {
      return (SocketConnectionAdapterDescriptor) super.getDescriptor();
   }
}
