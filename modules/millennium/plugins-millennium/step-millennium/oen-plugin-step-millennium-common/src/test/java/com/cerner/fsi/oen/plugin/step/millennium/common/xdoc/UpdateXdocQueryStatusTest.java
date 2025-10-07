package com.cerner.fsi.oen.plugin.step.millennium.common.xdoc;

import static org.mockito.Mockito.doReturn;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.internal.matchers.CapturingMatcher;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.common.dataaccess.SiQueryPersonReltnAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiQueryPersonReltn;
import com.cerner.fsi.oen.common.header.millennium.MillenniumXdocMessageHeaderConstants;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageReceivedEvent;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-millennium-common-test.xml")
public class UpdateXdocQueryStatusTest implements MillenniumXdocMessageHeaderConstants, AuditMessageHeaderConstants
{
   private static String authority = "surround.ip.devcerner.net";
   private UpdateXdocQueryStatusStep updateXdocQueryStatusStep;

   private SiQueryPersonReltnAccessManager mockSiQueryPersonReltnAccessManager = Mockito.mock(SiQueryPersonReltnAccessManager.class);
   private CapturingMatcher<SiQueryPersonReltn> capturingMatcher = new CapturingMatcher<SiQueryPersonReltn>();

   Map<String, Object> destinationHeaders = new HashMap<String, Object>();
   Map<String, Object> acknowledgmentHeaders = new HashMap<String, Object>();

   @BeforeClass
   public static void beforeClass()
   {
      MockManager.addDomain(authority, "FSIAUTOTESTUSER");
      MockManager.createMockSubject();
      MockManager.setPrimaryDomain(authority);
   }

   @AfterClass
   public static void afterClass()
   {
      MockManager.clearDomains();
   }

   @Before
   public void setUp()
   {
      destinationHeaders.put(MESSAGE_HEADER_CHILD_XDOC_QUERY_PERSON_RELTN_ID, 12345L);
      destinationHeaders.put(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 11111L);

      acknowledgmentHeaders.put(MESSAGE_HEADER_CHILD_XDOC_QUERY_PERSON_RELTN_ID, 12345L);
      acknowledgmentHeaders.put(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, 22222L);

      updateXdocQueryStatusStep = Mockito.spy(new UpdateXdocQueryStatusStep());
      Assert.assertNotNull(updateXdocQueryStatusStep);

      doReturn(mockSiQueryPersonReltnAccessManager).when(updateXdocQueryStatusStep).getSiQueryPersonReltnAccessManager(authority);
      Mockito.when(mockSiQueryPersonReltnAccessManager.updateSiQueryPersonReltn(Mockito.argThat(capturingMatcher))).thenReturn(
            1234567L);
   }

   @After
   public void tearDown()
   {
      destinationHeaders.clear();
      acknowledgmentHeaders.clear();
   }

   @Test
   public void testMessageContext_ChildXdocHeaderNull() throws OpenEngineException, InterruptedException
   {
      destinationHeaders.remove(MESSAGE_HEADER_CHILD_XDOC_QUERY_PERSON_RELTN_ID);
      DestinationMessageContext sentMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders).build();
      updateXdocQueryStatusStep.handle(new MessageSentEvent(sentMessageContext));

      List<SiQueryPersonReltn> siQueryPersonReltns = capturingMatcher.getAllValues();
      Assert.assertTrue(siQueryPersonReltns.isEmpty());
   }

   @Test
   public void testMessageContext_ChildXdocHeaderZero() throws OpenEngineException, InterruptedException
   {
      destinationHeaders.put(MESSAGE_HEADER_CHILD_XDOC_QUERY_PERSON_RELTN_ID, 0);
      DestinationMessageContext sentMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders).build();
      updateXdocQueryStatusStep.handle(new MessageSentEvent(sentMessageContext));

      List<SiQueryPersonReltn> siQueryPersonReltns = capturingMatcher.getAllValues();
      Assert.assertTrue(siQueryPersonReltns.isEmpty());
   }

   @Test
   public void testAcknowledgableMessageContext_NoMessageLog() throws OpenEngineException, InterruptedException
   {
      destinationHeaders.remove(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
      DestinationMessageContext destinationMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders)
            .build();
      updateXdocQueryStatusStep.handle(new MessageSentEvent(destinationMessageContext));

      List<SiQueryPersonReltn> siQueryPersonReltns = capturingMatcher.getAllValues();
      Assert.assertTrue(siQueryPersonReltns.isEmpty());

      SourceMessageContext sourceMessageContext = new MessageContextTestHelper.SourceMessageContextBuilder().headers(
            destinationHeaders).build();
      updateXdocQueryStatusStep.handle(new MessageReceivedEvent(sourceMessageContext));

      siQueryPersonReltns = capturingMatcher.getAllValues();
      Assert.assertTrue(siQueryPersonReltns.isEmpty());
   }

   @Test
   public void testAckMessageContext_NoMessageLog() throws OpenEngineException, InterruptedException
   {
      acknowledgmentHeaders.remove(MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
      AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            acknowledgmentHeaders).build();
      updateXdocQueryStatusStep.handle(new AcknowledgmentReceivedEvent(ackMessageContext));

      List<SiQueryPersonReltn> siQueryPersonReltns = capturingMatcher.getAllValues();
      Assert.assertTrue(siQueryPersonReltns.isEmpty());

      ackMessageContext = new MessageContextTestHelper.SourceAckMessageContextBuilder().headers(acknowledgmentHeaders).build();
      updateXdocQueryStatusStep.handle(new AcknowledgmentReceivedEvent(ackMessageContext));

      siQueryPersonReltns = capturingMatcher.getAllValues();
      Assert.assertTrue(siQueryPersonReltns.isEmpty());
   }
   
   @Test
   public void testAckMessageContext_MessageLog() throws OpenEngineException, InterruptedException
   {
      SourceMessageContext sourceMessageContext = new MessageContextTestHelper.SourceMessageContextBuilder().headers(destinationHeaders).build();
      
      AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            acknowledgmentHeaders).sourceMessage(sourceMessageContext).build();
      
      updateXdocQueryStatusStep.handle(new AcknowledgmentReceivedEvent(ackMessageContext));

      assertLogIds(11111L, 22222L);
   }

   @Test
   public void testDestinationMessageContext_MessageLog() throws OpenEngineException, InterruptedException
   {
      DestinationMessageContext destinationMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders)
            .build();
      updateXdocQueryStatusStep.handle(new MessageSentEvent(destinationMessageContext));

      assertLogIds(11111L, 0L);
   }

   @Test
   public void testSourceMessageContext_MessageLog() throws OpenEngineException, InterruptedException
   {
      SourceMessageContext sourceMessageContext = new MessageContextTestHelper.SourceMessageContextBuilder().headers(
            destinationHeaders).build();
      updateXdocQueryStatusStep.handle(new MessageReceivedEvent(sourceMessageContext));

      assertLogIds(11111L, 0L);
   }

   @Test
   public void testDestinationAckMessageContext_MessageLog() throws OpenEngineException, InterruptedException
   {
      AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
            acknowledgmentHeaders).build();
      updateXdocQueryStatusStep.handle(new AcknowledgmentReceivedEvent(ackMessageContext));

      assertLogIds(0L, 22222L);
   }

   @Test
   public void testSourceAckMessageContext_MessageLog() throws OpenEngineException, InterruptedException
   {
      AckMessageContext ackMessageContext = new MessageContextTestHelper.SourceAckMessageContextBuilder().headers(
            acknowledgmentHeaders).build();
      updateXdocQueryStatusStep.handle(new AcknowledgmentReceivedEvent(ackMessageContext));

      assertLogIds(0L, 22222L);
   }

   @Test
   public void testDestinationMessageContext_MessageAndAckMessageLog() throws OpenEngineException, InterruptedException
   {
      DestinationMessageContext sentMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders).build();

      //Add the acknowledgment to the destination message context.
      new MessageContextTestHelper.DestinationAckMessageContextBuilder().destinationMessage(sentMessageContext).headers(
            acknowledgmentHeaders).build();

      updateXdocQueryStatusStep.handle(new MessageSentEvent(sentMessageContext));

      assertLogIds(11111L, 22222L);
   }

   @Test
   public void testSourceMessageContext_MessageAndAckMessageLog() throws OpenEngineException, InterruptedException
   {
      SourceMessageContext sourceMessageContext = new MessageContextTestHelper.SourceMessageContextBuilder().headers(
            destinationHeaders).build();

      //Add the acknowledgment to the destination message context.
      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(sourceMessageContext).headers(
            acknowledgmentHeaders).build();

      updateXdocQueryStatusStep.handle(new MessageReceivedEvent(sourceMessageContext));

      assertLogIds(11111L, 22222L);
   }

   @Test
   public void testNoUpdate() throws OpenEngineException, InterruptedException
   {
      Mockito.when(mockSiQueryPersonReltnAccessManager.updateSiQueryPersonReltn(Mockito.argThat(capturingMatcher))).thenReturn(0L);

      DestinationMessageContext sentMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders).build();
      updateXdocQueryStatusStep.handle(new MessageSentEvent(sentMessageContext));

      assertLogIds(11111L, 0L);
   }

   @SuppressWarnings("unchecked")
   @Test
   public void testUpdateException() throws OpenEngineException, InterruptedException
   {
      Mockito.when(mockSiQueryPersonReltnAccessManager.updateSiQueryPersonReltn(Mockito.argThat(capturingMatcher))).thenThrow(
            SQLException.class);

      DestinationMessageContext sentMessageContext = new MessageContextTestHelper.DestinationMessageContextBuilder().headers(
            destinationHeaders).build();
      updateXdocQueryStatusStep.handle(new MessageSentEvent(sentMessageContext));

      assertLogIds(11111L, 0L);
   }

   private void assertLogIds(long expectMessageLogId, long expectAckMessageLogId)
   {
      SiQueryPersonReltn capturedSiQueryPersonReltn = capturingMatcher.getLastValue();
      Assert.assertNotNull(capturedSiQueryPersonReltn);
      Assert.assertEquals(expectAckMessageLogId, capturedSiQueryPersonReltn.getSiAckMessageLogId());
      Assert.assertEquals(expectMessageLogId, capturedSiQueryPersonReltn.getSiMessageLogId());
   }

}
