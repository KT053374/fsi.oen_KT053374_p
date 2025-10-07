
package com.cerner.fsi.oen.visualization;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Stack;

import javax.xml.bind.JAXBException;

import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.GenericXmlContextLoader;
import org.xml.sax.SAXException;

import com.cerner.common.core.types.Pair;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.DefaultSubscriptionsType;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.schema.xml.bind.template.EndpointTemplateDefinitionType;
import com.cerner.fsi.oen.schema.xml.bind.template.NamedStepTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.PropertiesTemplateType;
import com.cerner.fsi.oen.schema.xml.bind.template.SubscriptionTemplateDefinitionType;
import com.cerner.fsi.oen.schema.xml.bind.template.TemplateType;
import com.cerner.fsi.oen.visualization.event.emission.EmittedEvent.Context;
import com.cerner.fsi.oen.visualization.event.emission.EventEmissionMapping;
import com.cerner.fsi.oen.visualization.event.emission.StepContext;
import com.cerner.fsi.oen.visualization.xml.wrapper.PropertyWrapper;
import com.cerner.fsi.oen.visualization.xml.wrapper.StepWrapper;
import com.cerner.fsi.oen.visualization.xml.wrapper.SubscriptionWrapper;


@ContextConfiguration(locations = { "/spring/oen-template-visualization.xml" })
public class TemplateTracer
{
   protected OenContext oenContext;
   
   public static void main(String[] args) throws SAXException, IOException, JAXBException, Exception
   {
      String OUTPUT_DIR = "\\\\filesrvwhq\\fsidev\\DOC\\Feature\\MULTI\\HAAD\\Documentation\\oen";
      //String OUTPUT_DIR = "c:/temp/oen";
      TemplateTracer tracer = new TemplateTracer();
      Event event = tracer.trace("/com/cerner/fsi/oen/plugin/template/haad/oen-template-definition-haad-file-submission.xml",
            "/com/cerner/fsi/oen/plugin/step/haad/export/oen-default-config.xml");

      new HtmlVisualization(OUTPUT_DIR+File.separator+"submit.html").visualize(event); 
      
      
      event = tracer.trace("/com/cerner/fsi/oen/plugin/template/haad/oen-template-definition-haad-file-retrieval.xml",
            "/com/cerner/fsi/oen/plugin/step/haad/export/oen-default-config.xml");

      new HtmlVisualization(OUTPUT_DIR+File.separator+"retrieve.html").visualize(event);
   }
   
   TemplateType tt;
   String ttPath;
   
   Map<DefaultSubscriptionsType,String> dsts;
   
   public Event trace(String templateDefinitionPath, String defaultConfigPath) throws SAXException, IOException, JAXBException, Exception
   {
      return trace(templateDefinitionPath, defaultConfigPath, "/com/cerner/fsi/oen/config/export/oen-default-config.xml");
   }
   
   public Event trace(String templateDefinitionPath, String...defaultConfigPaths) throws SAXException, IOException, JAXBException, Exception
   {
      GenericXmlContextLoader loader = new GenericXmlContextLoader();
      ApplicationContext context = loader.loadContext(new String[] {"classpath:/spring/oen-test-core.xml", "classpath:/spring/oen-template-visualization.xml"});

      oenContext = (OenContext)context.getBean("testContext");
          
      ttPath = templateDefinitionPath;
      tt = XmlSchemaUtils.loadTemplateDefinitionXml(TemplateTracer.class.getResourceAsStream(templateDefinitionPath), false);
      
      dsts = new LinkedHashMap<DefaultSubscriptionsType, String>();
      for(String defaultConfigPath : defaultConfigPaths)
      {
         dsts.put(XmlSchemaUtils.loadConfigDefaultsXml(TemplateTracer.class.getResourceAsStream(defaultConfigPath), false), defaultConfigPath);
      }
      
      return trace(new Stack<Object>(), "MessageFlowEvent", null, null);
   }
   
   private Class<? extends OpenEngineEvent> mapEventName(String type)
   {
      return (Class<? extends OpenEngineEvent>) oenContext.getClassMappings().getGroup(com.cerner.fsi.oen.model.event.OpenEngineEvent.class).get(type);
   }
   
   protected Event trace(Stack<Object> stack, String eventType, List<PropertyWrapper> properties, Pair<Context,String> context)
   {
      Event event = new Event();
      event.type = eventType;
      event.eventClass = mapEventName(event.type);
      event.properties = properties;
      event.context = context;
      
      //prevent recursive loops
      int searchIndex = stack.search(event);
      if(searchIndex != -1)
      {
         Event other = (Event)stack.get(stack.size()-searchIndex);
         event.subscriptions = Arrays.<Subscription>asList(new ReferenceSubscription(other));
         return event;
      }
      
      List<SubscriptionWrapper> subscriptions = getSubscriptions(eventType, properties, context);
      
      if(subscriptions != null)
      {
         stack.push(event);
         event.subscriptions = new ArrayList<Subscription>();
         for(SubscriptionWrapper subscription : subscriptions)
         {
            event.subscriptions.add(trace(stack, subscription, context));
         }
         stack.pop();
      }
      
      return event;
   }
   
   protected Subscription trace(Stack<Object> stack, SubscriptionWrapper subscriptionWrapper, Pair<Context,String> context)
   {
      Subscription subscription = new Subscription();
      subscription.sourceDefinition = subscriptionWrapper.getSourceDefinition();
      
      stack.push(subscription);
      
      if(subscriptionWrapper.getSteps() != null)
      {
         subscription.steps = new ArrayList<Step>(subscriptionWrapper.getSteps().size());
         for(StepWrapper stepWrapper : subscriptionWrapper.getSteps())
         {
            subscription.steps.add(trace(stack, stepWrapper, mapEventName(subscriptionWrapper.getEvent()), context));
         }
      }
      
      subscription.properties = subscriptionWrapper.getProperties();
      
      stack.pop();
      
      return subscription;
   }
   
   protected Step trace(Stack<Object> stack, StepWrapper stepWrapper, Class<? extends OpenEngineEvent> parentEvent, Pair<Context,String> context)
   {
      if(stepWrapper.getStepType() == StepWrapper.StepType.STEP_REF)
      {
         System.out.println("Finding reference: "+stepWrapper.getName());
         stepWrapper = findNamedStep(stepWrapper);
      }
      
      if(stepWrapper == null)
      {
         //System.out.println("abc");
      }
      
      Step step = new Step();
      step.name = stepWrapper.getName();
      step.type = stepWrapper.getType();
      step.workPool = stepWrapper.getWorkPool();
      step.stepClass = oenContext.getClassMappings().getGroup(com.cerner.fsi.oen.model.step.Step.class).get(step.type);
      step.properties = stepWrapper.getStepProperties();
      
      stack.push(step);
      
      List<com.cerner.fsi.oen.visualization.event.emission.EmittedEvent> emittedEvents = EventEmissionMapping.getEmittedEvent(step.stepClass, new StepContext(parentEvent, stepWrapper.getStepProperties()));
      if(emittedEvents != null)
      {
         step.emittedEvents = new ArrayList<EventEmission>(emittedEvents.size());
         for(com.cerner.fsi.oen.visualization.event.emission.EmittedEvent ee : emittedEvents)
         {
            EventEmission emission = new EventEmission();
            String eventType = oenContext.getClassMappings().get(ee.getEventClass());
            emission.min = ee.getMin();
            emission.max = ee.getMax();
            emission.event = trace(stack, eventType, ee.getProperties(), ee.getContext() != null ? ee.getContext() : context);
            step.emittedEvents.add(emission);
         }
      }
      
      stack.pop();
      
      return step;
   }
   
   protected StepWrapper findNamedStep(StepWrapper ref)
   {
      for(NamedStepTemplateType step : tt.getSteps().getStep())
      {
         if(step.getName().equals(ref.getName()))
         {
            return new StepWrapper.Template.Named(step, ref);
         }
      }
      
      for(DefaultSubscriptionsType dst : dsts.keySet())
      {
         for(StepType step : dst.getSteps().getStep())
         {
            if(step.getName().equals(ref.getName()))
            {
               return new StepWrapper.Default.Named(step, ref);
            }
         }
      }
      
      return null;
   }
   
   private List<SubscriptionWrapper> getSubscriptions(String eventName, List<PropertyWrapper> properties, Pair<Context,String> context)
   {
      if(context == null)
      {
         return getSubscriptions(eventName, properties);
      }

      EndpointTemplateDefinitionType endpoint = null;
      
      if(context.getFirstValue().equals(Context.CONNECTION))
      {
         for(EndpointTemplateDefinitionType e : tt.getComChannel().getDestinationEndpoints().getEndpoint())
         {
            if(context.getSecondValue().equals(e.getConnectionAdapter().getType()))
            {
               endpoint = e;
               break;
            }
         }
      }
      else
      {
         for(EndpointTemplateDefinitionType e : tt.getComChannel().getDestinationEndpoints().getEndpoint())
         {
            if("ComChannelContributor".equals(e.getConnectionAdapter().getType()))
            {
               for(PropertiesTemplateType.Property p : e.getConnectionAdapter().getConnectionProperties().getProperty())
               {
                  if("channelType".equals(p.getName()) && context.getSecondValue().equals(p.getValue()))
                  {
                     endpoint = e;
                     break;
                  }
               }
            }
         }
      }
      
      //TODO: not really sure how I should be handling this...feels pretty hardcoded
      //set acknowledgeable property for MessageSentEvent
      if(endpoint != null && BestMatch.getEventClass(oenContext, eventName).equals(MessageSentEvent.class))
      {
         String acknowledgeable = "false".equals(PropertyWrapper.getProperty(PropertyWrapper.Template.wrapProperties(endpoint.getEndpointProperties()), "acknowledgmentDriven")) ? "false" : "true";
         properties = properties != null ? new ArrayList<PropertyWrapper>(properties) : new ArrayList<PropertyWrapper>();
         properties.add(new PropertyWrapper("acknowledgable", acknowledgeable));
      }

      BestMatch matcher = new BestMatch(oenContext, eventName, properties);
      
      if(endpoint != null && endpoint.getSubscriptions() != null)
      {
         for(SubscriptionTemplateDefinitionType subscription : endpoint.getSubscriptions().getSubscription())
         {
            matcher.checkMatch(new SubscriptionWrapper.Template(subscription, ttPath));
         }
      }
      
      if(endpoint != null && BestMatch.getEventClass(oenContext, eventName).equals(MessageSentEvent.class))
      {
         //if we matched a MessageSentEvent at the endpoint level, return
         if(matcher.getMatchingSubscriptions() != null && matcher.getMatchingSubscriptions().size() > 0)
         {
            return matcher.getMatchingSubscriptions();
         }
      }
           
      //default level
      for(Entry<DefaultSubscriptionsType,String> dst : dsts.entrySet())
      {
         matcher.nextLevel();
         
         for(SubscriptionType st : dst.getKey().getSubscriptions().getSubscription())
         {
            matcher.checkMatch(new SubscriptionWrapper.Default(st, dst.getValue()));
         }
      }
      
      return matcher.getMatchingSubscriptions();
   }

   
   private static class BestMatch
   {
      private final OenContext oenContext;
      private final String eventName;
      private final List<PropertyWrapper> properties;
      
      private String previousLevelBestMatchEventType = null;
      private int previousLevelBestMatchCount = -1;
      
      private String bestMatchEventType = null;
      private int bestMatchCount = -1;
      
      private List<SubscriptionWrapper> bestMatches = new ArrayList<SubscriptionWrapper>();
      
      public BestMatch(OenContext oenContext, String eventName, List<PropertyWrapper> properties)
      {
         this.oenContext = oenContext;
         this.eventName = eventName;
         this.properties = properties;
      }
      
      public void nextLevel()
      {
         if(bestMatchEventType != null)
         {
            previousLevelBestMatchEventType = bestMatchEventType;
            previousLevelBestMatchCount = bestMatchCount;
         }
         
         bestMatchEventType = null;
         bestMatchCount = -1;
      }
      
      public List<SubscriptionWrapper> getMatchingSubscriptions()
      {
         return bestMatches;
      }
      
      public void checkMatch(SubscriptionWrapper subscription)
      {
         if(isMatchingEventClass(subscription.getEvent(), eventName))
         {
            boolean match = true;
            int matchCount = 0;
            if(properties != null)
            {
               for(PropertyWrapper property : properties)
               {
                  if(subscription.getProperties() != null)
                  {
                     for(PropertyWrapper p : subscription.getProperties())
                     {
                        if(p.getName().equals(property.getName()))
                        {
                           if(p.getValue().equals(property.getValue()))
                           {
                              matchCount++;
                           }
                           else
                           {
                              match = false;
                              break;
                           }
                        }
                     }
                  }
               }
            }
            
            if(match)
            {
               //first make sure it's better than the previous level
               if(compareMatch(subscription.getEvent(), matchCount, previousLevelBestMatchEventType, previousLevelBestMatchCount) > 0)
               {
                  //then see if it's better or equal to the current level
                  int compare = compareMatch(subscription.getEvent(), matchCount, bestMatchEventType, bestMatchCount);
                  if(compare > 0)
                  {
                     //better match, reset
                     bestMatches.clear();
                     bestMatchCount = matchCount;
                     bestMatchEventType = subscription.getEvent();
                  }
                  
                  if(compare >= 0)
                  {
                     bestMatches.add(subscription);
                  }
               }
            }
         }
      }
      
      /**
       * @return >1 if the first event is a better match
       *         0  if the first event is an equal match to the second one
       *         <1 if the first event is a worse match
       */
      private int compareMatch(String eventName1, int propMatchCount1, String eventName2, int propMatchCount2)
      {
         int compare = compareEventClass(eventName1, eventName2);
         if(compare != 0)
         {
            return compare;
         }
         
         //same class...check properties
         return propMatchCount1 - propMatchCount2;
      }
      
      
      /**
      * @return >1 if the first event class is a more discrete class
      *         0  if the event classes are the same
      *         <1 if the first event class is a less discrete class
      */
      private int compareEventClass(String eventClass1, String eventClass2)
      {
         if(eventClass1 == null)
         {
            return eventClass2 == null ? 0 : -1;
         }
         else if(eventClass2 == null)
         {
            return 1;
         }
         
         if(eventClass1.equals(eventClass2))
         {
            return 0;
         }
         else if(getEventClass(oenContext, eventClass1).isAssignableFrom(getEventClass(oenContext, eventClass2)))
         {
            return -1;
         }
         else if(getEventClass(oenContext, eventClass2).isAssignableFrom(getEventClass(oenContext, eventClass1)))
         {
            return 1;
         }
         else
         {
            throw new IllegalArgumentException(eventClass1+" cannot be compared to "+eventClass2);
         }
      }
      
      private boolean isMatchingEventClass(String subscriptionEventType, String eventType)
      {
         return isEventType(subscriptionEventType, eventType) || isEventTypeSubclass(subscriptionEventType, eventType);
      }

      public static Class<?> getEventClass(OenContext oenContext, String eventType)
      {
         return oenContext.getClassMappings().getGroup(com.cerner.fsi.oen.model.event.OpenEngineEvent.class).get(eventType);
      }
      
      private boolean isEventTypeSubclass(String eventType, String checkType)
      {
         return !isEventType(eventType, checkType) && getEventClass(oenContext, eventType).isAssignableFrom(getEventClass(oenContext, checkType));
      }
      
      private boolean isEventType(String eventType, String checkType)
      {
         return getEventClass(oenContext, eventType).equals(getEventClass(oenContext, checkType));
      }
   }
   
   private List<SubscriptionWrapper> getSubscriptions(String eventName, List<PropertyWrapper> properties)
   {
      BestMatch matcher = new BestMatch(oenContext, eventName, properties);

      for(SubscriptionTemplateDefinitionType st : tt.getComChannel().getSubscriptions().getSubscription())
      {
         matcher.checkMatch(new SubscriptionWrapper.Template(st, ttPath));
      }
      
      for(Entry<DefaultSubscriptionsType,String> dst : dsts.entrySet())
      {
         matcher.nextLevel();
         
         for(SubscriptionType st : dst.getKey().getSubscriptions().getSubscription())
         {
            matcher.checkMatch(new SubscriptionWrapper.Default(st, dst.getValue()));
         }
      }
      
      return matcher.getMatchingSubscriptions();
   }
   
//   private static SubscriptionWrapper getSubscription(TemplateType tt, String eventName, List<PropertyWrapper> properties)
//   {
//      int bestMatchCount = -1;
//      SubscriptionWrapper bestMatch = null;
//      for(SubscriptionTemplateDefinitionType st : tt.getComChannel().getSubscriptions().getSubscription())
//      {
//         if(st.getEvent().equals(eventName))
//         {
//            boolean match = true;
//            int matchCount = 0;
//            SubscriptionWrapper w = new SubscriptionWrapper.Template(st);
//            for(PropertyWrapper property : properties)
//            {
//               for(PropertyWrapper p : w.getProperties())
//               {
//                  if(p.getName().equals(property.getName()))
//                  {
//                     if(p.getValue().equals(property.getValue()))
//                     {
//                        matchCount++;
//                     }
//                     else
//                     {
//                        match = false;
//                        break;
//                     }
//                  }
//               }
//            }
//            
//            if(match && matchCount > bestMatchCount)
//            {
//               bestMatch = w;
//            }
//         }
//         
//         return bestMatch;
//      }
//      
//      return null;
//   }
//   
//   private static SubscriptionWrapper getSubscription(DefaultSubscriptionsType dst, String eventName, List<PropertyWrapper> properties)
//   {
//      int bestMatchCount = -1;
//      SubscriptionWrapper bestMatch = null;
//      for(SubscriptionType st : dst.getSubscriptions().getSubscription())
//      {
//         if(st.getEvent().equals(eventName))
//         {
//            boolean match = true;
//            int matchCount = 0;
//            SubscriptionWrapper w = new SubscriptionWrapper.Default(st);
//            for(PropertyWrapper property : properties)
//            {
//               for(PropertyWrapper p : w.getProperties())
//               {
//                  if(p.getName().equals(property.getName()))
//                  {
//                     if(p.getValue().equals(property.getValue()))
//                     {
//                        matchCount++;
//                     }
//                     else
//                     {
//                        match = false;
//                        break;
//                     }
//                  }
//               }
//            }
//            
//            if(match && matchCount > bestMatchCount)
//            {
//               bestMatch = w;
//            }
//         }
//         
//         return bestMatch;
//      }
//      
//      return null;
//   }
}
