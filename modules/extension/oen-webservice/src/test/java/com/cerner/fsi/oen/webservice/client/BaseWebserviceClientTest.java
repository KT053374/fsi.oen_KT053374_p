package com.cerner.fsi.oen.webservice.client;

import static org.junit.Assert.assertEquals;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;
import javax.xml.soap.SOAPFault;
import javax.xml.ws.WebServiceFeature;
import javax.xml.ws.soap.AddressingFeature;
import javax.xml.ws.soap.SOAPFaultException;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.plugin.connection.webservice.HelloRequest;
import com.cerner.fsi.oen.plugin.connection.webservice.ObjectFactory;
import com.cerner.fsi.oen.plugin.connection.webservice.SayHelloObject;
import com.cerner.fsi.oen.webservice.client.http.HttpSessionData;
import com.cerner.fsi.oen.webservice.client.http.HttpTransportConfig;
import com.cerner.fsi.oen.webservice.client.http.auth.HttpBasicAuthPolicy;
import com.cerner.fsi.oen.webservice.client.http.auth.HttpLicenseAuthPolicy;
import com.cerner.fsi.oen.webservice.client.soap.SoapBindingConfig;
import com.cerner.fsi.oen.webservice.client.soap.SoapRequestParameters;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-webservice-test-cxf.xml")
public abstract class BaseWebserviceClientTest
{
   private static final long RESPONSE_TIMEOUT = 5000;

   private static final String NAMESPACE = "http://webservice.connection.plugin.oen.fsi.cerner.com/";

   private static final String helloPortEndpointAddress = "http://localhost:9090/HelloServicePort";

   private static final QName helloServiceQName = new QName(NAMESPACE, "HelloService");

   private static final QName helloPortQName = new QName(NAMESPACE, "HelloServicePort");

   private static final String SOAP_ACTION_HELLO = "sayHelloObject";

   private WebserviceClient client;

   private PortConfig portConfig;

   private SoapBindingConfig<HttpTransportConfig> bindingConfig;

   @Before
   public void setUp()
   {
      client = getFactory().createWebserviceClient();
      portConfig = new PortConfig();

      HttpTransportConfig transportConfig = new HttpTransportConfig();
      bindingConfig = new SoapBindingConfig<HttpTransportConfig>(transportConfig);
      portConfig.setBindingConfig(bindingConfig);
   }

   protected abstract WebserviceClientFactory getFactory();

   @Test
   public void testHelloRequestWsdl() throws WebserviceClientException, InterruptedException, ExecutionException, TimeoutException,
         JAXBException, UnsupportedEncodingException
   {
      initClient(helloServiceQName, helloPortQName, getWsdlUrl(), null);

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequest(request);
      Assert.assertNull(response.getFault());
   }

   @Test
   public void testHelloRequestEndpointAddress() throws WebserviceClientException, InterruptedException, ExecutionException,
         TimeoutException, JAXBException, UnsupportedEncodingException, MalformedURLException
   {
      initClient(null, helloPortQName, null, new URL(helloPortEndpointAddress));

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequest(request);
      Assert.assertNull(response.getFault());
   }

   @Test
   public void testHelloRequestWsAddressing() throws WebserviceClientException, InterruptedException, ExecutionException,
         TimeoutException, JAXBException, UnsupportedEncodingException, MalformedURLException
   {
      initClient(null, helloPortQName, null, new URL(helloPortEndpointAddress), new AddressingFeature(true));

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      ((SoapRequestParameters) request.getParameters()).setAction(SOAP_ACTION_HELLO);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequest(request);
      Assert.assertNull(response.getFault());
   }

   @Test
   public void testHelloRequestHttpBasicAuthPolicy() throws MalformedURLException, JAXBException, UnsupportedEncodingException,
         InterruptedException, ExecutionException, TimeoutException, WebserviceClientException
   {
      initClient(null, helloPortQName, null, new URL(helloPortEndpointAddress));

      HttpBasicAuthPolicy authPolicy = new HttpBasicAuthPolicy();
      authPolicy.setUsername("Mr. Test");
      authPolicy.setPassword("password");

      bindingConfig.getTransportConfig().setAuthPolicy(authPolicy);

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequest(request);
      Assert.assertNull(response.getFault());
   }

   @Test
   public void testHelloRequestHttpLicenseAuthPolicy() throws MalformedURLException, JAXBException, UnsupportedEncodingException,
         InterruptedException, ExecutionException, TimeoutException, WebserviceClientException
   {
      initClient(null, helloPortQName, null, new URL(helloPortEndpointAddress));

      HttpLicenseAuthPolicy authPolicy = new HttpLicenseAuthPolicy();
      authPolicy.setLicenseKey("123456");

      bindingConfig.getTransportConfig().setAuthPolicy(authPolicy);

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequest(request);
      Assert.assertNull(response.getFault());
   }

   @Test
   public void testHelloRequestHttpCookie() throws MalformedURLException, JAXBException, UnsupportedEncodingException,
         InterruptedException, ExecutionException, TimeoutException, WebserviceClientException
   {
      TestCookieOutInterceptor.getCookieList().add("TestCookie1=value1");

      initClient(null, helloPortQName, null, new URL(helloPortEndpointAddress));

      bindingConfig.getTransportConfig().getSessionConfig().setSessionEnabled(true);

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      //
      // Invoke first request to get cookie from server.
      //

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequest(request);

      assertEquals(1, response.getSessionData().getEntries().size());
      assertEquals("TestCookie1", response.getSessionData().getEntries().get("TestCookie1").getName());
      assertEquals("value1", response.getSessionData().getEntries().get("TestCookie1").getValue());

      //
      // Make second request.
      //

      // Set response from first request to default session data of second request.
      bindingConfig.getTransportConfig().getSessionConfig().setDefaultSessionData((HttpSessionData) response.getSessionData());

      // Clear cookies from server. Make a new cookie to ensure the default cookie and new server
      // cookies can overlay.
      TestCookieOutInterceptor.getCookieList().clear();
      TestCookieOutInterceptor.getCookieList().add("TestCookie2=value2");

      request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      response = executeRequest(request);

      assertEquals(2, response.getSessionData().getEntries().size());
      assertEquals("TestCookie1", response.getSessionData().getEntries().get("TestCookie1").getName());
      assertEquals("value1", response.getSessionData().getEntries().get("TestCookie1").getValue());
      assertEquals("TestCookie2", response.getSessionData().getEntries().get("TestCookie2").getName());
      assertEquals("value2", response.getSessionData().getEntries().get("TestCookie2").getValue());

      //
      // Reuse second request.
      //

      // Clear cookies from server. Ensure that both the default cookie and the cookie from the
      // server in the last request persist in a reused request.
      TestCookieOutInterceptor.getCookieList().clear();

      response = executeRequest(request);

      assertEquals(2, response.getSessionData().getEntries().size());
      assertEquals("TestCookie1", response.getSessionData().getEntries().get("TestCookie1").getName());
      assertEquals("value1", response.getSessionData().getEntries().get("TestCookie1").getValue());
      assertEquals("TestCookie2", response.getSessionData().getEntries().get("TestCookie2").getName());
      assertEquals("value2", response.getSessionData().getEntries().get("TestCookie2").getValue());
   }

   @Test
   public void testHelloRequestSoapFault() throws MalformedURLException, JAXBException, UnsupportedEncodingException,
         InterruptedException, ExecutionException, TimeoutException, WebserviceClientException
   {
      initClient(null, helloPortQName, null, new URL(helloPortEndpointAddress));

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName(HelloServiceImpl.FAULT_PATH_NAME);
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      SOAPFaultException fault = null;
      try
      {
         executeRequest(request);
      }
      catch (ExecutionException e)
      {
         fault = (SOAPFaultException) e.getCause();
      }
      
      Assert.assertNotNull(fault);
   }

   @Test
   public void testHelloRequestSync() throws WebserviceClientException, InterruptedException, ExecutionException, TimeoutException,
         JAXBException, UnsupportedEncodingException
   {
      initClient(helloServiceQName, helloPortQName, getWsdlUrl(), null);

      SayHelloObject sayHello = new SayHelloObject();
      HelloRequest helloRequest = new HelloRequest();
      helloRequest.setName("Mr. Test");
      sayHello.setSay(helloRequest);

      WebserviceClientRequest request = client.createRequest(helloPortQName);
      request.setObject(new ObjectFactory().createSayHelloObject(sayHello));

      WebserviceClientResponse response = executeRequestSync(request);
      Assert.assertNull(response.getFault());
   }

   private URL getWsdlUrl()
   {
      return getClass().getClassLoader().getResource("./wsdl/HelloService.wsdl");
   }

   private void initClient(QName service, QName port, URL wsdlUrl, URL endpointAddress, WebServiceFeature... features)
         throws JAXBException, WebserviceClientInitException
   {
      client.getServiceConfig().setWsdlUrl(wsdlUrl);
      client.getServiceConfig().setServiceName(service);
      client.getServiceConfig().setCacheSentBytes(true);

      JAXBContext jaxbContext = JAXBContext.newInstance("com.cerner.fsi.oen.plugin.connection.webservice");

      client.getServiceConfig().getPortConfigs().add(portConfig);
      portConfig.setPortName(port);
      portConfig.setEndpointAddress(endpointAddress);
      portConfig.setObjectType(new JaxbObjectType(jaxbContext));

      if (features != null)
      {
         bindingConfig.getFeatures().addAll(Arrays.asList(features));
      }

      client.init();
   }

   private WebserviceClientResponse executeRequest(WebserviceClientRequest request) throws InterruptedException,
         ExecutionException, TimeoutException, WebserviceClientException, UnsupportedEncodingException
   {
      WebserviceClientResponse response = request.execute().get();
      echo(request, response);
      return response;
   }

   private WebserviceClientResponse executeRequestSync(WebserviceClientRequest request) throws InterruptedException,
         ExecutionException, TimeoutException, WebserviceClientException, UnsupportedEncodingException
   {
      WebserviceClientResponse response = request.executeSync();
      echo(request, response);
      return response;
   }

   private static void echo(WebserviceClientRequest request, WebserviceClientResponse response) throws UnsupportedEncodingException
   {
      System.out.println(new String(request.getCachedSentBytes().toByteArray(), "UTF-8"));

      if (response.getFault() != null)
      {
         response.getFault().printStackTrace();
      }

      System.out.println(response.getObject());
      System.out.println(response.getResponseContext());
   }

}
