package com.cerner.fsi.oen.model.jmx.impl;

import java.io.IOException;
import java.util.Map;

import javax.management.NotCompliantMBeanException;
import javax.management.StandardMBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.comserver.jmx.StepMBean;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step;

public abstract class BaseStepMBeanFacade extends StandardMBean implements StepMBean
{
   protected static final Logger log = LoggerFactory.getLogger(StepMBean.class);

   protected final Step step;

   protected final StepConfig stepConfig;

   private final OenMBeanRegistrar oenMBeanRegistrar;

   public BaseStepMBeanFacade(Step step, StepConfig stepConfig, OenMBeanRegistrar oenMBeanRegistrar)
         throws NotCompliantMBeanException
   {
      super(StepMBean.class);

      this.step = step;
      this.stepConfig = stepConfig;
      this.oenMBeanRegistrar = oenMBeanRegistrar;
   }

   @Override
   public String getName() throws IOException
   {
      return step.getName();
   }

   @Override
   public String getDescription() throws IOException
   {
      return step.getDescription();
   }

   @Override
   public void setDescription(String description) throws IOException
   {
      ((BaseStep) step).setDescription(description);
   }

   @Override
   public Map<String, String> getStepProperties() throws IOException
   {
      return step.getDescribedPropertiesStringMap();
   }

   @Override
   public synchronized void delete() throws IOException
   {
      String name = step.getName();

      try
      {
         stepConfig.delete(step);
         oenMBeanRegistrar.unregisterStepMBean(name);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }
}
