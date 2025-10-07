//package com.cerner.fsi.oen.plugin.connection.webservice.client;
//
//import javax.xml.bind.JAXBContext;
//import javax.xml.bind.util.JAXBSource;
//import javax.xml.transform.Source;
//
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
//import com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest;
//import com.cerner.fsi.oen.model.connection.conversation.Conversation;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.model.message.MessageExchange;
//import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
//import com.cerner.fsi.oen.plugin.connection.webservice.HelloRequest;
//import com.cerner.fsi.oen.plugin.connection.webservice.ObjectFactory;
//import com.cerner.fsi.oen.plugin.connection.webservice.SayHelloObject;
//import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
//import com.cerner.fsi.oen.xml.message.payload.SourceToStringTypeConverter;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = "/spring/oen-plugin-connection-webservice.xml")
//public class WebserviceClientConnectionAdapterTest extends BaseConnectionAdapterTest
//{
//   private static final String WEBSERVICE_NS = "http://webservice.connection.plugin.oen.fsi.cerner.com/";
//
//   @Override
//   protected void doSetUp() throws Exception
//   {
//   }
//
//   @Override
//   protected void doTearDown() throws Exception
//   {
//   }
//
//   @Override
//   protected BaseEndpoint createEndpoint()
//   {
//      SoapProtocol protocol = new SoapProtocol();
//      protocol.setSoapVersion(SoapProtocol.SOAP_VERSION_1_1);
//
//      WebserviceClientConnectionAdapter connectionAdapter = new WebserviceClientConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setEndpointAddress("http://localhost:9090/HelloServicePort");
//      connectionAdapter.getConnectionProperties().setNamespace(WEBSERVICE_NS);
//      connectionAdapter.getConnectionProperties().setServiceName(null);
//      connectionAdapter.getConnectionProperties().setPortName(null);
//
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, protocol, connectionAdapter);
//   }
//
//   @Test
//   @DirtiesContext
//   public void testConnect() throws Exception, InterruptedException
//   {
//      connectionAdapter.prepareConnection();
//      Conversation conv = connectionAdapter.connect();
//      conv.open();
//
//      JAXBContext jaxbContext = JAXBContext.newInstance("com.cerner.fsi.oen.plugin.connection.webservice");
//
//      SayHelloObject sayHello = new SayHelloObject();
//      HelloRequest request = new HelloRequest();
//      request.setName("Mr. Test");
//      sayHello.setSay(request);
//
//      MessageExchange me = new MessageExchange(conv);
//      FlowMessageContext mc = me.createFlowMessage(null, null, comChannel);
//      mc.complete(MessagePayloadBuilder.create(Source.class,
//            new JAXBSource(jaxbContext, new ObjectFactory().createSayHelloObject(sayHello)), new SourceToStringTypeConverter(
//                  "UTF-8")));
//
//      conv.write(mc);
//      conv.flush();
//
//      // Get the sent message, before and after SOAP envelope is added.
//      String preSentString = mc.getMessagePayload().getContent(String.class);
//      String sentString = mc.getSentMessagePayload().getContent(String.class);
//
//      System.out.println(preSentString);
//      System.out.println(sentString);
//
//      MessageContext ack = conv.readComplete(-1);
//
//      String responseString = ack.getMessagePayload().getContent(String.class);
//
//      System.out.println(responseString);
//
//      connectionAdapter.disconnect();
//   }
//}
