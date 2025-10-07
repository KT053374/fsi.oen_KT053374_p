package com.cerner.fsi.oen.controller.jmx.impl.spring;

import com.cerner.fsi.oen.common.jmx.spring.OenServerMBeanExporter;
import com.cerner.fsi.oen.controller.jmx.impl.OenController;

public class ControllerMBeanExporter extends OenServerMBeanExporter
{
   private OenController oenController;
   private String registrationBehaviorName;
   
   protected void doAutoLoad() throws Exception
   {
      // Starting and loading are the same in the controller.
   }
   
   protected void doAutoStart() throws Exception
   {
      // handled by lifecycle listener
      //oenController.start();
   }
   
   protected void doDestroy() throws Exception
   {
      oenController.stop();
   }

   public void setOenController(OenController oenController)
   {
      this.oenController = oenController;
   }
   
   public void setRegistrationBehaviorName(String registrationBehaviorName) {
	   this.registrationBehaviorName = registrationBehaviorName;
   }
}
