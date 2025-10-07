///**
// * 
// */
//package com.cerner.fsi.oen.plugin.connection.webservice.client;
//
//import org.junit.Test;
//
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageContext;
//
///**
// * @author SS6485
// */
//public class WebserviceClientTLSConnectionAdapterTest extends AbstractWebserverClientTLSConnection
//{
//   @Override
//   protected BaseEndpoint createEndpoint()
//   {
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, createProtocol(), createConnectionAdapter());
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
//      FlowMessageContext mc = createMessageContext(conv);
//
//      conv.write(mc);
//      conv.flush();
//
//      // Get the sent message, before and after SOAP envelope is added.
//      logRequest(mc);
//
//      MessageContext ack = conv.readComplete(-1);
//
//      logResponse(ack);
//   }
//}
