package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import https.www_shafafiya_org.v2.AddDRGToEClaimResponse;
import https.www_shafafiya_org.v2.DownloadTransactionFileResponse;
import https.www_shafafiya_org.v2.SearchTransactionsResponse;
import https.www_shafafiya_org.v2.SetTransactionDownloadedResponse;
import https.www_shafafiya_org.v2.UploadTransactionResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBElement;
import javax.xml.namespace.QName;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.internal.matchers.CapturingMatcher;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.xml.message.payload.StringToSAXSourceTypeConverter;

/**
 * Unit test for {@link HaadAcknowledgmentReceivedStep}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadAcknowledgementReceivedStepTest
{
   @Mock
   private StepManager mockedStepManager;

   private HaadAcknowledgmentReceivedStep haadAcknowledgmentReceivedStep = new HaadAcknowledgmentReceivedStep();

   @Spy
   private HaadAcknowledgmentReceivedStep spyStep = haadAcknowledgmentReceivedStep;
   
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private CapturingMatcher<HaadAcknowledgmentReceivedEvent> eventCapturingMatcher = new CapturingMatcher<HaadAcknowledgmentReceivedEvent>();
   private CapturingMatcher<HaadNonacknowledgmentReceivedException> exceptionCapturingMatcher = new CapturingMatcher<HaadNonacknowledgmentReceivedException>();
   private final String errorMessage = "testing failure Message";
   private final String expectedErrorMessage = "[-1: "+errorMessage+"]";
   
   @Before
   public void setup()
   {
      MockitoAnnotations.initMocks(this);
   }
   
   @After
   public void tearDown()
   {
      headers.clear();
      Mockito.reset(mockedStepManager);
   }

   /**
    * Builds UploadTransactionResponse with given result code
    * @param resultCode
    * @return
    */
   private final UploadTransactionResponse buildUploadTransactionResponse(final int resultCode, final String errorMessage)
   {
      UploadTransactionResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createUploadTransactionResponse();
      response.setUploadTransactionResult(resultCode);
      response.setErrorMessage(errorMessage);

      return response;
   }

   /**
    * Builds SearchTransactionsResponse with given result code
    * @param resultCode
    * @return
    */
   private final SearchTransactionsResponse buildSearchTransactionsResponse(final int resultCode, final String errorMessage)
   {
      SearchTransactionsResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSearchTransactionsResponse();
      response.setSearchTransactionsResult(resultCode);
      response.setErrorMessage(errorMessage);
      
      return response;
   }

   /**
    * Builds DownloadTransactionFileResponse with given result code
    * @param resultCode
    * @return
    */
   private final DownloadTransactionFileResponse buildDownloadTransactionFileResponse(final int resultCode, final String errorMessage)
   {
      DownloadTransactionFileResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createDownloadTransactionFileResponse();
      response.setDownloadTransactionFileResult(resultCode);
      response.setErrorMessage(errorMessage);
      
      return response;
   }

   /**
    * Builds SetTransactionDownloadedResponse with given result code
    * @param resultCode
    * @return
    */
   private final SetTransactionDownloadedResponse buildSetTransactionDownloadedResponse(final int resultCode, final String errorMessage)
   {
      SetTransactionDownloadedResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createSetTransactionDownloadedResponse();
      response.setSetTransactionDownloadedResult(resultCode);
      response.setErrorMessage(errorMessage);
      
      return response;
   }

   /**
    * Builds AckMessageContext with given transaction response type and assert results and verifies event was emitted
    * @param response transaction response
    * @param disposition expected disposition
    * @param resultCode expected result code
    * @param success flag to assert event or exception
    */
   private void assertTransactionResponse(Object response, String disposition, int resultCode, boolean success)
         throws InterruptedException, OpenEngineException
   {
      @SuppressWarnings({ "unchecked", "rawtypes" })
      JAXBElement element = new JAXBElement(new QName(HaadSchemaConstants.NAMESPACE_SHAFAFIYA,
            response.getClass().getSimpleName()), response.getClass(),
            response);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);

      spyStep.handleEvent(event);

      if (success)
      {
         verify(mockedStepManager, Mockito.times(1)).submitEvent(Mockito.argThat(eventCapturingMatcher));
         assertEquals(ackMessageContext, eventCapturingMatcher.getLastValue().getMessageContext());
         assertEquals(resultCode, (int) eventCapturingMatcher.getLastValue().getResultCode());
         assertEquals(disposition, eventCapturingMatcher.getLastValue().getDisposition());
      }
      else
      {
         verify(mockedStepManager, Mockito.times(1)).submitEvent(Mockito.argThat(exceptionCapturingMatcher));
         assertEquals(ackMessageContext, exceptionCapturingMatcher.getLastValue().getMessageContext());
         assertEquals(resultCode, (int) exceptionCapturingMatcher.getLastValue().getResultCode());
         assertEquals(disposition, exceptionCapturingMatcher.getLastValue().getDisposition());
         assertEquals(expectedErrorMessage, exceptionCapturingMatcher.getLastValue().getLocalizedMessage());
      }
   }

   /**
    * Tests {@link HaadAcknowledgmentReceivedStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)}
    * with UploadTransactionResponse for success(0), warning(1) and failure(-1)
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testUploadTransactionResponse() throws InterruptedException, OpenEngineException
   {
      // success
      assertTransactionResponse(buildUploadTransactionResponse(0, ""), "success", 0, true);
      Mockito.reset(mockedStepManager);
      
      // warning
      assertTransactionResponse(buildUploadTransactionResponse(1, ""), "warning", 1, true);
      Mockito.reset(mockedStepManager);
      
      // failure
      assertTransactionResponse(buildUploadTransactionResponse(-1, errorMessage), "failure", -1, false);
   }

   /**
    * Tests {@link HaadAcknowledgmentReceivedStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)}
    * with SearchTransactionsResponse for success(0), warning(1) and failure(-1)
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSearchTransactionsResponse() throws InterruptedException, OpenEngineException
   {
      // success
      assertTransactionResponse(buildSearchTransactionsResponse(0, ""), "success", 0, true);
      Mockito.reset(mockedStepManager);
      
      // warning
      assertTransactionResponse(buildSearchTransactionsResponse(1, ""), "warning", 1, true);
      Mockito.reset(mockedStepManager);
      
      // failure
      assertTransactionResponse(buildSearchTransactionsResponse(-1, errorMessage), "failure", -1, false);
   }

   /**
    * Tests {@link HaadAcknowledgmentReceivedStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)}
    * with DownloadTransactionFileResponse for success(0), warning(1) and failure(-1)
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testDownloadTransactionFileResponse() throws InterruptedException, OpenEngineException
   {
      //success
      assertTransactionResponse(buildDownloadTransactionFileResponse(0, ""), "success", 0, true);
      Mockito.reset(mockedStepManager);
      
      // warning
      assertTransactionResponse(buildDownloadTransactionFileResponse(1, ""), "warning", 1, true);
      Mockito.reset(mockedStepManager);
      // failure
      assertTransactionResponse(buildDownloadTransactionFileResponse(-1, errorMessage), "failure", -1, false);
   }

   /**
    * Tests {@link HaadAcknowledgmentReceivedStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)}
    * with SetTransactionDownloadedResponse for success(0), warning(1) and failure(-1)
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSetTransactionDownloadedResponse() throws InterruptedException, OpenEngineException
   {
      // success
      assertTransactionResponse(buildSetTransactionDownloadedResponse(0, ""), "success", 0, true);
      Mockito.reset(mockedStepManager);
      
      // warning
      assertTransactionResponse(buildSetTransactionDownloadedResponse(1, ""), "warning", 1, true);
      Mockito.reset(mockedStepManager);
      
      // failure
      assertTransactionResponse(buildSetTransactionDownloadedResponse(-1, errorMessage), "failure", -1, false);
   }

   /**
    * Exception is thrown when the source(file context) is in a wrong format when parsing
    * InputSource to XMLReader (private function extractAckData)
    */
   @Test(expected = GeneralMessageLevelTypeConversionException.class)
   public void testHandleEventWithMalFormedContent() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException, IOException, SAXException
   {
      String TEST_FILE_CONTENT = "UploadTransactionResponse xmlns=\"https://www.shafafiya.org/v2/\""
            + "<UploadTransactionResult>0</UploadTransactionResult></UploadTransactionResponse>";

      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers)
            .payload(TEST_FILE_CONTENT)
            .payloadType(TEST_FILE_CONTENT.getClass())
            .typeConverters(new StringToSAXSourceTypeConverter())
            .build();

      haadAcknowledgmentReceivedStep.handleEvent(new AcknowledgmentReceivedEvent(ackMessageContext));
   }
   
   /**
    * Exception is thrown when unsupported transaction is received.
    */
   @Test(expected = IllegalArgumentException.class)
   public void testHandleEventWithUnspportedTransaction() throws OpenEngineException, InterruptedException
   
   {
      AddDRGToEClaimResponse response = new https.www_shafafiya_org.v2.ObjectFactory().createAddDRGToEClaimResponse();
      response.setErrorMessage("");
      JAXBElement<AddDRGToEClaimResponse> element = new JAXBElement<AddDRGToEClaimResponse>(new QName(
            HaadSchemaConstants.NAMESPACE_SHAFAFIYA, AddDRGToEClaimResponse.class.getSimpleName()), AddDRGToEClaimResponse.class,
            response);
      AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers)
            .payload(element)
            .payloadType(element.getClass())
            .build();

      haadAcknowledgmentReceivedStep.handleEvent(new AcknowledgmentReceivedEvent(ackMessageContext));
   }
}
