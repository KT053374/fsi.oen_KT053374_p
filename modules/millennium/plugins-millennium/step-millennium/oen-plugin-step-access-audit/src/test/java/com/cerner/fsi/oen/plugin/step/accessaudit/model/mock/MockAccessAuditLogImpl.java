package com.cerner.fsi.oen.plugin.step.accessaudit.model.mock;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.security.auditing.data.EventName;
import com.cerner.security.auditing.exception.AuditException;

public class MockAccessAuditLogImpl implements AccessAuditLog
{
   @Override
   public synchronized void init()
   {
   }

   @Override
   public synchronized MockAuditEvent createAuditEvent(MessageContext messageContext, String eventName, String eventType)
   {
      final UUID uuid = messageContext.getMessageExchange().getId();

      MockAuditEvent auditEvent = new MockAuditEvent(uuid, new EventName(eventName, eventType));

      return auditEvent;
   }

   @Override
   public synchronized void recordAuditEvent(AuditEvent auditEvent)
   {
   }

   @Override
   public Collection<AuditEvent> lookupRecordedAuditEvents(MessageContext messageContext)
   {
      return lookupRecordedAuditEvents(messageContext, null, null);
   }

   @Override
   public Collection<AuditEvent> lookupRecordedAuditEvents(MessageContext messageContext, String eventName, String eventType)
   {
      return new ArrayList<AuditEvent>(0);
   }

   @Override
   public void logAuditEvents(MessageContext messageContext, boolean success) throws AuditException
   {
      logAuditEvents(messageContext, null, null, success);
   }

   @Override
   public synchronized void logAuditEvents(MessageContext messageContext, String eventName, String eventType, boolean success)
         throws AuditException
   {
   }

   @Override
   public void clearAuditEvents(MessageContext messageContext)
   {
   }
}
