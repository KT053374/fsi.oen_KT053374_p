package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;

/**
 * Unit test for {@link HaadNonacknowledgmentReceivedException}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadNonacknowledgementReceivedExceptionTest
{
   private OenContext oenContext = OenContextTestHelper.getOenContext();;
   private HaadNonacknowledgmentReceivedException haadNonacknowledgmentReceivedException;
   private final Integer TEST_RESULT_CODE = 0;
   private final String TEST_DISPOSITION = "Test Disposition";
   private final String TEST_MESSAGE = "Test message";
   private AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().build();
   private Exception exception = new Exception();

   // Constructors
   @Test
   public void testConstructorWithException()
   {
      ackMessageContext = new MessageContextTestHelper.SourceAckMessageContextBuilder().build();

      haadNonacknowledgmentReceivedException = new HaadNonacknowledgmentReceivedException(exception, ackMessageContext,
            TEST_RESULT_CODE, TEST_DISPOSITION);

      assertEquals(exception, haadNonacknowledgmentReceivedException.getCause());
      assertEquals(ackMessageContext, haadNonacknowledgmentReceivedException.getMessageContext());
      assertEquals(TEST_RESULT_CODE, haadNonacknowledgmentReceivedException.getResultCode());
      assertEquals(TEST_DISPOSITION, haadNonacknowledgmentReceivedException.getDisposition());
   }

   @Test
   public void testConstructorWithOenConext()
   {
      haadNonacknowledgmentReceivedException = new HaadNonacknowledgmentReceivedException(oenContext);

      assertNull(haadNonacknowledgmentReceivedException.getResultCode());
      assertNull(haadNonacknowledgmentReceivedException.getDisposition());
   }

   @Test
   public void testConstructorWithMessageAndAckMessageContext()
   {
      haadNonacknowledgmentReceivedException = new HaadNonacknowledgmentReceivedException(TEST_MESSAGE, ackMessageContext,
            TEST_RESULT_CODE, TEST_DISPOSITION);

      String returnedErrorMessage = "[" + TEST_RESULT_CODE + ": " + TEST_MESSAGE + "]";
      assertEquals(TEST_RESULT_CODE, haadNonacknowledgmentReceivedException.getResultCode());
      assertEquals(TEST_DISPOSITION, haadNonacknowledgmentReceivedException.getDisposition());
      assertEquals(returnedErrorMessage, haadNonacknowledgmentReceivedException.getLocalizedMessage());
      assertEquals(ackMessageContext, haadNonacknowledgmentReceivedException.getMessageContext());
   }

   @Test
   public void testCompareSubscriptionProperties()
   {
      oenContext = OenContextTestHelper.getOenContext();

      HaadAcknowledgmentReceivedEvent subscriber = new HaadAcknowledgmentReceivedEvent(oenContext);
      HaadAcknowledgmentReceivedEvent subscription = new HaadAcknowledgmentReceivedEvent(oenContext);

      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      // result code
      subscriber.setResultCode(1);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      subscription.setResultCode(2);
      assertFalse(subscriber.compareSubscriptionProperties(subscription));

      subscription.setResultCode(1);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      // disposition
      subscriber.setDisposition("success");
      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      subscription.setDisposition("failure");
      assertFalse(subscriber.compareSubscriptionProperties(subscription));

      subscription.setDisposition("success");
      assertTrue(subscriber.compareSubscriptionProperties(subscription));
   }

   // Mutators
   @Test
   public void testSetters()
   {
      haadNonacknowledgmentReceivedException = new HaadNonacknowledgmentReceivedException(oenContext);

      assertNull(haadNonacknowledgmentReceivedException.getResultCode());
      assertNull(haadNonacknowledgmentReceivedException.getDisposition());

      haadNonacknowledgmentReceivedException.setResultCode(TEST_RESULT_CODE);
      haadNonacknowledgmentReceivedException.setDisposition(TEST_DISPOSITION);

      assertEquals(TEST_RESULT_CODE, haadNonacknowledgmentReceivedException.getResultCode());
      assertEquals(TEST_DISPOSITION, haadNonacknowledgmentReceivedException.getDisposition());
   }
}
