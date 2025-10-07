/**
 * Created: Nov 18, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 18, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;

import javax.management.NotCompliantMBeanException;

import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.jmx.impl.BaseStepMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.step.Step;

/**
 * @author [System Integration]
 * 
 */
public class ProxyStepMBeanFacade extends BaseStepMBeanFacade implements ProxyMbean
{
   /**
    * @param step
    * @throws NotCompliantMBeanException
    */
   public ProxyStepMBeanFacade(Step step, StepConfig stepConfig, OenMBeanRegistrar oenMBeanRegistrar)
         throws NotCompliantMBeanException
   {
      super(step, stepConfig, oenMBeanRegistrar);
   }

   public synchronized void delete() throws IOException
   {
      super.delete();
   }

   public int getHandledEventsCount()
   {
      throw new UnsupportedOperationException();
   }

   public boolean isOnline()
   {
      throw new UnsupportedOperationException();
   }

   public void setOffline(boolean ofline)
   {
      throw new UnsupportedOperationException();
   }

   public void reRegisterForNotification()
   {
      throw new UnsupportedOperationException();      
   }

}
