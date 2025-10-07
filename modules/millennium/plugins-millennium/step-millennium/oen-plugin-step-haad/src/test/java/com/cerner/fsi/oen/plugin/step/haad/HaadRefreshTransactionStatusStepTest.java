package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.common.servicelocator.ServiceProviderRegistrar;
import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.system.code.Code;

/**
 * Unit test for {@link HaadRefreshTransactionStatusStep}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadRefreshTransactionStatusStepTest
{
   @Mock
   private static SiHaadTransactionDBManager MOCK_SI_HAAD_TRANSACTION_MANAGER;
   
   @Mock
   private Code statusCode;
   
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private HaadRefreshTransactionStatusStep haadRefreshTransactionStatusStep;
   private final String statusCodeCDF = "something";
   private final long testSiHaadTransactionId = 10000;

   @Before
   public void setUp()
   {
      MockitoAnnotations.initMocks(this);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID, ((Number) testSiHaadTransactionId).doubleValue());
      haadRefreshTransactionStatusStep = new HaadRefreshTransactionStatusStep();
      ServiceProviderRegistrar.getRegistrar()
            .bind(SiHaadTransactionDBManager.class)
            .toMockInstance(MOCK_SI_HAAD_TRANSACTION_MANAGER);
   }

   @After
   public void tearDown()
   {
      ServiceProviderRegistrar.getRegistrar().clearRuntimeBinding(SiHaadTransactionDBManager.class);
      headers.clear();
   }

   /**
    * Tests/verifies call to dataaccess and header update with MessageLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventMessageLevelEvent() throws OpenEngineException, InterruptedException
   {
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      setUpMockAndVerifyEmptyTransactionInHeader(event.getMessageContext());

      haadRefreshTransactionStatusStep.handleEvent(event);

      verifyDataAccessCallAndHeaderUpdate(event.getMessageContext());
   }

   /**
    * Tests/verifies call to dataaccess and header update with ProcessLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventProcessLevelEvent() throws OpenEngineException, InterruptedException
   {
      final FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .build();

      ProcessTestEvent event = new ProcessTestEvent(flowMessageContext);

      setUpMockAndVerifyEmptyTransactionInHeader(event.getMessageContext());

      haadRefreshTransactionStatusStep.handleEvent(event);

      verifyDataAccessCallAndHeaderUpdate(event.getMessageContext());
   }

   // Setting up mock behavior for SiHaadTransactionDBManager and verifying precondition of header.
   private void setUpMockAndVerifyEmptyTransactionInHeader(MessageContext context)
   {
      Mockito.when(statusCode.getMeaning()).thenReturn(statusCodeCDF);
      SiHaadTransaction transaction = new SiHaadTransaction.Builder().siHaadTransactionId(testSiHaadTransactionId).statusCode(statusCode).build();

      Mockito.when(MOCK_SI_HAAD_TRANSACTION_MANAGER.retrieveSiHaadTransaction(testSiHaadTransactionId)).thenReturn(
            transaction);

      // verify header does not have transaction status yet
      assertEquals(null, (String) context.getMessageHeaders()
            .get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_STATUS));
   }

   // Verifying retrieveCurrentTransaction call, and header update.
   private void verifyDataAccessCallAndHeaderUpdate(MessageContext context)
   {
      // verify call to dataaccess was made
      Mockito.verify(MOCK_SI_HAAD_TRANSACTION_MANAGER).retrieveSiHaadTransaction(testSiHaadTransactionId);

      // verify that header was updated
      assertEquals(
            statusCodeCDF,
            (String) context.getMessageExchange()
                  .getMessageHeaders()
                  .get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_STATUS));
   }

}
