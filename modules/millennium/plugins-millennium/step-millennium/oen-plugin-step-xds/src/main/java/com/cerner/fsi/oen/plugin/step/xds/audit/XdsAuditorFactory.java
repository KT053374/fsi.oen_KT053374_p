/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsAuditorFactory
{
   public XdsAuditor createAuditor(XDSValueObject valueObject, AccessAuditLog accessAuditLog)
   {
      if (valueObject == null)
      {
         throw new NullPointerException("[valueObject = null]");
      }

      XdsAuditor auditor;

      if (valueObject instanceof XDSSubmissionSet)
      {
         auditor = new XdsSubmissionSetAuditor((XDSSubmissionSet) valueObject, accessAuditLog);
      }
      else if (valueObject instanceof XDSRegistryQuery)
      {
         auditor = new XdsRegistryQueryAuditor((XDSRegistryQuery) valueObject, accessAuditLog);
      }
      else if (valueObject instanceof XDSPIXV3QueryRequest)
      {
         auditor = new XdsPixV3QueryRequestAuditor((XDSPIXV3QueryRequest) valueObject, accessAuditLog);
      }
      else if (valueObject instanceof XDSRetrieveDocumentSet)
      {
         auditor = new XdsRetrieveDocumentSetAuditor((XDSRetrieveDocumentSet) valueObject, accessAuditLog);
      }
      else
      {
         throw new IllegalArgumentException(valueObject.toString());
      }

      return auditor;
   }
}
