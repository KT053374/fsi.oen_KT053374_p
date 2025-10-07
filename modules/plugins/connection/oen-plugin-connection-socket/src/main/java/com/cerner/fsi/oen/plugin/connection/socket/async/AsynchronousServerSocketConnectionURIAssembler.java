//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import java.net.URI;
//import java.net.URISyntaxException;
//
//import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
//
//public class AsynchronousServerSocketConnectionURIAssembler extends
//      ConnectionURIAssembler<AsynchronousServerSocketConnectionAdapter, AsynchronousServerSocketConnectionProperties>
//{
//   private static final String scheme = "tcp";
//
//   public AsynchronousServerSocketConnectionURIAssembler(AsynchronousServerSocketConnectionAdapter connectionAdapter)
//   {
//      super(connectionAdapter);
//   }
//
//   protected Class<AsynchronousServerSocketConnectionProperties> getConnectionPropertiesClass()
//   {
//      return AsynchronousServerSocketConnectionProperties.class;
//   }
//
//   protected URI assembleActiveConnectionURI(AsynchronousServerSocketConnectionAdapter connectionAdapter) throws URISyntaxException
//   {
//      return new URI(scheme, null, connectionAdapter.getLocalHostName(), connectionAdapter.getLocalPort(), null, null, null);
//   }
//
//   protected URI assembleInactiveConnectionURI(AsynchronousServerSocketConnectionProperties connectionProperties) throws URISyntaxException
//   {
//      return new URI(scheme, null, connectionProperties.getLocalHostName(), connectionProperties.getLocalPort(), null, null, null);
//   }
//}
