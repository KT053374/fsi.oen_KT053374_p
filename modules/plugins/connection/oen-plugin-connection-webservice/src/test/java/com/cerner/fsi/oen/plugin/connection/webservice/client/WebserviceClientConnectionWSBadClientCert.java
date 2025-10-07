//package com.cerner.fsi.oen.plugin.connection.webservice.client;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import junit.framework.TestCase;
//
//import org.apache.ws.security.handler.WSHandlerConstants;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.conversation.ReadException;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = "/spring/oen-plugin-connection-webservice-ws.xml")
//public class WebserviceClientConnectionWSBadClientCert extends AbstractWebserviceClientConnection
//{
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest#createEndpoint()
//    */
//   @Override
//   protected BaseEndpoint createEndpoint()
//   {
//      SoapProtocol protocol = createProtocol();
//      List<String> list = new ArrayList<String>();
//      list.add(WSHandlerConstants.SIGNATURE);
//      protocol.setInboundWsSecurityActions(list);
//      protocol.setOutboundWsSecurityActions(list);
//      protocol.setSignKeyAlias("mykey");
//      protocol.setSignKeyPassword("password");
//      protocol.setSignKeyStoreLocation("./src/test/resources/keystores/client2.jks");
//      protocol.setSignKeyStorePassword("password");
//      protocol.setSignTrustLocation("./src/test/resources/keystores/clienttrust.jks");
//      protocol.setSignTrustPassword("password");
//      protocol.setWsSecurityEnabled(true);
//      protocol.setLoadDefaultTrust(Boolean.FALSE);
//      protocol.setUseSingleCertificate(Boolean.TRUE);
//      protocol.setSignKeyIdentifier("DirectReference");
//
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, protocol, createConnectionAdapter());
//   }
//
//   @Test
//   @DirtiesContext
//   public void testSignature() throws Exception
//   {
//      connectionAdapter.prepareConnection();
//      ConversationAdapter conv = connectionAdapter.connect();
//
//      conv.open();
//
//      FlowMessageContext mc = createMessageContext(conv);
//
//      conv.write(mc);
//      conv.flush();
//
//      // Get the sent message, before and after SOAP envelope is added.
//      logRequest(mc);
//
//      MessageContext ack;
//      try
//      {
//         ack = conv.readComplete(-1);
//      }
//      catch (ReadException e)
//      {
//         e.printStackTrace(System.out);
//         return;
//      }
//
//      logResponse(ack);
//
//      TestCase.fail("Did not get expected exception.");
//   }
//
//}
