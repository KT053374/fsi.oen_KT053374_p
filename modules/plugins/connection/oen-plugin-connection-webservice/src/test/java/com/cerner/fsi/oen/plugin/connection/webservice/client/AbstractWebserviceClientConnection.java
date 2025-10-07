///**
// *
// */
//package com.cerner.fsi.oen.plugin.connection.webservice.client;
//
//import javax.xml.bind.JAXBContext;
//import javax.xml.bind.JAXBException;
//import javax.xml.bind.util.JAXBSource;
//import javax.xml.transform.Source;
//
//import com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest;
//import com.cerner.fsi.oen.model.connection.conversation.Conversation;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.model.message.MessageExchange;
//import com.cerner.fsi.oen.model.message.WritableMessageContext;
//import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
//import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
//import com.cerner.fsi.oen.plugin.connection.webservice.HelloRequest;
//import com.cerner.fsi.oen.plugin.connection.webservice.ObjectFactory;
//import com.cerner.fsi.oen.plugin.connection.webservice.SayHelloObject;
//import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
//import com.cerner.fsi.oen.xml.message.payload.SourceToStringTypeConverter;
//
///**
// * @author SS6485
// */
//public abstract class AbstractWebserviceClientConnection extends BaseConnectionAdapterTest
//{
//   protected static final String WEBSERVICE_NS = "http://webservice.connection.plugin.oen.fsi.cerner.com/";
//
//   protected SoapProtocol createProtocol()
//   {
//      SoapProtocol protocol = new SoapProtocol();
//      protocol.setSoapVersion(SoapProtocol.SOAP_VERSION_1_1);
//      return protocol;
//   }
//
//   protected WebserviceClientConnectionAdapter createConnectionAdapter()
//   {
//      WebserviceClientConnectionAdapter connectionAdapter = new WebserviceClientConnectionAdapter();
//      // connectionAdapter.getConnectionProperties().setWsdlUrl(getClass().getResource("/wsdl/HelloService.wsdl").toExternalForm());
//      connectionAdapter.getConnectionProperties().setEndpointAddress("http://localhost:9090/HelloServicePort");
//      connectionAdapter.getConnectionProperties().setNamespace(WEBSERVICE_NS);
//      connectionAdapter.getConnectionProperties().setServiceName(null);
//      connectionAdapter.getConnectionProperties().setPortName(null);
//
//      return connectionAdapter;
//   }
//
//   protected void logRequest(WritableMessageContext mc) throws UnsupportedTypeConversionException
//   {
//      String preSentString = mc.getMessagePayload().getContent(String.class);
//      String sentString = mc.getWrittenMessagePayload().getContent(String.class);
//
//      System.out.println(preSentString);
//      System.out.println(sentString);
//   }
//
//   protected void logResponse(MessageContext mc) throws UnsupportedTypeConversionException
//   {
//      String responseString = mc.getMessagePayload().getContent(String.class);
//
//      System.out.println(responseString);
//   }
//
//   protected FlowMessageContext createMessageContext(Conversation<?> conv) throws JAXBException
//   {
//      JAXBContext jaxbContext = JAXBContext.newInstance("com.cerner.fsi.oen.plugin.connection.webservice");
//
//      SayHelloObject sayHello = new SayHelloObject();
//      HelloRequest request = new HelloRequest();
//      request.setName("Mr. Test");
//      sayHello.setSay(request);
//
//      MessageExchange me = new MessageExchange(conv);
//      FlowMessageContext mc = me.createFlowMessage(null, comChannel);
//      mc.transformMessagePayload(MessagePayloadBuilder.create(Source.class,
//            new JAXBSource(jaxbContext, new ObjectFactory().createSayHelloObject(sayHello)), new SourceToStringTypeConverter(
//                  "UTF-8")));
//      mc.seal();
//      return mc;
//   }
//
//   /*
//    * (non-Javadoc)
//    *
//    * @see com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest#doSetUp()
//    */
//   @Override
//   protected void doSetUp() throws Exception
//   {
//      // TODO Auto-generated method stub
//
//   }
//
//   /*
//    * (non-Javadoc)
//    *
//    * @see com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest#doTearDown()
//    */
//   @Override
//   protected void doTearDown() throws Exception
//   {
//      // TODO Auto-generated method stub
//   }
//
//}
