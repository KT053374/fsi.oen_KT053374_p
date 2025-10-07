package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;

/**
 * Unit test for {@link HaadFilterEvent}
 * 
 * @author [System Integration]
 */
public class HaadFilterEventTest implements HaadMessageHeaderConstants
{
   private HaadFilterEvent haadFilterEvent;
   private OenContext oenContext = OenContextTestHelper.getOenContext();
   private FlowMessageContext messageContext;
   private final String filterValue = "test transaction status";

   /**
    * Tests constructor with OenContext and mutator
    * {@link HaadFilterEvent#HaadFilterEvent(OenContext)} {@link HaadFilterEvent#setState(String)}
    */
   @Test
   public void testConstructorOenContext()
   {
      haadFilterEvent = new HaadFilterEvent(oenContext);

      assertNull(haadFilterEvent.getFilterName());

      haadFilterEvent.setFilterName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);

      assertEquals(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, haadFilterEvent.getFilterName());
      
      assertNull(haadFilterEvent.getFilterValue());
      
      haadFilterEvent.setFilterValue(filterValue);
      
      assertEquals(filterValue, haadFilterEvent.getFilterValue());

   }

   /**
    * Tests constructor with FlowMessageContext and accessor
    * {@link HaadFilterEvent#HaadFilterEvent(FlowMessageContext)} {@link HaadFilterEvent#getState()}
    */
   @Test
   public void testConstructorFlowMessageContext()
   {
      messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      messageContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, filterValue);
      haadFilterEvent = new HaadFilterEvent(messageContext, MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, filterValue);

      assertEquals(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS, haadFilterEvent.getFilterName());
      assertEquals(filterValue, haadFilterEvent.getFilterValue());
   }

   /**
    * Tests compareSubscriptionProperties by changing values in context.
    * {@link HaadFilterEvent#compareSubscriptionProperties(com.cerner.fsi.oen.subscription.SubscribableEvent)}
    */
   @Test
   public void testCompareSubscriptionProperties()
   {
      HaadFilterEvent subscriber = new HaadFilterEvent(oenContext);
      HaadFilterEvent subscription = new HaadFilterEvent(oenContext);

      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      // filterName
      subscriber.setFilterName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      subscription.setFilterName("different.filter.name");
      assertFalse(subscriber.compareSubscriptionProperties(subscription));

      subscription.setFilterName(MESSAGE_HEADER_HAAD_TRANSACTION_STATUS);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));
      
      // filterValue
      subscriber.setFilterValue(filterValue);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));
      
      subscription.setFilterValue("different filter value");
      assertFalse(subscriber.compareSubscriptionProperties(subscription));
      
      subscription.setFilterValue(filterValue);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));
   }

}
