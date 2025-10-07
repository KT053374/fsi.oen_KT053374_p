package com.cerner.fsi.oen.plugin.connection.socket;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public class SocketUtils
{
   public static void setSocketOptions(Socket socket, SocketOptions options) throws SocketException
   {
      if (options.getReceiveBufferSize() > 0)
      {
         socket.setReceiveBufferSize(options.getReceiveBufferSize());
      }

      socket.setReuseAddress(options.isReuseAddress());

      if (options.getSoTimeout() > -1)
      {
         socket.setSoTimeout(options.getSoTimeout());
      }

      if (options.getSendBufferSize() > 0)
      {
         socket.setSendBufferSize(options.getSendBufferSize());
      }

      if (options.getSoLinger() > -1)
      {
         socket.setSoLinger(true, options.getSoLinger());
      }
      else
      {
         socket.setSoLinger(false, -1);
      }

      socket.setKeepAlive(options.isKeepAlive());

      socket.setTcpNoDelay(options.isTcpNoDelay());
   }

   public static void setServerSocketOptions(ServerSocket serverSocket, ServerSocketOptions options) throws SocketException
   {
      if (options.getReceiveBufferSize() > 0)
      {
         serverSocket.setReceiveBufferSize(options.getReceiveBufferSize());
      }

      serverSocket.setReuseAddress(options.isReuseAddress());

      if (options.getSoTimeout() > -1)
      {
         serverSocket.setSoTimeout(options.getSoTimeout());
      }
   }
}
