//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import java.net.URI;
//import java.net.URISyntaxException;
//
//import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
//
//public class AsynchronousSocketConnectionURIAssembler extends ConnectionURIAssembler<AsynchronousSocketConnectionAdapter, AsynchronousSocketConnectionProperties>
//{
//   private static final String scheme = "tcp";
//
//   public AsynchronousSocketConnectionURIAssembler(AsynchronousSocketConnectionAdapter connectionAdapter)
//   {
//      super(connectionAdapter);
//   }
//
//   protected Class<AsynchronousSocketConnectionProperties> getConnectionPropertiesClass()
//   {
//      return AsynchronousSocketConnectionProperties.class;
//   }
//
//   protected URI assembleActiveConnectionURI(AsynchronousSocketConnectionAdapter connectionAdapter) throws URISyntaxException
//   {
//      return new URI(scheme, null, connectionAdapter.getRemoteHostName(), connectionAdapter.getRemotePort(), null, null, null);
//   }
//
//   protected URI assembleInactiveConnectionURI(AsynchronousSocketConnectionProperties connectionProperties) throws URISyntaxException
//   {
//      return new URI(scheme, null, connectionProperties.getRemoteHostName(), connectionProperties.getRemotePort(), null, null, null);
//   }
//}
