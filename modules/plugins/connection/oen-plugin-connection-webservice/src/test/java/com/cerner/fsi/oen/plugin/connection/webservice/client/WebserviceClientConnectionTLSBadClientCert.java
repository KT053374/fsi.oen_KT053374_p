//package com.cerner.fsi.oen.plugin.connection.webservice.client;
//
//import junit.framework.TestCase;
//
//import org.junit.Test;
//
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.conversation.WriteException;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.message.MessageContext;
//
//public class WebserviceClientConnectionTLSBadClientCert extends AbstractWebserverClientTLSConnection
//{
//   @Override
//   protected BaseEndpoint createEndpoint()
//   {
//      WebserviceClientConnectionAdapter connectionAdapter = createConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setKeystore("file:./src/test/resources/keystores/client2.jks");
//      connectionAdapter.getConnectionProperties().setTruststore("file:./src/test/resources/keystores/trustboth.jks");
//
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, createProtocol(), connectionAdapter);
//   }
//
//   @Test
//   public void testConnect() throws Exception
//   {
//      connectionAdapter.prepareConnection();
//      ConversationAdapter conv = connectionAdapter.connect();
//
//      conv.open();
//
//      MessageContext mc = createMessageContext(conv);
//
//      try
//      {
//         conv.write(mc);
//      }
//      catch (WriteException e)
//      {
//         e.printStackTrace(System.out);
//         // test was successful.
//         return;
//      }
//
//      TestCase.fail("Did not recieve the expected exception.");
//   }
//}
