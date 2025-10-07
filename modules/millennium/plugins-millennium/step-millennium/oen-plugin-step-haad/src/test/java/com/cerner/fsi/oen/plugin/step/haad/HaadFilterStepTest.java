package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.step.StepManager;

/**
 * Unit test for HaadFilterStep
 * 
 * @author [System Integration]
 */
public class HaadFilterStepTest implements HaadMessageHeaderConstants
{
   @Mock
   private StepManager stepManager;

   @Mock
   private OenContext oenContext;
   
   @Captor
   private ArgumentCaptor<HaadFilterEvent> eventCapturingMatcher;
   
   private FlowMessageContext messageContext;
   private HaadFilterStep haadFilterStep = new HaadFilterStep();
   private List<String> filterValue = new ArrayList<String>();
   private ProcessTestEvent event;
   private ProcessTestEvent spyEvent;

   @Before
   public void setUp() throws InterruptedException
   {
      MockitoAnnotations.initMocks(this);
      messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "test transaction status");
      event = new ProcessTestEvent(messageContext);
      spyEvent = Mockito.spy(event);

      Mockito.when(spyEvent.getOenContext()).thenReturn(oenContext);
      Mockito.when(haadFilterStep.getStepManager(spyEvent)).thenReturn(stepManager);
      Mockito.doNothing().when(stepManager).submitEvent((OpenEngineEvent) Mockito.any());
   }

   @After
   public void tearDown() throws Exception
   {
      filterValue.clear();
      Mockito.reset(stepManager);
   }

   /**
    * Testing with matching status by verifying event being emitted.
    */
   @Test
   public void testHaadFilterStepEventEmittedExactMatchHeaderValue() throws OpenEngineException, InterruptedException
   {
      filterValue.add("test transaction status");
      haadFilterStep.setFilterValues(filterValue);

      haadFilterStep.setHeaderName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent)).submitEvent(eventCapturingMatcher.capture());
      assertEquals(messageContext, eventCapturingMatcher.getValue().getMessageContext());
   }
   
   /**
    * Testing with case insensitive matching status by verifying event being emitted.
    */
   @Test
   public void testHaadFilterStepEventEmittedMatchWithCaseInsensitive() throws OpenEngineException, InterruptedException
   {
      filterValue.add("Test Transaction Status");
      haadFilterStep.setFilterValues(filterValue);

      haadFilterStep.setHeaderName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent)).submitEvent(eventCapturingMatcher.capture());
      assertEquals(messageContext, eventCapturingMatcher.getValue().getMessageContext());
   }

   /**
    * Testing event not being emitted when
    *    1. no headerName
    *    2. null headerValue
    *    3. null filterValues
    *    3. empty headerValue
    *    4. no matching headerValue
    */
   @Test
   public void testHaadFilterStepNoEventEmitted() throws OpenEngineException, InterruptedException
   {
      // no headerName
      spyEvent.getMessageContext().getMessageExchange().getMessageHeaders().clearAll();
      
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent), Mockito.never()).submitEvent(Mockito.any(HaadFilterEvent.class));
      
      Mockito.reset(stepManager);
      
      // null headerValue
      haadFilterStep.setHeaderName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent), Mockito.never()).submitEvent(Mockito.any(HaadFilterEvent.class));
     
      Mockito.reset(stepManager);
      
      // null filterValues
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "test transaction status");
      haadFilterStep.setHeaderName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent), Mockito.never()).submitEvent(Mockito.any(HaadFilterEvent.class));
     
      Mockito.reset(stepManager);

      filterValue.add("test none matching status");
      haadFilterStep.setFilterValues(filterValue);
      // empty headerValue
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "");
      haadFilterStep.setHeaderName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent), Mockito.never()).submitEvent(Mockito.any(HaadFilterEvent.class));
     
      Mockito.reset(stepManager);
      
      // no matching headerValue
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, "test transaction status");
      haadFilterStep.setHeaderName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      
      haadFilterStep.handleEvent(spyEvent);
      Mockito.verify(haadFilterStep.getStepManager(spyEvent), Mockito.never()).submitEvent(Mockito.any(HaadFilterEvent.class));
   }
   
   /**
    * Testing short circuiting when message context is marked as skipped.
    */
   @Test
   public void testSkippedMessageContext() throws InterruptedException, OpenEngineException
   {
      messageContext.skip();
      spyEvent = Mockito.spy(event);
      
      haadFilterStep.handleEvent(spyEvent);
      
      Mockito.verify(haadFilterStep.getStepManager(spyEvent), Mockito.never()).submitEvent(eventCapturingMatcher.capture());
   }
}
