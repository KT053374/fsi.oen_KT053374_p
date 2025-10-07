package com.cerner.fsi.oen.model.jmx.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.management.NotCompliantMBeanException;
import javax.management.ObjectName;
import javax.management.StandardMBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.comserver.jmx.EndpointMBean;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointProperties;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.stats.util.TypeDescriptorConverter;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;

public abstract class BaseEndpointMBeanFacade extends StandardMBean implements EndpointMBean
{
   protected static final Logger log = LoggerFactory.getLogger(EndpointMBean.class);

   protected final Endpoint endpoint;

   protected final EndpointConfig endpointConfig;

   private final ClassMappings classMappings;

   protected final OenMBeanRegistrar oenMBeanRegistrar;

   protected final SubscriptionMBeanSupport subscriptionMBeanSupport;

   private final TypeDescriptorConverter typeDescriptorConverter = new TypeDescriptorConverter();

   public BaseEndpointMBeanFacade(Endpoint endpoint, EndpointConfig endpointConfig, StepConfig stepConfig,
         ClassMappings classMappings, OenMBeanRegistrar oenMBeanRegistrar) throws NotCompliantMBeanException
   {
      super(EndpointMBean.class);

      this.endpoint = endpoint;
      this.endpointConfig = endpointConfig;
      this.subscriptionMBeanSupport = new EndpointSubscriptionMBeanSupport(endpoint, stepConfig, classMappings, oenMBeanRegistrar);
      this.classMappings = classMappings;
      this.oenMBeanRegistrar = oenMBeanRegistrar;
   }

   @Override
   public synchronized String getName() throws IOException
   {
      try
      {
         return endpoint.getName();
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
   public synchronized String getDescription() throws IOException
   {
      try
      {
         return endpoint.getDescription();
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
   public synchronized void setDescription(String description) throws IOException
   {
      try
      {
         ((BaseEndpoint) endpoint).setDescription(description);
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
   public synchronized boolean isSource() throws IOException
   {
      try
      {
         return endpoint.isSource();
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
   public synchronized boolean isDestination() throws IOException
   {
      try
      {
         return endpoint.isDestination();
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
   public synchronized boolean isDedicated() throws IOException
   {
      try
      {
         return endpoint.isDedicated();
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
   public synchronized boolean isExclusionary() throws IOException
   {
      try
      {
         return endpoint.isExclusionary();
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
   public synchronized ObjectName[] getAllRegisteredComChannels() throws IOException
   {
      return getComChannelObjectNames(endpoint.getRegisteredComChannels());
   }

   @Override
   public synchronized ObjectName[] getComChannelsRegisteredAsSource() throws IOException
   {
      return getComChannelObjectNames(endpoint.isSource() ? ((SourceEndpoint) endpoint).getRegisteredComChannels() : null);
   }

   @Override
   public synchronized ObjectName[] getComChannelsRegisteredAsDestination() throws IOException
   {
      return getComChannelObjectNames(endpoint.isDestination() ? ((DestinationEndpoint) endpoint).getRegisteredComChannels() : null);
   }

   private ObjectName[] getComChannelObjectNames(Collection<ComChannel> comChannels) throws IOException
   {
      if (comChannels == null)
      {
         return new ObjectName[0];
      }

      List<ObjectName> comChannelNames = new ArrayList<ObjectName>(comChannels.size());

      for (ComChannel c : comChannels)
      {
         comChannelNames.add(oenMBeanRegistrar.getObjectName(ComChannel.class, c.getName()));
      }

      return comChannelNames.toArray(new ObjectName[0]);
   }

   @Override
   public synchronized TypeDescriptor getEndpointDescriptor() throws IOException
   {
      return typeDescriptorConverter.convertDescribedType(endpoint.getClass(), classMappings);
   }

   @Override
   public synchronized Map<String, String> getEndpointProperties() throws IOException
   {
      return endpoint.getEndpointProperties().getDescribedPropertiesStringMap();
   }

   @Override
   public synchronized void setEndpointProperty(String name, String value) throws IOException
   {
      EndpointProperties properties = endpoint.getEndpointProperties();
      PropertyMapper.setProperty(properties, name, value);
      endpoint.setEndpointProperties(properties);
   }

   @Override
   public synchronized void setEndpointProperties(final Map<String, String> nvPairs) throws IOException
   {
      EndpointProperties properties = endpoint.getEndpointProperties();
      PropertyMapper.setProperties(properties, nvPairs);
      endpoint.setEndpointProperties(properties);
   }

   @Override
   public synchronized TypeDescriptor getConnectionDescriptor() throws IOException
   {
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();
      return connectionAdapter != null ? typeDescriptorConverter.convertDescribedType(connectionAdapter.getClass(), classMappings)
            : null;
   }

   @Override
   public synchronized Map<String, String> getConnectionProperties() throws IOException
   {
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();

      if (connectionAdapter == null)
      {
         return null;
      }

      return connectionAdapter.getConnectionProperties().getDescribedPropertiesStringMap();
   }

   @Override
   public synchronized void setConnectionProperty(String name, String value) throws IOException
   {
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();
      if (connectionAdapter == null)
      {
         throw new IllegalStateException();
      }

      ConnectionProperties properties = connectionAdapter.getConnectionProperties();
      PropertyMapper.setProperty(properties, name, value);
      connectionAdapter.setConnectionProperties(properties);
   }

   @Override
   public synchronized void setConnectionProperties(final Map<String, String> nvPairs) throws IOException
   {
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();
      if (connectionAdapter == null)
      {
         throw new IllegalStateException();
      }

      ConnectionProperties properties = connectionAdapter.getConnectionProperties();
      PropertyMapper.setProperties(properties, nvPairs);
      connectionAdapter.setConnectionProperties(properties);
   }

   @Override
   public synchronized TypeDescriptor getProtocolDescriptor() throws IOException
   {
      Protocol protocol = endpoint.getProtocol();
      return protocol != null ? typeDescriptorConverter.convertDescribedType(protocol.getClass(), classMappings) : null;
   }

   @Override
   public synchronized Map<String, String> getProtocolProperties() throws IOException
   {
      Protocol protocol = endpoint.getProtocol();
      if (protocol == null)
      {
         return null;
      }

      return protocol.getDescribedPropertiesStringMap();
   }

   @Override
   public synchronized void setProtocolProperty(String name, String value) throws IOException
   {
      if (endpoint.getProtocol() == null)
      {
         throw new IllegalStateException();
      }

      Protocol protocol = endpoint.getProtocol();
      PropertyMapper.setProperty(protocol, name, value);
      endpoint.setProtocol(protocol);
   }

   @Override
   public synchronized void setProtocolProperties(final Map<String, String> nvPairs) throws IOException
   {
      final Protocol protocol = endpoint.getProtocol();
      if (protocol == null)
      {
         throw new IllegalStateException();
      }

      PropertyMapper.setProperties(protocol, nvPairs);
      endpoint.setProtocol(protocol);
   }

   @Override
   public synchronized ObjectName getComserver() throws IOException
   {
      return oenMBeanRegistrar.getObjectName(OenContext.class, endpoint.getOenContext().getName());
   }

   protected OenEventSubscriptionRegistry getSubscriptionRegistry()
   {
      return endpoint;
   }

   @Override
   public synchronized void delete() throws IOException
   {
      String name = endpoint.getName();

      try
      {
         endpointConfig.delete(endpoint);
         oenMBeanRegistrar.unregisterEndpointMBean(name);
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

   private static class EndpointSubscriptionMBeanSupport extends SubscriptionMBeanSupport
   {
      final Endpoint endpoint;

      EndpointSubscriptionMBeanSupport(Endpoint endpoint, StepConfig stepConfig, ClassMappings classMappings,
            OenMBeanRegistrar oenMBeanRegistrar)
      {
         super(stepConfig, classMappings, oenMBeanRegistrar);

         this.endpoint = endpoint;
      }

      @Override
      protected OenEventSubscriptionRegistry getSubscriptionRegistry()
      {
         return endpoint;
      }

      @Override
      protected OenContext getOenContext()
      {
         return endpoint.getOenContext();
      }
   }
}
