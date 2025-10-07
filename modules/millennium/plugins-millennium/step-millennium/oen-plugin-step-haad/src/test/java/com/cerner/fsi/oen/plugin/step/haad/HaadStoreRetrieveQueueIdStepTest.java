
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
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;

@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadStoreRetrieveQueueIdStepTest
{
   @Mock
   private SiHaadTransactionDBManager MOCK_SI_HAAD_TRANSACTION_MANAGER;
   
   @Captor
   private ArgumentCaptor<SiHaadTransaction> siHaadTransactionCapturer;

   @Captor
   private ArgumentCaptor<HaadUpdateTroubleshootingInfoException> exceptionCapturingMatcher;

   private final static String domain = "provide";
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private HaadStoreRetrieveQueueIdStep haadStoreRetrieveQueueIdStep;
   
   @Before
   public void setUp()
   {
      MockitoAnnotations.initMocks(this);
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID, 123456789.0);
      headers.put(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS, new Number[]{987654321.0});
      haadStoreRetrieveQueueIdStep = new HaadStoreRetrieveQueueIdStep();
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

      haadStoreRetrieveQueueIdStep.handleEvent(event);

      verifyDataAccessCallAndHeaderUpdate(event.getMessageContext());
   }
   
   @Test
   public void testHaadUpdateTroubleshootinInfoExceptionNullQueueId() throws OpenEngineException, InterruptedException
   {
      StepManager mockedStepManager = Mockito.mock(StepManager.class);
      headers.put(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS, null);
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      HaadStoreRetrieveQueueIdStep spyStep = Mockito.spy(haadStoreRetrieveQueueIdStep);
      
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);
      
      // 3 times for the files being processed, and 1 time for emitting an exception
      verify(spyStep.getStepManager(event)).submitEvent(exceptionCapturingMatcher.capture());
      Assert.assertEquals(MessageContextUtils.getFlowMessage(event.getMessageContext()), exceptionCapturingMatcher.getValue().getMessageContext());
      Assert.assertEquals("Null or missing QueueId.", exceptionCapturingMatcher.getValue().getMessage());
   }
   
   @Test
   public void testHaadUpdateTroubleshootinInfoExceptionNoQueueId() throws OpenEngineException, InterruptedException
   {
      StepManager mockedStepManager = Mockito.mock(StepManager.class);
      headers.put(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS, new Number[]{});
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      HaadStoreRetrieveQueueIdStep spyStep = Mockito.spy(haadStoreRetrieveQueueIdStep);
      
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);
      
      // 3 times for the files being processed, and 1 time for emitting an exception
      verify(spyStep.getStepManager(event)).submitEvent(exceptionCapturingMatcher.capture());
      Assert.assertEquals(MessageContextUtils.getFlowMessage(event.getMessageContext()), exceptionCapturingMatcher.getValue().getMessageContext());
      Assert.assertEquals("Null or missing QueueId.", exceptionCapturingMatcher.getValue().getMessage());
   }
   
   @Test
   public void testHaadUpdateTroubleshootinInfoExceptionUpdatingTransaction() throws OpenEngineException, InterruptedException
   {
      StepManager mockedStepManager = Mockito.mock(StepManager.class);
      
      final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            headers).build();

      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);

      HaadStoreRetrieveQueueIdStep spyStep = Mockito.spy(haadStoreRetrieveQueueIdStep);
      
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      Mockito.doThrow(Exception.class).when(MOCK_SI_HAAD_TRANSACTION_MANAGER).updateSiHaadTransaction(siHaadTransactionCapturer.capture());

      spyStep.handleEvent(event);
      
      // 3 times for the files being processed, and 1 time for emitting an exception
      verify(spyStep.getStepManager(event)).submitEvent(exceptionCapturingMatcher.capture());
      Assert.assertEquals(MessageContextUtils.getFlowMessage(event.getMessageContext()), exceptionCapturingMatcher.getValue().getMessageContext());
   }

   // Setting up mock behavior for SiHaadTransactionDBManager and verifying precondition of header.
   private void setUpMockAndVerifyEmptyTransactionInHeader(MessageContext context)
   {
      Mockito.doNothing()
            .when(MOCK_SI_HAAD_TRANSACTION_MANAGER)
            .updateSiHaadTransaction(siHaadTransactionCapturer.capture());
   }

   // Verifying updateHaadTransaction call, and header update.
   private void verifyDataAccessCallAndHeaderUpdate(MessageContext context)
   {
      // verify call to dataaccess was made
      Mockito.verify(MOCK_SI_HAAD_TRANSACTION_MANAGER).updateSiHaadTransaction(siHaadTransactionCapturer.getValue());

      long expectedSiHaadTransactionId = ((Number)context.getMessageHeaders().get(
            HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue();
      
      long expectedQueueId = ((Number[])context.getMessageHeaders().get(
            ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
      
      assertEquals(expectedSiHaadTransactionId, siHaadTransactionCapturer.getValue().getSiHaadTransactionId());
      assertEquals(expectedQueueId, siHaadTransactionCapturer.getValue().getRetrieveQueueId());
   }
}
