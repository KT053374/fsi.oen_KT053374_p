package com.cerner.fsi.oen.config.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DirtyPropertiesMappingRule;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.dao.data.property.PropertyEntryDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionEntryDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionStepRelationDo;
import com.cerner.fsi.oen.config.dao.data.workpool.WorkPoolDo;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionStepRefListType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionStepRefListType.StepRef;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;

public class SubscriptionBuilderImpl implements SubscriptionBuilder
{
   private WorkPoolConfig workPoolConfig;

   private StepConfig stepConfig;

   private OenContextConfig oenContextConfig;

   private ClassMappings classMappings;

   public SubscriptionBuilderImpl()
   {
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> createSubscription(Class<? extends OpenEngineEvent> eventClass,
         Map<String, String> eventProperties, boolean broadcastNotification, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return createSubscription(eventClass, eventProperties, broadcastNotification, oenContext);
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> createSubscription(Class<? extends OpenEngineEvent> eventClass,
         final Map<String, String> eventProperties, boolean broadcastNotification, OenContext oenContext)
   {
      OpenEngineEvent event;
      try
      {
         event = eventClass.getConstructor(OenContext.class).newInstance(oenContext);
      }
      catch (Exception e)
      {
         throw new IllegalStateException(OenConfigI18n.get("oen.subscription.builder.err.invalid_event_type", eventClass), e);
      }

      if (eventProperties != null)
      {
         new PropertyMapper.To(event, new DescribedPropertiesMappingRule(true))
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return eventProperties.get(propName);
            }
         };
      }

      EventSubscription<Step, OpenEngineEvent> subscription = new EventSubscription<Step, OpenEngineEvent>(event,
            broadcastNotification);

      return subscription;
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionEntryDo subscriptionEntryDo, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return createSubscription(subscriptionEntryDo, oenContext);
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionEntryDo subscriptionEntryDo, OenContext oenContext)
   {
      PropertySetDo subscriptionPropertySetDo = subscriptionEntryDo.getSubscriptionProperties();

      EventSubscription<Step, OpenEngineEvent> subscription = createSubscription(classMappings.get(OpenEngineEvent.class,
            subscriptionEntryDo.getEventType()), subscriptionPropertySetDo != null ? subscriptionPropertySetDo.propertiesToMap()
            : null, subscriptionEntryDo.isBroadcastEnabled(), oenContext);

      List<SubscriptionStepRelationDo> subscriptionStepRelationDos = subscriptionEntryDo.getSteps();
      if (subscriptionStepRelationDos != null)
      {
         for (SubscriptionStepRelationDo subscriptionStepRelationDo : subscriptionStepRelationDos)
         {
            Step step = stepConfig.get(subscriptionStepRelationDo.getStep().getName());
            if (step == null)
            {
               throw new IllegalArgumentException(OenConfigI18n.get("oen.config.step.not_found",
                     subscriptionStepRelationDo.getStep().getName()));
            }

            WorkPoolDo workPoolDo = subscriptionStepRelationDo.getWorkPool();
            String workPoolName = workPoolDo != null ? workPoolDo.getName() : null;
            subscription.getFacets().add(
                  new EventSubscriptionFacet<Step, OpenEngineEvent>(step, subscription.getEvent(),
                        subscriptionStepRelationDo.getSequence(), workPoolName));
         }
      }

      return subscription;
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionType subscriptionType, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return createSubscription(subscriptionType, oenContext);
   }

   @Override
   public EventSubscription<Step, OpenEngineEvent> createSubscription(SubscriptionType subscriptionType, OenContext oenContext)
   {
      EventSubscription<Step, OpenEngineEvent> subscription = createSubscription(
            classMappings.get(OpenEngineEvent.class, subscriptionType.getEvent()),
            XmlSchemaUtils.propertiesToMap(subscriptionType.getSubscriptionProperties()), subscriptionType.isBroadcast(),
            oenContext);

      // Auto-sequence to use if there is no sequence explicitly set on an element.
      int autoSequence = 0;

      for (StepRef stepRef : subscriptionType.getSteps().getStepRef())
      {
         Step step = stepConfig.get(stepRef.getName());
         if (step == null)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.step.err.not_found", stepRef.getName()));
         }

         String workPoolName = stepRef.getWorkPool();
         Integer explicitSequence = stepRef.getSequence();

         subscription.getFacets().add(
               new EventSubscriptionFacet<Step, OpenEngineEvent>(step, subscription.getEvent(),
                     explicitSequence != null ? explicitSequence : autoSequence, workPoolName));

         autoSequence++;
      }

      return subscription;
   }

   @Override
   public SubscriptionEntryDo toDataObject(EventSubscription<Step, OpenEngineEvent> subscription)
   {
      final SubscriptionEntryDo subscriptionDo = new SubscriptionEntryDo();

      OpenEngineEvent event = subscription.getEvent();
      subscriptionDo.setEventType(classMappings.get(subscription.getEvent().getClass()));
      subscriptionDo.setBroadcastEnabled(subscription.isBroadcastNotification());

      PropertySetDo subscriptionPropertySetDo = subscriptionDo.getSubscriptionProperties();
      if (subscriptionPropertySetDo == null)
      {
         subscriptionPropertySetDo = new PropertySetDo();
         subscriptionDo.setSubscriptionProperties(subscriptionPropertySetDo);
      }
      if (subscriptionPropertySetDo.getProperties() == null)
      {
         subscriptionPropertySetDo.setProperties(new HashMap<String, PropertyEntryDo>());
      }
      else
      {
         subscriptionPropertySetDo.getProperties().clear();
      }
      final PropertySetDo propertySetDo = subscriptionPropertySetDo;
      new PropertyMapper.From(event, new DescribedPropertiesMappingRule(false), new DirtyPropertiesMappingRule(event.getClass()))
      {
         @Override
         public void forEachProperty(String propName, String propValue)
         {
            PropertyEntryDo propertyEntryDo = new PropertyEntryDo(propName, propValue);
            propertyEntryDo.setPropertySet(propertySetDo);
            propertySetDo.getProperties().put(propName, propertyEntryDo);
         }
      };

      List<EventSubscriptionFacet<Step, OpenEngineEvent>> facets = subscription.getFacets();
      List<SubscriptionStepRelationDo> subscriptionStepRelationDos = new ArrayList<SubscriptionStepRelationDo>(facets.size());

      for (EventSubscriptionFacet<Step, OpenEngineEvent> facet : subscription.getFacets())
      {
         SubscriptionStepRelationDo subscriptionStepRelationDo = new SubscriptionStepRelationDo();
         subscriptionStepRelationDo.setSubscription(subscriptionDo);
         subscriptionStepRelationDo.setSequence(facet.getSequence());

         OenWorkPoolDescriptor workPoolDescriptor = workPoolConfig.get(event.getOenContext()).get(facet.getWorkPool());
         if (workPoolDescriptor != null)
         {
            subscriptionStepRelationDo.setWorkPool(workPoolConfig.toDataObject(workPoolDescriptor));
         }

         subscriptionStepRelationDo.setStep(stepConfig.toDataObject(facet.getSubscriber()));
         subscriptionStepRelationDos.add(subscriptionStepRelationDo);
      }

      if (subscriptionDo.getSteps() == null)
      {
         subscriptionDo.setSteps(subscriptionStepRelationDos);
      }
      else
      {
         subscriptionDo.getSteps().retainAll(subscriptionStepRelationDos);
         subscriptionDo.getSteps().addAll(subscriptionStepRelationDos);
      }

      return subscriptionDo;
   }

   @Override
   public SubscriptionType toXmlObject(EventSubscription<Step, OpenEngineEvent> subscription, final ObjectFactory factory)
   {
      final SubscriptionType subscriptionType = factory.createSubscriptionType();

      final OpenEngineEvent event = subscription.getEvent();

      subscriptionType.setEvent(classMappings.get(event.getClass()));

      final PropertiesType subscriptionProperties = factory.createPropertiesType();
      new PropertyMapper.From(event, new DescribedPropertiesMappingRule(false), new DirtyPropertiesMappingRule(event.getClass()))
      {
         @Override
         public void forEachProperty(String propName, String propValue)
         {
            if (propValue != null)
            {
               PropertiesType.Property prop = factory.createPropertiesTypeProperty();
               prop.setName(propName);
               prop.setValue(propValue);
               subscriptionProperties.getProperty().add(prop);
            }
         }
      };
      subscriptionType.setSubscriptionProperties(subscriptionProperties);

      final SubscriptionStepRefListType subscriptionStepRefListType = factory.createSubscriptionStepRefListType();
      for (EventSubscriptionFacet<Step, OpenEngineEvent> facet : subscription.getFacets())
      {
         StepRef stepRef = factory.createSubscriptionStepRefListTypeStepRef();
         stepRef.setName(facet.getSubscriber().getName());
         stepRef.setSequence(facet.getSequence());
         stepRef.setWorkPool(facet.getWorkPool());

         subscriptionStepRefListType.getStepRef().add(stepRef);
      }
      subscriptionType.setSteps(subscriptionStepRefListType);

      return subscriptionType;
   }

   @Override
   public void load()
   {
      if (!oenContextConfig.isLoaded())
      {
         oenContextConfig.load();
      }

      if (!workPoolConfig.isLoaded())
      {
         workPoolConfig.load();
      }

      if (!stepConfig.isLoaded())
      {
         stepConfig.load();
      }
   }

   @Override
   public void load(String contextName)
   {
      if (!oenContextConfig.isLoaded())
      {
         oenContextConfig.load();
      }

      if (!workPoolConfig.isLoaded(contextName))
      {
         workPoolConfig.load(contextName);
      }

      if (!stepConfig.isLoaded())
      {
         stepConfig.load();
      }
   }

   @Override
   public void clear()
   {
      stepConfig.clear();
      workPoolConfig.clear();
      oenContextConfig.clear();
   }

   @Override
   public void clear(String contextName)
   {
      workPoolConfig.clear(contextName);
      oenContextConfig.clear(contextName);
   }

   public void setWorkPoolConfig(WorkPoolConfig workPoolConfig)
   {
      this.workPoolConfig = workPoolConfig;
   }

   public void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   public void setClassMappings(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }
}
