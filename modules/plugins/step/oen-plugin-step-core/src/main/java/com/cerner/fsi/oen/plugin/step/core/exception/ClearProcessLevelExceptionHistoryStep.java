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
 * Clears all the process level exception history from the exception history
 * list.
 * 
 * @author System Integration
 *
 */
@HandledEventTypes({ MessageLevelEvent.class, ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.clearprocesslevelexceptionhistorystep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.clearprocesslevelexceptionhistorystep.description")
public class ClearProcessLevelExceptionHistoryStep extends BaseStep 
{
	@Override
	protected void handleEvent(final ProcessLevelEvent event)
	{
		clearProcessLevelExceptionHistory(getStepManager(event));
	}

	@Override
	protected void handleEvent(final MessageLevelEvent event)
	{
		clearProcessLevelExceptionHistory(getStepManager(event));
	}

	private void clearProcessLevelExceptionHistory(StepManager stepManager) 
	{
		stepManager.getEventProcessingContext().getExceptionHistory().clearProcessLevelExceptions();
	}
}