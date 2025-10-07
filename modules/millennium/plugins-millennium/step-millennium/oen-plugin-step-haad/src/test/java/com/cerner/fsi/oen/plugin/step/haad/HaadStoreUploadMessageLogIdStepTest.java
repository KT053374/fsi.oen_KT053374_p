
package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.common.servicelocator.ServiceProviderRegistrar;
import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;

@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadStoreUploadMessageLogIdStepTest
{
   @Mock
   private SiHaadTransactionDBManager MOCK_SI_HAAD_TRANSACTION_MANAGER;
   
   @Captor
   private ArgumentCaptor<SiHaadTransaction> siHaadTransactionCapturer;
   
   @Captor
   private ArgumentCaptor<HaadUpdateTroubleshootingInfoException> exceptionCapturingMatcher;
   
   private final static String domain = "provide";
   
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private HaadStoreUploadMessageLogIdStep haadStoreUploadMessageLogIdStep;
   
   @Before
   public void setUp()
   {
      MockitoAnnotations.initMocks(this);
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID, 10000);
      headers.put(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 20000);
      haadStoreUploadMessageLogIdStep = new HaadStoreUploadMessageLogIdStep();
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
   public void testHandleEventMessageLevelEventWithBothLogIds() throws OpenEngineException, InterruptedException
   {
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();
      
      ackMessageContext.getAckSubjectMessage().getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 30000);
      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
      
      setUpMockAndVerifyEmptyTransactionInHeader();

      haadStoreUploadMessageLogIdStep.handleEvent(event);

      verifyDataAccessCallAndHeaderUpdate(new Long(30000), new Long(20000));
   }
   
   /**
    * Tests/verifies call to dataaccess and header update with MessageLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventMessageLevelEventWithMessageContextLogId() throws OpenEngineException, InterruptedException
   {
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();
      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
      
      setUpMockAndVerifyEmptyTransactionInHeader();

      haadStoreUploadMessageLogIdStep.handleEvent(event);

      verifyDataAccessCallAndHeaderUpdate(new Long(0), new Long(20000));
   }
   
   /**
    * Tests/verifies call to dataaccess and header update with MessageLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventMessageLevelEventWithAckMessageContextLogId() throws OpenEngineException, InterruptedException
   {
      headers.put(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, null);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers).build();
      
      ackMessageContext.getAckSubjectMessage().getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 30000);
      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
      
      setUpMockAndVerifyEmptyTransactionInHeader();

      haadStoreUploadMessageLogIdStep.handleEvent(event);

      verifyDataAccessCallAndHeaderUpdate(new Long(30000), new Long(0));
   }
   
   /**
    * Tests/verifies call to dataaccess and header update with MessageLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventMessageLevelEventWithNoIds() throws OpenEngineException, InterruptedException
   {
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().build();
      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
      
      setUpMockAndVerifyEmptyTransactionInHeader();

      haadStoreUploadMessageLogIdStep.handleEvent(event);
      
      Mockito.verify(MOCK_SI_HAAD_TRANSACTION_MANAGER, Mockito.never()).updateSiHaadTransaction(Mockito.any(SiHaadTransaction.class));
   }
   
   @Test
   public void testHaadUpdateTroubleshootinInfoException() throws OpenEngineException, InterruptedException
   {
      StepManager mockedStepManager = Mockito.mock(StepManager.class);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();

      ackMessageContext.getAckSubjectMessage().getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 30000);
      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
      
      HaadStoreUploadMessageLogIdStep spyStep = Mockito.spy(haadStoreUploadMessageLogIdStep);
      
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      Mockito.doThrow(Exception.class).when(MOCK_SI_HAAD_TRANSACTION_MANAGER).updateSiHaadTransaction(siHaadTransactionCapturer.capture());

      spyStep.handleEvent(event);
      
      // 3 times for the files being processed, and 1 time for emitting an exception
      verify(spyStep.getStepManager(event)).submitEvent(exceptionCapturingMatcher.capture());
      Assert.assertEquals(MessageContextUtils.getFlowMessage(event.getMessageContext()), exceptionCapturingMatcher.getValue().getMessageContext());
   }
   
   @Test
   public void testNullAckMessageContext() throws OpenEngineException, InterruptedException
   {
      headers.put(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, null);
      
      final DestinationMessageContext destinationMsgContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(headers).build();
      
      destinationMsgContext.getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 30000);
      
      DestinationMessageContext spyContext = Mockito.spy(destinationMsgContext);
            
      Mockito.when(spyContext.getAckMessageContext()).thenReturn(null);
      
      MessageSentEvent event = new MessageSentEvent(spyContext);
      
      setUpMockAndVerifyEmptyTransactionInHeader();

      haadStoreUploadMessageLogIdStep.handleEvent(event);
      
      verifyDataAccessCallAndHeaderUpdate(new Long(30000), new Long(0));
      
   }

   // Setting up mock behavior for SiHaadTransactionDBManager and verifying precondition of header.
   private void setUpMockAndVerifyEmptyTransactionInHeader()
   {
      Mockito.doNothing()
            .when(MOCK_SI_HAAD_TRANSACTION_MANAGER)
            .updateSiHaadTransaction(siHaadTransactionCapturer.capture());
   }

   // Verifying updateHaadTransaction call, and header update.
   private void verifyDataAccessCallAndHeaderUpdate(Long expectedRequestMessageLogId, Long expectedResponseMessageLogId)
   {
      // verify call to dataaccess was made
      Mockito.verify(MOCK_SI_HAAD_TRANSACTION_MANAGER).updateSiHaadTransaction(siHaadTransactionCapturer.getValue());
      
      assertEquals(expectedRequestMessageLogId, (Number) siHaadTransactionCapturer.getValue().getSubmitMsgLogId());
      assertEquals(expectedResponseMessageLogId, (Long) siHaadTransactionCapturer.getValue().getSubmitRespMsgLogId());
   }
}
