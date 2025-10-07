package com.cerner.fsi.oen.plugin.step.haad;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.haad.i18n.OenHaadStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class })
public class HaadFilterStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(HaadFilterStep.class);
   
   @Property
   private volatile String headerName;

   @Property
   private volatile List<String> filterValues;

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      FlowMessageContext messageContext = event.getMessageContext();
      MessageHeaders exchangeMessageHeaders = messageContext.getMessageExchange().getMessageHeaders();

      
      if(messageContext.isSkipped())
      {
         if(log.isDebugEnabled())
         {
            log.debug(OenHaadStepI18n.get("oen.step.haad.HaadFilterStep.message_skipped"), messageContext);
         }
         return;
      }
      
      if (StringUtils.isEmpty(headerName))
      {
         return;
      }

      Object headerValue = exchangeMessageHeaders.get(headerName);

      if (headerValue == null)
      {
         return;
      }
      
      String stringHeaderValue = headerValue.toString();
      
      if(StringUtils.isEmpty(stringHeaderValue))
      {
         return;
      }
      
      if (filterValues != null)
      {
         for (String s : filterValues)
         {
            if (StringUtils.equalsIgnoreCase(s, stringHeaderValue))
            {
               getStepManager(event).submitEvent(new HaadFilterEvent(messageContext, headerName, stringHeaderValue));
               return;
            }
         }
      }
   }

   public String getHeaderName()
   {
      return headerName;
   }

   public void setHeaderName(String headerName)
   {
      this.headerName = headerName;
   }

   public List<String> getFilterValues()
   {
      return filterValues;
   }

   public void setFilterValues(List<String> filterValues)
   {
      this.filterValues = filterValues;
   }
}
