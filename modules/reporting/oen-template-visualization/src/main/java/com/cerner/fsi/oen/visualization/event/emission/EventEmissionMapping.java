
package com.cerner.fsi.oen.visualization.event.emission;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.cerner.common.core.types.Pair;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.message.MessageSplitEvent;
import com.cerner.fsi.oen.plugin.step.core.message.SplitMessageStep;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.core.receiveack.MalformedAcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentStep;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentTimeoutException;
import com.cerner.fsi.oen.plugin.step.core.route.RouteStep;
import com.cerner.fsi.oen.plugin.step.core.script.GeneralMessageLevelScriptException;
import com.cerner.fsi.oen.plugin.step.haad.HaadAcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadAcknowledgmentReceivedStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadActivateTransactionStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadCheckDownloadsReadyStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadDownloadReadyStatusEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadDownloadSavedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadFilterEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadFilterStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadNonacknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.haad.HaadNotifyUploadResultStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadRefreshTransactionStatusStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadSaveDownloadException;
import com.cerner.fsi.oen.plugin.step.haad.HaadSaveDownloadStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadStoreRetrieveQueueIdStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadStoreUploadMessageLogIdStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadTransactionActivatedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadUpdateTransactionStatusStep;
import com.cerner.fsi.oen.plugin.step.haad.HaadUpdateTroubleshootingInfoException;
import com.cerner.fsi.oen.stats.OenSeverityLevel;
import com.cerner.fsi.oen.visualization.event.emission.EmittedEvent.Context;
import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.jdbc.JDBCException;


public class EventEmissionMapping
{
   static Map<Class<?>, EventEmission> map = new HashMap<Class<?>, EventEmission>();
   
   static
   {
      map.put(SplitMessageStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            List<PropertyWrapper> props = Collections.singletonList(getProperty(stepContext, "splitLabel"));
            EmittedEvent ee = new EmittedEvent(MessageSplitEvent.class, props, 1, 1, null);
            return Arrays.asList(new EmittedEvent[]{ee});
         }
      });
      
      map.put(RouteStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            List<EmittedEvent> events = new ArrayList<EmittedEvent>();
        
            Map<Context, List<String>> contexts = parseFilters(stepContext.getProperties());
            
            if(contexts != null)
            {
               for(Entry<Context,List<String>> entry : contexts.entrySet())
               {
                  for(String value : entry.getValue())
                  {
                     events.add(new EmittedEvent(MessageSentEvent.class,  null, 0, 1, Pair.create(entry.getKey(), value)));
                  }
               }
            }
            
            return events;
         }

         private Map<Context, List<String>> parseFilters(List<PropertyWrapper> properties)
         {
            Map<Context, List<String>> contexts = new HashMap<EmittedEvent.Context, List<String>>();
            String filters = getProperty(properties, "filters").getValue();
            Context context;
            if(filters.startsWith("chann"))
            {
               context = Context.CHANNEL;
            }
            else if(filters.startsWith("conn"))
            {
               context = Context.CONNECTION;
            }
            else
            {
               //invalid
               return null;
            }
            
            filters = filters.substring(filters.indexOf("{")+1, filters.indexOf("}"));
            List<String> values = new ArrayList<String>();
            values.add(filters.trim());
            contexts.put(context, values);
            
            return contexts;
         }
      });

      map.put(ReceiveAcknowledgmentStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            List<EmittedEvent> events = new ArrayList<EmittedEvent>();
            events.add(new EmittedEvent(AcknowledgmentReceivedEvent.class, null, 0, 1, null));
            events.add(new EmittedEvent(ReceiveAcknowledgmentException.class, null, 0, 1, null));
            events.add(new EmittedEvent(ReceiveAcknowledgmentTimeoutException.class, null, 0, 1, null));

            if(getProperty(stepContext, "scriptName") != null)
            {
               events.add(new EmittedEvent(GeneralMessageLevelScriptException.class, null, 0, 1, null));
               events.add(new EmittedEvent(MalformedAcknowledgmentReceivedException.class, null, 0, 1, null));
            }
            
            if(getProperty(stepContext, "verify") != null && "true".equals(getProperty(stepContext, "verify").getValue()))
            {
               events.add(new EmittedEvent(GeneralMessageLevelTypeConversionException.class, null, 0, 1, null));
               
               if(getProperty(stepContext, "scriptName") == null) //make sure it wasn't already added above
               {
                  events.add(new EmittedEvent(MalformedAcknowledgmentReceivedException.class, null, 0, 1, null));
               }
            }
            
            return events;
         }
      });

      map.put(HaadAcknowledgmentReceivedStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            return Arrays.asList(new EmittedEvent(HaadAcknowledgmentReceivedEvent.class, null, 0, 1, null),
                                 new EmittedEvent(HaadNonacknowledgmentReceivedException.class, null, 0, 1, null));
         }
      });

      map.put(HaadCheckDownloadsReadyStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            EmittedEvent ee = new EmittedEvent(HaadDownloadReadyStatusEvent.class, null, 0, EmittedEvent.UNBOUNDED_MAX, null);
            
            //if the poll log fails
            EmittedEvent ex = new EmittedEvent(HaadUpdateTroubleshootingInfoException.class, 
                  Arrays.asList(new PropertyWrapper("severityLevel", String.valueOf(OenSeverityLevel.SEVERITY_LEVEL_FATAL))), 0, 1, null);
            
            return Arrays.asList(new EmittedEvent[]{ee, ex});
         }
      });

      map.put(HaadSaveDownloadStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            EmittedEvent ee = new EmittedEvent(HaadDownloadSavedEvent.class, null, 0, 1, null);
            
            //wraps DomainCallExecption
            EmittedEvent ex = new EmittedEvent(HaadSaveDownloadException.class, null, 0, 1, null);
            return Arrays.asList(new EmittedEvent[]{ee, ex});
         }
      });

      map.put(HaadFilterStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            List<EmittedEvent> events = new ArrayList<EmittedEvent>();
            
            PropertyWrapper headerNameProp = getProperty(stepContext, "headerName");
            PropertyWrapper filterValuesProp = getProperty(stepContext, "filterValues");
            if(filterValuesProp != null)
            {
               String[] filterValues = filterValuesProp.getValue().split(",");
               for(String filterValue : filterValues)
               {
                  List<PropertyWrapper> eventProps = new ArrayList<PropertyWrapper>();
                  eventProps.add(new PropertyWrapper("filterName", headerNameProp.getValue()));
                  eventProps.add(new PropertyWrapper("filterValue", filterValue));
                  events.add(new EmittedEvent(HaadFilterEvent.class, eventProps, 0, 1, null));
               }
            }
            
            return events;
         }
      });
      
      map.put(HaadActivateTransactionStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            return Arrays.asList(new EmittedEvent(HaadTransactionActivatedEvent.class, null, 0, 1, null));
         }
      });
      
      map.put(HaadRefreshTransactionStatusStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            return generalWrappedException(stepContext, JDBCException.class);
         }
      });

      
      map.put(HaadUpdateTransactionStatusStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            //wraps JDBCException
            return generalWrappedException(stepContext, JDBCException.class);
         }
      });
      
      map.put(HaadNotifyUploadResultStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            //wraps DomainCallException
            return generalWrappedException(stepContext, DomainCallException.class);
         }
      });
      
      map.put(HaadStoreUploadMessageLogIdStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            return Arrays.asList(new EmittedEvent(HaadUpdateTroubleshootingInfoException.class, null, 0, 1, null));
         }
      });
      
      map.put(HaadStoreRetrieveQueueIdStep.class, new EventEmission()
      {
         @Override
         public List<EmittedEvent> getEmittedEvents(StepContext stepContext)
         {
            return Arrays.asList(new EmittedEvent(HaadUpdateTroubleshootingInfoException.class, null, 0, 1, null));
         }
      });
     
   }
   
   private static List<EmittedEvent> generalWrappedException(StepContext stepContext, Class<?> exceptionType)
   {
      List<PropertyWrapper> properties = new ArrayList<PropertyWrapper>();
      if(RuntimeException.class.isAssignableFrom(exceptionType))
      {
         properties.add(new PropertyWrapper("severityLevel", String.valueOf(OenSeverityLevel.SEVERITY_LEVEL_FATAL)));
      }
      else
      {
         properties.add(new PropertyWrapper("severityLevel", String.valueOf(OenSeverityLevel.SEVERITY_LEVEL_NORMAL)));
      }
      
      if(stepContext != null && stepContext.getParentEvent() != null)
      {
         if(MessageLevelEvent.class.isAssignableFrom(stepContext.getParentEvent()))
         {
            return Arrays.asList(new EmittedEvent(GeneralMessageLevelException.class, properties, 0, 1, null)); //if at message level
         }
         else if(ProcessLevelEvent.class.isAssignableFrom(stepContext.getParentEvent()))
         {
            return Arrays.asList(new EmittedEvent(GeneralProcessLevelException.class, properties, 0, 1, null)); //if at message level
         }
      }
      
      //if we don't know the context, return both
      return Arrays.asList(new EmittedEvent(GeneralProcessLevelException.class, properties, 0, 1, null),  //if at process level
                           new EmittedEvent(GeneralMessageLevelException.class, properties, 0, 1, null)); //if at message level
   }

   
   private static PropertyWrapper getProperty(List<PropertyWrapper> properties, String name)
   {
      if(properties != null)
      {
         for(PropertyWrapper property : properties)
         {
            if(property.getName().equals(name))
            {
               return property;
            }
         }
      }
      
      return null;
   }
   
   private static PropertyWrapper getProperty(StepContext stepContext, String name)
   {
      return getProperty(stepContext.getProperties(), name);
   }
   
   public static List<EmittedEvent> getEmittedEvent(Class<?> stepClass, StepContext stepContext)
   {
      EventEmission emission = map.get(stepClass);
      if(emission != null)
      {
         return emission.getEmittedEvents(stepContext);
      }
      
      return null;
   }
   
//   public static List<EmittedEvent> getEmittedEvent(Class<?> stepClass, List<PropertyWrapper> properties)
//   {
//      return getEmittedEvent(stepClass, new StepContext(null, properties));
//   }
}
