//package com.cerner.fsi.oen.plugin.connection.http.client;
//
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
//import com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.event.OpenEngineException;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.model.message.MessageExchange;
//import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
//import com.cerner.fsi.oen.model.protocol.EofProtocol;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = "/spring/oen-plugin-connection-http.xml")
//public class HttpClientConnectionAdapterTest extends BaseConnectionAdapterTest
//{
//   private HttpClientConnectionAdapter connectionAdapter;
//
//   protected void doSetUp()
//   {
//      connectionAdapter = (HttpClientConnectionAdapter) super.connectionAdapter;
//      connectionAdapter.getConnectionProperties().setTruststore("c:/_code/test_oen/certs/oen.truststore");
//      connectionAdapter.getConnectionProperties().setKeystore("c:/_code/test_oen/certs/oen.keystore");
//      connectionAdapter.getConnectionProperties().setTrustPassword("password");
//      connectionAdapter.getConnectionProperties().setKeyPassword("password");
//      connectionAdapter.getConnectionProperties().setRequestMethod("POST");
//      connectionAdapter.getConnectionProperties().setRequestUrl("https://ipvmsysint3.northamerica.cerner.net:444");
//   }
//
//   @Test
//   public void testConnect() throws OpenEngineException
//   {
//      connectionAdapter.prepareConnection();
//      ConversationAdapter conv = connectionAdapter.connect();
//
//      conv.open();
//
//      MessageExchange me = new MessageExchange(conv);
//      MessageContext mc = me.createFlowMessage(null, null, comChannel);
//      mc.complete(MessagePayloadBuilder.createStringPayload("this is a test"));
//
//      conv.write(mc);
//      conv.flush();
//   }
//
//   protected BaseEndpoint createEndpoint()
//   {
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, new EofProtocol(), new HttpClientConnectionAdapter());
//   }
//
//   protected void doTearDown()
//   {
//   }
//}
