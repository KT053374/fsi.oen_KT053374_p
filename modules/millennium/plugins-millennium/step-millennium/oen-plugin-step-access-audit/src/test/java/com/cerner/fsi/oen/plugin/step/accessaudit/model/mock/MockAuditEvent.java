package com.cerner.fsi.oen.plugin.step.accessaudit.model.mock;

import java.util.UUID;

import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.security.auditing.data.EventName;

public class MockAuditEvent extends AuditEvent
{
   protected MockAuditEvent(UUID uuid, EventName eventName)
   {
      super(uuid, eventName);
   }
}
