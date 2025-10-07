package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mock;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.system.enterprise.client.DomainCallException;

/**
 * Unit test for {@link HaadSaveDownloadException}
 * 
 * @author [System Integration]
 */
public class HaadSaveDownloadExceptionTest
{
   @Mock
   private DomainCallException exception;
   
   private final OenContext oenContext = OenContextTestHelper.getOenContext();
   private final String message = "test exception message";
   private final FlowMessageContext messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
   
   private HaadSaveDownloadException haadSaveDownloadException;

   /**
    * Tests constructor with OenContext
    * {@link HaadSaveDownloadException#HaadSaveDownloadException(OenContext)}
    */
   @Test
   public void testConstructorWithOenContext()
   {
      haadSaveDownloadException = new HaadSaveDownloadException(oenContext);

      Assert.assertEquals(oenContext, haadSaveDownloadException.getOenContext());
      Assert.assertNull(haadSaveDownloadException.getMessage());
      Assert.assertNull(haadSaveDownloadException.getMessageContext());
      Assert.assertNull(haadSaveDownloadException.getCause());
   }

   /**
    * Tests constructor with FlowMessageContext
    * {@link HaadSaveDownloadException#HaadSaveDownloadException(FlowMessageContext)}
    */
   @Test
   public void testConstructorWithFlowMessageContext()
   {
      haadSaveDownloadException = new HaadSaveDownloadException(messageContext);
      
      Assert.assertNull(haadSaveDownloadException.getMessage());
      Assert.assertEquals(messageContext, haadSaveDownloadException.getMessageContext());
      Assert.assertNull(haadSaveDownloadException.getCause());
   }

   /**
    * Tests constructor with message and FlowMessagecontext
    * {@link HaadSaveDownloadException#HaadSaveDownloadException(String, FlowMessageContext)}
    */
   @Test
   public void testConstructorWithMessageAndFlowMessageContext()
   {
      haadSaveDownloadException = new HaadSaveDownloadException(message, messageContext);
      
      Assert.assertEquals(message, haadSaveDownloadException.getMessage());
      Assert.assertEquals(messageContext, haadSaveDownloadException.getMessageContext());
      Assert.assertNull(haadSaveDownloadException.getCause());
   }

   /**
    * Tests constructor with DomainCallException and FlowMessageContext
    * {@link HaadSaveDownloadException#HaadSaveDownloadException(DomainCallException, FlowMessageContext)}
    */
   @Test
   public void testConstuctorWithExceptionAndFlowMessageContext()
   {
      haadSaveDownloadException = new HaadSaveDownloadException(exception, messageContext);

      Assert.assertEquals(messageContext, haadSaveDownloadException.getMessageContext());
      Assert.assertEquals(exception, haadSaveDownloadException.getCause());
   }

   /**
    * Tests compareSubscriptionsProperties
    * {@link HaadSaveDownloadException#compareSubscriptionProperties(com.cerner.fsi.oen.subscription.SubscribableEvent)}
    */
   @Test
   public void testCompareSubscriptionProperties()
   {
      HaadSaveDownloadException subscriber = new HaadSaveDownloadException(oenContext);
      haadSaveDownloadException = new HaadSaveDownloadException(oenContext);
      HaadFilterEvent haadFilterEventSubscription = new HaadFilterEvent(oenContext);

      assertTrue(subscriber.compareSubscriptionProperties(haadSaveDownloadException));
      assertFalse(subscriber.compareSubscriptionProperties(haadFilterEventSubscription));
   }
}
