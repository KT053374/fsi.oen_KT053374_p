
package com.cerner.fsi.oen.plugin.step.core.message;

import org.junit.*;
import org.mockito.Mockito;

import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;

public class DeferMessageStepTest
{
   private DeferMessageStep testStep;
   private Long testDeferTime = (long) 100000;

   @Before
   public void setUp() throws Exception
   {
      testStep = new DeferMessageStep();
   }

   @After
   public void tearDown() throws Exception
   {
   }

   @Test
   public void testHandleEventWithProcessLevelEvent()
   {
      SourceMessageContext context = new MessageContextTestHelper.SourceMessageContextBuilder().build();

      SourceMessageContext spyContext = Mockito.spy(context);

      FlowMessageContext messageContext= new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(spyContext).build();
      
      ProcessTestEvent event = new ProcessTestEvent(messageContext);
      
      testStep.setDeferTime(testDeferTime);
      
      Assert.assertNull(spyContext.getDeferTime());
      Assert.assertFalse(spyContext.isDeferred());
      
      testStep.handleEvent(event);
      
      Assert.assertEquals(testDeferTime, spyContext.getDeferTime());
      Assert.assertTrue(spyContext.isDeferred());
      Mockito.verify(spyContext).defer(testDeferTime);
   }
   
   @Test
   @Ignore
   public void testHandleEventWithMessageLevelEvent()
   {
      SourceMessageContext context = new MessageContextTestHelper.SourceMessageContextBuilder().build();

      SourceMessageContext spyContext = Mockito.spy(context);

      AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().sourceMessage(spyContext).build();
      
      AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
      
      testStep.setDeferTime(testDeferTime);
      
      Assert.assertNull(spyContext.getDeferTime());
      Assert.assertFalse(spyContext.isDeferred());
      
      testStep.handleEvent(event);
      
      Assert.assertEquals(testDeferTime, spyContext.getDeferTime());
      Assert.assertTrue(spyContext.isDeferred());
      Mockito.verify(spyContext).defer(testDeferTime);
   }
   
   @Test
   public void testGetAndSetDeferTime()
   {
      // verify default defer time 10 seconds
      Assert.assertEquals(new Long(10000), testStep.getDeferTime());
      
      // set defer time to 5 seconds and verify it has been set
      testStep.setDeferTime(new Long(5000));
      Assert.assertEquals(new Long(5000), testStep.getDeferTime());
      
      // set system property to 15 seconds
      System.setProperty("com.cerner.fsi.oen.plugin.step.core.message.DeferMessageStep.deferTime", "15000");
      
      // try setting defer time back to 10 seconds, and verify it has been set to 15 seconds
      testStep.setDeferTime(new Long(10000));
      Assert.assertEquals(new Long(15000), testStep.getDeferTime());
      
   }
   

}
