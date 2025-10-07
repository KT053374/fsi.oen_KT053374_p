/**
 * Created: Oct 22, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Oct 22, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.util;

import javax.management.MBeanServerConnection;
import javax.management.ObjectInstance;

/**
 * @author [System Integration]
 *
 */
public class MBeanConnectionResource
{
   
   private JmxResource jmxResource;
   
   private ObjectInstance instance;

   public MBeanConnectionResource(JmxResource jmxResource, ObjectInstance instance)
   {
      this.jmxResource = jmxResource;
      this.setInstance(instance);
   }

   public MBeanServerConnection getServerConnection()
   {
      return jmxResource.getMbeanServer();
   }

   public void setInstance(ObjectInstance instance)
   {
      this.instance = instance;
   }

   public ObjectInstance getInstance()
   {
      return instance;
   }
   
   public JmxResource getJmxResource ()
   {
      return jmxResource;
   }
}
