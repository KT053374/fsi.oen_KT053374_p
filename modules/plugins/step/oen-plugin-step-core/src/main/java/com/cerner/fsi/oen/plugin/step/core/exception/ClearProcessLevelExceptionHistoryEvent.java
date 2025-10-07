package com.cerner.fsi.oen.plugin.step.core.exception;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

/**
 * This event is called to clear all the message level exception history from
 * the exception history list.
 * 
 * @author System Integration
 *
 */
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.clearprocesslevelexceptionhistoryevent.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.clearprocesslevelexceptionhistoryevent.description")
public class ClearProcessLevelExceptionHistoryEvent extends BaseProcessLevelEvent
{
	public ClearProcessLevelExceptionHistoryEvent(OenContext oenContext) 
	{
		super(oenContext);
	}

	public ClearProcessLevelExceptionHistoryEvent(FlowMessageContext messageContext) 
	{
		super(messageContext);
	}
}