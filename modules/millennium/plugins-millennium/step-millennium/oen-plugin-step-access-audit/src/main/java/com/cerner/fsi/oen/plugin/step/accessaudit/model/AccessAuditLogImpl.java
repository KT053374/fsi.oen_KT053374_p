package com.cerner.fsi.oen.plugin.step.accessaudit.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.UUID;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.security.auditing.AuditContext;
import com.cerner.security.auditing.data.AuditData;
import com.cerner.security.auditing.data.EventName;
import com.cerner.security.auditing.data.Status;
import com.cerner.security.auditing.exception.AuditException;

public class AccessAuditLogImpl implements AccessAuditLog
{
   private static final String CONTEXT_NAME = "OpenEngine";

   private final Map<UUID, AuditContext> initialContexts = new HashMap<UUID, AuditContext>();

   private final Map<UUID, Collection<AuditEvent>> auditEventsByUUID = new HashMap<UUID, Collection<AuditEvent>>();

   @Override
   public synchronized void init()
   {
   }

   @Override
   public synchronized AuditEvent createAuditEvent(MessageContext messageContext, String eventName, String eventType)
   {
      final UUID uuid = messageContext.getMessageExchange().getId();

      AuditEvent auditEvent = new AuditEvent(uuid, new EventName(eventName, eventType));

      return auditEvent;
   }

   @Override
   public synchronized void recordAuditEvent(AuditEvent auditEvent)
   {
      final UUID uuid = auditEvent.getUUID();

      Collection<AuditEvent> auditEvents = auditEventsByUUID.get(uuid);
      if (auditEvents == null)
      {
         auditEvents = new LinkedList<AuditEvent>();
         auditEventsByUUID.put(uuid, auditEvents);
      }

      auditEvents.add(auditEvent);
   }

   @Override
   public synchronized Collection<AuditEvent> lookupRecordedAuditEvents(MessageContext messageContext)
   {
      return lookupRecordedAuditEvents(messageContext, null, null);
   }

   @Override
   public synchronized Collection<AuditEvent> lookupRecordedAuditEvents(MessageContext messageContext, String eventName,
         String eventType)
   {
      final UUID uuid = messageContext.getMessageExchange().getId();
      final Collection<AuditEvent> auditEvents = auditEventsByUUID.get(uuid);

      Collection<AuditEvent> filteredAuditEvents = new ArrayList<AuditEvent>(0);

      if (auditEvents == null)
      {
         return filteredAuditEvents;
      }

      for (AuditEvent auditEvent : auditEvents)
      {
         EventName auditEventName = auditEvent.getEventName();
         if ((eventName == null || eventName.equals(auditEventName.getEventName()))
               && (eventType == null || eventType.equals(auditEventName.getEventType())))
         {
            filteredAuditEvents.add(auditEvent);
         }
      }

      return filteredAuditEvents;
   }

   @Override
   public synchronized void logAuditEvents(MessageContext messageContext, boolean success) throws AuditException
   {
      logAuditEvents(messageContext, null, null, success);
   }

   @Override
   public synchronized void logAuditEvents(MessageContext messageContext, String eventName, String eventType, boolean success)
         throws AuditException
   {
      final UUID uuid = messageContext.getMessageExchange().getId();

      AuditContext initialContext = initialContexts.get(uuid);
      if (initialContext == null)
      {
         initialContext = AuditContext.createInitialContext(null, CONTEXT_NAME);
         initialContexts.put(uuid, initialContext);
      }

      AuditContext auditContext = initialContext.createChildContext(messageContext.getEndpoint().getName());

      Collection<AuditEvent> auditEvents = lookupRecordedAuditEvents(messageContext, eventName, eventType);

      Collection<AuditEvent> allAuditEventsByUUID = auditEventsByUUID.get(uuid);

      for (AuditEvent auditEvent : auditEvents)
      {
         EventName auditEventName = auditEvent.getEventName();

         auditContext.logEvent(auditEventName, success ? Status.SUCCESS : Status.FAILURE,
               auditEvent.getAuditData().toArray(new AuditData[0]));

         allAuditEventsByUUID.remove(auditEvent);
         if (allAuditEventsByUUID.size() == 0)
         {
            clearAuditEvents(messageContext);
         }
      }
   }

   @Override
   public synchronized void clearAuditEvents(MessageContext messageContext)
   {
      final UUID uuid = messageContext.getMessageExchange().getId();

      initialContexts.remove(uuid);
      auditEventsByUUID.remove(uuid);
   }
}
