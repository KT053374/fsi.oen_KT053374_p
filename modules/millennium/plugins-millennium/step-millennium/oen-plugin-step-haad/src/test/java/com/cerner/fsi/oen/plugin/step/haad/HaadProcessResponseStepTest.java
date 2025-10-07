package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import https.www_shafafiya_org.v2.AddDRGToEClaimResponse;
import https.www_shafafiya_org.v2.DownloadTransactionFileResponse;
import https.www_shafafiya_org.v2.SearchTransactionsResponse;

import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;

import org.junit.*;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;

/**
 * Unit test for {@link HaadProcessResponseStep}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadProcessResponseStepTest
{
   private static final String domain = "provide";
   private HaadProcessResponseStep step;
   private final Map<String, Object> headers = new HashMap<String, Object>();

   @Before
   public void setUp() throws Exception
   {
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
      step = new HaadProcessResponseStep();
   }

   @After
   public void tearDown() throws Exception
   {
      headers.clear();
      MockManager.clearDomains();
   }

   private final String buildTestFileContent()
   {
      return ("<Files>"
            + "<File FileID='31830' FileName='MyFile1.xml' SenderID='MF2057' ReceiverID='A001' TransactionDate='11/04/2010 10:44:03' RecordCount='15' IsDownloaded='True' />"
            + "<File FileID='31824' FileName='MyFile2.xml' SenderID='MF2102' ReceiverID='A001' TransactionDate='12/04/2010 18:12:10' RecordCount='8123' IsDownloaded='False' />"
            + "<File FileID='31821' FileName='MyFile3.xml' SenderID='MF2058' ReceiverID='A001' TransactionDate='31/03/2010 16:59:31' RecordCount='6930' IsDownloaded='True' />"
            + "</Files>");
   }

   /**
    * Tests handleEvent with AckMessageContext that has been split from FlowMessageContext couple of times.
    * Parent FlowMessageContext contains split_label of downloadContext where it should store fileName and fileContent to it's header
    * MessageContext used in this test case
    *    FlowMessageContext(downloadContext)
    *       FlowMesssageContext(download)
    *          AckMessageContext()
    */
   @Test
   public void testHandleEventDownloadTransactionFileResponse() throws JAXBException, OpenEngineException,
         InterruptedException, UnsupportedTypeConversionException
   {
      DownloadTransactionFileResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createDownloadTransactionFileResponse();
      response.setFileName("existing_fileName_success");
      response.setFile("file content".getBytes());

      JAXBElement<DownloadTransactionFileResponse> element = new JAXBElement<DownloadTransactionFileResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, DownloadTransactionFileResponse.class.getSimpleName()),
            DownloadTransactionFileResponse.class, response);
      
      FlowMessageContext parentFlowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      
      FlowMessageContext childFlowMessageContext = parentFlowMessageContext.split("downloadContext");
      
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass()).flowMessage(childFlowMessageContext.split("download"))
            .build();
      
      FlowMessageContext flowContext = childFlowMessageContext;
      
      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));
      
      assertEquals("existing_fileName_success", flowContext.getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_NAME));
      Assert.assertArrayEquals("file content".getBytes(), (byte[])flowContext.getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_CONTENT));
   }
   
   /**
    * Tests step with SearchTransactionResponse, verifying MessageHeader was updated with contents
    * from response.
    */
   @Test
   public void testHandleEventSearchTransactionsResponseValidFoundTransaction() throws JAXBException, OpenEngineException,
         InterruptedException, UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      response.setFoundTransactions(buildTestFileContent());
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{"31830", "31824", "31821"};

      Assert.assertArrayEquals(expected, actual);
   }

   /**
    * Tests step with SearchTransactionResponse that has null foundTransaction
    */
   @Test
   public void testHandleEventSearchTransactionsResponseNullFoundTransaction() throws JAXBException, OpenEngineException,
         InterruptedException, UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{};
      Assert.assertArrayEquals(expected, actual);
   }

   /**
    * Tests step with SearchTransactionResponse that has empty string in foundTransaction
    */
   @Test
   public void testHandleEventSearchTransactionsResponseEmptyFoundTransaction() throws JAXBException, OpenEngineException,
         InterruptedException, UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      response.setFoundTransactions("");
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{};
      Assert.assertArrayEquals(expected, actual);
   }

   /**
    * Tests step with SearchTransactionResponse that has no File element
    */
   @Test
   public void testHandleEventSearchTransactionsResponseNoFileElements() throws JAXBException, OpenEngineException,
         InterruptedException, UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      response.setFoundTransactions("<Files></Files>");
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{};
      Assert.assertArrayEquals(expected, actual);
   }

   /**
    * Tests step with SearchTransactionResponse that has no fileId attribute
    */
   @Test
   public void testHandleEventSearchTransactionsResponseNoFileID() throws JAXBException, OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      response.setFoundTransactions("<Files><File></File></Files>");
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{};
      Assert.assertArrayEquals(expected, actual);
   }

   /**
    * Tests step with SearchTransactionResponse that has blank fileID attribute
    */
   @Test
   public void testHandleEventSearchTransactionsResponseBlankFileID() throws JAXBException, OpenEngineException,
         InterruptedException, UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      response.setFoundTransactions("<Files><File FileID = \'\'></File></Files>");
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{};
      Assert.assertArrayEquals(expected, actual);
   }

   /**
    * Tests step with SearchTransactionResponse that has malformed xml
    */
   @Test
   public void testHandleEventSearchTransactionsResponseMalformedXml() throws JAXBException, OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setErrorMessage("");
      response.setSearchTransactionsResult(0);
      response.setFoundTransactions("<Files><Fil></File></Files>");
      JAXBElement<SearchTransactionsResponse> element = new JAXBElement<SearchTransactionsResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, SearchTransactionsResponse.class.getSimpleName()),
            SearchTransactionsResponse.class, response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));

      String[] actual = (String[]) messageContext.getMessageExchange().getMessageHeaders().get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      String[] expected = new String[]{};
      Assert.assertArrayEquals(expected, actual);
   }
   
   @Test(expected = IllegalArgumentException.class)
   public void testHandleEventWithUnspportedTransaction() throws OpenEngineException, InterruptedException
   {
      AddDRGToEClaimResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createAddDRGToEClaimResponse();
      response.setErrorMessage("");
      JAXBElement<AddDRGToEClaimResponse> element = new JAXBElement<AddDRGToEClaimResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, AddDRGToEClaimResponse.class.getSimpleName()), AddDRGToEClaimResponse.class,
            response);
      AckMessageContext messageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      step.handleEvent(new AcknowledgmentReceivedEvent(messageContext));
   }
}
