package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.internal.matchers.CapturingMatcher;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextCallback;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.haad.broker.HaadTransactionBroker;
import com.cerner.fsi.oen.plugin.step.haad.broker.HaadTransactionBrokerImpl;

/**
 * Unit test for {@link HaadActivateTransactionStep}
 * 
 * @author [System Integration]
 */
public class HaadActivateTransactionStepTest implements HaadMessageHeaderConstants
{
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private CapturingMatcher<HaadTransactionActivatedEvent> eventCapturingMatcher = new CapturingMatcher<HaadTransactionActivatedEvent>();

   private OenContext oenContext = OenContextTestHelper.getOenContext();
   private HaadTransactionBroker haadTransactionBroker;

   private HaadActivateTransactionStep haadActivateTransactionStep;
   private FlowMessageContext messageContext;
   private ProcessTestEvent event;
   private ProcessTestEvent spyEvent;

   private String test_accountName = "test log in";
   private String test_facilityID = "test facility id";

   @Before
   public void setUp() throws Exception
   {
      haadActivateTransactionStep = new HaadActivateTransactionStep();
      haadTransactionBroker = new HaadTransactionBrokerImpl();

      headers.put(MESSAGE_HEADER_HAAD_REQUEST_LOGIN, test_accountName);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID, test_facilityID);

      messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers).build();
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "POLLING");

      event = new ProcessTestEvent(messageContext);

      spyEvent = getTestEvent(event);

      Mockito.when(spyEvent.getOenContext()).thenReturn(oenContext);
      oenContext.setObject("haadTransactionBroker", haadTransactionBroker);
   }

   @After
   public void tearDown() throws Exception
   {
      headers.clear();
      eventCapturingMatcher.getAllValues().clear();
   }

   /**
    * Testing true path where event is submitted and callback was called.
    */
   @Test
   public void testHaadActivateTransactionStepHandleEventAddTransactionTrue() throws OpenEngineException, InterruptedException
   {

      haadActivateTransactionStep.handleEvent(spyEvent);

      Mockito.verify(haadActivateTransactionStep.getStepManager(spyEvent)).submitEvent(Mockito.argThat(eventCapturingMatcher));

      assertEquals(messageContext, eventCapturingMatcher.getLastValue().getMessageContext());

      // verify that transaction is added and open
      assertFalse(haadTransactionBroker.addTransaction(test_accountName, test_facilityID));

      // call the callback
      messageContext.markProcessed();
      
      // verify that transaction is closed by trying to add same transaction
      assertTrue(haadTransactionBroker.addTransaction(test_accountName, test_facilityID));
   }

   /**
    * Testing false path where event is not submitted.
    */
   @Test
   public void testHaadActivateTransactionStepHandleEventAddTransactionFalse() throws OpenEngineException, InterruptedException
   {
      // add transaction prior to handling event to trigger false path.
      haadTransactionBroker.addTransaction(test_accountName, test_facilityID);

      haadActivateTransactionStep.handleEvent(spyEvent);

      Mockito.verify(haadActivateTransactionStep.getStepManager(spyEvent), Mockito.never()).submitEvent(
            (OpenEngineEvent) Mockito.any(HaadTransactionActivatedEvent.class));
   }

   /**
    * Testing condition where MessageContext is skipped and step returns with no further action
    */
   @Test
   public void testHaadActivateTransactionStepHandleEventMessageContextSkipped() throws OpenEngineException, InterruptedException
   {
      FlowMessageContext spyContext = Mockito.spy(messageContext);
      Mockito.when(spyContext.isSkipped()).thenReturn(true);

      event = new ProcessTestEvent(spyContext);

      haadActivateTransactionStep.handleEvent(event);

      Mockito.verify(spyContext, Mockito.never()).addMessageContextCallback(Mockito.any(MessageContextCallback.class));
   }
   
   /**
    * Testing condition where transaction status is not "POLLING" returns with no further action
    */
   @Test
   public void testHaadActivateTransactionStepHandleEventStatusNotPolling() throws OpenEngineException, InterruptedException
   {
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "UPLOADED");
      FlowMessageContext spyContext = Mockito.spy(messageContext);

      event = new ProcessTestEvent(spyContext);

      haadActivateTransactionStep.handleEvent(event);

      Mockito.verify(spyContext, Mockito.never()).addMessageContextCallback(Mockito.any(MessageContextCallback.class));
   }

   private ProcessTestEvent getTestEvent(ProcessTestEvent processTestEvent)
   {
      processTestEvent = Mockito.spy(processTestEvent);
      return processTestEvent;
   }
}
