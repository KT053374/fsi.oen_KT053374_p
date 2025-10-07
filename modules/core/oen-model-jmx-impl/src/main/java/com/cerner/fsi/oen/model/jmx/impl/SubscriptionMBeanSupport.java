package com.cerner.fsi.oen.model.jmx.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.util.SubscriptionBuilder;
import com.cerner.fsi.oen.config.util.SubscriptionBuilderImpl;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBeanFacet;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionMBean;

public abstract class SubscriptionMBeanSupport implements SubscriptionMBean
{
   private static final Logger log = LoggerFactory.getLogger(SubscriptionMBean.class);

   protected final StepConfig stepConfig;

   protected final ClassMappings classMappings;

   protected final OenMBeanRegistrar oenMBeanRegistrar;

   private final SubscriptionBuilder subscriptionBuilder = new SubscriptionBuilderImpl();

   private EventSubscription<Step, OpenEngineEvent> contextSubscription;

   public SubscriptionMBeanSupport(StepConfig stepConfig, ClassMappings classMappings, OenMBeanRegistrar oenMBeanRegistrar)
   {
      this.stepConfig = stepConfig;
      this.classMappings = classMappings;
      this.oenMBeanRegistrar = oenMBeanRegistrar;
   }

   protected abstract OenEventSubscriptionRegistry getSubscriptionRegistry();

   protected abstract OenContext getOenContext();

   @Override
   public synchronized void createSubscription(String eventType, boolean isBroadcastEnabled) throws IOException
   {
      try
      {
         contextSubscription = createEventSubscription(eventType, null, isBroadcastEnabled, null);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void createSubscription(String eventType, Map<String, String> eventProperties, boolean isBroadcastEnabled)
         throws IOException
   {
      try
      {
         contextSubscription = createEventSubscription(eventType, eventProperties, isBroadcastEnabled, null);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void addSubscriptionFacet(Integer sequence, String stepType, Map<String, String> stepProperties,
         String workPool) throws IOException
   {
      Step step;
      try
      {
         step = stepConfig.get(classMappings.get(Step.class, stepType), stepProperties);
         if (step == null)
         {
            step = stepConfig.create(null, classMappings.get(Step.class, stepType), stepProperties);
            stepConfig.registerNew(step);
            oenMBeanRegistrar.registerStepMBean(step);
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      addSubscriptionFacet(sequence, step.getName(), workPool);
   }

   @Override
   public synchronized void addSubscriptionFacet(Integer sequence, String stepName, String workPool) throws IOException
   {
      try
      {
         EventSubscriptionFacet<Step, OpenEngineEvent> subscriptionFacet = createEventSubscriptionFacet(sequence, stepName,
               workPool);
         contextSubscription.getFacets().add(subscriptionFacet);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void removeSubscriptionFacet() throws IOException
   {
      try
      {
         removeSubscriptionFacet0(contextSubscription.getFacets().size() - 1);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void removeSubscriptionFacet(int sequence) throws IOException
   {
      try
      {
         removeSubscriptionFacet0(sequence);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   private void removeSubscriptionFacet0(int sequence)
   {
      contextSubscription.getFacets().remove(sequence);
   }

   @Override
   public synchronized SubscriptionBean getContextSubscription() throws IOException
   {
      try
      {
         return contextSubscription != null ? createSubscriptionBean(contextSubscription) : null;
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   @Override
   public synchronized void subscribeWithContextSubscription() throws IOException
   {
      try
      {
         if (contextSubscription == null)
         {
            throw new IllegalStateException("contextSubscription = null");
         }

         if (!getSubscriptionRegistry().subscribe(contextSubscription))
         {
            throw new IllegalArgumentException();
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      removeContextSubscription();
   }

   @Override
   public synchronized void unsubscribeWithContextSubscription() throws IOException
   {
      try
      {
         if (contextSubscription == null)
         {
            throw new IllegalStateException("contextSubscription = null");
         }

         if (!getSubscriptionRegistry().unsubscribe(contextSubscription))
         {
            throw new IllegalArgumentException();
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      removeContextSubscription();
   }

   @Override
   public synchronized void removeContextSubscription()
   {
      contextSubscription = null;
   }

   @Override
   public synchronized void setContextSubscriptionEventProperty(String name, String value) throws IOException
   {
      try
      {
         if (contextSubscription == null)
         {
            throw new IllegalStateException("contextSubscription = null");
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }

      PropertyMapper.setProperty(contextSubscription, name, value);
   }

   @Override
   public synchronized List<SubscriptionBean> getSubscriptions() throws IOException
   {
      try
      {
         Collection<EventSubscription<Step, OpenEngineEvent>> subscriptions = getSubscriptionRegistry().getAllSubscriptions(true);
         List<SubscriptionBean> subscriptionBeans = new ArrayList<SubscriptionBean>(subscriptions.size());
         for (EventSubscription<Step, OpenEngineEvent> subscription : subscriptions)
         {
            subscriptionBeans.add(createSubscriptionBean(subscription));
         }

         return subscriptionBeans;
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new IOException(e.getMessage());
      }
   }

   private SubscriptionBean createSubscriptionBean(EventSubscription<Step, OpenEngineEvent> eventSubscription)
   {
      List<EventSubscriptionFacet<Step, OpenEngineEvent>> eventSubscriptionFacets = eventSubscription.getFacets();

      SubscriptionBeanFacet[] subscriptionBeanFacets = new SubscriptionBeanFacet[eventSubscriptionFacets.size()];
      for (int i = 0; i < eventSubscriptionFacets.size(); i++)
      {
         subscriptionBeanFacets[i] = createSubscriptionBeanFacet(eventSubscriptionFacets.get(i));
      }

      OpenEngineEvent event = eventSubscription.getEvent();

      SubscriptionBean subscriptionBean = new SubscriptionBean(classMappings.get(eventSubscription.getEvent().getClass()),
            event.getDescribedPropertiesStringMap(), subscriptionBeanFacets, eventSubscription.isBroadcastNotification());

      return subscriptionBean;
   }

   private SubscriptionBeanFacet createSubscriptionBeanFacet(EventSubscriptionFacet<Step, OpenEngineEvent> facet)
   {
      return new SubscriptionBeanFacet(facet.getSequence(), classMappings.get(facet.getSubscriber().getClass()),
            facet.getSubscriber().getName(), facet.getWorkPool());
   }

   private EventSubscription<Step, OpenEngineEvent> createEventSubscription(String eventType, Map<String, String> eventProperties,
         boolean isBroadcastEnabled, SubscriptionBeanFacet[] subscriptionBeanFacets)
   {
      EventSubscription<Step, OpenEngineEvent> eventSubscription = subscriptionBuilder.createSubscription(
            classMappings.get(OpenEngineEvent.class, eventType), eventProperties, isBroadcastEnabled, getOenContext());

      if (subscriptionBeanFacets != null)
      {
         for (SubscriptionBeanFacet subscriptionBeanFacet : subscriptionBeanFacets)
         {
            eventSubscription.getFacets().add(createEventSubscriptionFacet(subscriptionBeanFacet));
         }
      }

      return eventSubscription;
   }

   private EventSubscriptionFacet<Step, OpenEngineEvent> createEventSubscriptionFacet(SubscriptionBeanFacet subscriptionBeanFacet)
   {
      return createEventSubscriptionFacet(subscriptionBeanFacet.getSequence(), subscriptionBeanFacet.getStepName(),
            subscriptionBeanFacet.getWorkPoolName());
   }

   private EventSubscriptionFacet<Step, OpenEngineEvent> createEventSubscriptionFacet(Integer sequence, String stepName,
         String workPool)
   {
      Step step = stepConfig.get(stepName);
      if (step == null)
      {
         throw new IllegalArgumentException("stepName = " + stepName);
      }

      if (contextSubscription == null)
      {
         throw new IllegalStateException();
      }

      EventSubscriptionFacet<Step, OpenEngineEvent> subscriptionFacet = new EventSubscriptionFacet<Step, OpenEngineEvent>(step,
            contextSubscription.getEvent());

      return subscriptionFacet;
   }
}
