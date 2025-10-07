package com.cerner.fsi.oen.plugin.step.haad;

import https.www_shafafiya_org.v2.UploadTransaction;
import https.www_shafafiya_org.v2.UploadTransactionResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;
import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.xml.message.payload.SourceToJaxbElementTypeConverter;
import com.cerner.fsi.oen.xml.message.payload.StringToSAXSourceTypeConverter;
import com.cerner.junit.madhatter.code.CodeAttribute;
import com.cerner.junit.madhatter.code.MadhatterCodeRegistrar;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.domain.mock.MockDomainDirectory;
import com.cerner.system.code.CodeSetUID;
import com.cerner.system.code.CodeUID;
import com.cerner.system.enterprise.domain.DomainDirectory;

/**
 * Unit test for {@link HaadNotifyUploadResultStep}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadNotifyUploadResultStepTest
{
   private final Map<String, Object> headers = new HashMap<String, Object>();

   private HaadNotifyUploadResultStep step = new HaadNotifyUploadResultStep();

   private static final String domain = "provide";
   private static final String QUALIFIED_DOMAIN = "provide";
   
   private static final CodeSetUID CS_4003365 = new CodeSetUID(QUALIFIED_DOMAIN, 4003365L);
   private static final CodeUID    CS4003365_COMMFAILURE = new CodeUID(QUALIFIED_DOMAIN, 2825041115L);
   
   
   @BeforeClass
   public static void setup()
   {
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
      MockDomainDirectory mockddir = (MockDomainDirectory) DomainDirectory.getDirectory();
      mockddir.addDomain(domain, "FSIAUTOTESTUSER", TimeZone.getTimeZone("UTC"));
      
      MadhatterCodeRegistrar.registerCode(CS4003365_COMMFAILURE.getId(), CodeAttribute.MEANING, "COMMFAILURE");
      MadhatterCodeRegistrar.registerCode(CS4003365_COMMFAILURE.getId(), CodeAttribute.DISPLAY, "Communication Failure");
      MadhatterCodeRegistrar.registerCodeSet(CS_4003365.getId(), CS4003365_COMMFAILURE.getId());
      
   }
   
   /**
    * Uses 1202002.provide.notifyUploadResultStep.request.xml/1202002.provide.notifyUploadResultStep.reply.xml
    * This test case demonstrates that the delegate was populated correctly with the response contents 
    * by matching it with the request and did not throw an exception.
    * @throws JAXBException 
    */
   @Test
   public void testHandleEventSuccess() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException, JAXBException
   {
      String TEST_FILE_CONTENT = buildTestFileContent(1, "this is for step test success message");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_AUTH_ID, "4782302502");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_NBR, 1234.0);
      
      StringToSAXSourceTypeConverter converter = new StringToSAXSourceTypeConverter();
      SAXSource source = converter.convert(TEST_FILE_CONTENT);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers)
            .payload(source)
            .payloadType(Source.class)
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(UploadTransactionResponse.class)))
            .build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      step.handleEvent(event);
   }
   
   /**
    * Uses 1202002.provide.commfailure.request.xml/1202002.provide.commfailure.reply.xml
    * Tests HandleEvent with no upload response message payload(update call was not made)
    * @throws InterruptedException 
    * @throws OpenEngineException 
    * @throws JAXBException 
    */
   @Test
   public void testHandleEventNullPayload() throws OpenEngineException, InterruptedException, JAXBException
   {
      
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_AUTH_ID, "123456789");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_NBR, 1234.0);
      
      UploadTransaction transaction = new https.www_shafafiya_org.v2.ObjectFactory().createUploadTransaction();
      
      JAXBElement<UploadTransaction> element = new JAXBElement<UploadTransaction>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, UploadTransaction.class.getSimpleName()),
            UploadTransaction.class, transaction);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      step.handleEvent(event);
   }
   
   /**
    * Tests failed handle event
    * @throws JAXBException 
    */
   @Test(expected = GeneralMessageLevelException.class)
   public void testHandleEventFail() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException, JAXBException
   {
      String TEST_FILE_CONTENT = buildTestFileContent(2, "this is for step test success message");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_AUTH_ID, "123456789");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_NBR, 1234.0);
      
      StringToSAXSourceTypeConverter converter = new StringToSAXSourceTypeConverter();
      SAXSource source = converter.convert(TEST_FILE_CONTENT);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers)
            .payload(source)
            .payloadType(Source.class)
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(UploadTransactionResponse.class)))
            .build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      step.handleEvent(event);
      
   }

   /**
    * Throws RuntimeException when file content is not formatted right.
    * @throws UnsupportedTypeConversionException 
    * @throws JAXBException 
    */
   @Test(expected = GeneralMessageLevelTypeConversionException.class)
   public void testHandleEventMalformattedContent() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException, JAXBException
   {
      String TEST_FILE_CONTENT = String.format("<UploadTransactionResponse xmlns=\"https://www.shafafiya.org/v2/\">"
            + "<UploadTransactionResu>%d</UploadTransactionResult>" + "<errorMessage>this is success message</errorMessage>"
            + "<errorReport>dGhpcyBpcyBzdWNjZXNzIHJlcG9ydA==</errorReport>" + "</UploadTransactionResponse>", 0);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_AUTH_ID, "123456789");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_NBR, 1234);
      
      StringToSAXSourceTypeConverter converter = new StringToSAXSourceTypeConverter();
      SAXSource source = converter.convert(TEST_FILE_CONTENT);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers)
            .payload(source)
            .payloadType(Source.class)
            .typeConverters(new SourceToJaxbElementTypeConverter(JAXBContext.newInstance(UploadTransactionResponse.class)))
            .build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      step.handleEvent(event);
   }

   private final String buildTestFileContent(int resultCode, String errorMessage)
   {
      return String.format("<UploadTransactionResponse xmlns=\"https://www.shafafiya.org/v2/\">"
            + "<UploadTransactionResult>%d</UploadTransactionResult>" + "<errorMessage>%s</errorMessage>"
            + "<errorReport>dGhpcyBpcyBzdWNjZXNzIHJlcG9ydA==</errorReport>" + "</UploadTransactionResponse>", resultCode, errorMessage);
   }
}
