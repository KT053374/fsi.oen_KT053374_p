package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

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
 * Unit test for {@link HaadAcknowledgmentReceivedEvent}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadAcknowledgmentReceivedEventTest
{

   private HaadAcknowledgmentReceivedEvent event;
   private OenContext oenContext;
   private AckMessageContext ackMessageContext;
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private final String TEST_REQUEST_TYPE = "Test Return Type";
   private final String TEST_DISPOSITION = "Test Disposition";
   private final Integer TEST_RESULTCODE = 0;

   // constructors
   @Test
   public void testConstructorWithOenContext()
   {
      oenContext = OenContextTestHelper.getOenContext();
      event = new HaadAcknowledgmentReceivedEvent(oenContext);
      assertEquals(null, event.getResultCode());
      assertEquals(null, event.getRequestType());
      assertEquals(null, event.getDisposition());
   }

   @Test
   public void testConstructorWithAckMessageContext()
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_TYPE, TEST_REQUEST_TYPE);
      ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(headers).build();
      event = new HaadAcknowledgmentReceivedEvent(ackMessageContext, TEST_RESULTCODE, TEST_DISPOSITION);
      assertEquals(TEST_RESULTCODE, event.getResultCode());
      assertEquals(TEST_DISPOSITION, event.getDisposition());
      assertEquals(TEST_REQUEST_TYPE, event.getRequestType());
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

      // request type
      subscriber.setRequestType(TEST_REQUEST_TYPE);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));

      subscription.setRequestType("different request type");
      assertFalse(subscriber.compareSubscriptionProperties(subscription));

      subscription.setRequestType(TEST_REQUEST_TYPE);
      assertTrue(subscriber.compareSubscriptionProperties(subscription));
   }

   // Mutators
   @Test
   public void testSetters()
   {
      oenContext = OenContextTestHelper.getOenContext();
      event = new HaadAcknowledgmentReceivedEvent(oenContext);

      assertEquals(null, event.getResultCode());
      assertEquals(null, event.getRequestType());
      assertEquals(null, event.getDisposition());

      event.setResultCode(TEST_RESULTCODE);
      event.setRequestType(TEST_REQUEST_TYPE);
      event.setDisposition(TEST_DISPOSITION);

      assertEquals(TEST_RESULTCODE, event.getResultCode());
      assertEquals(TEST_REQUEST_TYPE, event.getRequestType());
      assertEquals(TEST_DISPOSITION, event.getDisposition());
   }
}
