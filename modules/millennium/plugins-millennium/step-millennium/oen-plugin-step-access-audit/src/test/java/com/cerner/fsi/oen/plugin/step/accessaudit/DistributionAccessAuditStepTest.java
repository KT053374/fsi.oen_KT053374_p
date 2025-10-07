package com.cerner.fsi.oen.plugin.step.accessaudit;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import com.cerner.fsi.oen.common.header.millennium.MillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.context.TestOenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageFlowEvent;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.mock.MockAccessAuditLogImpl;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.mock.MockAuditEvent;
import com.cerner.mid.user.UserMID;
import com.cerner.security.auditing.data.AuditData;
import com.cerner.security.auditing.data.AuditParticipantHelper;
import com.cerner.security.auditing.data.hl7.ParticipantLifecycle;
import com.cerner.security.auditing.data.hl7.ParticipantRole;
import com.cerner.security.auditing.data.hl7.ParticipantType;
import com.cerner.services.security.auditing.AuditLog;
import com.cerner.services.security.auditing.AuditManager;
import com.cerner.system.enterprise.domain.Domain;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AuditManager.class})
@SuppressStaticInitializationFor({"com.cerner.services.security.auditing.AuditManager"})
public class DistributionAccessAuditStepTest implements MillenniumRoutingMessageHeaderConstants
{
   private static String authority = "surround.ip.devcerner.net";

   private DistributionAccessAuditStep distributionAccessAuditStep;
   private AuditLog mockAuditLog;
   private Domain mockDomain;
   Map<String, Object> messageHeaders = new HashMap<String, Object>();

   AccessAuditLog mockAccessAuditLog = mock(MockAccessAuditLogImpl.class);
   MockAuditEvent mockAuditEvent = mock(MockAuditEvent.class);
   MillenniumSupport mockMillenniumSupport = mock(MillenniumSupport.class);
   OpenEngineEvent mockOpenEngineEvent = mock(OpenEngineEvent.class);
   TestOenContext mockOenContext = mock(TestOenContext.class);  

   @Before
   public void setUp()
   {
      messageHeaders.put(MESSAGE_HEADER_PERSON_ID, 100L);
      messageHeaders.put(MESSAGE_HEADER_ENCOUNTER_ID, 200L);
      messageHeaders.put(MESSAGE_HEADER_ORGANIZATION_ID, 300L);
      messageHeaders.put(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE, 400L);
      messageHeaders.put(MESSAGE_HEADER_USER_ID, 500L);

      distributionAccessAuditStep = spy(new DistributionAccessAuditStep());
      Assert.assertNotNull(distributionAccessAuditStep);
      PowerMockito.mockStatic(AuditManager.class);
      mockAuditLog = Mockito.mock(AuditLog.class);
      mockDomain = mock(Domain.class);

      doReturn(mockAccessAuditLog).when(distributionAccessAuditStep).getAccessAuditLog(any(OpenEngineEvent.class));
      doReturn(mockMillenniumSupport).when(distributionAccessAuditStep).getMillenniumSupport();
      doNothing().when(mockAuditEvent).addAuditData(any(AuditData.class));
      when(AuditManager.getLog(anyString())).thenReturn(mockAuditLog);
      when(AuditManager.getDomain()).thenReturn(mockDomain);
      when(mockDomain.getCanonicalName()).thenReturn(authority);
   }

   @Test
   public void testMessageContextIsSkipped() throws OpenEngineException, InterruptedException
   {
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      flowMessageContext.skip();
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      Assert.assertNull(distributionAccessAuditStep.getAuditLog());
   }

   @Test
   public void testCreateAuditEvent_personUserType() throws OpenEngineException, InterruptedException
   {      
      messageHeaders.put(MESSAGE_HEADER_SYSTEM_USER_IND, "false");
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(2, 1, 1, 1, 1, 1, 1, 2, 5);
   }

  @Test
   public void testCreateAuditEvent_sytemUserType() throws OpenEngineException, InterruptedException
   {
      messageHeaders.put(MESSAGE_HEADER_SYSTEM_USER_IND, "true");
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(1, 1, 1, 1, 2, 1, 1, 2, 5);
   }

   @Test
   public void testCreateAuditEvent_nullUserType() throws OpenEngineException, InterruptedException
   {
      messageHeaders.remove(MESSAGE_HEADER_USER_ID);
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
     
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      UserMID userMID = UserMID.create(authority, 11112222L);
      doReturn(userMID).when(distributionAccessAuditStep).getUserMID(any(OpenEngineEvent.class));      
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(1, 1, 1, 1, 2, 1, 1, 2, 5);
      verify(mockAuditEvent).addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(11112222)));
   }
   
   @Test
   public void testCreateAuditEvent_noPersonId() throws OpenEngineException, InterruptedException
   {      
      messageHeaders.put(MESSAGE_HEADER_SYSTEM_USER_IND, "true");
      messageHeaders.remove(MESSAGE_HEADER_PERSON_ID);
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(0, 1, 1, 1, 2, 1, 1, 1, 4);
   }
   
  @Test
   public void testCreateAuditEvent_noPersonEncounterId() throws OpenEngineException, InterruptedException
   {
      messageHeaders.remove(MESSAGE_HEADER_PERSON_ID);
      messageHeaders.remove(MESSAGE_HEADER_ENCOUNTER_ID);
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(1, 0, 1, 1, 1, 1, 1, 0, 3);
   }
   
   @Test
   public void testCreateAuditEvent_noPersonEncounterOrgId() throws OpenEngineException, InterruptedException
   {
      messageHeaders.remove(MESSAGE_HEADER_PERSON_ID);
      messageHeaders.remove(MESSAGE_HEADER_ENCOUNTER_ID);
      messageHeaders.remove(MESSAGE_HEADER_ORGANIZATION_ID);
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(1, 0, 0, 0, 1, 1, 1, 0, 2);
   }
   
   @Test
   public void testCreateAuditEvent_onlyHaveUserId() throws OpenEngineException, InterruptedException
   {
      messageHeaders.clear();
      messageHeaders.put(MESSAGE_HEADER_USER_ID, 500L);
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(1, 0, 0, 0, 0, 0, 1, 0, 1);
   }
   
   @Test
   public void testCreateAuditEvent_haveNothing() throws OpenEngineException, InterruptedException
   {
      messageHeaders.clear();
      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(messageHeaders)
            .build();
      when(
            mockAccessAuditLog.createAuditEvent(Mockito.<FlowMessageContext> eq(flowMessageContext), any(String.class),
                  any(String.class))).thenReturn(mockAuditEvent);
      when(
    		  mockMillenniumSupport.getDomain(any(TestOenContext.class))).thenReturn(authority);
      UserMID userMID = UserMID.create(authority, 11112222L);
      doReturn(userMID).when(distributionAccessAuditStep).getUserMID(any(OpenEngineEvent.class));    
      distributionAccessAuditStep.handle(new MessageFlowEvent(flowMessageContext));
      verifyAuditDataTimes(0, 0, 0, 0, 1, 0, 1, 0, 1);
   }
   
   /**
    * Verify times of fields get audited and data get audited.
    * 
    * @param personTimes
    *             - times of ParticipantType.PERSON get audited 
    * @param encounterTimes
    *             - times of ParticipantType.ENCOUNTER get audited
    * @param organizationTimes
    *             - times of ParticipantType.ORGANIZATION get audited
    * @param dataRepositotyTimes
    *             - times of ParticipantRole.DATA_REPOSITORY get audited
    * @param systemObjTimes
    *             - times of ParticipantType.SYSTEM_OBJECT get audited
    * @param dataDestinationTimes
    *             - times of ParticipantRole.DATA_DESTINATION get audited
    * @param userTimes
    *             - times of ParticipantRole.USER get audited
    * @param patientTimes
    *             - times of ParticipantRole.PATIENT get audited
    * @param disclosureTimes
    *             - times of ParticipantLifecycle.DISCLOSURE get audited
    */
   private void verifyAuditDataTimes(int personTimes, int encounterTimes, int organizationTimes, int dataRepositotyTimes,
         int systemObjTimes, int dataDestinationTimes, int userTimes, int patientTimes, int disclosureTimes)
   {
      verify(mockAuditEvent, times(personTimes)).addAuditData(ParticipantType.PERSON);
      verify(mockAuditEvent, times(encounterTimes)).addAuditData(ParticipantType.ENCOUNTER);
      verify(mockAuditEvent, times(organizationTimes)).addAuditData(ParticipantType.ORGANIZATION);
      verify(mockAuditEvent, times(dataRepositotyTimes)).addAuditData(ParticipantRole.DATA_REPOSITORY);
      verify(mockAuditEvent, times(systemObjTimes)).addAuditData(ParticipantType.SYSTEM_OBJECT);
      verify(mockAuditEvent, times(dataDestinationTimes)).addAuditData(ParticipantRole.DATA_DESTINATION);
      verify(mockAuditEvent, times(userTimes)).addAuditData(ParticipantRole.USER);
      verify(mockAuditEvent, times(patientTimes)).addAuditData(ParticipantRole.PATIENT);
      verify(mockAuditEvent, times(disclosureTimes)).addAuditData(ParticipantLifecycle.DISCLOSURE);
      
      if (messageHeaders.containsKey(MESSAGE_HEADER_PERSON_ID))
      {
         verify(mockAuditEvent).addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(100)));
      }
      
      if (messageHeaders.containsKey(MESSAGE_HEADER_ENCOUNTER_ID))
      {
         verify(mockAuditEvent).addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(200)));
      }
      
      if (messageHeaders.containsKey(MESSAGE_HEADER_ORGANIZATION_ID))
      {
         verify(mockAuditEvent).addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(300)));
      }
      
      if (messageHeaders.containsKey(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE))
      {
         verify(mockAuditEvent).addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(400)));
      }
      
      if (messageHeaders.containsKey(MESSAGE_HEADER_USER_ID))
      {
         verify(mockAuditEvent).addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(500)));
      }
      
      verify(mockAccessAuditLog).recordAuditEvent(mockAuditEvent);
   }

}
