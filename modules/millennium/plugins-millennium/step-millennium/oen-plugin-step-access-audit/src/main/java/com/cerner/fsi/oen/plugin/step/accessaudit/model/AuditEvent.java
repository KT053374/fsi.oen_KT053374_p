package com.cerner.fsi.oen.plugin.step.accessaudit.model;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.UUID;

import com.cerner.security.auditing.data.AuditData;
import com.cerner.security.auditing.data.EventName;

public class AuditEvent
{
   private final UUID uuid;

   private final EventName eventName;

   private final LinkedList<AuditData> auditData = new LinkedList<AuditData>();

   protected AuditEvent(UUID uuid, EventName eventName)
   {
      this.uuid = uuid;
      this.eventName = eventName;
   }

   public void addAuditData(AuditData... auditData)
   {
      this.auditData.addAll(Arrays.asList(auditData));
   }

   protected UUID getUUID()
   {
      return uuid;
   }

   protected EventName getEventName()
   {
      return eventName;
   }
   
   protected LinkedList<AuditData> getAuditData()
   {
      return auditData;
   }
}
