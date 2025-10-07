package com.cerner.fsi.oen.config.endpoint;

import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DirtyProperties;
import com.cerner.fsi.oen.common.property.DirtyPropertiesMappingRule;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.config.BaseContextualConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.dao.ContextualNameableDao;
import com.cerner.fsi.oen.config.dao.data.endpoint.BidirectionalEndpointDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.DestinationEndpointDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.SourceEndpointDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionEntryDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;
import com.cerner.fsi.oen.config.dao.endpoint.EndpointDao;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.util.PropertyUtils;
import com.cerner.fsi.oen.config.util.SubscriptionBuilder;
import com.cerner.fsi.oen.config.util.SubscriptionSupport;
import com.cerner.fsi.oen.model.comchannel.ComChannelListenerAliasAwareConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointProperties;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpointImpl;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ConnectionAdapterType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType.EndpointTypes;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.config.ProtocolType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionListType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.subscription.EventSubscription;

/**
 * Configuration API for Endpoint domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class EndpointConfigImpl extends BaseContextualConfig<Endpoint, EndpointDo, EndpointType> implements EndpointConfig
{
   public static final String NAME_BASE = "Endpoint";

   private volatile SubscriptionBuilder subscriptionBuilder;

   private volatile SubscriptionSupport subscriptionSupport;

   private volatile EndpointDao endpointDao;

   public EndpointConfigImpl()
   {
   }

   @Override
   protected EndpointRegistry initRegistry(OenContext oenContext)
   {
      return new EndpointRegistry(this, oenContext);
   }

   @Override
   protected void loadDependencyConfigs()
   {
      super.loadDependencyConfigs();
      subscriptionBuilder.load();
   }

   @Override
   protected void loadDependencyConfigs(String contextName)
   {
      super.loadDependencyConfigs(contextName);
      subscriptionBuilder.load(contextName);
   }

   @Override
   protected void clearDependencyConfigs()
   {
      subscriptionBuilder.clear();
      super.clearDependencyConfigs();
   }

   @Override
   protected void clearDependencyConfigs(String contextName)
   {
      subscriptionBuilder.clear(contextName);
      super.clearDependencyConfigs(contextName);
   }

   @Override
   protected String getConfigType()
   {
      return OenConfigI18n.get("oen.config.nameable.type_endpoint");
   }

   @Override
   public String generateName(Endpoint endpoint)
   {
      return super.generateName(endpoint);
   }

   @Override
   protected String deriveNameBase(Nameable... nameComponents)
   {
      ConnectionAdapter<?> connectionAdapter = null;
      Endpoint endpoint = null;

      for (Nameable nameable : nameComponents)
      {
         if (nameable instanceof Endpoint)
         {
            endpoint = (Endpoint) nameable;
         }
         else
         {
            connectionAdapter = (ConnectionAdapter<?>) nameable;
         }
      }

      String nameBase;

      if (connectionAdapter != null)
      {
         nameBase = deriveNameBase(connectionAdapter);
      }
      else
      {
         nameBase = NAME_BASE;
      }

      if (endpoint != null)
      {
         // FIXME use a regex instead
         if (endpoint instanceof SourceEndpoint)
         {
            if (!nameBase.contains("{in}"))
               nameBase += "{in}";
         }
         else
         {
            if (!nameBase.contains("{out}"))
               nameBase += "{out}";
         }
      }

      return nameBase;
   }

   protected String deriveNameBase(ConnectionAdapter<?> connectionAdapter)
   {
      String nameBase = null;

      if (connectionAdapter != null)
      {
         String connectionUri = null;
         try
         {
            connectionUri = connectionAdapter.getConnectionURI().toString();
         }
         catch (URISyntaxException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }

         if (connectionUri != null)
         {
            try
            {
               nameBase = URLDecoder.decode(connectionUri, "UTF-8");
            }
            catch (UnsupportedEncodingException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenConfigI18n.get("oen.config.endpoint.err.derive_name_base.decode", connectionUri), e);
               }

               nameBase = NAME_BASE;
            }
         }
      }

      if (nameBase == null)
      {
         nameBase = NAME_BASE;
      }

      return nameBase;
   }

   @Override
   public Endpoint create(String name, Class<? extends Protocol> protocolClass, Map<String, String> protocolProperties,
         Class<? extends ConnectionAdapter<?>> connectionAdapterClass, Map<String, String> connectionProperties, boolean isSource,
         boolean isDestination, Map<String, String> endpointProperties, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return create(name, protocolClass, protocolProperties, connectionAdapterClass, connectionProperties, isSource, isDestination,
            endpointProperties, oenContext);
   }

   @Override
   public Endpoint create(String name, Class<? extends Protocol> protocolClass, final Map<String, String> protocolPropertiesMap,
         Class<? extends ConnectionAdapter<?>> connectionAdapterClass, final Map<String, String> connectionPropertiesMap,
         boolean isSource, boolean isDestination, final Map<String, String> endpointPropertiesMap, OenContext oenContext)
   {
      BaseEndpoint baseEndpoint = null;
      if (name != null)
      {
         baseEndpoint = (BaseEndpoint) get(oenContext).get(name);
      }
      if (baseEndpoint == null)
      {
         if (isSource && !isDestination)
         {
            baseEndpoint = new SourceEndpointImpl(oenContext);
         }
         else if (isDestination && !isSource)
         {
            baseEndpoint = new DestinationEndpointImpl(oenContext);
         }
         else
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.create_endpoint.invalid_endpoint_type",
                  name));
         }
      }

      if (endpointPropertiesMap != null)
      {
         EndpointProperties endpointProperties = baseEndpoint.getEndpointProperties();
         new PropertyMapper.To(endpointProperties, new DescribedPropertiesMappingRule(true))
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return endpointPropertiesMap.get(propName);
            }
         };
         baseEndpoint.setEndpointProperties(endpointProperties);
      }

      if (protocolClass != null)
      {
         Protocol protocol;
         try
         {
            protocol = protocolClass.newInstance();
         }
         catch (Exception e)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.invalid_protocol_type", name,
                  protocolClass.getName()), e);
         }
         baseEndpoint.setProtocol(protocol);
      }

      if (protocolPropertiesMap != null)
      {
         Protocol protocol = baseEndpoint.getProtocol();
         if (protocol == null)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.properties.no_protocol_type", name));
         }

         new PropertyMapper.To(protocol)
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return protocolPropertiesMap.get(propName);
            }
         };
         baseEndpoint.setProtocol(protocol);
      }

      if (connectionAdapterClass != null && baseEndpoint.getConnectionAdapter() == null)
      {
         ConnectionAdapter<?> connectionAdapter;
         try
         {
            if (name == null)
            {
               connectionAdapter = connectionAdapterClass.newInstance();
               if (connectionPropertiesMap != null)
               {
                  ConnectionProperties connectionProperties = connectionAdapter.getConnectionProperties();
                  new PropertyMapper.To(connectionProperties, new DescribedPropertiesMappingRule(true))
                  {
                     @Override
                     public Object forEachProperty(String propName)
                     {
                        return connectionPropertiesMap.get(propName);
                     }
                  };
                  if (connectionProperties instanceof ComChannelListenerAliasAwareConnectionProperties)
                  {
                     ComChannelListenerAliasAwareConnectionProperties listenerAwareProps = (ComChannelListenerAliasAwareConnectionProperties) connectionProperties;
                     if (listenerAwareProps.getListenerAlias() == null)
                     {
                        String channelName = ComChannelConfig.ComChannelContext.channelName.get();
                        listenerAwareProps.setListenerAlias(channelName);
                     }
                  }
                  connectionAdapter.setConnectionProperties(connectionProperties);
               }
               name = doGenerateName(null, connectionAdapter, baseEndpoint);
            }

            if (baseEndpoint.getName() == null)
            {
               baseEndpoint.setName(name);
            }

            connectionAdapter = connectionAdapterClass.getConstructor(Endpoint.class).newInstance(baseEndpoint);
         }
         catch (Exception e)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.invalid_connection_type", name,
                  connectionAdapterClass.getName()), e);
         }
         baseEndpoint.setConnectionAdapter(connectionAdapter);
      }

      if (connectionPropertiesMap != null)
      {
         ConnectionAdapter<?> connectionAdapter = baseEndpoint.getConnectionAdapter();
         if (connectionAdapter == null)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.properties.no_connection_type", name));
         }

         ConnectionProperties connectionProperties = connectionAdapter.getConnectionProperties();
         new PropertyMapper.To(connectionProperties, new DescribedPropertiesMappingRule(true))
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return connectionPropertiesMap.get(propName);
            }
         };
         connectionAdapter.setConnectionProperties(connectionProperties);
      }

      try
      {
         baseEndpoint.init();
      }
      catch (Exception e)
      {
         throw new RuntimeException(OenConfigI18n.get("oen.config.endpoint.err.init_endpoint_exception", name), e);
      }

      return baseEndpoint;
   }

   @Override
   protected Endpoint loadOrCreate(EndpointDo endpointDo)
   {
      final String name = endpointDo.getName();
      final String contextName = endpointDo.getOenContextName();
      final boolean isSource = endpointDo instanceof SourceEndpointDo || endpointDo instanceof BidirectionalEndpointDo;
      final boolean isDestination = endpointDo instanceof DestinationEndpointDo || endpointDo instanceof BidirectionalEndpointDo;
      final String protocolType = endpointDo.getProtocolType();
      final String connectionType = endpointDo.getConnectionType();
      final PropertySetDo protocolProperties = endpointDo.getProtocolProperties();
      final PropertySetDo connectionProperties = endpointDo.getConnectionProperties();
      final PropertySetDo endpointProperties = endpointDo.getEndpointProperties();

      @SuppressWarnings("unchecked")
      final BaseEndpoint baseEndpoint = (BaseEndpoint) create(
            name,
            protocolType != null ? classMappings.get(Protocol.class, protocolType) : null,
            protocolProperties != null ? protocolProperties.propertiesToMap() : null,
            (Class<? extends ConnectionAdapter<?>>) (connectionType != null ? classMappings.get(ConnectionAdapter.class,
                  connectionType) : null), connectionProperties != null ? connectionProperties.propertiesToMap() : null, isSource,
            isDestination, endpointProperties != null ? endpointProperties.propertiesToMap() : null, contextName);

      if (baseEndpoint.getId() == null)
      {
         baseEndpoint.setId(endpointDo.getId());
      }
      baseEndpoint.setDescription(endpointDo.getDescription());

      baseEndpoint.setDedicated(endpointDo.isDedicatedInd());

      final SubscriptionSetDo subscriptionSetDo = endpointDo.getSubscriptions();
      if (subscriptionSetDo != null)
      {
         for (SubscriptionEntryDo subscriptionDo : subscriptionSetDo.getSubscriptions())
         {
            EventSubscription<Step, OpenEngineEvent> subscription = subscriptionBuilder.createSubscription(subscriptionDo,
                  contextName);
            baseEndpoint.subscribe(subscription);
         }
      }

      return baseEndpoint;
   }

   @Override
   public Endpoint create(EndpointType endpointType, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return create(endpointType, oenContext);
   }

   @Override
   public Endpoint create(EndpointType endpointType, OenContext oenContext)
   {
      final String contextName = oenContext.getName();

      final String name = endpointType.getName();
      final EndpointTypes type = endpointType.getType();
      final boolean isSource = type.equals(EndpointTypes.SOURCE) || type.equals(EndpointTypes.BIDIRECTIONAL);
      final boolean isDestination = type.equals(EndpointTypes.DESTINATION) || type.equals(EndpointTypes.BIDIRECTIONAL);

      @SuppressWarnings("unchecked")
      final BaseEndpoint baseEndpoint = (BaseEndpoint) create(name, classMappings.get(Protocol.class, endpointType.getProtocol()
            .getType()), XmlSchemaUtils.propertiesToMap(endpointType.getProtocol().getProtocolProperties()),
            (Class<? extends ConnectionAdapter<?>>) classMappings.get(ConnectionAdapter.class, endpointType.getConnectionAdapter()
                  .getType()), XmlSchemaUtils.propertiesToMap(endpointType.getConnectionAdapter().getConnectionProperties()),
            isSource, isDestination, XmlSchemaUtils.propertiesToMap(endpointType.getEndpointProperties()), contextName);

      baseEndpoint.setDescription(endpointType.getDescription());
      baseEndpoint.setDedicated(endpointType.isDedicated());
      baseEndpoint.setExclusionary(endpointType.isExclusionary());

      SubscriptionListType subscriptionListType = endpointType.getSubscriptions();

      if (subscriptionListType != null)
      {
         for (SubscriptionType subscriptionType : subscriptionListType.getSubscription())
         {
            baseEndpoint.subscribe(subscriptionBuilder.createSubscription(subscriptionType, contextName));
         }
      }

      return baseEndpoint;
   }

   @Override
   public EndpointDo toDataObject(Endpoint endpoint)
   {
      final EndpointDo endpointDo;

      final Long id = endpoint.getId();
      if (id == null)
      {
         if (endpoint.isSource() && endpoint.isDestination())
         {
            endpointDo = new BidirectionalEndpointDo();
         }
         else if (endpoint.isSource())
         {
            endpointDo = new SourceEndpointDo();
         }
         else
         {
            endpointDo = new DestinationEndpointDo();
         }
      }
      else
      {
         if (!isDataAccessEnabled())
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.data_access_disabled", getConfigType()));
         }

         endpointDo = endpointDao.findById(id);

         if (endpointDo == null)
         {
            return null;
         }
      }

      endpointDo.setName(endpoint.getName());
      endpointDo.setDescription(endpoint.getDescription());
      endpointDo.setOenContext(oenContextConfig.toDataObject(endpoint.getOenContext()));
      endpointDo.setDedicatedInd(endpoint.isDedicated());
      endpointDo.setExclusionaryInd(endpoint.isExclusionary());

      PropertySetDo endpointPropertySetDo = endpointDo.getEndpointProperties();
      if (endpointPropertySetDo == null)
      {
         endpointPropertySetDo = new PropertySetDo();
         endpointDo.setEndpointProperties(endpointPropertySetDo);
      }
      PropertyUtils.mapPropertySetDo(endpointPropertySetDo, endpoint.getEndpointProperties());

      PropertySetDo connectionPropertySetDo = endpointDo.getConnectionProperties();
      if (connectionPropertySetDo == null)
      {
         connectionPropertySetDo = new PropertySetDo();
         endpointDo.setConnectionProperties(connectionPropertySetDo);
      }
      final ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();
      if (connectionAdapter != null)
      {
         endpointDo.setConnectionType(classMappings.get(connectionAdapter.getClass()));

         PropertyUtils.mapPropertySetDo(connectionPropertySetDo, connectionAdapter.getConnectionProperties());
      }

      PropertySetDo protocolPropertySetDo = endpointDo.getProtocolProperties();
      if (protocolPropertySetDo == null)
      {
         protocolPropertySetDo = new PropertySetDo();
         endpointDo.setProtocolProperties(protocolPropertySetDo);
      }
      final Protocol protocol = endpoint.getProtocol();
      if (protocol != null)
      {
         endpointDo.setProtocolType(classMappings.get(protocol.getClass()));

         PropertyUtils.mapPropertySetDo(protocolPropertySetDo, protocol);
      }

      subscriptionSupport.setSubscribleDoSubscriptions(endpoint, endpointDo);

      return endpointDo;
   }

   @SuppressWarnings("unchecked")
   @Override
   public EndpointType toXmlObject(Endpoint endpoint, final ObjectFactory factory)
   {
      final EndpointType endpointType = factory.createEndpointType();

      if (endpoint.isSource() && endpoint.isDestination())
      {
         endpointType.setType(EndpointTypes.BIDIRECTIONAL);
      }
      else if (endpoint.isSource())
      {
         endpointType.setType(EndpointTypes.SOURCE);
      }
      else
      {
         endpointType.setType(EndpointTypes.DESTINATION);
      }

      endpointType.setName(endpoint.getName());
      endpointType.setDescription(endpoint.getDescription());
      endpointType.setDedicated(endpoint.isDedicated());
      endpointType.setExclusionary(endpoint.isExclusionary());
      endpointType.setSubscriptions(factory.createSubscriptionListType());

      final PropertiesType endpointProperties = factory.createPropertiesType();
      new PropertyMapper.From(endpoint.getEndpointProperties(), new DescribedPropertiesMappingRule(false),
            new DirtyPropertiesMappingRule(endpoint.getEndpointProperties().getClass()))
      {
         @Override
         public void forEachProperty(String propName, String propValue)
         {
            if (propValue != null)
            {
               PropertiesType.Property prop = factory.createPropertiesTypeProperty();
               prop.setName(propName);
               prop.setValue(propValue);
               endpointProperties.getProperty().add(prop);
            }
         };
      };
      endpointType.setEndpointProperties(endpointProperties);

      final ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();
      if (connectionAdapter != null)
      {
         ConnectionAdapterType connectionAdapterType = factory.createConnectionAdapterType();
         connectionAdapterType.setType(classMappings.get(connectionAdapter.getClass()));

         final PropertiesType connectionProperties = factory.createPropertiesType();
         new PropertyMapper.From(connectionAdapter.getConnectionProperties(), new DescribedPropertiesMappingRule(false),
               new DirtyPropertiesMappingRule((Class<? extends DirtyProperties>) connectionAdapter.getConnectionProperties()
                     .getClass()))
         {
            @Override
            public void forEachProperty(String propName, String propValue)
            {
               if (propValue != null)
               {
                  PropertiesType.Property prop = factory.createPropertiesTypeProperty();
                  prop.setName(propName);
                  prop.setValue(propValue);
                  connectionProperties.getProperty().add(prop);
               }
            };
         };
         connectionAdapterType.setConnectionProperties(connectionProperties);
         endpointType.setConnectionAdapter(connectionAdapterType);
      }

      final Protocol protocol = endpoint.getProtocol();
      if (protocol != null)
      {
         ProtocolType protocolType = factory.createProtocolType();
         protocolType.setType(classMappings.get(protocol.getClass()));

         final PropertiesType protocolProperties = factory.createPropertiesType();
         new PropertyMapper.From(protocol, new DescribedPropertiesMappingRule(false), new DirtyPropertiesMappingRule(
               protocol.getClass()))
         {
            @Override
            public void forEachProperty(String propName, String propValue)
            {
               if (propValue != null)
               {
                  PropertiesType.Property prop = factory.createPropertiesTypeProperty();
                  prop.setName(propName);
                  prop.setValue(propValue);
                  protocolProperties.getProperty().add(prop);
               }
            };
         };
         protocolType.setProtocolProperties(protocolProperties);
         endpointType.setProtocol(protocolType);
      }

      for (EventSubscription<Step, OpenEngineEvent> subscription : endpoint.getAllSubscriptions(false))
      {
         endpointType.getSubscriptions().getSubscription().add(subscriptionBuilder.toXmlObject(subscription, factory));
      }

      return endpointType;
   }

   @Override
   public EndpointRegistry get(String contextName)
   {
      return (EndpointRegistry) super.get(contextName);
   }

   @Override
   protected ContextualNameableDao<EndpointDo> getNameableDao()
   {
      return endpointDao;
   }

   public void setSubscriptionBuilder(SubscriptionBuilder subscriptionBuilder)
   {
      this.subscriptionBuilder = subscriptionBuilder;
      this.subscriptionSupport = new SubscriptionSupport(subscriptionBuilder);
   }

   public void setEndpointDao(EndpointDao endpointDao)
   {
      this.endpointDao = endpointDao;
   }

   public static final class EndpointRegistry extends BaseContextualRegistry<Endpoint, EndpointDo, EndpointType>
   {
      private EndpointRegistry(EndpointConfigImpl endpointConfig, OenContext oenContext)
      {
         super(endpointConfig, oenContext);
      }

      @Override
      public void registerNew(Endpoint nameable)
      {
         super.registerNew(nameable);
      }
   }
}
