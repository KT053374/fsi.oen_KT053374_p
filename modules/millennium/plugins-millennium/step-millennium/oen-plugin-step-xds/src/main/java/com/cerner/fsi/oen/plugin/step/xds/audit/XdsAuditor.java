/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.audit;

import com.cerner.fsi.oen.model.message.MessageContext;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface XdsAuditor
{
   void recordAuditEvents(MessageContext messageContext);
}
