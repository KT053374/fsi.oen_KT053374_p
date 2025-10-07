package com.cerner.fsi.oen.plugin.connection.socket;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.MllpProtocol;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
import org.apache.commons.io.IOUtils;

@TypeDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.serversocket.display")
@TypeDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.serversocket.description")
@ConnectionAdapterProfile(connectType = ConnectType.ACCEPTING, defaultProtocol = MllpProtocol.class, protocolTypes = { MllpProtocol.class })
public class ServerSocketConnectionAdapter extends
      BaseSocketConnectionAdapter<ServerSocketFactory, ServerSocketConnectionProperties> implements
      MultiConnectionConnectionAdapter<ServerSocketConnectionProperties>, ServerSocketConnectionAdapterDescriptor
{
   private volatile ServerSocket serverSocket;

   private volatile InetSocketAddress listenerInetSocketAddress;

   public ServerSocketConnectionAdapter()
   {
   }

   public ServerSocketConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected ServerSocketConnectionProperties initConnectionProperties()
   {
      return new ServerSocketConnectionProperties();
   }

   @Override
   protected ServerSocketConnectionURIAssembler initConnectionURIAssembler()
   {
      return new ServerSocketConnectionURIAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
   }

   @Override
   protected void doActivate(ServerSocketConnectionProperties activeConnectionProperties) throws Exception
   {
      super.doActivate((BaseSocketConnectionProperties) activeConnectionProperties);
   }

   @Override
   protected ServerSocketFactory createDefaultFactory()
   {
      return ServerSocketFactory.getDefault();
   }

   @Override
   protected ServerSocketFactory createSecureFactory(SSLContext sslContext)
   {
      return sslContext.getServerSocketFactory();
   }

   @Override
   protected ServerSocketConnection doPrepareConnection() throws Exception
   {
      if (!bindServer())
      {
         return null;
      }

      final ServerSocket serverSocket = this.serverSocket;
      if (serverSocket == null)
      {
         return null;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenSocketConnI18n.get("oen.connection.server_socket.listening", name, listenerInetSocketAddress));
      }

      Socket socket = null;
      boolean socketWasCreated = false;
      try
      {
         socket = serverSocket.accept();
         SocketUtils.setSocketOptions(socket, this);
         socketWasCreated = true;
      }
      finally
      {
         if(!socketWasCreated)
         {
            IOUtils.closeQuietly(socket);
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenSocketConnI18n.get("oen.connection.server_socket.accepted", name, socket.getLocalSocketAddress(),
               socket.getRemoteSocketAddress()));
      }

      return new ServerSocketConnection(socket, this);
   }

   private boolean bindServer() throws IOException
   {
      final ServerSocket serverSocket;

      connectionAdapterLock.lock();
      try
      {
         if (!isActive())
         {
            return false;
         }

         if (this.serverSocket != null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenSocketConnI18n.get("oen.connection.server_socket.already_bound", name, listenerInetSocketAddress));
            }

            return true;
         }

         this.serverSocket = serverSocket = socketFactory.createServerSocket();
         SocketUtils.setServerSocketOptions(serverSocket, this);
      }
      finally
      {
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
               log.debug(OenSocketConnI18n.get("oen.connection.server_socket.binding", name, localHostName, localPort));
            }

            serverSocket.bind(new InetSocketAddress(localHostName, localPort));
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenSocketConnI18n.get("oen.connection.server_socket.binding_ephemeral", name, localHostName));
            }

            serverSocket.bind(new InetSocketAddress(localHostName, 0));
         }
      }
      else if (localPort > 0)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.server_socket.binding_wildcard", name, localPort));
         }

         serverSocket.bind(new InetSocketAddress(localPort));
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.server_socket.binding_wildcard_ephemeral", name));
         }

         serverSocket.bind(null);
      }

      final InetSocketAddress listenerInetSocketAddress;

      connectionAdapterLock.lock();
      try
      {
         listenerInetSocketAddress = (InetSocketAddress) serverSocket.getLocalSocketAddress();

         if (isActive())
         {
            this.listenerInetSocketAddress = listenerInetSocketAddress;
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenSocketConnI18n.get("oen.connection.server_socket.bound", name, listenerInetSocketAddress));
      }

      return true;
   }

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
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
      ServerSocket serverSocket = this.serverSocket;
      this.serverSocket = null;
      this.listenerInetSocketAddress = null;

      super.doInactivate();

      if (serverSocket != null)
      {
         serverSocket.close();
      }
   }

   @Override
   public ServerSocketConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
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
   protected ServerSocketConnectionAdapterDescriptor getDescriptor()
   {
      return (ServerSocketConnectionAdapterDescriptor) super.getDescriptor();
   }
}
