package com.cerner.fsi.oen.plugin.connection.socket;

import java.net.Socket;

public class ServerSocketConnection extends BaseSocketConnection<ServerSocketConnectionAdapter> implements
      SocketConnectionDescriptor
{
   public ServerSocketConnection(Socket socket, ServerSocketConnectionAdapter connectionAdapter)
   {
      super(socket, connectionAdapter);
   }
}
