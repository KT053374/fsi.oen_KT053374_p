package com.cerner.fsi.oen.plugin.connection.socket;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnection;
import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;

public abstract class BaseSocketConnection<C extends BaseSocketConnectionAdapter<?, ?>> extends BaseConnection<C> implements
      SocketConnectionDescriptor
{
   protected final Socket socket;

   protected final InetSocketAddress localInetSocketAddress;

   protected volatile InetSocketAddress remoteInetSocketAddress;

   public BaseSocketConnection(Socket socket, C connectionAdapter)
   {
      super(connectionAdapter);

      this.socket = socket;
      this.localInetSocketAddress = (InetSocketAddress) socket.getLocalSocketAddress();
   }

   @Override
   protected SocketConversation<C> initConversation(OenLock connectionLock)
   {
      return new SocketConversation<C>(socket, this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      remoteInetSocketAddress = (InetSocketAddress) socket.getRemoteSocketAddress();

      if (socket.isConnected())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.socket.connected", name, remoteInetSocketAddress));
         }

         return true;
      }
      else
      {
         return false;
      }
   }

   protected void doDisconnect() throws IOException
   {
      socket.close();

      if (log.isDebugEnabled())
      {
         log.debug(OenSocketConnI18n.get("oen.connection.socket.disconnected", name, remoteInetSocketAddress));
      }
   }

   public String getLocalInetSocketAddress()
   {
      return localInetSocketAddress.toString();
   }

   public String getRemoteInetSocketAddress()
   {
      InetSocketAddress remoteInetSocketAddress = this.remoteInetSocketAddress;
      return remoteInetSocketAddress != null ? remoteInetSocketAddress.toString() : null;
   }

}
