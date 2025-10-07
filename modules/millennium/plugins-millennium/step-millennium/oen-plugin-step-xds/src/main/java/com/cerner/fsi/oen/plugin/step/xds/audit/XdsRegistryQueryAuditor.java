/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AccessAuditLog;
import com.cerner.fsi.oen.plugin.step.accessaudit.model.AuditEvent;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlMessageHeaderConstants;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;
import com.cerner.security.auditing.data.AuditParticipantHelper;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsRegistryQueryAuditor extends BaseXdsQueryAuditor<XDSRegistryQuery> implements EbXmlMessageHeaderConstants
{
   public XdsRegistryQueryAuditor(XDSRegistryQuery valueObject, AccessAuditLog accessAuditLog)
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
      XDSRegistryQuery query = (XDSRegistryQuery) valueObject;

      MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      String homeCommunityId = (String) messageHeaders.get(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOME);

      auditEvent.addAuditData(AuditParticipantHelper.createParticipantName("Registry Stored Query: "
            + query.getQueryIdentifier().getUrn() + (homeCommunityId == null ? "" : ("|" + homeCommunityId))));
   }
}
