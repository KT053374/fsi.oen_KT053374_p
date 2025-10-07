///**
// *
// */
//package com.cerner.fsi.oen.plugin.connection.webservice.client;
//
//import java.net.InetAddress;
//import java.net.UnknownHostException;
//
//import org.junit.runner.RunWith;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
///**
// * @author SS6485
// */
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = "/spring/oen-plugin-connection-webservice-tls.xml")
//public abstract class AbstractWebserverClientTLSConnection extends AbstractWebserviceClientConnection
//{
//   @Override
//   protected WebserviceClientConnectionAdapter createConnectionAdapter()
//   {
//      WebserviceClientConnectionAdapter connectionAdapter = super.createConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setEndpointAddress(
//            "https://" + getHostname() + ".northamerica.cerner.net:9443/HelloServicePort");
//      connectionAdapter.getConnectionProperties().setKeyPassword("password");
//      connectionAdapter.getConnectionProperties().setKeystore("file:./src/test/resources/keystores/clientkey.jks");
//      connectionAdapter.getConnectionProperties().setSslEnabled(true);
//      connectionAdapter.getConnectionProperties().setTruststore("file:./src/test/resources/keystores/clienttrust.jks");
//      connectionAdapter.getConnectionProperties().setTrustPassword("password");
//
//      return connectionAdapter;
//   }
//
//   public static String getHostname()
//   {
//      try
//      {
//         InetAddress addr = InetAddress.getLocalHost();
//
//         // Get IP Address
//         @SuppressWarnings("unused")
//         byte[] ipAddr = addr.getAddress();
//
//         // Get hostname
//         return addr.getHostName();
//      }
//      catch (UnknownHostException e)
//      {
//         return "localhost";
//      }
//   }
//
//}
