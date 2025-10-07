/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import java.util.List;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface XdsTransformer
{
   List<? extends XdsProcessEvent> transformMessage(FlowMessageContext messageContext) throws XdsTransformException;
}
