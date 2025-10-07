package com.cerner.fsi.oen.plugin.step.xds.audit;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSAction;

@HandledEventTypes(XdsProcessEvent.class)
public class XdsAuditStep extends BaseStep implements XdsMessageHeaderConstants
{
   private final XdsAuditorFactory xdsAuditorFactory = new XdsAuditorFactory();

   private volatile AccessAuditLog accessAuditLog;

   public XdsAuditStep()
   {
   }

   @Override
   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException
   {
      if (event.getMessageContext().isSkipped())
      {
         return;
      }

      audit(event, event.getMessageContext(), ((XdsProcessEvent) event).getValueObject());
   }

   private void audit(OpenEngineEvent event, MessageContext messageContext, XDSValueObject xdsValueObject)
   {
      XDSAction action = xdsValueObject.getAction();
      if (action == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.err.no_action", xdsValueObject));
      }

      XdsAuditor auditor = xdsAuditorFactory.createAuditor(xdsValueObject, getAccessAuditLog(event));
      auditor.recordAuditEvents(messageContext);
   }

   protected synchronized AccessAuditLog getAccessAuditLog(OpenEngineEvent event)
   {
      if (accessAuditLog == null)
      {
         accessAuditLog = event.getOenContext().getObject(AccessAuditLog.class, AccessAuditLog.ACCESS_AUDIT_LOG_NAME);
      }
      return accessAuditLog;
   }
}
