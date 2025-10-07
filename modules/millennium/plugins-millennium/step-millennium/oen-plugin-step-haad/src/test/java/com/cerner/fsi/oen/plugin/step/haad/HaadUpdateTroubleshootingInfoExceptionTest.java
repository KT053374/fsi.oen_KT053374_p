
package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;

public class HaadUpdateTroubleshootingInfoExceptionTest
{
   private final OenContext oenContext = OenContextTestHelper.getOenContext();
   private final String message = "test exception message";
   private final FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
   private final Exception exception = Mockito.mock(Exception.class);
   private HaadUpdateTroubleshootingInfoException haadUpdateTroubleshootinInfoException;

   /**
    * Tests constructor with OenContext
    * {@link HaadUpdateTroubleshootingInfoException#HaadUpdateTroubleshootinInfoException(OenContext)}
    */
   @Test
   public void testConstructorWithOenContext()
   {
      haadUpdateTroubleshootinInfoException = new HaadUpdateTroubleshootingInfoException(oenContext);

      Assert.assertEquals(oenContext, haadUpdateTroubleshootinInfoException.getOenContext());
      Assert.assertNull(haadUpdateTroubleshootinInfoException.getMessage());
      Assert.assertNull(haadUpdateTroubleshootinInfoException.getMessageContext());
      Assert.assertNull(haadUpdateTroubleshootinInfoException.getCause());
   }

   /**
    * Tests constructor with FlowMessageContext
    * {@link HaadUpdateTroubleshootingInfoException#HaadUpdateTroubleshootinInfoException(FlowMessageContext)}
    */
   @Test
   public void testConstructorWithFlowMessageContext()
   {
      haadUpdateTroubleshootinInfoException = new HaadUpdateTroubleshootingInfoException(messageContext);
      
      Assert.assertNull(haadUpdateTroubleshootinInfoException.getMessage());
      Assert.assertEquals(messageContext, haadUpdateTroubleshootinInfoException.getMessageContext());
      Assert.assertNull(haadUpdateTroubleshootinInfoException.getCause());
   }

   /**
    * Tests constructor with message and FlowMessagecontext
    * {@link HaadUpdateTroubleshootingInfoException#HaadUpdateTroubleshootinInfoException(String, FlowMessageContext)}
    */
   @Test
   public void testConstructorWithMessageAndFlowMessageContext()
   {
      haadUpdateTroubleshootinInfoException = new HaadUpdateTroubleshootingInfoException(message, messageContext);
      
      Assert.assertEquals(message, haadUpdateTroubleshootinInfoException.getMessage());
      Assert.assertEquals(messageContext, haadUpdateTroubleshootinInfoException.getMessageContext());
      Assert.assertNull(haadUpdateTroubleshootinInfoException.getCause());
   }

   /**
    * Tests constructor with Exception and FlowMessageContext
    * {@link HaadUpdateTroubleshootingInfoException#HaadUpdateTroubleshootinInfoException(Exception, FlowMessageContext)}
    */
   @Test
   public void testConstuctorWithExceptionAndFlowMessageContext()
   {
      haadUpdateTroubleshootinInfoException = new HaadUpdateTroubleshootingInfoException(exception, messageContext);

      Assert.assertEquals(messageContext, haadUpdateTroubleshootinInfoException.getMessageContext());
      Assert.assertEquals(exception, haadUpdateTroubleshootinInfoException.getCause());
   }

   /**
    * Tests compareSubscriptionsProperties
    * {@link HaadUpdateTroubleshootingInfoException#compareSubscriptionProperties(com.cerner.fsi.oen.subscription.SubscribableEvent)}
    */
   @Test
   public void testCompareSubscriptionProperties()
   {
      HaadUpdateTroubleshootingInfoException subscriber = new HaadUpdateTroubleshootingInfoException(oenContext);
      haadUpdateTroubleshootinInfoException = new HaadUpdateTroubleshootingInfoException(oenContext);
      HaadFilterEvent haadFilterEventSubscription = new HaadFilterEvent(oenContext);

      assertTrue(subscriber.compareSubscriptionProperties(haadUpdateTroubleshootinInfoException));
      assertFalse(subscriber.compareSubscriptionProperties(haadFilterEventSubscription));
   }
}
