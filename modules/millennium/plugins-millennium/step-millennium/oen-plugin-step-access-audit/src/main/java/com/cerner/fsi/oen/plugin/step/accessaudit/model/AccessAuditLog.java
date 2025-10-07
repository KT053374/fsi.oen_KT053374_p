package com.cerner.fsi.oen.plugin.step.accessaudit.model;

import java.util.Collection;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.security.auditing.exception.AuditException;

public interface AccessAuditLog
{
   String ACCESS_AUDIT_LOG_NAME = "oenAccessAuditLog";

   void init();

   AuditEvent createAuditEvent(MessageContext messageContext, String eventName, String eventType);

   void recordAuditEvent(AuditEvent auditEvent);

   Collection<AuditEvent> lookupRecordedAuditEvents(MessageContext messageContext);

   Collection<AuditEvent> lookupRecordedAuditEvents(MessageContext messageContext, String eventName, String eventType);

   void logAuditEvents(MessageContext messageContext, boolean success) throws AuditException;

   void logAuditEvents(MessageContext messageContext, String eventName, String eventType, boolean success) throws AuditException;

   void clearAuditEvents(MessageContext messageContext);
}
