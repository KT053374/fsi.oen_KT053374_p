/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.xds.common.XDSValueObject;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseXdsAuditor<V extends XDSValueObject> implements XdsAuditor, XdsMessageHeaderConstants
{
   protected static final Logger log = LoggerFactory.getLogger(XdsAuditor.class);

   protected V valueObject;

   protected AccessAuditLog accessAuditLog;

   public BaseXdsAuditor(V valueObject, AccessAuditLog accessAuditLog)
   {
      this.valueObject = valueObject;
      this.accessAuditLog = accessAuditLog;
   }

   /**
    * @see com.cerner.fsi.oen.plugin.step.xds.audit.XdsAuditor#recordAuditEvents(com.cerner.fsi.oen.model.message.MessageContext)
    */
   public void recordAuditEvents(MessageContext messageContext)
   {
      List<AuditEvent> auditEvents = createAuditEvents(messageContext);

      for (AuditEvent auditEvent : auditEvents)
      {
         accessAuditLog.recordAuditEvent(auditEvent);
      }
   }

   protected abstract List<AuditEvent> createAuditEvents(MessageContext messageContext);
}
