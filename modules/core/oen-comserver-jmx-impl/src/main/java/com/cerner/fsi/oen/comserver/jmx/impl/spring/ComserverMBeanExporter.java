package com.cerner.fsi.oen.comserver.jmx.impl.spring;

import com.cerner.fsi.oen.common.jmx.spring.OenServerMBeanExporter;
import com.cerner.fsi.oen.comserver.jmx.impl.ResidentComserverMBeanFacade;

public class ComserverMBeanExporter extends OenServerMBeanExporter
{
   private ResidentComserverMBeanFacade comserverMBeanFacade;
   private String registrationBehaviorName;
   
   protected void doAutoLoad() throws Exception
   {
      //comserverMBeanFacade.loadMemory();
   }
   
   protected void doAutoStart() throws Exception
   {
      //comserverMBeanFacade.startServices();
   }
   
   protected void doDestroy() throws Exception
   {
      comserverMBeanFacade.stopServices();
      comserverMBeanFacade.clearMemory();
   }

   public void setComserverMBeanFacade(ResidentComserverMBeanFacade comserverMBeanFacade)
   {
      this.comserverMBeanFacade = comserverMBeanFacade;
   }
   
   public void setRegistrationBehaviorName(String registrationBehaviorName) {
	   this.registrationBehaviorName = registrationBehaviorName;
   }
}
