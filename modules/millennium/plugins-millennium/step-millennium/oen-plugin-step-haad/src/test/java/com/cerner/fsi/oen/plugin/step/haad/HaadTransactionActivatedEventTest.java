package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;

/**
 * Unit test for {@link HaadTransactionActivatedEvent}
 * 
 * @author [System Integration]
 */
public class HaadTransactionActivatedEventTest implements HaadMessageHeaderConstants
{

   private HaadTransactionActivatedEvent haadTransactionActivatedEvent;
   private OenContext oenContext = OenContextTestHelper.getOenContext();
   private FlowMessageContext messageContext;

   /**
    * Tests constructor with oenContext
    * {@link HaadTransactionActivatedEvent#HaadTransactionActivatedEvent(OenContext)}
    */
   @Test
   public void testConstructorOenContext()
   {
      haadTransactionActivatedEvent = new HaadTransactionActivatedEvent(oenContext);
      assertEquals(oenContext, haadTransactionActivatedEvent.getOenContext());
   }

   /**
    * Tests constructor with FlowMessageContext
    * {@link HaadTransactionActivatedEvent#HaadTransactionActivatedEvent(FlowMessageContext)}
    */
   @Test
   public void testConstructorFlowMessageContext()
   {
      messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      haadTransactionActivatedEvent = new HaadTransactionActivatedEvent(messageContext);
      assertEquals(messageContext, haadTransactionActivatedEvent.getMessageContext());
   }

   /**
    * Tests compareSubscriptionsProperties
    * {@link HaadTransactionActivatedEvent#compareSubscriptionProperties(com.cerner.fsi.oen.subscription.SubscribableEvent)}
    */
   @Test
   public void testCompareSubscriptionProperties()
   {
      HaadTransactionActivatedEvent subscriber = new HaadTransactionActivatedEvent(oenContext);
      HaadTransactionActivatedEvent haadTransasctionActivatedEventsubscription = new HaadTransactionActivatedEvent(oenContext);
      HaadFilterEvent haadFilterEventSubscription = new HaadFilterEvent(oenContext);

      assertTrue(subscriber.compareSubscriptionProperties(haadTransasctionActivatedEventsubscription));
      assertFalse(subscriber.compareSubscriptionProperties(haadFilterEventSubscription));
   }

}
