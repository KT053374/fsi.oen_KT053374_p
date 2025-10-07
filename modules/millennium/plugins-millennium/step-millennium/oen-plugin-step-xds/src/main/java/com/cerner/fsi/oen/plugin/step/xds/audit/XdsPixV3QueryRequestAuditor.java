/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsPixV3QueryRequestAuditor extends BaseXdsQueryAuditor<XDSPIXV3QueryRequest>
{
   public XdsPixV3QueryRequestAuditor(XDSPIXV3QueryRequest valueObject, AccessAuditLog accessAuditLog)
   {
      super(valueObject, accessAuditLog);
   }

   /**
    * @see com.cerner.fsi.oen.plugin.step.xds.audit.BaseXdsQueryAuditor#addQueryAuditData(com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent,
    *      com.cerner.fsi.oen.model.message.MessageContext)
    */
   @Override
   protected void addQueryAuditData(AuditEvent auditEvent, MessageContext messageContext)
   {
      // do nothing
   }
}
