package com.cerner.fsi.oen.model.jmx.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.management.NotCompliantMBeanException;
import javax.management.ObjectName;
import javax.management.StandardMBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.comserver.jmx.ComChannelMBean;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelImpl;
import com.cerner.fsi.oen.model.comchannel.ComChannelProperties;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointUtils;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;

public abstract class BaseComChannelMBeanFacade extends StandardMBean implements ComChannelMBean
{
   protected static final Logger log = LoggerFactory.getLogger(ComChannelMBean.class);

   protected final ComChannel comChannel;

   protected final ComChannelConfig comChannelConfig;

   private final EndpointConfig endpointConfig;

   protected final OenMBeanRegistrar oenMBeanRegistrar;

   protected final SubscriptionMBeanSupport subscriptionMBeanSupport;

   public BaseComChannelMBeanFacade(ComChannel comChannel, ComChannelConfig comChannelConfig, EndpointConfig endpointConfig,
         StepConfig stepConfig, ClassMappings classMappings, OenMBeanRegistrar oenMBeanRegistrar) throws NotCompliantMBeanException
   {
      super(ComChannelMBean.class);

      this.comChannel = comChannel;
      this.comChannelConfig = comChannelConfig;
      this.endpointConfig = endpointConfig;
      this.oenMBeanRegistrar = oenMBeanRegistrar;
      this.subscriptionMBeanSupport = new ComChannelSubscriptionMBeanSupport(comChannel, stepConfig, classMappings,
            oenMBeanRegistrar);
   }

   @Override
   public synchronized void addSourceEndpoint(String name) throws IOException
   {
      Endpoint endpoint = endpointConfig.get(comChannel.getOenContext().getName()).get(name);
      if (endpoint == null)
      {
         throw new IllegalArgumentException();
      }

      if (!(endpoint.isSource()))
      {
         throw new IllegalArgumentException();
      }

      comChannel.addEndpoint((SourceEndpoint) endpoint);
   }

   @Override
   public synchronized void removeSourceEndpoint(String name) throws IOException
   {
      Endpoint endpoint = endpointConfig.get(comChannel.getOenContext().getName()).get(name);
      if (endpoint == null)
      {
         throw new IllegalArgumentException();
      }

      if (!(endpoint.isSource()))
      {
         throw new IllegalArgumentException();
      }

      comChannel.removeEndpoint((SourceEndpoint) endpoint);
   }

   @Override
   public synchronized void addDestinationEndpoint(String name) throws IOException
   {
      Endpoint endpoint = endpointConfig.get(comChannel.getOenContext().getName()).get(name);
      if (endpoint == null)
      {
         throw new IllegalArgumentException();
      }

      if (!(endpoint instanceof DestinationEndpoint))
      {
         throw new IllegalArgumentException();
      }

      comChannel.addEndpoint((DestinationEndpoint) endpoint);
   }

   @Override
   public synchronized void removeDestinationEndpoint(String name) throws IOException
   {
      Endpoint endpoint = endpointConfig.get(comChannel.getOenContext().getName()).get(name);
      if (endpoint == null)
      {
         throw new IllegalArgumentException();
      }

      if (!(endpoint instanceof DestinationEndpoint))
      {
         throw new IllegalArgumentException();
      }

      comChannel.removeEndpoint((DestinationEndpoint) endpoint);
   }

   @Override
   public synchronized ObjectName[] getSourceEndpoints() throws IOException
   {
      return getEndpointObjectNames(comChannel.getSourceEndpoints());
   }

   @Override
   public synchronized ObjectName[] getDestinationEndpoints() throws IOException
   {
      return getEndpointObjectNames(comChannel.getDestinationEndpoints());
   }

   private ObjectName[] getEndpointObjectNames(Set<? extends Endpoint> endpoints)
   {
      List<ObjectName> endpointNames = new ArrayList<ObjectName>(endpoints.size());

      for (Endpoint ep : endpoints)
      {
         endpointNames.add(oenMBeanRegistrar.getObjectName(Endpoint.class, ep.getName()));
      }

      return endpointNames.toArray(new ObjectName[0]);
   }

   @Override
   public synchronized String getName() throws IOException
   {
      return comChannel.getName();
   }

   @Override
   public synchronized String getDescription() throws IOException
   {
      return comChannel.getDescription();
   }

   @Override
   public synchronized void setDescription(String description) throws IOException
   {
      ((ComChannelImpl) comChannel).setDescription(description);
   }

   @Override
   public synchronized boolean isAutoStart() throws IOException
   {
      return comChannel.isAutoStart();
   }

   @Override
   public synchronized void setAutoStart(boolean autoStart) throws IOException
   {
      ((ComChannelImpl) comChannel).setAutoStart(autoStart);
   }

   @Override
   public synchronized Map<String, String> getComChannelProperties() throws IOException
   {
      return comChannel.getComChannelProperties().getDescribedPropertiesStringMap();
   }

   @Override
   public synchronized void setComChannelProperty(String name, String value) throws IOException
   {
      ComChannelProperties properties = comChannel.getComChannelProperties();
      PropertyMapper.setProperty(properties, name, value);
      comChannel.setComChannelProperties(properties);
   }

   @Override
   public synchronized void setComChannelProperties(final Map<String, String> nvPairs) throws IOException
   {
      ComChannelProperties properties = comChannel.getComChannelProperties();
      PropertyMapper.setProperties(properties, nvPairs);
      comChannel.setComChannelProperties(properties);
   }

   @Override
   public synchronized Map<String, String> getRouterProperties() throws IOException
   {
      Router<?> router = comChannel.getRouter();
      return router != null ? router.getRouterProperties().getDescribedPropertiesStringMap() : null;
   }

   @Override
   public synchronized void setRouterProperty(String name, String value) throws IOException
   {
      Router<?> router = comChannel.getRouter();
      if (router == null)
      {
         throw new IllegalStateException();
      }

      RouterProperties properties = router.getRouterProperties();
      PropertyMapper.setProperty(properties, name, value);
      router.setRouterProperties(properties);
   }

   @Override
   public synchronized void setRouterProperties(final Map<String, String> nvPairs) throws IOException
   {
      Router<?> router = comChannel.getRouter();
      if (router == null)
      {
         throw new IllegalStateException();
      }

      RouterProperties properties = router.getRouterProperties();
      PropertyMapper.setProperties(properties, nvPairs);
      router.setRouterProperties(properties);
   }

   @Override
   public synchronized ObjectName getComserver() throws IOException
   {
      return oenMBeanRegistrar.getObjectName(OenContext.class, comChannel.getOenContext().getName());
   }

   @Override
   public synchronized void delete() throws IOException
   {
      String name = comChannel.getName();

      try
      {
         Collection<String> endpointNames = NameableUtils.toNames(EndpointUtils.dedicatedEndpoints(comChannel.getEndpoints()));

         comChannelConfig.delete(comChannel);

         for (String endpointName : endpointNames)
         {
            oenMBeanRegistrar.unregisterEndpointMBean(endpointName);
         }

         oenMBeanRegistrar.unregisterComChannelMBean(name);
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
   public synchronized void createSubscription(String eventType, boolean isBroadcastEnabled) throws IOException
   {
      subscriptionMBeanSupport.createSubscription(eventType, isBroadcastEnabled);
   }

   @Override
   public synchronized void createSubscription(String eventType, Map<String, String> eventProperties, boolean isBroadcastEnabled)
         throws IOException
   {
      subscriptionMBeanSupport.createSubscription(eventType, eventProperties, isBroadcastEnabled);
   }

   @Override
   public synchronized void addSubscriptionFacet(Integer sequence, String stepType, Map<String, String> stepProperties,
         String workPool) throws IOException
   {
      subscriptionMBeanSupport.addSubscriptionFacet(sequence, stepType, stepProperties, workPool);
   }

   @Override
   public synchronized void addSubscriptionFacet(Integer sequence, String stepName, String workPool) throws IOException
   {
      subscriptionMBeanSupport.addSubscriptionFacet(sequence, stepName, workPool);
   }

   @Override
   public synchronized void removeSubscriptionFacet() throws IOException
   {
      subscriptionMBeanSupport.removeSubscriptionFacet();
   }

   @Override
   public synchronized void removeSubscriptionFacet(int sequence) throws IOException
   {
      subscriptionMBeanSupport.removeSubscriptionFacet(sequence);
   }

   @Override
   public synchronized SubscriptionBean getContextSubscription() throws IOException
   {
      return subscriptionMBeanSupport.getContextSubscription();
   }

   @Override
   public synchronized void subscribeWithContextSubscription() throws IOException
   {
      subscriptionMBeanSupport.subscribeWithContextSubscription();
   }

   @Override
   public synchronized void unsubscribeWithContextSubscription() throws IOException
   {
      subscriptionMBeanSupport.unsubscribeWithContextSubscription();
   }

   @Override
   public synchronized void removeContextSubscription() throws IOException
   {
      subscriptionMBeanSupport.removeContextSubscription();
   }

   @Override
   public synchronized void setContextSubscriptionEventProperty(String name, String value) throws IOException
   {
      subscriptionMBeanSupport.setContextSubscriptionEventProperty(name, value);
   }

   @Override
   public synchronized List<SubscriptionBean> getSubscriptions() throws IOException
   {
      return subscriptionMBeanSupport.getSubscriptions();
   }

   private static class ComChannelSubscriptionMBeanSupport extends SubscriptionMBeanSupport
   {
      final ComChannel comChannel;

      ComChannelSubscriptionMBeanSupport(ComChannel comChannel, StepConfig stepConfig, ClassMappings classMappings,
            OenMBeanRegistrar oenMBeanRegistrar)
      {
         super(stepConfig, classMappings, oenMBeanRegistrar);

         this.comChannel = comChannel;
      }

      @Override
      protected OenEventSubscriptionRegistry getSubscriptionRegistry()
      {
         return comChannel;
      }

      @Override
      protected OenContext getOenContext()
      {
         return comChannel.getOenContext();
      }
   }
}
