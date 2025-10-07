package com.cerner.fsi.oen.plugin.connection.socket;

import java.net.InetSocketAddress;
import java.net.Socket;

import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;

public class SocketConnection extends BaseSocketConnection<SocketConnectionAdapter> implements SocketConnectionDescriptor
{
   public SocketConnection(Socket socket, SocketConnectionAdapter connectionAdapter)
   {
      super(socket, connectionAdapter);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      assert !socket.isConnected();

      final String remoteHost = connectionAdapter.getRemoteHostName();
      final int remotePort = connectionAdapter.getRemotePort();

      final InetSocketAddress inetSocketAddress;

      if (remoteHost != null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.socket.connecting", name, remoteHost, remotePort));
         }

         inetSocketAddress = new InetSocketAddress(remoteHost, remotePort);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenSocketConnI18n.get("oen.connection.socket.connecting_wildcard", name, remotePort));
         }

         inetSocketAddress = new InetSocketAddress(remotePort);
      }

      final int connectTimeout = connectionAdapter.getConnectTimeout();
      if (connectTimeout > INT_VALUE_UNDEFINED)
      {
         socket.connect(inetSocketAddress, connectTimeout);
      }
      else
      {
         socket.connect(inetSocketAddress);
      }

      return super.doConnect();
   }

}
