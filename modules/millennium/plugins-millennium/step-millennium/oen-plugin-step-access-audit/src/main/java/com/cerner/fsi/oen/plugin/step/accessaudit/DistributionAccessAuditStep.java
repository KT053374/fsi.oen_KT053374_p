package com.cerner.fsi.oen.plugin.step.accessaudit;

import com.cerner.fsi.oen.common.header.millennium.MillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.mid.user.UserMID;
import com.cerner.msvc.security.user.UserContext;
import com.cerner.msvc.security.user.UserContextFactory;
import com.cerner.security.auditing.data.AuditData;
import com.cerner.security.auditing.data.AuditParticipantHelper;
import com.cerner.security.auditing.data.AuditSourceHelper;
import com.cerner.security.auditing.data.hl7.ParticipantLifecycle;
import com.cerner.security.auditing.data.hl7.ParticipantRole;
import com.cerner.security.auditing.data.hl7.ParticipantType;
import com.cerner.services.security.auditing.AuditManager;

/**
 * This step will create AuditEvent objects and record them with the AccessAuditLog service.
 * 
 * @author [System Integration]
 */
@HandledEventTypes({ ProcessLevelEvent.class })
public class DistributionAccessAuditStep extends BaseStep
{  
   private volatile MillenniumSupport millenniumSupport;
   
   private volatile AccessAuditLog accessAuditLog;
   
   @Property
   private volatile String eventName;

   @Property
   private volatile String eventType;

   @Property
   private volatile String personIdHeader = MillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_PERSON_ID;

   @Property
   private volatile String encounterIdHeader = MillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_ENCOUNTER_ID;

   @Property
   private volatile String sourceIdHeader = MillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_ORGANIZATION_ID;

   @Property
   private volatile String destinationIdHeader = MillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE;

   @Property
   private volatile String userIdHeader = MillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_USER_ID;

   public DistributionAccessAuditStep()
   {
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) 
   {
      if (event.getMessageContext().isSkipped())
      {
         return;
      }
      
      audit(event, event.getMessageContext());
   }
   
   private void audit(OpenEngineEvent event, MessageContext messageContext)
   {
      accessAuditLog = getAccessAuditLog(event);
      
      AuditEvent auditEvent = createAuditEvent(event, messageContext);
      accessAuditLog.recordAuditEvent(auditEvent);
   }
   
   /**
    * Create an audit event.
    * 
    * @param event
    * @param messageContext
    * @return an AuditEvent object
    */
   private AuditEvent createAuditEvent(OpenEngineEvent event, MessageContext messageContext)
   {      
      final AuditEvent auditEvent = accessAuditLog.createAuditEvent(messageContext, eventName, eventType);
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final Number personId = (Number) messageHeaders.get(personIdHeader);
      final Number encounterId = (Number) messageHeaders.get(encounterIdHeader);
      final Number sourceId = (Number) messageHeaders.get(sourceIdHeader);
      final Number destinationId = (Number) messageHeaders.get(destinationIdHeader);
      Number userId = (Number) messageHeaders.get(userIdHeader);
      final Boolean systemUserInd = Boolean.valueOf((String) messageHeaders.get(MillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_SYSTEM_USER_IND));
      
      // audit person 
      if (personId != null && personId.longValue() > 0)
      {
         auditEvent.addAuditData(ParticipantType.PERSON);
         auditEvent.addAuditData(ParticipantRole.PATIENT);
         auditEvent.addAuditData(ParticipantLifecycle.DISCLOSURE);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(personId)));
      }
      
      // audit encounter
      if (encounterId != null && encounterId.longValue() > 0)
      {
         auditEvent.addAuditData(ParticipantType.ENCOUNTER);
         auditEvent.addAuditData(ParticipantRole.PATIENT);
         auditEvent.addAuditData(ParticipantLifecycle.DISCLOSURE);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(encounterId)));
      }
      
      // audit source
      if (sourceId != null && sourceId.longValue() > 0)
      {
         auditEvent.addAuditData(ParticipantType.ORGANIZATION);
         auditEvent.addAuditData(ParticipantRole.DATA_REPOSITORY);
         auditEvent.addAuditData(ParticipantLifecycle.DISCLOSURE);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(sourceId)));
      }
      
      // audit destination
      if (destinationId != null && destinationId.longValue() > 0)
      {
         auditEvent.addAuditData(ParticipantType.SYSTEM_OBJECT);
         auditEvent.addAuditData(ParticipantRole.DATA_DESTINATION);
         auditEvent.addAuditData(ParticipantLifecycle.DISCLOSURE);
         auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(destinationId)));
      }
      
      // audit user
      auditEvent.addAuditData(getParticipantType(userId, systemUserInd));
      auditEvent.addAuditData(ParticipantRole.USER);
      auditEvent.addAuditData(ParticipantLifecycle.DISCLOSURE);
      
      if (userId == null || userId.longValue() <= 0)
      {
         UserMID userMID = getUserMID(event);
         if (userMID != null)
         {
            userId = UserMID.getCanonicalValue(userMID);
         }
      }
      auditEvent.addAuditData(AuditParticipantHelper.createParticipantId(String.valueOf(userId)));   
      
      String domain = getMillenniumSupport().getDomain(event.getOenContext());
      AuditManager.getLog(domain);
      auditEvent.addAuditData(AuditSourceHelper.createAuditSource(AuditManager.getDomain().getCanonicalName()));
      return auditEvent;
   }
   
   /**
    * Get participant type.
    * 
    * @param userId
    * @param systemUserInd
    */
   private AuditData getParticipantType(Number userId, Boolean systemUserInd)
   {
      // message header of "oen.user_id" is valued
      if (userId != null && userId.longValue() > 0)
      {
         // message header of "oen.system_user_ind" is true, the participant type is SYSTEM_OBJECT 
         if (systemUserInd != null && systemUserInd.booleanValue())
         {
            return ParticipantType.SYSTEM_OBJECT;
         }
         else
         {
            return ParticipantType.PERSON;
         }
      }
      // user id header is not valued, the system level user ID of the comServer will be used
      else
      {
         return ParticipantType.SYSTEM_OBJECT;
      }
   }
   
   /**
    * Get UserMID of current user context.
    * 
    * @param event
    * @return userMID
    */
   UserMID getUserMID(OpenEngineEvent event)
   {
      final UserContext userContext = UserContextFactory.getFactory()
            .getContext(getMillenniumSupport().getDomain(event.getOenContext()));
      UserMID userMID = null;
      if (userContext != null)
      {
         String userUID = userContext.currentRoleProfile().getUser().getUID();
         if (userUID != null)
         {
            userMID = UserMID.create(userUID);
         }
      }
      return userMID;
   }
   
   protected synchronized AccessAuditLog getAccessAuditLog(OpenEngineEvent event)
   {
      if (accessAuditLog == null)
      {
         accessAuditLog = event.getOenContext().getObject(AccessAuditLog.class, AccessAuditLog.ACCESS_AUDIT_LOG_NAME);
      }      
      return accessAuditLog;
   }
   
   protected synchronized MillenniumSupport getMillenniumSupport()
   {
      if (millenniumSupport == null)
      {
    	  millenniumSupport = new MillenniumSupport();
      }      
      return millenniumSupport;
   }
   
   public AccessAuditLog getAuditLog()
   {
      return accessAuditLog;
   }

   public String getEventName()
   {
      return eventName;
   }

   public void setEventName(String eventName)
   {
      this.eventName = eventName;
   }

   public String getEventType()
   {
      return eventType;
   }

   public void setEventType(String eventType)
   {
      this.eventType = eventType;
   }

   public String getPersonIdHeader()
   {
      return personIdHeader;
   }

   public void setPersonIdHeader(String personIdHeader)
   {
      this.personIdHeader = personIdHeader;
   }

   public String getEncounterIdHeader()
   {
      return encounterIdHeader;
   }

   public void setEncounterIdHeader(String encounterIdHeader)
   {
      this.encounterIdHeader = encounterIdHeader;
   }

   public String getSourceIdHeader()
   {
      return sourceIdHeader;
   }

   public void setSourceIdHeader(String sourceIdHeader)
   {
      this.sourceIdHeader = sourceIdHeader;
   }

   public String getDestinationIdHeader()
   {
      return destinationIdHeader;
   }

   public void setDestinationIdHeader(String destinationIdHeader)
   {
      this.destinationIdHeader = destinationIdHeader;
   }

   public String getUserIdHeader()
   {
      return userIdHeader;
   }

   public void setUserIdHeader(String userIdHeader)
   {
      this.userIdHeader = userIdHeader;
   }

}
