package com.cerner.fsi.oen.plugin.step.haad;

import https.www_shafafiya_org.v2.DownloadTransactionFile;
import https.www_shafafiya_org.v2.SearchTransactions;
import https.www_shafafiya_org.v2.SetTransactionDownloaded;
import https.www_shafafiya_org.v2.UploadTransactionResponse;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.internal.matchers.CapturingMatcher;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.message.payload.SourceToJaxbElementTypeConverter;
import com.cerner.fsi.oen.xml.message.payload.StringToSAXSourceTypeConverter;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;

@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadBuildRequestXmlStepTest
{
   private ProcessTestEvent event;
   private HaadBuildRequestXmlStep step;
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private CapturingMatcher<JAXBElement<?>> JaxbElementCapturingMatcher = new CapturingMatcher<JAXBElement<?>>();

   @Before
   public void setUp()
   {
      step = new HaadBuildRequestXmlStep();
   }

   @After
   public void tearDown() throws Exception
   {
      headers.clear();
   }

   private final String buildTestFileContent(int resultCode)
   {
      return String.format("<UploadTransactionResponse xmlns=\"https://www.shafafiya.org/v2/\">"
            + "<UploadTransactionResult>%d</UploadTransactionResult></UploadTransactionResponse>", resultCode);
   }

   @Test
   public void testHandleEventUploadTransaction() throws OpenEngineException, InterruptedException, JAXBException
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, "login");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, "password");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_FILE_NAME, "file name");
      
      byte[] payload = buildTestFileContent(1).getBytes();
      step.setRequestType("UploadTransaction");
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .payload(payload)
            .payloadType(payload.getClass())
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(UploadTransactionResponse.class)))
            .build();
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      event = new ProcessTestEvent(spyContext);
      step.handleEvent(event);

      Mockito.verify(spyContext).transformMessagePayload(
            XmlMessagePayloadBuilder.createJAXBElementPayload(Mockito.argThat(JaxbElementCapturingMatcher), JaxbContextCache.get()
                  .getOrCreateJaxbContext(Arrays.asList(HaadSchemaConstants.JAXB_CONTEXT_PATH), getClass().getClassLoader(), true),
                  "UTF-8"));
   }
   
   @Test
   public void testHandleEventSearchTransactions() throws OpenEngineException, InterruptedException, JAXBException
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, "login");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, "password");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID, "facility id");
      
      byte[] payload = buildTestFileContent(1).getBytes();
      step.setRequestType("SearchTransactions");
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .payload(payload)
            .payloadType(payload.getClass())
            .typeConverters(new StringToSAXSourceTypeConverter())
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(SearchTransactions.class)))
            .build();
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      event = new ProcessTestEvent(spyContext);
      step.handleEvent(event);

      Mockito.verify(spyContext).transformMessagePayload(
            XmlMessagePayloadBuilder.createJAXBElementPayload(Mockito.argThat(JaxbElementCapturingMatcher), JaxbContextCache.get()
                  .getOrCreateJaxbContext(Arrays.asList(HaadSchemaConstants.JAXB_CONTEXT_PATH), getClass().getClassLoader(), true),
                  "UTF-8"));
   }
   
   @Test
   public void testHandleEventDownloadTransactionFile() throws OpenEngineException, InterruptedException, JAXBException
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, "login");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, "password");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID, "file id");
      
      byte[] payload = buildTestFileContent(1).getBytes();
      step.setRequestType("DownloadTransactionFile");
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .payload(payload)
            .payloadType(payload.getClass())
            .typeConverters(new StringToSAXSourceTypeConverter())
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(DownloadTransactionFile.class)))
            .build();
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      event = new ProcessTestEvent(spyContext);
      step.handleEvent(event);

      Mockito.verify(spyContext).transformMessagePayload(
            XmlMessagePayloadBuilder.createJAXBElementPayload(Mockito.argThat(JaxbElementCapturingMatcher), JaxbContextCache.get()
                  .getOrCreateJaxbContext(Arrays.asList(HaadSchemaConstants.JAXB_CONTEXT_PATH), getClass().getClassLoader(), true),
                  "UTF-8"));
   }

   @Test
   public void testHandleEventSetTransactionDownloaded() throws OpenEngineException, InterruptedException, JAXBException
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, "login");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, "password");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID, "file id");
      
      byte[] payload = buildTestFileContent(1).getBytes();
      step.setRequestType("SetTransactionDownloaded");
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .payload(payload)
            .payloadType(payload.getClass())
            .typeConverters(new StringToSAXSourceTypeConverter())
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(SetTransactionDownloaded.class)))
            .build();
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      event = new ProcessTestEvent(spyContext);
      step.handleEvent(event);

      Mockito.verify(spyContext).transformMessagePayload(
            XmlMessagePayloadBuilder.createJAXBElementPayload(Mockito.argThat(JaxbElementCapturingMatcher), JaxbContextCache.get()
                  .getOrCreateJaxbContext(Arrays.asList(HaadSchemaConstants.JAXB_CONTEXT_PATH), getClass().getClassLoader(), true),
                  "UTF-8"));
   }
   
   @Test(expected = IllegalArgumentException.class)
   public void testHandleEventWithUnspportedTransaction() throws OpenEngineException, InterruptedException, JAXBException
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, "login");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, "password");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID, "file id");
      
      byte[] payload = buildTestFileContent(1).getBytes();
      step.setRequestType("ExceptionTesting");
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .payload(payload)
            .payloadType(payload.getClass())
            .typeConverters(new StringToSAXSourceTypeConverter())
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(SetTransactionDownloaded.class)))
            .build();
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      event = new ProcessTestEvent(spyContext);
      step.handleEvent(event);
   }
   
   @Test(expected = GeneralProcessLevelTypeConversionException.class)
   public void testHandleEventGeneralProcessLevelException() throws OpenEngineException, InterruptedException
   {
      step.setRequestType("SetTransactionDownloaded");
      FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      Mockito.doThrow(JAXBException.class).when(spyContext).transformMessagePayload(Mockito.any(MessagePayload.class));
      event = new ProcessTestEvent(spyContext);
      step.handleEvent(event);
   }
   
}
