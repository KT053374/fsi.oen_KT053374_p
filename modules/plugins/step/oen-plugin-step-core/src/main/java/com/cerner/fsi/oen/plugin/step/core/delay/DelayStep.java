package com.cerner.fsi.oen.plugin.step.core.delay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes(OpenEngineEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.delaystep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.delaystep.description")
public class DelayStep extends BaseStep
{
   public static final long DEFAULT_DELAY_TIME = 1000;

   public static final int DEFAULT_SEVERITY_MULTIPLIER = 5;

   private static final Logger log = LoggerFactory.getLogger(DelayStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.delaystep.delaytime.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.delaystep.delaytime.description")
   @PropertyRequired(false)
   private long time = DEFAULT_DELAY_TIME;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.delaystep.severitymultiplier.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.delaystep.severitymultiplier.description")
   @PropertyRequired(false)
   private int severityMultiplier = DEFAULT_SEVERITY_MULTIPLIER;

   @Property
   private boolean interruptable = true;

   public DelayStep()
   {
   }

   public DelayStep(long time)
   {
      this.time = time;
   }

   protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
      final int severityLevel = event instanceof OpenEngineException ? ((OpenEngineException) event).getSeverityLevel() : 0;
      final long delayTime = time * (long) Math.pow(severityMultiplier, severityLevel);

      if (log.isDebugEnabled())
      {
         log.debug(OenCoreStepI18n.get("oen.step.delay.delaying", event, delayTime));
      }

      if (event instanceof EndpointLevelEvent)
      {
         Endpoint endpoint = ((EndpointLevelEvent) event).getEndpoint();
         if (endpoint.isActive())
         {
            if (interruptable)
            {
               endpoint.pauseUntilInactivating(delayTime);
            }
            else
            {
               endpoint.pauseUntilInactive(delayTime);
            }
         }
      }
      else if (event instanceof ChannelLevelEvent)
      {
         ComChannel channel = ((ChannelLevelEvent) event).getComChannel();
         if (channel.isOpen())
         {
            if (interruptable)
            {
               channel.pauseUntilClosing(delayTime);
            }
            else
            {
               channel.pauseUntilClosed(delayTime);
            }
         }
      }
      else
      {
         Thread.sleep(delayTime);
      }
   }

   public long getTime()
   {
      return time;
   }

   public void setTime(long time)
   {
      this.time = time;
   }

   public int getSeverityMultiplier()
   {
      return severityMultiplier;
   }

   public void setSeverityMultiplier(int severityMultiplier)
   {
      this.severityMultiplier = severityMultiplier;
   }

   public boolean isInterruptable()
   {
      return interruptable;
   }

   public void setInterruptable(boolean interruptable)
   {
      this.interruptable = interruptable;
   }

}
