package com.cerner.fsi.oen.plugin.step.core.exception;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

/**
 * Clears all the message level exception history from the exception history
 * list.
 * 
 * @author System Integration
 *
 */
@HandledEventTypes({ MessageLevelEvent.class, ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.clearmessagelevelexceptionhistorystep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.clearmessagelevelexceptionhistorystep.description")
public class ClearMessageLevelExceptionHistoryStep extends BaseStep 
{
	@Override
	protected void handleEvent(final ProcessLevelEvent event) 
	{
		clearMessageLevelExceptionHistory(getStepManager(event));
	}

	@Override
	protected void handleEvent(final MessageLevelEvent event) 
	{
		clearMessageLevelExceptionHistory(getStepManager(event));
	}

	private void clearMessageLevelExceptionHistory(StepManager stepManager) 
	{
		stepManager.getEventProcessingContext().getExceptionHistory().clearMessageLevelExceptions();
	}
}