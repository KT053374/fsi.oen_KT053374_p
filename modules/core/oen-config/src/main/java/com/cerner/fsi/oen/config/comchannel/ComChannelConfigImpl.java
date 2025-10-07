package com.cerner.fsi.oen.config.comchannel;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DirtyProperties;
import com.cerner.fsi.oen.common.property.DirtyPropertiesMappingRule;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.config.BaseContextualConfig;
import com.cerner.fsi.oen.config.dao.ContextualNameableDao;
import com.cerner.fsi.oen.config.dao.comchannel.ComChannelDao;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.config.dao.data.comchannel.DestinationEndpointComChannelRelationDo;
import com.cerner.fsi.oen.config.dao.data.comchannel.EndpointComChannelRelationDo;
import com.cerner.fsi.oen.config.dao.data.comchannel.SourceEndpointComChannelRelationDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertyEntryDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionEntryDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.util.PropertyUtils;
import com.cerner.fsi.oen.config.util.SubscriptionBuilder;
import com.cerner.fsi.oen.config.util.SubscriptionSupport;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelImpl;
import com.cerner.fsi.oen.model.comchannel.ComChannelProperties;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointUtils;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.router.BaseRouter;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointRefListType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointRefListType.EndpointRef;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.config.RouterType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionListType;
import com.cerner.fsi.oen.schema.xml.bind.config.SubscriptionType;
import com.cerner.fsi.oen.subscription.EventSubscription;

/**
 * Configuration API for ComChannel domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class ComChannelConfigImpl extends BaseContextualConfig<ComChannel, ComChannelDo, ComChannelType> implements
      ComChannelConfig
{
   public static final String PSEUDO_PROPERTY_COMCHANNEL_TEMPLATE = "comChannelTemplate";

   private volatile EndpointConfig endpointConfig;

   private volatile ComChannelDao comChannelDao;

   private volatile SubscriptionBuilder subscriptionBuilder;

   private volatile SubscriptionSupport subscriptionSupport;

   public ComChannelConfigImpl()
   {
   }

   @Override
   protected void loadDependencyConfigs()
   {
      super.loadDependencyConfigs();

      subscriptionBuilder.load();

      if (!endpointConfig.isLoaded())
      {
         endpointConfig.load();
      }
   }

   @Override
   protected void loadDependencyConfigs(String contextName)
   {
      super.loadDependencyConfigs(contextName);

      subscriptionBuilder.load(contextName);

      if (!endpointConfig.isLoaded(contextName))
      {
         endpointConfig.load(contextName);
      }
   }

   @Override
   protected void clearDependencyConfigs()
   {
      endpointConfig.clear();
      subscriptionBuilder.clear();
      super.clearDependencyConfigs();
   }

   @Override
   protected void clearDependencyConfigs(String contextName)
   {
      endpointConfig.clear(contextName);
      subscriptionBuilder.clear(contextName);
      super.clearDependencyConfigs(contextName);
   }

   @Override
   protected String getConfigType()
   {
      return OenConfigI18n.get("oen.config.nameable.type_comchannel");
   }

   @Override
   protected ComChannelRegistry initRegistry(OenContext oenContext)
   {
      return new ComChannelRegistry(this, oenContext);
   }

   @Override
   protected String deriveNameBase(Nameable... nameComponents)
   {
      return "ComChannel";
   }

   @Override
   public ComChannel create(String name, String channelType, String template, boolean isAutoStart,
         Class<? extends Router<?>> routerClass, Map<String, String> routerProperties, Map<String, String> comChannelProperties,
         String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return create(name, channelType, template, isAutoStart, routerClass, routerProperties, comChannelProperties, oenContext);
   }

   @Override
   public ComChannel create(String name, String channelType, String template, boolean isAutoStart,
         Class<? extends Router<?>> routerClass, final Map<String, String> routerPropertiesMap,
         final Map<String, String> comChannelPropertiesMap, OenContext oenContext)
   {
      ComChannelImpl baseComChannel = null;
      if (name != null)
      {
         baseComChannel = (ComChannelImpl) get(oenContext).get(name);
      }
      if (baseComChannel == null)
      {
         baseComChannel = new ComChannelImpl(oenContext);
         baseComChannel.setName(name);
      }

      baseComChannel.setType(channelType);
      baseComChannel.setTemplate(template);
      baseComChannel.setAutoStart(isAutoStart);

      final Router<?> router;
      if (routerClass != null)
      {
         try
         {
            router = routerClass.getConstructor(ComChannel.class).newInstance(baseComChannel);
         }
         catch (Exception e)
         {
            throw new IllegalArgumentException(OenConfigI18n.get("oen.config.comchannel.err.invalid_router_type", name,
                  routerClass.getName()), e);
         }

         baseComChannel.setRouter(router);

         if (routerPropertiesMap != null)
         {
            RouterProperties routerProperties = router.getRouterProperties();
            new PropertyMapper.To(routerProperties)
            {
               @Override
               public Object forEachProperty(String propName)
               {
                  return routerPropertiesMap.get(propName);
               }
            };
            router.setRouterProperties(routerProperties);
         }
      }

      if (comChannelPropertiesMap != null)
      {
         ComChannelProperties comChannelProperties = baseComChannel.getComChannelProperties();
         new PropertyMapper.To(comChannelProperties)
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return comChannelPropertiesMap.get(propName);
            }
         };
         baseComChannel.setComChannelProperties(comChannelProperties);
      }

      return baseComChannel;
   }

   @Override
   protected ComChannel loadOrCreate(ComChannelDo comChannelDo)
   {
      final String name = comChannelDo.getName();
      final String contextName = comChannelDo.getOenContextName();
      final PropertySetDo routerProperties = comChannelDo.getRouterProperties();
      final PropertySetDo comChannelProperties = comChannelDo.getComChannelProperties();
      final String routerType = comChannelDo.getRouterType();
      String template = comChannelProperties != null ? comChannelProperties.propertiesToMap().get(
            PSEUDO_PROPERTY_COMCHANNEL_TEMPLATE) : null;

      @SuppressWarnings("unchecked")
      final ComChannelImpl baseComChannel = (ComChannelImpl) create(name, comChannelDo.getType(), template,
            comChannelDo.isAutostartInd(),
            routerType != null ? (Class<? extends Router<?>>) classMappings.get(Router.class, routerType) : null,
            routerProperties != null ? routerProperties.propertiesToMap() : null,
            comChannelProperties != null ? comChannelProperties.propertiesToMap() : null, contextName);

      if (baseComChannel.getId() == null)
      {
         baseComChannel.setId(comChannelDo.getId());
      }
      baseComChannel.setDescription(comChannelDo.getDescription());

      final Set<EndpointComChannelRelationDo> endpointRelationDos = comChannelDo.getEndpoints();
      if (endpointRelationDos != null)
      {
         for (EndpointComChannelRelationDo erdo : endpointRelationDos)
         {
            Endpoint endpoint = endpointConfig.get(contextName).get(erdo.getEndpoint().getName());
            if (endpoint == null)
            {
               throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.not_found", erdo.getEndpoint()
                     .getName()));
            }

            if (erdo instanceof SourceEndpointComChannelRelationDo)
            {
               if (!(endpoint.isSource()))
               {
                  throw new IllegalStateException(OenConfigI18n.get("oen.config.comchannel.err.invalid_endpoint_mapping",
                        comChannelDo.getName()));
               }
            }
            else if (erdo instanceof DestinationEndpointComChannelRelationDo)
            {
               if (!(endpoint instanceof DestinationEndpoint))
               {
                  throw new IllegalStateException(OenConfigI18n.get("oen.config.comchannel.err.invalid_endpoint_mapping",
                        comChannelDo.getName()));
               }
            }

            endpoint.register(baseComChannel);
            baseComChannel.addEndpoint(endpoint);
         }
      }

      final SubscriptionSetDo subscriptionSetDo = comChannelDo.getSubscriptions();
      if (subscriptionSetDo != null)
      {
         for (SubscriptionEntryDo subscriptionDo : subscriptionSetDo.getSubscriptions())
         {
            EventSubscription<Step, OpenEngineEvent> subscription = subscriptionBuilder.createSubscription(subscriptionDo,
                  contextName);
            baseComChannel.subscribe(subscription);
         }
      }

      return baseComChannel;
   }

   @Override
   public ComChannel create(ComChannelType nameableType, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return create(nameableType, oenContext);
   }

   @Override
   public ComChannel create(ComChannelType comChannelType, OenContext oenContext)
   {
      final String contextName = oenContext.getName();
      final String name = comChannelType.getName();
      final RouterType router = comChannelType.getRouter();
      final String routerType = router != null ? comChannelType.getRouter().getType() : null;

      @SuppressWarnings("unchecked")
      ComChannelImpl baseComChannel = (ComChannelImpl) create(name, comChannelType.getType(), comChannelType.getTemplate(),
            comChannelType.isAutostart(), (Class<? extends Router<?>>) classMappings.get(Router.class, routerType),
            router != null ? XmlSchemaUtils.propertiesToMap(router.getRouterProperties()) : null,
            XmlSchemaUtils.propertiesToMap(comChannelType.getComChannelProperties()), contextName);

      baseComChannel.setDescription(comChannelType.getDescription());

      EndpointRefListType sourceEndpointRefListType = comChannelType.getSourceEndpoints();
      if (sourceEndpointRefListType != null)
      {
         for (EndpointRef endpointRef : sourceEndpointRefListType.getEndpointRef())
         {
            Endpoint endpoint = endpointConfig.get(contextName).get(endpointRef.getName());
            if (endpoint == null)
            {
               throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.not_found", endpointRef.getName()));
            }

            if (!(endpoint.isSource()))
            {
               throw new IllegalStateException(OenConfigI18n.get("oen.config.comchannel.err.invalid_endpoint_mapping",
                     comChannelType.getName()));
            }

            baseComChannel.addEndpoint((SourceEndpoint) endpoint);
         }
      }

      EndpointRefListType destinationEndpointRefListType = comChannelType.getDestinationEndpoints();
      if (destinationEndpointRefListType != null)
      {
         for (EndpointRef endpointRef : destinationEndpointRefListType.getEndpointRef())
         {
            Endpoint endpoint = endpointConfig.get(contextName).get(endpointRef.getName());
            if (endpoint == null)
            {
               throw new IllegalArgumentException(OenConfigI18n.get("oen.config.endpoint.err.not_found", endpointRef.getName()));
            }

            if (!(endpoint instanceof DestinationEndpoint))
            {
               throw new IllegalStateException(OenConfigI18n.get("oen.config.comchannel.err.invalid_endpoint_mapping",
                     comChannelType.getName()));
            }

            baseComChannel.addEndpoint((DestinationEndpoint) endpoint);
         }
      }

      BaseRouter<?> baseRouter = (BaseRouter<?>) baseComChannel.getRouter();
      if (baseRouter != null)
      {
         PropertiesType routerProperties = comChannelType.getRouter().getRouterProperties();
         if (routerProperties != null)
         {
            final Map<String, String> routerPropertiesMap = XmlSchemaUtils.propertiesToMap(routerProperties);
            new PropertyMapper.To(baseRouter.getRouterProperties())
            {
               @Override
               public Object forEachProperty(String propName)
               {
                  return routerPropertiesMap.get(propName);
               }
            };
         }
      }

      PropertiesType comChannelProperties = comChannelType.getComChannelProperties();
      if (comChannelProperties != null)
      {
         final Map<String, String> comChannelPropertiesMap = XmlSchemaUtils.propertiesToMap(comChannelProperties);
         new PropertyMapper.To(baseComChannel.getComChannelProperties())
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return comChannelPropertiesMap.get(propName);
            }
         };
      }

      SubscriptionListType subscriptionListType = comChannelType.getSubscriptions();
      if (subscriptionListType != null)
      {
         for (SubscriptionType subscriptionType : subscriptionListType.getSubscription())
         {
            baseComChannel.subscribe(subscriptionBuilder.createSubscription(subscriptionType, contextName));
         }
      }

      return baseComChannel;
   }

   @Override
   public ComChannelDo toDataObject(ComChannel comChannel)
   {
      final ComChannelDo comChannelDo;

      final Long id = comChannel.getId();
      if (id == null)
      {
         comChannelDo = new ComChannelDo();
      }
      else
      {
         if (!isDataAccessEnabled())
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.data_access_disabled", getConfigType()));
         }

         comChannelDo = comChannelDao.findById(id);

         if (comChannelDo == null)
         {
            return null;
         }
      }

      comChannelDo.setName(comChannel.getName());
      comChannelDo.setType(comChannel.getType());
      comChannelDo.setDescription(comChannel.getDescription());
      comChannelDo.setOenContext(oenContextConfig.toDataObject(comChannel.getOenContext()));
      comChannelDo.setAutostartInd(comChannel.isAutoStart());

      final Collection<SourceEndpoint> sourceEndpoints = comChannel.getSourceEndpoints();
      final Collection<DestinationEndpoint> destinationEndpoints = comChannel.getDestinationEndpoints();

      final Set<EndpointComChannelRelationDo> endpoints = new HashSet<EndpointComChannelRelationDo>(sourceEndpoints.size()
            + destinationEndpoints.size());

      for (SourceEndpoint sourceEndpoint : sourceEndpoints)
      {
         EndpointDo endpointDo = endpointConfig.toDataObject(sourceEndpoint);
         endpoints.add(new SourceEndpointComChannelRelationDo(comChannelDo, endpointDo));
      }

      for (DestinationEndpoint destinationEndpoint : destinationEndpoints)
      {
         EndpointDo endpointDo = endpointConfig.toDataObject(destinationEndpoint);
         endpoints.add(new DestinationEndpointComChannelRelationDo(comChannelDo, endpointDo));
      }

      if (comChannelDo.getEndpoints() == null)
      {
         comChannelDo.setEndpoints(new HashSet<EndpointComChannelRelationDo>(endpoints.size()));
      }
      comChannelDo.getEndpoints().retainAll(endpoints);
      comChannelDo.getEndpoints().addAll(endpoints);

      PropertySetDo channelPropertySetDo = comChannelDo.getComChannelProperties();
      if (channelPropertySetDo == null)
      {
         channelPropertySetDo = new PropertySetDo();
         comChannelDo.setComChannelProperties(channelPropertySetDo);
      }
      PropertyUtils.mapPropertySetDo(channelPropertySetDo, comChannel.getComChannelProperties());

      // Set pseudo-properties.
      if (comChannel.getTemplate() != null)
      {
         PropertyEntryDo templatePseudoProperty = new PropertyEntryDo(PSEUDO_PROPERTY_COMCHANNEL_TEMPLATE, comChannel.getTemplate());
         templatePseudoProperty.setPropertySet(channelPropertySetDo);
         channelPropertySetDo.getProperties().put(PSEUDO_PROPERTY_COMCHANNEL_TEMPLATE, templatePseudoProperty);
      }

      PropertySetDo routerPropertySetDo = comChannelDo.getRouterProperties();
      if (routerPropertySetDo == null)
      {
         routerPropertySetDo = new PropertySetDo();
         comChannelDo.setRouterProperties(routerPropertySetDo);
      }
      final Router<?> router = comChannel.getRouter();
      if (router != null)
      {
         comChannelDo.setRouterType(classMappings.get(router.getClass()));
         PropertyUtils.mapPropertySetDo(routerPropertySetDo, router.getRouterProperties());
      }

      subscriptionSupport.setSubscribleDoSubscriptions(comChannel, comChannelDo);

      return comChannelDo;
   }

   @SuppressWarnings("unchecked")
   @Override
   public ComChannelType toXmlObject(ComChannel comChannel, final ObjectFactory factory)
   {
      ComChannelType comChannelType = factory.createComChannelType();

      Collection<SourceEndpoint> sourceEndpoints = comChannel.getSourceEndpoints();
      Collection<DestinationEndpoint> destinationEndpoints = comChannel.getDestinationEndpoints();

      comChannelType.setName(comChannel.getName());
      comChannelType.setType(comChannel.getType());
      comChannelType.setTemplate(comChannel.getTemplate());
      comChannelType.setDescription(comChannel.getDescription());
      comChannelType.setAutostart(comChannel.isAutoStart());
      comChannelType.setSourceEndpoints(factory.createEndpointRefListType());
      comChannelType.setDestinationEndpoints(factory.createEndpointRefListType());
      comChannelType.setSubscriptions(factory.createSubscriptionListType());

      for (SourceEndpoint sourceEndpoint : sourceEndpoints)
      {
         EndpointRef endpointRef = factory.createEndpointRefListTypeEndpointRef();
         endpointRef.setName(sourceEndpoint.getName());
         comChannelType.getSourceEndpoints().getEndpointRef().add(endpointRef);
      }

      for (DestinationEndpoint destinationEndpoint : destinationEndpoints)
      {
         EndpointRef endpointRef = factory.createEndpointRefListTypeEndpointRef();
         endpointRef.setName(destinationEndpoint.getName());
         comChannelType.getDestinationEndpoints().getEndpointRef().add(endpointRef);
      }

      Router<?> router = comChannel.getRouter();
      if (router != null)
      {
         RouterType routerType = factory.createRouterType();
         routerType.setType(classMappings.get(comChannel.getRouter().getClass()));

         final PropertiesType routerProperties = factory.createPropertiesType();
         new PropertyMapper.From(router.getRouterProperties(), new DescribedPropertiesMappingRule(false),
               new DirtyPropertiesMappingRule((Class<? extends DirtyProperties>) router.getRouterProperties().getClass()))
         {
            @Override
            public void forEachProperty(String propName, String propValue)
            {
               if (propValue != null)
               {
                  PropertiesType.Property prop = factory.createPropertiesTypeProperty();
                  prop.setName(propName);
                  prop.setValue(propValue);
                  routerProperties.getProperty().add(prop);
               }
            };
         };
         routerType.setRouterProperties(routerProperties);
         comChannelType.setRouter(routerType);
      }

      final PropertiesType comChannelProperties = factory.createPropertiesType();
      new PropertyMapper.From(comChannel.getComChannelProperties())
      {
         @Override
         public void forEachProperty(String propName, String propValue)
         {
            if (propValue != null)
            {
               PropertiesType.Property prop = factory.createPropertiesTypeProperty();
               prop.setName(propName);
               prop.setValue(propValue);
               comChannelProperties.getProperty().add(prop);
            }
         };
      };
      comChannelType.setComChannelProperties(comChannelProperties);

      for (EventSubscription<Step, OpenEngineEvent> subscription : comChannel.getAllSubscriptions(false))
      {
         comChannelType.getSubscriptions().getSubscription().add(subscriptionBuilder.toXmlObject(subscription, factory));
      }

      return comChannelType;
   }

   @Override
   public ComChannelRegistry get(String contextName)
   {
      return (ComChannelRegistry) super.get(contextName);
   }

   @Override
   protected ContextualNameableDao<ComChannelDo> getNameableDao()
   {
      return comChannelDao;
   }

   public void setComChannelDao(ComChannelDao comChannelDao)
   {
      this.comChannelDao = comChannelDao;
   }

   public void setEndpointConfig(EndpointConfig endpointConfig)
   {
      this.endpointConfig = endpointConfig;
   }

   public void setSubscriptionBuilder(SubscriptionBuilder subscriptionBuilder)
   {
      this.subscriptionBuilder = subscriptionBuilder;
      this.subscriptionSupport = new SubscriptionSupport(subscriptionBuilder);
   }

   public static final class ComChannelRegistry extends BaseContextualRegistry<ComChannel, ComChannelDo, ComChannelType>
   {
      private final ComChannelConfigImpl comChannelConfig;

      private ComChannelRegistry(ComChannelConfigImpl comChannelConfig, OenContext oenContext)
      {
         super(comChannelConfig, oenContext);

         this.comChannelConfig = comChannelConfig;
      }

      @Override
      public void registerNew(ComChannel nameable)
      {
         super.registerNew(nameable);
      }

      @Override
      public void delete(String name)
      {
         Set<Endpoint> endpoints = get(name).getEndpoints();
         deleteEndpoints(name, endpoints);
         super.delete(name);
      }

      private void deleteEndpoints(String comChannelName, Set<Endpoint> endpoints)
      {
         Collection<Endpoint> dedicatedEndpoints = EndpointUtils.dedicatedEndpoints(endpoints);

         if (log.isDebugEnabled())
         {
            Set<Endpoint> notDedicatedEndpoints = endpoints != null ? new HashSet<Endpoint>(endpoints) : new HashSet<Endpoint>(0);
            notDedicatedEndpoints.removeAll(dedicatedEndpoints);

            log.debug(OenConfigI18n.get("oen.config.comchannel.deleting_endpoints", comChannelName,
                  NameableUtils.listNames(dedicatedEndpoints), NameableUtils.listNames(notDedicatedEndpoints)));
         }

         for (Endpoint endpoint : dedicatedEndpoints)
         {
            comChannelConfig.endpointConfig.get(oenContext).delete(endpoint.getName());
         }
      }
   }
}
