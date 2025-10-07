package com.cerner.fsi.oen.kernel.jmx.impl;

import javax.management.NotCompliantMBeanException;

import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.jmx.impl.BaseStepMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.step.Step;

public class ResidentStepMBeanFacade extends BaseStepMBeanFacade
{
   public ResidentStepMBeanFacade(Step step, StepConfig stepConfig, OenMBeanRegistrar oenMBeanRegistrar)
         throws NotCompliantMBeanException
   {
      super(step, stepConfig, oenMBeanRegistrar);
   }

   public int getHandledEventsCount()
   {
      return step.getHandledEventsCount();
   }
}
