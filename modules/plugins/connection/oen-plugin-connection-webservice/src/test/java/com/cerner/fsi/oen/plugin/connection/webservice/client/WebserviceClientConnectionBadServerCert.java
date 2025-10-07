///**
// * 
// */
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
///**
// * @author SS6485
// */
//public class WebserviceClientConnectionBadServerCert extends AbstractWebserverClientTLSConnection
//{
//
//   @Override
//   protected BaseEndpoint createEndpoint()
//   {
//      WebserviceClientConnectionAdapter connectionAdapter = createConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setTruststore("file:./src/test/resources/keystores/trust2.jks");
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
//
//}
