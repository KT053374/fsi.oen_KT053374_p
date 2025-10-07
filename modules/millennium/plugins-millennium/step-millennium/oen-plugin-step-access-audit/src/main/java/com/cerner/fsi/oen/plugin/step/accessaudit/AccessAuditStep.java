package com.cerner.fsi.oen.plugin.step.accessaudit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.security.auditing.exception.AuditException;

@HandledEventTypes({ MessageLevelEvent.class, ProcessLevelEvent.class })
public class AccessAuditStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(AccessAuditStep.class);

   private volatile AccessAuditLog accessAuditLog;

   @Property
   private volatile String eventName;

   @Property
   private volatile String eventType;

   @Property
   private volatile boolean success;

   public AccessAuditStep()
   {
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      accessAudit(event, event.getMessageContext());
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      accessAudit(event, event.getMessageContext());
   }

   private void accessAudit(OpenEngineEvent event, MessageContext messageContext)
   {
      AccessAuditLog accessAuditLog = getAccessAuditLog(event);

      try
      {
         accessAuditLog.logAuditEvents(messageContext, eventName, eventType, success);
      }
      catch (AuditException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }
   }

   private synchronized AccessAuditLog getAccessAuditLog(OpenEngineEvent event)
   {
      if (accessAuditLog == null)
      {
         accessAuditLog = event.getOenContext().getObject(AccessAuditLog.class, AccessAuditLog.ACCESS_AUDIT_LOG_NAME);
      }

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

   public boolean isSuccess()
   {
      return success;
   }

   public void setSuccess(boolean success)
   {
      this.success = success;
   }
}
