
package com.cerner.fsi.oen.test.haad;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.namespace.QName;

import org.apache.cxf.endpoint.Server;
import org.apache.cxf.feature.Feature;
import org.apache.cxf.feature.LoggingFeature;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.transport.http_jaxws_spi.JAXWSHttpSpiTransportFactory;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.support.GenericXmlContextLoader;

import com.cerner.fsi.haad.jaxb.commontypes.AuthorizationType;
import com.cerner.fsi.haad.jaxb.commontypes.DiagnosisType;
import com.cerner.fsi.haad.jaxb.commontypes.HeaderDispositionFlag;
import com.cerner.fsi.haad.jaxb.commontypes.ObservationType;
import com.cerner.fsi.haad.jaxb.transactions.PriorAuthorization;
import com.cerner.fsi.haad.jaxb.transactions.PriorRequest;
import com.cerner.fsi.haad.jaxb.transactions.PriorRequest.Authorization.Activity;
import com.cerner.fsi.haad.jaxb.transactions.PriorRequest.Authorization.Activity.Observation;
import com.cerner.fsi.haad.model.format.HAADDateTimeFormat;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.test.core.util.InjectableStep.ErrorCollector;
import com.cerner.fsi.oen.test.haad.mock.services.HaadComserverServiceMocks;
import com.cerner.junit.madhatter.enterprise.domain.mock.MockDomainDirectory;

public abstract class HaadComserverTestCase extends BaseHaadTest
{
   public static abstract class MockedHaadComserverTestCase extends HaadComserverTestCase
   {
      protected Server haadServer;
      
      @Override
      public void execute()
      {
         ((MockDomainDirectory) MockDomainDirectory.getDirectory()).addDomain(TEST_DOMAIN, "FSIAUTOTESTUSER");
         super.execute();
      }
      
      @Override
      public void setUp()
      {
         super.setUp();
         
         //just in case there were any cals remaining from past tests
         HaadComserverServiceMocks.clear(TEST_DOMAIN);
         
         haadServer = createMockHaadServer();
      }
      
      @Override
      public void tearDown()
      {
         HaadComserverServiceMocks.clear(TEST_DOMAIN);
         
         haadServer.stop();
         haadServer.destroy();
         
         super.tearDown();
      }
      
      protected Server createMockHaadServer()
      {
         com.cerner.fsi.oen.test.haad.mock.services.webservice.HaadWebservices implementor = 
               new com.cerner.fsi.oen.test.haad.mock.services.webservice.HaadWebservices();
         JaxWsServerFactoryBean svrFactory = new JaxWsServerFactoryBean();
         //svrFactory.setServiceClass(WebservicesSoap.class);
         svrFactory.setAddress("http://localhost:9090/HaadWebservices");
         svrFactory.setServiceBean(implementor);
         svrFactory.setWsdlLocation("/wsdl/HaadWebservices.wsdl");
         svrFactory.setServiceName(new QName("https://www.shafafiya.org/v2/", "HaadWebservices", "tns"));
         svrFactory.setEndpointName(new QName("https://www.shafafiya.org/v2/", "HaadWebservicesSoap12", "tns"));
         List<Feature> features = new ArrayList<Feature>();
         features.add(new WSAddressingFeature());
         features.add(new LoggingFeature());
         svrFactory.setFeatures(features);
         //svrFactory.getInInterceptors().add(new LoggingInInterceptor());
         //svrFactory.getOutInterceptors().add(new LoggingOutInterceptor());
         return svrFactory.create();
      }
   }
   
   
   protected static final String TEST_CHANNEL_NAME_SUBMISSION = "TestFileSubmissionOutbound";
   protected static final String TEST_CHANNEL_NAME_RETRIEVAL =  "TestFileRetrievalOutbound";
   protected static final String TEMPLATE_INPUT_FILE_NAME_SUBMISSION = "mock-oen-test-haad-file-submission-template-input.xml";
   protected static final String TEMPLATE_INPUT_FILE_NAME_RETRIEVAL = "mock-oen-test-haad-file-retrieval-template-input.xml";
   
   protected final ErrorCollector errorCollector = new ErrorCollector();


   @Override
   protected String getPrimaryTestChannelName()
   {
      return TEST_CHANNEL_NAME_SUBMISSION;
   }

   @Override
   protected String[] getInvolvedChannelNames()
   {
      return new String[] { TEST_CHANNEL_NAME_SUBMISSION, TEST_CHANNEL_NAME_RETRIEVAL };
   }
   
   @Override
   protected String[] getTemplateInputFileNames()
   {
      return new String[] { TEMPLATE_INPUT_FILE_NAME_SUBMISSION, TEMPLATE_INPUT_FILE_NAME_RETRIEVAL };
   }
   
   
   
   protected long timestamp = System.currentTimeMillis();
   
   protected String default_login = "oen_test_pharmacy";
   protected String default_pwd = "pass";
   protected String default_facilityId = "MF119";
   
   protected String[] authIds;
   protected double[] siHaadTransactionIds;
   protected String[] priorRequestFilenames;
   protected PriorRequest[] priorRequests;
   protected byte[][] priorRequestBytes;
   protected double[] transactionNbrs;
   
   protected String[] responseFileIds;
   protected String[] priorAuthFilenames;
   protected PriorAuthorization[] priorAuths;
   protected byte[][] priorAuthBytes;

   protected long   default_poll_id = 323232;
   protected long   default_request_si_message_log_id = 0;  //when running in a unit test, msglog won't be written
   protected long   default_response_si_message_log_id = 0; //when running in a unit test, msglog won't be written

   protected String default_fileId = "OENI-PA-"+timestamp;
   
   protected int getTransactionCount()
   {
      return 1;
   }
   
   protected String getLoginForTransaction(int index)
   {
      return default_login;
   }
   
   protected String getPwdForTransaction(int index)
   {
      return default_pwd;
   }
   
   protected String getFacilityForTransaction(int index)
   {
      return default_facilityId;
   }
   
   protected void createDefaultIdentifiers()
   {
      int count = getTransactionCount();
      authIds = new String[count];
      transactionNbrs = new double[count];
      siHaadTransactionIds = new double[count];
      priorRequestFilenames = new String[count];
      priorRequests = new PriorRequest[count];
      priorRequestBytes = new byte[count][];
      responseFileIds = new String[count];
      priorAuthFilenames = new String[count];
      priorAuths = new PriorAuthorization[count];
      priorAuthBytes = new byte[count][];
      
      for(int i=0; i<count; i++)
      {
         authIds[i] = getFacilityForTransaction(0)+"-OENI-"+timestamp+"-"+i;
         transactionNbrs[i] = 10000.0 + i;
         siHaadTransactionIds[i] = 20000.0 + i;
         priorRequestFilenames[i] = "OENI-PR-"+timestamp+"-"+i+".xml";
         priorRequests[i] = buildPriorRequest(authIds[i], getFacilityForTransaction(i));
         priorRequestBytes[i] = marshall(priorRequests[i], true);
         responseFileIds[i] = String.valueOf(i);
         priorAuthFilenames[i] = "OENI-PA-"+timestamp+"-"+i+".xml";
         priorAuths[i] = buildAcceptAuthorization(priorRequests[i]);
         priorAuthBytes[i] = marshall(priorAuths[i], true);
      }
      
   }
   
   public void setUp()
   {
      autowire();
      
      try
      {
         super.setUp();
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }         
      
      createDefaultIdentifiers();
      createInjectionPoints(this.errorCollector);
   }
   
   public abstract void createInjectionPoints(ErrorCollector errorCollector);
   
   public void tearDown()
   {
      try
      {
         super.tearDown();
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
   }

   protected String[] getContextConfigurations()
   {
      return new String[]{/*"/spring/oen-test-haad-cxf-service.xml", */"/spring/oen-test-core.xml", "/spring/oen-test-haad.xml"};
   }
   
   public void autowire()
   {     
      ConfigurableApplicationContext applicationContext;
      try
      {
         applicationContext = new GenericXmlContextLoader().loadContext(getContextConfigurations());
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }

      applicationContext.getAutowireCapableBeanFactory().autowireBeanProperties(HaadComserverTestCase.this, AutowireCapableBeanFactory.AUTOWIRE_NO, false);
   }
   
   public void execute()
   {
      setUp();
      
      try
      {
         try
         {
            runSteps();
         }
         finally
         {
            errorCollector.assertEmpty();
         }
      }
      finally
      {
         tearDown();
      }
   }
   
   protected void startComserver()
   {
      try
      {
         oenComserver.start();
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
   }
   
   public abstract void runSteps();
   
   public static String HEADER_TEST_REF_INDEX = "test.ref.index";

   //convenience methods for most common use cases
   protected void enqueuePriorRequest()
   {
      enqueuePriorRequest(0);
   }
   
   protected void enqueuePriorRequest(int index)
   {
      enqueuePriorRequest(default_login, default_pwd, priorRequestFilenames[index], priorRequestBytes[index], authIds[index], default_facilityId, true, transactionNbrs[index], siHaadTransactionIds[index], index);
   }
   
   protected void enqueuePriorRequest(String login, String pwd, String filename, byte[] fileContent, String authId, String facilityId, boolean retrieveResponse, double transactionId, double siHaadTransactionId, int refIndex)
   {
      Map<String, Serializable> headers = new HashMap<String, Serializable>();
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_LOGIN, login);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, pwd);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_FILE_NAME, filename);
      headers.put(MESSAGE_HEADER_HAAD_TRANSACTION_AUTH_ID, authId);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID, facilityId);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_RETRIEVE_RESPONSE, String.valueOf(retrieveResponse));
      headers.put(MESSAGE_HEADER_HAAD_TRANSACTION_NBR, transactionId);
      headers.put(MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID, siHaadTransactionId);
      
      //this is only here as a convenience for distinguishing between test messages in tests.  it is not used by the comserver at all
      headers.put(HEADER_TEST_REF_INDEX, refIndex);
      
      try
      {
         enqueueMessage(headers, fileContent);
      }
      catch (QueueException e)
      {
         throw new RuntimeException(e);
      }
      catch (IOException e)
      {
         throw new RuntimeException(e);
      }
   }
   
   protected static int getTestRefIndex(OpenEngineEvent event)
   {
      MessageHeaders headers = null;
      if(event instanceof ProcessLevelEvent)
      {
         headers = ((ProcessLevelEvent)event).getMessageContext().getMessageHeaders();
      }
      else if(event instanceof MessageLevelEvent)
      {
         headers = ((MessageLevelEvent)event).getMessageContext().getMessageHeaders();
      }
      else
      {
         throw new RuntimeException("handling of event not yet implemented: "+event.getClass().getSimpleName());
      }
      
      Integer idx = (Integer) headers.get(HEADER_TEST_REF_INDEX);
      if(idx == null)
      {
         throw new RuntimeException(HEADER_TEST_REF_INDEX+" header not set");
      }
      
      return idx;
   }
   
   protected PriorRequest buildPriorRequest(String authId, String facilityId)
   {
      com.cerner.fsi.haad.jaxb.transactions.ObjectFactory factory = new com.cerner.fsi.haad.jaxb.transactions.ObjectFactory();
      PriorRequest priorRequest = factory.createPriorRequest();
      priorRequest.setHeader(factory.createPriorRequestHeader());
      priorRequest.getHeader().setSenderID(facilityId);
      priorRequest.getHeader().setReceiverID("A001");
      priorRequest.getHeader().setTransactionDate(HAADDateTimeFormat.formatDateTime(new Date()));
      priorRequest.getHeader().setRecordCount(BigInteger.valueOf(1));
      priorRequest.getHeader().setDispositionFlag(HeaderDispositionFlag.PTE_SUBMIT);
      priorRequest.setAuthorization(factory.createPriorRequestAuthorization());
      priorRequest.getAuthorization().setType(AuthorizationType.AUTHORIZATION);
      priorRequest.getAuthorization().setID(authId);
      priorRequest.getAuthorization().setMemberID("212977");
      priorRequest.getAuthorization().setPayerID("A001");
      priorRequest.getAuthorization().setDateOrdered(HAADDateTimeFormat.formatDateOnly(new LocalDate().minusDays(1))); //yesterday
      priorRequest.getAuthorization().setEncounter(factory.createPriorRequestAuthorizationEncounter());
      priorRequest.getAuthorization().getEncounter().setFacilityID(facilityId);
      priorRequest.getAuthorization().getEncounter().setType(BigInteger.valueOf(3));
      priorRequest.getAuthorization().getDiagnosis().add(factory.createPriorRequestAuthorizationDiagnosis());
      priorRequest.getAuthorization().getDiagnosis().get(0).setType(DiagnosisType.PRINCIPAL);
      priorRequest.getAuthorization().getDiagnosis().get(0).setCode("540.0");
      priorRequest.getAuthorization().getActivity().add(factory.createPriorRequestAuthorizationActivity());
      priorRequest.getAuthorization().getActivity().get(0).setID("1");
      priorRequest.getAuthorization().getActivity().get(0).setStart(HAADDateTimeFormat.formatDateTime(new Date()));
      priorRequest.getAuthorization().getActivity().get(0).setType(BigInteger.valueOf(3));
      priorRequest.getAuthorization().getActivity().get(0).setCode("44950");
      priorRequest.getAuthorization().getActivity().get(0).setQuantity(1f);
      priorRequest.getAuthorization().getActivity().get(0).setNet(1500f);
      priorRequest.getAuthorization().getActivity().get(0).getObservation().add(factory.createPriorRequestAuthorizationActivityObservation());
      priorRequest.getAuthorization().getActivity().get(0).getObservation().get(0).setType(ObservationType.TEXT);
      priorRequest.getAuthorization().getActivity().get(0).getObservation().get(0).setCode("Duration");
      priorRequest.getAuthorization().getActivity().get(0).getObservation().get(0).setValue("14");
      priorRequest.getAuthorization().getActivity().get(0).getObservation().get(0).setValueType("Days");
      return priorRequest;
   }
   
   protected static PriorAuthorization buildAcceptAuthorization(PriorRequest request)
   {
         com.cerner.fsi.haad.jaxb.transactions.ObjectFactory factory = new com.cerner.fsi.haad.jaxb.transactions.ObjectFactory();
         PriorAuthorization response = factory.createPriorAuthorization();
         
         response.setHeader(factory.createPriorAuthorizationHeader());
         response.getHeader().setSenderID(request.getHeader().getReceiverID());
         response.getHeader().setReceiverID(request.getHeader().getSenderID());
         response.getHeader().setTransactionDate(HAADDateTimeFormat.formatDateTime(new Date()));
         response.getHeader().setDispositionFlag(request.getHeader().getDispositionFlag());
         response.getHeader().setRecordCount(request.getHeader().getRecordCount());
         
         response.setAuthorization(factory.createPriorAuthorizationAuthorization());
         response.getAuthorization().setResult("Yes");
         response.getAuthorization().setID(request.getAuthorization().getID());
         String IDPayer = (request.getAuthorization().getID().length() > 32 ? request.getAuthorization().getID().substring(0, 32) : request.getAuthorization().getID()) + "-PYR-"+System.currentTimeMillis();
         response.getAuthorization().setIDPayer(IDPayer);
         response.getAuthorization().setStart(HAADDateTimeFormat.formatDateTime(new Date()));  //not sure what these represent
         response.getAuthorization().setEnd(HAADDateTimeFormat.formatDateTime(new Date()));    //not sure what these represent
         response.getAuthorization().setLimit(50000f);
         response.getAuthorization().setComments("Authorization approved automatically");
         
         for(Activity reqActivity : request.getAuthorization().getActivity())
         {
            com.cerner.fsi.haad.jaxb.transactions.PriorAuthorization.Authorization.Activity respActivity = factory.createPriorAuthorizationAuthorizationActivity();
            response.getAuthorization().getActivity().add(respActivity);
            respActivity.setID(reqActivity.getID());
            respActivity.setType(reqActivity.getType());
            respActivity.setCode(reqActivity.getCode());
            respActivity.setQuantity(reqActivity.getQuantity());
            respActivity.setNet(reqActivity.getNet());
            respActivity.setList(50f);
            respActivity.setPatientShare(10f);
            respActivity.setPaymentAmount(40f);
            
            for(Observation reqObservation : reqActivity.getObservation())
            {
               com.cerner.fsi.haad.jaxb.transactions.PriorAuthorization.Authorization.Activity.Observation respObservation = factory.createPriorAuthorizationAuthorizationActivityObservation();
               respActivity.getObservation().add(respObservation);
               respObservation.setType(reqObservation.getType());
               respObservation.setCode(reqObservation.getCode());
               respObservation.setValue(reqObservation.getValue());
               respObservation.setValueType(reqObservation.getValueType());
            }
         }
         
         return response;
   }
   
   //TODO: move or use this from some place common
   public static <T> byte[] marshall(T file, boolean prettyPrint)
   {
      try
      {
         JAXBContext jc = JAXBContext.newInstance(file.getClass());
         Marshaller marshaller = jc.createMarshaller();
         if(prettyPrint)
         {
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
         }
         
         ByteArrayOutputStream os = new ByteArrayOutputStream();
         marshaller.marshal(file, os);
         return os.toByteArray();
      }
      catch (JAXBException e)
      {
         throw new RuntimeException(e);
      }
   }
   
   public static String buildFileHeaderXml(String...fileIds)
   {
      StringBuilder xml = new StringBuilder();
      xml.append("<Files>");
      for(String fileId : fileIds)
      {
         //does not build all attributes on the File element, but we only use FileId
         xml.append("<File FileID=\""+fileId+"\" />");
      }
      xml.append("</Files>");
      
      return xml.toString();
   }
   
   /**
    * Convert the given number of seconds to milliseconds
    * @return
    */
   public static int seconds(int seconds)
   {
      return seconds * 1000;
   }
}
