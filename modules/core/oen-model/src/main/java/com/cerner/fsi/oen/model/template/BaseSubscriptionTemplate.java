/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedProperties.Properties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@Properties(describeAll = false)
public abstract class BaseSubscriptionTemplate<S extends BaseStepTemplate> implements DescribedType, DescribedProperties
{
   @Property
   private OpenEngineEvent event;

   @Property
   private List<S> stepTemplates;

   @Property
   private Boolean broadcastNotification;

   public BaseSubscriptionTemplate()
   {
   }

   /**
    * @return the event
    */
   public OpenEngineEvent getEvent()
   {
      return event;
   }

   /**
    * @param event
    *           the event to set
    */
   public void setEvent(OpenEngineEvent event)
   {
      this.event = event;
   }

   /**
    * @return the stepTemplates
    */
   public List<S> getStepTemplates()
   {
      if (stepTemplates == null)
      {
         stepTemplates = new ArrayList<S>(0);
      }
      return stepTemplates;
   }

   /**
    * @param stepTemplates
    *           the stepTemplates to set
    */
   public void setStepTemplates(List<S> stepTemplates)
   {
      this.stepTemplates = stepTemplates;
   }

   /**
    * @return the broadcastNotification
    */
   public Boolean getBroadcastNotification()
   {
      return broadcastNotification;
   }

   /**
    * @param broadcastNotification
    *           the broadcastNotification to set
    */
   public void setBroadcastNotification(Boolean broadcastNotification)
   {
      this.broadcastNotification = broadcastNotification;
   }

   /**
    * @see com.cerner.fsi.oen.common.property.DescribedProperties#getDescribedPropertiesStringMap(MappingRule...)
    */
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }
}
