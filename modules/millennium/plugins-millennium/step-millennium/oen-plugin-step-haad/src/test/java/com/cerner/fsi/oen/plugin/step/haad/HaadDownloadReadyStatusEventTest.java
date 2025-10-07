package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;

/**
 * Unit test for {@link HaadDownloadReadyStatusEvent}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadDownloadReadyStatusEventTest implements HaadMessageHeaderConstants
{
   private HaadDownloadReadyStatusEvent haadDownloadReadyStatusEvent;
   private FlowMessageContext messageContext;
   private final String testFileId = "test Id";

   /**
    * Testing {@link HaadDownloadReadyStatusEvent#HaadDownloadReadyStatusEvent(FlowMessageContext, String)}
    * and {@link HaadDownloadReadyStatusEvent#getFileId()}
    */
   @Test
   public void testConstructorWithFlowContextMessageAndFileId()
   {
      messageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      haadDownloadReadyStatusEvent = new HaadDownloadReadyStatusEvent(messageContext, testFileId);

      assertEquals(testFileId, haadDownloadReadyStatusEvent.getFileId());
      assertEquals(testFileId, messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID));
   }

   /**
    * Testing {@link HaadDownloadReadyStatusEvent#HaadDownloadReadyStatusEvent(OenContext)}
    */
   @Test
   public void testConstructorWithOenContext()
   {
      OenContext oenContext = OenContextTestHelper.getOenContext();
      haadDownloadReadyStatusEvent = new HaadDownloadReadyStatusEvent(oenContext);

      assertEquals(oenContext, haadDownloadReadyStatusEvent.getOenContext());
   }

}
