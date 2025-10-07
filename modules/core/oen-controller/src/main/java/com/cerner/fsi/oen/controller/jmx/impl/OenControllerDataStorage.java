/**
 * Created: June 3, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  June 3, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.controller.jmx.impl;

import java.io.IOException;
import java.net.MalformedURLException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import javax.management.JMException;
import javax.management.MBeanServerConnection;
import javax.management.MalformedObjectNameException;
import javax.management.NotCompliantMBeanException;
import javax.management.ObjectInstance;
import javax.management.ObjectName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.NameableRegistry;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.dao.comchannel.ComChannelDao;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;
import com.cerner.fsi.oen.config.dao.endpoint.EndpointDao;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBeanFacade;
import com.cerner.fsi.oen.controller.proxy.ProxyComServerMBeanFacade;
import com.cerner.fsi.oen.controller.proxy.ProxyEndpointMBeanFacade;
import com.cerner.fsi.oen.controller.proxy.ProxyRmiRemoteManagedQueueListener;
import com.cerner.fsi.oen.controller.proxy.ProxyStepMBeanFacade;
import com.cerner.fsi.oen.controller.util.JmxResource;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.controller.util.OenControllerUtil;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptorImpl;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.queue.connection.ManagedQueueListenerConnectionAdapterDescriptor;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;
import com.cerner.fsi.oen.queue.dao.QueueListenerDao;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.model.ManagedQueueListenerUtil;
import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListener;
import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemotingManager;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.ComChannelStats.ChannelState;
import com.cerner.fsi.oen.stats.ConfigType;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.stats.EndpointStats.ConnectionState;
import com.cerner.fsi.oen.work.Work;
import com.cerner.fsi.oen.work.WorkManager;
import com.cerner.fsi.oen.work.WorkPool;

/**
 * <P>
 * Class that does actual data storage for statistics. This class is responsible for querying
 * database using dos, daos and config. Creating JMX connection object for each comserver in the
 * domain and updating any relation between comserver, com channel and endpoints if necessary. This
 * class is intended to be used by <code>OneController</code> and
 * <code>NotificationEventQueueProcessorclass</code> only. Class doesn't provide a public
 * constructor.
 * </P>
 * 
 * @author [Jigar Shah]
 */
public final class OenControllerDataStorage
{
   private static final int REMOTE_LISTENER_PRIORITY = 2;

   private static final Logger log = LoggerFactory.getLogger(OenControllerDataStorage.class);

   public static enum StatObjectType
   {
      ENDPOINT,
      COMCHANNEL,
      COMSERVER_TYPE
   }

   private WorkManager<OenWork> workManager = new WorkManager<OenWork>();

   private WorkPool connectionWorkPool;

   private OenWorkPoolDescriptorImpl jmxConnectionPoolDescriptor = null;

   // keyed by channel name
   protected volatile Map<String, ComChannelStats> comChannelStatsMap;

   // keyed by endpoint name
   protected volatile Map<String, EndpointStats> endpointStatsMap;

   // keyed by comserver name
   protected volatile Map<String, Collection<ComChannelStats>> comserverChannelStatsMap;

   // keyed by comserver name
   protected volatile Map<String, Collection<EndpointStats>> comserverEndpointStatsMap;

   // keyed by channel name
   protected volatile Map<String, Collection<EndpointStats>> comChannelEndpointStatsMap;

   // Map to keep list of Endpoints that uses Managed Queue Connection Adapter.
   protected volatile Map<String, EndpointStats> managedQueueConnectionEndpointMap;

   // Map to keep the instance of Remote Managed Queue Listener Proxies for all endpoints
   // that are Managed Queue Listener.
   protected volatile Map<String, ProxyRmiRemoteManagedQueueListener> rmiRemoteManagedQueueListenerProxyMap;

   // This array will keep list of all endpoint that are managed queue listener and their remote
   // proxy is registered
   // to RMI.
   protected volatile ArrayList<String> registeredManagedQueueListenerProxyArray;

   // Map to keep instance of ProxyEndpointMBeanFacade for each Endpoint
   protected volatile Map<String, ProxyEndpointMBeanFacade> endpointProxyMap;

   // Map to keep instance of ProxyComChannelMBeanFacade for each comChannel.
   protected volatile Map<String, ProxyComChannelMBeanFacade> comChannelProxyMap;

   // Map to keep instance of ProxyComServerMBeanFacade for each comServer
   protected volatile Map<String, ProxyComServerMBeanFacade> comServerProxyMap;

   protected volatile Map<String, ProxyStepMBeanFacade> stepProxyMap;

   // Map to keep list of JMX resources for each comServer.
   protected volatile Map<String, JmxResource> comServerMbeanUrlMap;

   // Map to keep list of MBeanConnection object for each endpoint.
   protected volatile Map<String, MBeanConnectionResource> endpointMBeanMap;

   // Map to keep list of MBeanConnection object for each comChannel.
   protected volatile Map<String, MBeanConnectionResource> comChannelMBeanMap;

   // Map to keep list of MBeanConnection object for each comServer.
   protected volatile Map<String, MBeanConnectionResource> comServerMBeanMap;

   private volatile Map<String, MBeanConnectionResource> stepMBeanMap;

   // List of all known Endpoints
   protected volatile Map<String, Endpoint> allEndpointMap;

   // List of all known ComChannel
   protected volatile Map<String, ComChannel> allComChannelMap;

   // List of all known OenContext (comServer)
   protected volatile Map<String, OenContext> allOenContextMap;

   // Map to establish relation between endpoint and comchannel. Keyed endpoint name. This indicates
   // what comchannel each endpoint belongs to.
   protected volatile Map<String, Set<String>> endpointBelongsToComchannelsMap;

   protected volatile Map<String, RemoteObjectKey> rmiRemoteManagedEndpointKeyObjectMap;

   // Map to identify step objectName given the step Name.
   protected volatile Map<String, ObjectName> stepObjectNameMap;

   protected ListenerDo listenerDo;

   protected OenContextDao oenContextDao;

   protected QueueListenerDao<?> queueListenerDao;

   protected QueueEntryDao<?> queueEntryDao;

   protected RemotingManager remotingManager;

   protected EndpointDao endpointDao;

   protected OenDefaultConfig oenDefaultConfig;

   protected EndpointConfig endpointConfig;

   protected ComChannelDao comChannelDao;

   protected ComChannelConfig comChannelConfig;

   protected OenContextConfig contextConfig;

   protected OenConfig oenConfig;

   protected StepConfig stepConfig;

   protected ClassMappings classMappings;

   protected OenPluginRegistry oenPluginRegistry;

   protected ControllerOenMBeanRegistrar oenRegistrar;

   private final OenController oenController;

   protected OenControllerDataStorage(OenController controller)
   {
      oenController = controller;
      endpointConfig = controller.getEndpointConfig();
      comChannelConfig = controller.getComChannelConfig();
      contextConfig = controller.getContextConfig();
      remotingManager = controller.getRemotingManager();
      queueListenerDao = controller.getQueueListenerDao();
      queueEntryDao = controller.getQueueEntryDao();
      endpointDao = controller.getEndpointDao();
      oenConfig = controller.getOenConfig();
      oenDefaultConfig = controller.getOenDefaultConfig();
      classMappings = controller.getOenClassMappings();
      oenPluginRegistry = controller.getOenPluginRegistry();
      stepConfig = controller.getStepConfig();
      oenRegistrar = new ControllerOenMBeanRegistrar(controller.getServer(), oenConfig, classMappings, this, oenPluginRegistry);

      // If any of the config object or DAO is null then information cannot be retrieved or
      // maintained, hence throw illegal state
      // exception.
      if (endpointConfig == null || comChannelConfig == null || contextConfig == null || remotingManager == null
            || queueListenerDao == null || queueEntryDao == null || endpointDao == null)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.constructor.null_param"));
         }

         throw new IllegalStateException();
      }

      init();

      // Load OenContext configuration.
      this.contextConfig.load();

      // Populate the JMX URL, create MBeanResource and initial(from database using configuration)
      // statistics for comserver,
      // endpoint and com channel. Sequence of the call is important to be able to establish
      // relations.
      getAllContextFromConfig();
   }

   /**
    * Initialize all maps.
    */
   private void init()
   {
      comChannelStatsMap = new ConcurrentHashMap<String, ComChannelStats>();
      endpointStatsMap = new ConcurrentHashMap<String, EndpointStats>();
      comserverChannelStatsMap = new ConcurrentHashMap<String, Collection<ComChannelStats>>();
      comserverEndpointStatsMap = new ConcurrentHashMap<String, Collection<EndpointStats>>();
      comChannelEndpointStatsMap = new ConcurrentHashMap<String, Collection<EndpointStats>>();
      managedQueueConnectionEndpointMap = new ConcurrentHashMap<String, EndpointStats>();
      rmiRemoteManagedQueueListenerProxyMap = new ConcurrentHashMap<String, ProxyRmiRemoteManagedQueueListener>();
      registeredManagedQueueListenerProxyArray = new ArrayList<String>();
      comServerMbeanUrlMap = new ConcurrentHashMap<String, JmxResource>();
      endpointMBeanMap = new ConcurrentHashMap<String, MBeanConnectionResource>();
      comServerMBeanMap = new ConcurrentHashMap<String, MBeanConnectionResource>();
      comChannelMBeanMap = new ConcurrentHashMap<String, MBeanConnectionResource>();
      stepMBeanMap = new ConcurrentHashMap<String, MBeanConnectionResource>();
      endpointBelongsToComchannelsMap = new ConcurrentHashMap<String, Set<String>>();
      allEndpointMap = new ConcurrentHashMap<String, Endpoint>();
      allComChannelMap = new ConcurrentHashMap<String, ComChannel>();
      allOenContextMap = new ConcurrentHashMap<String, OenContext>();
      endpointProxyMap = new ConcurrentHashMap<String, ProxyEndpointMBeanFacade>();
      comServerProxyMap = new ConcurrentHashMap<String, ProxyComServerMBeanFacade>();
      comChannelProxyMap = new ConcurrentHashMap<String, ProxyComChannelMBeanFacade>();
      stepProxyMap = new ConcurrentHashMap<String, ProxyStepMBeanFacade>();
      rmiRemoteManagedEndpointKeyObjectMap = new ConcurrentHashMap<String, RemoteObjectKey>();
      stepObjectNameMap = new ConcurrentHashMap<String, ObjectName>();
   }

   private void getAllContextFromConfig()
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "getAllContextFromConfig()"));
      }

      Collection<OenContext> oenContexts = contextConfig.getAllRegistered();

      // Used to for all worker thread to join later when coundown is 0
      final CountDownLatch countDownLatch1 = new CountDownLatch(oenContexts.size());

      // Create the WorkPool using the pool descriptor and start the work manager
      workManager = new WorkManager<OenWork>();

      jmxConnectionPoolDescriptor = new OenWorkPoolDescriptorImpl();
      jmxConnectionPoolDescriptor.setCorePoolSize(10);
      jmxConnectionPoolDescriptor.setMaxPoolSize(Integer.MAX_VALUE);
      jmxConnectionPoolDescriptor.setName("ControllerJmxConnectionPool");
      jmxConnectionPoolDescriptor.setKeepAliveSeconds(10);
      jmxConnectionPoolDescriptor.setQueueCapacity(Integer.MAX_VALUE);

      connectionWorkPool = workManager.createWorkPool(jmxConnectionPoolDescriptor);
      workManager.startup();

      // For every context(comserver) create the JMX Resource object, that will be used to query for
      // different MBeans.
      for (OenContext oenContext : oenContexts)
      {
         final String comServerName = oenContext.getName();
         final String urlString = oenContext.getServiceUrl();

         allOenContextMap.put(comServerName, oenContext);
         comserverEndpointStatsMap.put(comServerName, new ArrayList<EndpointStats>());
         comserverChannelStatsMap.put(comServerName, new ArrayList<ComChannelStats>());

         // Create new Work class with run calling generateJMXResourceAndMBeanResourceForComServer.
         // This section is done
         // as multithreaded since each jmx connection may take x amount of seconds to connect until
         // timeout and that we can
         // increase the through put by multithreading.
         connectionWorkPool.getExecutor().execute(new Work()
         {
            @Override
            public void doRun()
            {
               try
               {
                  getAllComChannelAndEndpointsForOenContext(comServerName);

                  generateJMXResourceAndMBeanResourceForComServer(comServerName, urlString);

                  if (comServerMBeanMap.containsKey(comServerName))
                  {
                     MBeanConnectionResource resource = comServerMBeanMap.get(comServerName);

                     generateEndpointMBeanResourceWithNullObjectInstance(comServerName, resource.getJmxResource());
                     generateComChannelMBeanResourceWithNullObjectInstance(comServerName, resource.getJmxResource());
                  }
               }
               finally
               {
                  // Decrement the count since this work is done.
                  countDownLatch1.countDown();
               }
            }
         });
      }

      try
      {
         countDownLatch1.await();
      }
      catch (InterruptedException e)
      {
         Thread.interrupted();
         return;
      }

      // Create managed queue listener proxies for all endpoints that are using managed queue
      // connection adaptor.
      registerManageQueueListener();

      // Create all MBeanProxies
      createAllMbeanProxies();

      final CountDownLatch countDownLatch2 = new CountDownLatch(oenContexts.size());

      for (OenContext oenContext : oenContexts)
      {
         final String comServerName = oenContext.getName();

         connectionWorkPool.getExecutor().execute(new Work()
         {
            @Override
            public void doRun()
            {
               try
               {
                  if (comServerMBeanMap.containsKey(comServerName))
                  {
                     MBeanConnectionResource resource = comServerMBeanMap.get(comServerName);

                     if (resource.getJmxResource().isOnline())
                     {
                        getEndpointObjectInstanceForComServer(resource.getJmxResource());
                        getComChannelObjectInstanceForComServer(resource.getJmxResource());

                        refreshStatsForComServer(comServerName);
                     }
                  }
               }
               finally
               {
                  // Decrement the count since this work is done.
                  countDownLatch2.countDown();
               }
            }
         });
      }

      try
      {
         countDownLatch2.await();
      }
      catch (InterruptedException e)
      {
         Thread.interrupted();
         return;
      }

      workManager.shutdown();
   }

   /**
    * <P>
    * This method is only called during startup of the controller to get initial information of
    * <code>ComChannel</code> and <code>Endpoint</code> for each known <code>OenContext</code> from
    * database.
    * </P>
    * 
    * @param contextName
    *           Name of ComServer(OenContext).
    */
   private void getAllComChannelAndEndpointsForOenContext(String contextName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "getAllComChannelAndEndpointsFromConfig"));
      }

      NameableRegistry<Endpoint, EndpointDo, EndpointType> endpointRegistry;
      NameableRegistry<ComChannel, ComChannelDo, ComChannelType> comChannelRegistry;
      Collection<Endpoint> endpointCollection;
      Collection<ComChannel> comChannelCollection;

      oenConfig.load(contextName);
      OenContext oenContext = contextConfig.get(contextName);

      try
      {
         oenDefaultConfig.load(oenContext);
         oenConfig.migrateStandardTemplateComChannels(contextName);
      }
      catch (Exception e)
      {
         oenConfig.clear(contextName);

         throw new IllegalStateException(e);
      }

      // Collect Endpoints for OenContext
      endpointRegistry = endpointConfig.get(contextName);
      endpointCollection = endpointRegistry.getAllRegistered();

      // Collect ComChannel for OenContext
      comChannelRegistry = comChannelConfig.get(contextName);
      comChannelCollection = comChannelRegistry.getAllRegistered();

      // Both for loop are to be run after loading configs for endpoint and comchannel as setNew
      // method for both are
      // dependent on each other.
      for (Endpoint epoint : endpointCollection)
      {
         setNewEndpointInfo(epoint);
      }

      for (ComChannel channel : comChannelCollection)
      {
         setNewComChannelInfo(channel);
      }
   }

   /**
    * This is helper method to getAllComChannelAndEndpointsForOenContext() to set the initial
    * statistic information for Endpoint.
    * 
    * @param endPoint
    *           Instance of Endpoint that will be used to update its statistics.
    */
   protected void setNewEndpointInfo(Endpoint endPoint)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setNewEndpointInfo"));
      }

      String eDoName = endPoint.getName();
      String eContextName = endPoint.getOenContext().getName();

      if (allEndpointMap.containsKey(eDoName))
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.existing_endpoint",
               eDoName, eContextName);
         if (log.isTraceEnabled())
         {
            log.trace(msg);
         }
         return;
      }

      // Check if the associated oenContext(ComServer) is known. If we know nothing about the
      // associated
      // comserver we should not add this endpoint as we will not be able to update it stat upon
      // refresh request.
      if (!comserverEndpointStatsMap.containsKey(eContextName))
      {
         String msg = OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.invalid_oenContext_name", endPoint.getName(),
               eContextName);
         if (log.isErrorEnabled())
         {
            log.error(msg);
         }
         throw new IllegalStateException(msg);
      }

      EndpointStats endpointStat = new EndpointStats();
      endpointStat.setName(eDoName);
      endpointStat.setState(ConnectionState.DISCONNECTED.ordinal());
      endpointStat.setActiveState(false);
      endpointStat.setPendingMessagesCount(0);

      if (endPoint.getConnectionAdapter() instanceof ManagedQueueListenerConnectionAdapterDescriptor)
      {
         setQueueDepthAndDoManagedQueueProcessing(endPoint, endpointStat);
      }

      endpointStatsMap.put(eDoName, endpointStat);
      comserverEndpointStatsMap.get(eContextName).add(endpointStat);
      allEndpointMap.put(eDoName, endPoint);
      endpointBelongsToComchannelsMap.put(eDoName, new HashSet<String>());
   }

   /**
    * This is help method to <code>getAllComChannelAndEndpointsForOenContext()</code> to set the
    * initial statistic information for ComChannel.
    * 
    * @param comChannel
    *           Instance of <code>ComChannel</code> class whose information needs to be stored first
    *           time in memory.
    */
   protected void setNewComChannelInfo(ComChannel comChannel)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setNewComChannelInfo"));
      }

      String comChannelName = comChannel.getName();
      String oenContextName = comChannel.getOenContext().getName();

      // Check if this comchannel is not already in memory if so there is no need to go through all
      // process again.
      if (allComChannelMap.containsKey(comChannelName))
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.existing_channel",
               comChannel.getName(), oenContextName);
         if (log.isTraceEnabled())
         {
            log.trace(msg);
         }
         return;
      }

      // Check if the associated oenContext(ComServer) is known. If we know nothing about the
      // comserver we should not add this
      // ComChannel.
      if (!comserverChannelStatsMap.containsKey(oenContextName))
      {
         String msg = OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.invalid_oenContext_name", comChannel.getName(),
               oenContextName);
         if (log.isErrorEnabled())
         {
            log.error(msg);
         }
         throw new IllegalStateException(msg);
      }

      ComChannelStats channelStat = new ComChannelStats();
      channelStat.setName(comChannelName);
      channelStat.setState(ChannelState.CLOSED.ordinal());
      channelStat.setLastSubmittedTime(0);
      channelStat.setLastCompletedTime(0);
      comChannelStatsMap.put(comChannelName, channelStat);

      // Establish relation of this comchannel with com server
      comserverChannelStatsMap.get(oenContextName).add(channelStat);

      // Now make the ArrayList of endpoints to establish relation with comchannel.
      Collection<EndpointStats> endpointStats = new ArrayList<EndpointStats>();
      comChannelEndpointStatsMap.put(comChannelName, endpointStats);

      // Establish relation of endpoints with this com channel, We will have to do same processing
      // twice; once for
      // destination endpoints and once for source endpoints.
      Set<? extends Endpoint> endpointSet = comChannel.getDestinationEndpoints();
      Iterator<? extends Endpoint> itr = endpointSet.iterator();

      establishRelationBetweenEndpointAndComChannel(itr, comChannelName, endpointStats);

      endpointSet = comChannel.getSourceEndpoints();
      itr = endpointSet.iterator();

      establishRelationBetweenEndpointAndComChannel(itr, comChannelName, endpointStats);

      // Finally add this new comchannel to all comchannel map, to identify that we have collected
      // all information.
      allComChannelMap.put(comChannelName, comChannel);
   }

   /**
    * @param comServerName
    * @param resource
    */
   private void generateEndpointMBeanResourceWithNullObjectInstance(String comServerName, JmxResource resource)
   {
      Collection<EndpointStats> endpointStatsSet = comserverEndpointStatsMap.get(comServerName);

      for (EndpointStats stat : endpointStatsSet)
      {
         endpointMBeanMap.put(stat.getName(), new MBeanConnectionResource(resource, null));
      }
   }

   /**
    * @param comServerName
    * @param resource
    */
   private void generateComChannelMBeanResourceWithNullObjectInstance(String comServerName, JmxResource resource)
   {
      Collection<ComChannelStats> comChannelStatsSet = comserverChannelStatsMap.get(comServerName);

      for (ComChannelStats stat : comChannelStatsSet)
      {
         comChannelMBeanMap.put(stat.getName(), new MBeanConnectionResource(resource, null));
      }
   }

   private void registerStepProxies()
   {
      Collection<Step> stepCollection;

      // Collect Steps
      stepConfig.load();
      stepCollection = stepConfig.getAllRegistered();

      for (Step step : stepCollection)
      {
         try
         {
            oenRegistrar.registerStepMBean(step);
         }
         catch (JMException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(
                     OenControllerI18n.get(
                           "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_create_stepmbeanproxy",
                           step.getName()), e);
            }
            throw new IllegalStateException(e);
         }
      }
   }

   /**
    * <p>
    * This method as name suggests establishes relation between comchannel and its endpoints within
    * memory. It iterates through all endpoints represented by Iterator and assign them to the
    * <code>ComChannel</code> represented by comChannelName.
    * 
    * @param itr
    *           Instance of class {@link Iterator} with any element that extends Endpoint.
    * @param comChannelName
    *           com channel name to identify the com channel with whom endpoints in above iterator
    *           needs to be associated.
    * @param endpointStats
    *           collection of endpoint stats that contains all endpoint stat objects.
    */
   private void establishRelationBetweenEndpointAndComChannel(Iterator<? extends Endpoint> itr, String comChannelName,
         Collection<EndpointStats> endpointStats)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "establishRelationBetweenEndpointAndComChannel"));
      }

      EndpointStats endPointStat;
      String tempEndpointName = "";

      while (itr.hasNext())
      {
         // Get the endpoint stats for each endpoint related to comChannel and assign to
         // comchannel-endpoint relation map
         endPointStat = endpointStatsMap.get(itr.next().getName());
         if (endPointStat != null)
         {
            tempEndpointName = endPointStat.getName();

            endpointStats.add(endPointStat);

            // Make this relation so we know the comchannel name to use when we want to destroy any
            // endpoint.
            if (endpointBelongsToComchannelsMap.containsKey(tempEndpointName))
            {
               endpointBelongsToComchannelsMap.get(tempEndpointName).add(comChannelName);
            }
            else
            {
               Set<String> comChannelNames = new HashSet<String>();
               comChannelNames.add(comChannelName);
               endpointBelongsToComchannelsMap.put(tempEndpointName, comChannelNames);
            }
         }
      }
   }

   /**
    * <p>
    * Method to add Endpoint that is Managed Queue Connection adapter to
    * managedQueueConnectionEndpointMap. This method find the current queue depth of the database
    * value. It is callers responsibility to only pass Endpoint whose connection adapter is
    * <Code>instanceOf BaseManagedQueueListener</Code>
    * </p>
    * 
    * @param endpoint
    * @param endpointStat
    */
   private void setQueueDepthAndDoManagedQueueProcessing(Endpoint endpoint, EndpointStats endpointStat)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setQueueDepthAndDoManagedQueueProcessing"));
      }

      int queueDepth = 0;
      String listenerAlias = getListenerAlias(endpoint);
      // If this is endpoint that might not have registered channel.
      if (listenerAlias != null)
      {
         listenerDo = queueListenerDao.findByAlias(getListenerAlias(endpoint));

         // If have channel but no listener alias for the endpoint. This might happen if endpoint is
         // never opened.
         queueDepth = listenerDo != null ? queueEntryDao.countByListenerId(listenerDo.getListenerId()) : 0;
      }

      try
      {

         synchronized (endpointStat)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.lock_in_endpointstat", endpointStat.getName()));
            }
            endpointStat.setPendingMessagesCount(queueDepth);
         }
      }
      finally
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.lock_out_endpointstat", endpointStat.getName()));
         }
      }

      managedQueueConnectionEndpointMap.put(endpoint.getName(), endpointStat);
   }

   private boolean getEndpointObjectInstanceForComServer(JmxResource jmxResource)
   {
      ObjectName objectName;

      try
      {
         objectName = new ObjectName("oen:*,type=Endpoint");

      }
      catch (MalformedObjectNameException e1)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_ObjectName",
                  e1.getMessage()));
         }
         return false;
      }

      String name = "";
      ObjectInstance instance = null;

      if (jmxResource.isOnline())
      {
         Set<ObjectInstance> objectInstanceSet = getObjectInstanceSets(jmxResource.getMbeanServer(), objectName);
         Iterator<ObjectInstance> itr = objectInstanceSet.iterator();

         while (itr.hasNext())
         {
            instance = itr.next();
            try
            {
               name = (String) jmxResource.getMbeanServer().getAttribute(instance.getObjectName(), "Name");
               endpointMBeanMap.put(name, new MBeanConnectionResource(jmxResource, instance));
            }
            catch (Exception e)
            {
               log.error(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_invoke",
                     "getName", "unknown", e.getMessage()));
               return false;
            }
         }// end while iterator each endpoinMbean.

         return true;
      }
      else
      {
         return false;
      }
   }

   private boolean getComChannelObjectInstanceForComServer(JmxResource jmxResource)
   {
      ObjectName objectName;
      try
      {
         objectName = new ObjectName("oen:*,type=ComChannel");
      }
      catch (MalformedObjectNameException e1)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_ObjectName",
                  e1.getMessage()));
         }
         return false;
      }

      Iterator<ObjectInstance> itr = null;
      ObjectInstance instance = null;
      Set<ObjectInstance> objectInstanceSet = null;
      String name = "";

      if (jmxResource.isOnline())
      {
         objectInstanceSet = getObjectInstanceSets(jmxResource.getMbeanServer(), objectName);
         itr = objectInstanceSet.iterator();

         while (itr.hasNext())
         {
            instance = itr.next();
            try
            {
               name = (String) jmxResource.getMbeanServer().getAttribute(instance.getObjectName(), "Name");
               comChannelMBeanMap.put(name, new MBeanConnectionResource(jmxResource, instance));
            }
            catch (Exception e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_invoke",
                        "getName", "unknown", e.getMessage()));
               }
               return false;
            }
         }

         return true;
      }

      return false;
   }

   // TODO might not need this method remove it after OEN Manager is satisfied.
   @SuppressWarnings("unused")
   private boolean getStepObjectInstanceForComServer(JmxResource jmxResource)
   {
      ObjectName objectName;
      try
      {
         objectName = new ObjectName("oen:*,type=Step");
      }
      catch (MalformedObjectNameException e1)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_ObjectName",
                  e1.getMessage()));
         }
         return false;
      }

      Iterator<ObjectInstance> itr = null;
      ObjectInstance instance = null;
      Set<ObjectInstance> objectInstanceSet = null;
      String name = "";

      if (jmxResource.isOnline())
      {
         objectInstanceSet = getObjectInstanceSets(jmxResource.getMbeanServer(), objectName);
         itr = objectInstanceSet.iterator();

         while (itr.hasNext())
         {
            instance = itr.next();
            try
            {
               name = (String) jmxResource.getMbeanServer().getAttribute(instance.getObjectName(), "Name");
               stepMBeanMap.put(name, new MBeanConnectionResource(jmxResource, instance));
            }
            catch (Exception e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.JMException.MBeanObjectInstances_invoke",
                        "getName", "unknown", e.getMessage()));
               }
               return false;
            }
         }

         return true;
      }
      return false;
   }

   @SuppressWarnings("unchecked")
   private Set<ObjectInstance> getObjectInstanceSets(MBeanServerConnection serverConnection, ObjectName objectName)
   {
      try
      {
         return serverConnection.queryMBeans(objectName, null);
      }
      catch (IOException e1)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.queryMBean_fail",
                  e1.getMessage()));
         }
         return new HashSet<ObjectInstance>();
      }
   }

   /**
    * <P>
    * This method creates MBean proxies for endpoints, chomchannels and comservers. If MBean of any
    * of endpoint, comchannel and/or comserver is not found in the respective collection maps, this
    * method will set that MBeanProxy to off-line mode. During off-line mode proxy may not be able
    * to perform certain operations.
    * </P>
    */
   private void createAllMbeanProxies()
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "createAllMbeanProxies"));
      }

      for (OenContext context : allOenContextMap.values())
      {
         try
         {
            oenRegistrar.registerComserverMBean(context);
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_create_comservermbeanproxy",
                     context.getName()), e);
            }
            throw new IllegalStateException(e);
         }
      }

      for (Endpoint endpoint : allEndpointMap.values())
      {
         try
         {
            oenRegistrar.registerEndpointMBean(endpoint);
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_create_endpointmbeanproxy",
                     endpoint.getName()), e);
            }
            throw new IllegalStateException(e);
         }
      }

      for (ComChannel channel : allComChannelMap.values())
      {
         try
         {
            oenRegistrar.registerComChannelMBean(channel);
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_create_comchannelmbeanproxy",
                     channel.getName()), e);
            }
            throw new IllegalStateException(e);
         }
      }

      registerStepProxies();
   }

   /**
    * @param name
    */
   private void addNewEndpoint(String name)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "addNewEndpoint(String name)"));
      }

      EndpointDo endpointDo = endpointDao.findByName(name);
      if (endpointDo == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.addNewEndpoint.no_endpointdo", name));
         }

         return;
      }

      setNewEndpointInfo(endpointConfig.create(endpointDo));
   }

   private void addNewComChannel(String name)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "addNewComChannel(String name)"));
      }

      ComChannelDo channelDo = comChannelDao.findByName(name);

      if (channelDo == null)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.addnewcomchannle.no_comchanneldo", name));

         }

         return;
      }

      ComChannel comChannel = comChannelConfig.create(channelDo);
      setNewComChannelInfo(comChannel);

   }

   private void refreshComChannelStatsHelper(ComChannelStats comChannelStats)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[comChannelStats = " + comChannelStats + "]");
      }

      synchronized (comChannelStats)
      {
         ProxyComChannelMBeanFacade comChannelMBProxy = comChannelProxyMap.get(comChannelStats.getName());

         try
         {
            comChannelStats.setState(comChannelMBProxy.getChannelState());
            comChannelStats.setNumMessageProcessed(comChannelMBProxy.getSubmittedMessagesCount());
         }
         catch (IOException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
      }
   }

   private void refreshEndpointStats(String name, boolean checkEndpoint)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "refreshEndpointStats(String name, boolean checkEndpoint)"));
      }

      EndpointStats endpointStat = null;

      if (checkEndpoint)
      {
         if (!endpointStatsMap.containsKey(name))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.refresh.endpoint_notfound", name));
            }
            return;
         }
      }

      if (endpointStatsMap.containsKey(name))
      {
         endpointStat = endpointStatsMap.get(name);
      }
      else
      {
         endpointStat = new EndpointStats();
         endpointStat.setName(name);
         endpointStatsMap.put(name, endpointStat);
      }

      ProxyEndpointMBeanFacade endpointMBProxy = endpointProxyMap.get(name);

      if (log.isTraceEnabled())
      {
         log.trace("[endpointStats = " + endpointStat + "]");
      }

      try
      {
         synchronized (endpointStat)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.lock_out_endpointstat",
                     endpointStat.getName()));
            }

            try
            {
               // Only get queue depth if this is Managed Queue Listener Connection Adapter
               if (managedQueueConnectionEndpointMap.containsKey(name))
               {
                  // Only update if proxy is not off line, otherwise stat has correct value via
                  // managed queue listener proxy.
                  if (endpointMBProxy.isOnline())
                  {
                     endpointStat.setPendingMessagesCount(endpointMBProxy.getPendingMessagesCount());
                  }
               }
               else
               {
                  endpointStat.setPendingMessagesCount(-1);
               }

               endpointStat.setActiveState(endpointMBProxy.isActive());
               endpointStat.setLastReceivedTime(endpointMBProxy.getLastReceivedTimestamp());
               endpointStat.setLastSentTime(endpointMBProxy.getLastSentTimestamp());
               endpointStat.setState(endpointMBProxy.getConnectionState());
            }
            catch (IOException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error("", e);
               }
            }
         }
      }
      finally
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.lock_out_endpointstat", endpointStat.getName()));
         }
      }
   }

   /**
    * Will change the stat of communication server to online and will make all further JMX calls to
    * the MBeanServer listening at jmxServiceUrl.
    * 
    * @param comServerName
    * @param jmxServiceUrl
    * @param controller
    */
   public void setComServerOnlineAndRegisterForNotification(String comServerName, String jmxServiceUrl, OenController controller)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setComServerOnlineAndRegisterForNotification(String comServerName, OenController controller)"));
      }
      MBeanConnectionResource connectionResource = null;

      // Check if we have proxy. If not we need to gather all information using the JMX service URL
      if (comServerProxyMap.containsKey(comServerName))
      {
         ProxyComServerMBeanFacade comServerMbeanProxy = comServerProxyMap.get(comServerName);
         JmxResource jmxResource = comServerMbeanUrlMap.get(comServerName);

         // Get MBean server and potentially reconnect.
         MBeanServerConnection mbeanServer = jmxResource.getMbeanServer();

         // We might need to create Object Instance and server connection for this com server if
         // comserver was off-line
         // when controller started.
         // Check if MBean map for comserver has the MBeanConnectionResource for this com server.
         // If jmx resource doesn't have valid mbean server or if jmx service url changed create new
         // resource.
         if (!comServerMBeanMap.containsKey(comServerName) || !jmxResource.getJmxUrl().equalsIgnoreCase(jmxServiceUrl)
               || mbeanServer == null)
         {
            if (!jmxResource.getJmxUrl().equalsIgnoreCase(jmxServiceUrl) || mbeanServer == null)
            {
               if (generateJMXResourceAndMBeanResourceForComServer(comServerName, jmxServiceUrl))
               {
                  jmxResource = comServerMbeanUrlMap.get(comServerName);
               }
               else
               {
                  if (log.isWarnEnabled())
                  {
                     log.warn(OenControllerI18n.get(
                           "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.comserver_online_fail", comServerName));
                  }
                  return;
               }
            }

            // Now we have both jmx resource and connection resource so set them in proxy.
            connectionResource = comServerMBeanMap.get(comServerName);
            comServerMbeanProxy.setObjInstance(connectionResource.getInstance());
            comServerMbeanProxy.setJmxResource(jmxResource);
            // comServerMbeanProxy.setOnline(true);
         }
         else
         {
            connectionResource = comServerMBeanMap.get(comServerName);
         }
      }
      else
      {
         // At this time we will not allow to register a ComServer that is not saved in Database.
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.register.unknown_comserver", comServerName);
         if (log.isErrorEnabled())
         {
            log.error(msg);

         }
         throw new IllegalStateException(msg);
      }

      updateComChannelProxiesWithMBeanInstanceForComServer(comServerName);
      updateEndpointProxiesWithMBeanInstanceForComServer(comServerName);

      // Now register for notifications
      ArrayList<MBeanConnectionResource> connectionResources = new ArrayList<MBeanConnectionResource>();
      connectionResources.add(connectionResource);
      controller.registerToJMXNotification(connectionResources.toArray(new MBeanConnectionResource[connectionResources.size()]));

      // comServerProxyMap.get(comServerName).setOnline(true);

      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.comserver_online",
               comServerName));
      }
   }

   private boolean generateJMXResourceAndMBeanResourceForComServer(String comServerName, String jmxUrl)
   {
      // we need to get server connection, retry creating JmxResource
      JmxResource tempJmxResource = null;
      try
      {
         // If jmx connection fails this will return tempJMXResource with null server connection
         tempJmxResource = OenControllerUtil.createJMXResource(jmxUrl, comServerName, oenController);
      }
      catch (MalformedURLException e)
      {
         if (log.isErrorEnabled())
         {
            log.error(
                  OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.malformatedurl", jmxUrl),
                  e);
         }
         return false;
      }

      comServerMbeanUrlMap.put(comServerName, tempJmxResource);
      // We got the server connection now create the objectInstance using
      // createMBeanConnectionResource
      MBeanConnectionResource connectionResource = OenControllerUtil.createMBeanConnectionResource(tempJmxResource,
            OenContext.class, comServerName);

      if (log.isTraceEnabled())
      {
         log.trace("[comServerName = " + comServerName + "], [connectionResource = " + connectionResource + "]");
      }

      comServerMBeanMap.put(comServerName, connectionResource);

      if (connectionResource.getInstance() == null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_set_comserver_online", comServerName));
         }

         return false;
      }

      return true;
   }

   public void updateComChannelProxyWithMBeanInstanceForComServer(String comChannelName, String comServerName,
         JmxResource comServerJmxResource)
   {
      if (comChannelProxyMap.containsKey(comChannelName))
      {
         ProxyComChannelMBeanFacade comChannelMbeanProxy = comChannelProxyMap.get(comChannelName);

         if (!comChannelMBeanMap.containsKey(comChannelName))
         {
            // We got the server connection now create the objectInstance using
            // createMBeanConnectionResource
            MBeanConnectionResource connectionResource = OenControllerUtil.createMBeanConnectionResource(comServerJmxResource,
                  ComChannel.class, comChannelName);

            if (connectionResource == null)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_set_comchannel_online",
                        comChannelName, comChannelName));
               }
               return;
            }

            comChannelMbeanProxy.setObjInstance(connectionResource.getInstance());
            comChannelMbeanProxy.setJmxResource(comServerJmxResource);
            comChannelMBeanMap.put(comChannelName, connectionResource);
         }

         // comChannelProxyMap.get(comChannelName).setOnline(true);

         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.comchannel_online",
                  comChannelName));
         }
      }
   }

   /**
    * @param comServerName
    */
   private void updateComChannelProxiesWithMBeanInstanceForComServer(String comServerName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "updateComChannelProxiesWithMBeanInstanceForComServer(String comServerName)"));
      }

      JmxResource jmxResource = comServerMbeanUrlMap.get(comServerName);

      for (ComChannelStats stat : comserverChannelStatsMap.get(comServerName))
      {
         updateComChannelProxyWithMBeanInstanceForComServer(stat.getName(), comServerName, jmxResource);
      }
   }

   public void updateEndpointProxyWithMBeanInstanceForComServer(String endpointName, String comServerName,
         JmxResource comServerJmxResource)
   {
      if (endpointProxyMap.containsKey(endpointName))
      {
         ProxyEndpointMBeanFacade endpointMbeanProxy = endpointProxyMap.get(endpointName);

         if (!endpointMBeanMap.containsKey(endpointName))
         {
            // We got the server connection now create the objectInstance using
            // createMBeanConnectionResource
            MBeanConnectionResource connectionResource = OenControllerUtil.createMBeanConnectionResource(comServerJmxResource,
                  Endpoint.class, endpointName);
            if (connectionResource == null)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.cannot_set_endpoint_online",
                        comServerName, endpointName));
               }
               return;
            }

            endpointMbeanProxy.setObjInstance(connectionResource.getInstance());
            endpointMbeanProxy.setJmxResource(comServerJmxResource);
            endpointMBeanMap.put(endpointName, connectionResource);
         }

         // endpointProxyMap.get(endpointName).setOnline(true);

         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.endpoint_online",
                  endpointName));
         }
      }
   }

   private void updateEndpointProxiesWithMBeanInstanceForComServer(String comServerName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setEndpointsOnlineForComServer(String comServerName)"));
      }

      JmxResource jmxResource = comServerMbeanUrlMap.get(comServerName);

      // Loop for each endpoint that belongs to this comserver.
      for (EndpointStats stats : comserverEndpointStatsMap.get(comServerName))
      {
         updateEndpointProxyWithMBeanInstanceForComServer(stats.getName(), comServerName, jmxResource);
      }
   }

   public void setComServersOffline(String comserverName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setComServersOffline(String comServerName)"));
      }

      if (comServerProxyMap.containsKey(comserverName))
      {
         ProxyComServerMBeanFacade comserver = comServerProxyMap.get(comserverName);
         synchronized (comserver)
         {
            // comserver.setOnline(false);

            if (log.isTraceEnabled())
            {
               log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.comserver_ofline",
                     comserverName));
            }

            setComChannelsOfflineForComServer(comserverName);
            setEndpointsOfflineForComServer(comserverName);
         }

      }
   }

   // TODO we may not need this method any more since there is no offline setting.
   private void setEndpointsOfflineForComServer(String comserverName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setEndpointsOflineForComServer(String comServerName)"));
      }

      registerManagedQueueListernerProxies(comserverName, true);

      for (EndpointStats stats : comserverEndpointStatsMap.get(comserverName))
      {
         if (endpointProxyMap.containsKey(stats.getName()))
         {
            ProxyEndpointMBeanFacade endpointFacade = endpointProxyMap.get(stats.getName());
            synchronized (endpointFacade)
            {
               // endpointFacade.setOnline(false);
            }
         }
      }
   }

   /**
    * @param comServerName
    */
   // TODO we may not need this method as setting offline is not needed.
   private void setComChannelsOfflineForComServer(String comServerName)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "setComChannelsOflineForComServer(String comServerName)"));
      }

      for (ComChannelStats stat : comserverChannelStatsMap.get(comServerName))
      {
         if (comChannelProxyMap.containsKey(stat.getName()))
         {
            ProxyComChannelMBeanFacade comChannelFacade = comChannelProxyMap.get(stat.getName());
            synchronized (comChannelFacade)
            {
               // comChannelFacade.setOnline(false);
            }
         }
      }
   }

   public Map<String, ProxyRmiRemoteManagedQueueListener> getRemoteManagedQueueListenerMap()
   {
      return rmiRemoteManagedQueueListenerProxyMap;
   }

   public boolean isManagedQueueConnectionAdapter(String endpointName)
   {
      return managedQueueConnectionEndpointMap.containsKey(endpointName);
   }

   /**
    * Generic method to create comchannel or endpoint stat object
    * 
    * @param name
    *           - name associated to the comchannel or endpoint that is to be created
    * @param type
    *           - StatObjectType that indicates if the stat object to be created is of type endpoint
    *           or comchannel.
    */
   protected void createNewStatObject(String name, StatObjectType type)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "createNewStatObject(String name, StatObjectType type)"));
      }

      if (type == StatObjectType.ENDPOINT)
      {
         if (!this.endpointStatsMap.containsKey(name))
         {
            addNewEndpoint(name);
            refreshEndpointStats(name);
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.addNewStatObject",
                     "ComChannel", name));
            }
         }
      }
      else if (type == StatObjectType.COMCHANNEL)
      {
         if (!this.comserverEndpointStatsMap.containsKey(name))
         {
            addNewComChannel(name);
            refreshComChannelStats(name);
         }
         else
         {
            log.debug(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.addNewStatObject",
                  "Endpoint", name));
         }
      }
   }

   /**
    * Method to register or unregister all remote ManagedQueueListener proxies for end points
    * associated specific com Channel.
    * 
    * @param comServerName
    *           String representing com server name.
    * @param doRegister
    *           boolean to specify if end point proxies needs to be registered or unregistered,
    *           value of true will registers while value of false will unregister.
    */
   private void registerManagedQueueListernerProxies(String comServerName, boolean doRegister)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "registerRemoteManagedQueueListernerProxies(String comServerName, boolean doRegister)"));
      }

      if (comserverEndpointStatsMap.containsKey(comServerName))
      {
         Collection<EndpointStats> endPointCollection = this.comChannelEndpointStatsMap.get(comServerName);
         String endpointName;

         for (EndpointStats endpointStat : endPointCollection)
         {
            endpointName = endpointStat.getName();

            if (managedQueueConnectionEndpointMap.containsKey(endpointName))
            {

               if (doRegister)
               {
                  registerUnregisterManagedQueueListenerProxy(endpointName, true);
               }
               else
               {
                  if (rmiRemoteManagedQueueListenerProxyMap.containsKey(endpointName))
                  {
                     registerUnregisterManagedQueueListenerProxy(endpointName, false);

                  }
                  else
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug(OenControllerI18n.get(
                              "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerRemoteManagedQueueListernerProxies.unregisterremoteManagedQueueListenerproxy.endpoint_notfound",
                              endpointName));
                     }
                  }
               }
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerRemoteManagedQueueListernerProxies.endpoint_not_managed_queue_listener",
                        endpointName));
               }
            }
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerremoteManagedQueueListenerproxy.comserver_notfound",
                  comServerName));
         }
      }
   }

   public void registerManagedQueueListenerProxy(String endpointName)
   {
      if (endpointName == null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerManagedQueueListenerProxy_endpoint_not_ManagedQueueListener",
                  "null"));

            return;
         }

      }
      else if (isManagedQueueConnectionAdapter(endpointName))
      {
         synchronized (registeredManagedQueueListenerProxyArray)
         {
            if (registeredManagedQueueListenerProxyArray.contains(endpointName))
            {
               registerUnregisterManagedQueueListenerProxy(endpointName, true);
            }
         }

         return;
      }

      if (log.isWarnEnabled())
      {
         log.warn(OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerManagedQueueListenerProxy_endpoint_not_ManagedQueueListener",
               endpointName));
      }
   }

   /**
    * Method to unregister a remote managed queue listener proxy from RMI.
    * 
    * @param endpointName
    *           Name of the endpoint whose remote managed queue listener proxy needs to be
    *           unregistered from RMI.
    */
   public void unregisterManagedQueueListenerProxy(String endpointName)
   {
      if (endpointName == null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.unregisterManagedQueueListenerProxy_endpoint_not_ManagedQueueListener",
                  "null"));

            return;
         }

      }
      else if (isManagedQueueConnectionAdapter(endpointName))
      {
         synchronized (registeredManagedQueueListenerProxyArray)
         {
            if (registeredManagedQueueListenerProxyArray.contains(endpointName))
            {
               registerUnregisterManagedQueueListenerProxy(endpointName, false);
            }
         }

         return;
      }

      if (log.isWarnEnabled())
      {
         log.warn(OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.unregisterManagedQueueListenerProxy_endpoint_not_ManagedQueueListener",
               endpointName));
      }
   }

   public void unregisterAllManagedQueueListenerProxy()
   {
      for (String name : managedQueueConnectionEndpointMap.keySet())
      {
         registerUnregisterManagedQueueListenerProxy(name, false);
      }
   }

   /**
    * Registers proxy for Managed Queue Listener with priority of {@code REMOTE_LISTENER_PRIORITY}.
    * Comserver registers the actual Listener with higher priority and it's bean is used unless the
    * bean is down. If the actual Listener is down the proxy is used.
    * 
    * @param endpointName
    * @param register
    */
   protected void registerUnregisterManagedQueueListenerProxy(String endpointName, boolean register)
   {
      if (log.isTraceEnabled())
      {
         log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.methodcall",
               "registerUnregisterManagedQueueListenerProxies(String endpointName, boolean register)"));
      }

      String listenerName;
      Endpoint tempEndpoint;

      if (allEndpointMap.containsKey(endpointName))
      {
         tempEndpoint = allEndpointMap.get(endpointName);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerunregisterMQLProxies_endpoint_notfound",
                  endpointName));
         }
         return;
      }

      listenerName = getListenerAlias(tempEndpoint);

      if (listenerName != null)
      {
         ProxyRmiRemoteManagedQueueListener remoteManagedQueueListenerProxy;

         if (register)
         {
            remoteManagedQueueListenerProxy = rmiRemoteManagedQueueListenerProxyMap.get(endpointName);

            if (remoteManagedQueueListenerProxy == null)
            {
               remoteManagedQueueListenerProxy = new ProxyRmiRemoteManagedQueueListener(endpointStatsMap.get(endpointName), this.queueEntryDao);
               rmiRemoteManagedQueueListenerProxyMap.put(endpointName, remoteManagedQueueListenerProxy);
            }

            try
            {
               synchronized (registeredManagedQueueListenerProxyArray)
               {
                  RemoteObjectKey remoteObjectKey = new RemoteObjectKey(listenerName, RemoteManagedQueueListener.class);
                  remotingManager.registerObject(remoteObjectKey, remoteManagedQueueListenerProxy, REMOTE_LISTENER_PRIORITY);
                  registeredManagedQueueListenerProxyArray.add(endpointName);
                  rmiRemoteManagedEndpointKeyObjectMap.put(endpointName, remoteObjectKey);
               }

            }
            catch (RemoteException re)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerunregisterMQLProxies.register_failed",
                        endpointName, re.getMessage()));
               }
            }
         }
         else
         {
            try
            {
               synchronized (registeredManagedQueueListenerProxyArray)
               {
                  if (registeredManagedQueueListenerProxyArray.contains(endpointName))
                  {
                     remotingManager.unregisterObject(new RemoteObjectKey(listenerName, RemoteManagedQueueListener.class));
                     registeredManagedQueueListenerProxyArray.remove(endpointName);
                  }
               }
            }
            catch (RemoteException re)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.registerunregisterMQLProxies.unregister_failed",
                        endpointName, re.getMessage()));
               }
            }

            rmiRemoteManagedQueueListenerProxyMap.remove(endpointName);
         }
      }
   }

   /**
    * Registers all Proxy MangedQueueListerner Endpoints.
    */
   private void registerManageQueueListener()
   {
      for (String endpointName : managedQueueConnectionEndpointMap.keySet())
      {
         registerUnregisterManagedQueueListenerProxy(endpointName, true);
      }
   }

   /**
    * @param endpointStat
    */
   public void updateEndpointStats(EndpointStats endpointStat)
   {
      String name = endpointStat.getName();
      EndpointStats savedStat = this.endpointStatsMap.get(name);
      if (savedStat != null)
      {
         synchronized (savedStat)
         {
            savedStat.setActiveState(endpointStat.isActiveState());
            savedStat.setLastReceivedTime(endpointStat.getLastReceivedTime());
            savedStat.setLastSentTime(endpointStat.getLastSentTime());
            savedStat.setPendingMessagesCount(endpointStat.getPendingMessagesCount());
            savedStat.setState(endpointStat.getState());

            if (log.isDebugEnabled())
            {
               log.debug("[endpointStat = " + savedStat + "]");
            }
         }
      }
      else
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.item_not_found", name,
                  "Endpoint"));
         }
      }
   }

   /**
    * @param comChannelStat
    */
   public void updateComChannelStats(ComChannelStats comChannelStat)
   {
      String name = comChannelStat.getName();
      ComChannelStats savedStat = this.comChannelStatsMap.get(name);

      if (savedStat != null)
      {
         synchronized (savedStat)
         {
            savedStat.setNumMessageProcessed(comChannelStat.getNumMessageProcessed());
            savedStat.setState(comChannelStat.getState());
            savedStat.setLastSubmittedTime(comChannelStat.getLastCompletedTime());
            savedStat.setLastCompletedTime(comChannelStat.getLastCompletedTime());

            if (log.isDebugEnabled())
            {
               log.debug("[comChannelStat = " + savedStat + "]");
            }
         }
      }
      else
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.item_not_found", name,
                  "ComChannel"));
         }
      }
   }

   /**
    * 
    */
   public void refreshAll()
   {
      refreshAllEndpointStats();
      refreshAllComChannelStats();
   }

   /**
    * @param name
    * @return
    */
   public ObjectName getComserverObjectName(String name)
   {
      if (comServerProxyMap.containsKey(name))
      {
         return oenRegistrar.getObjectName(OenContext.class, name);
      }

      if (log.isWarnEnabled())
      {
         log.warn(OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.NoObjectName.no_proxy_found", name, "Comserver"));
      }

      return null;
   }

   public ObjectName[] getAllComserverObjectNames()
   {
      ArrayList<ObjectName> objectNames = new ArrayList<ObjectName>(comServerProxyMap.size());
      ObjectName tempObjectName;

      for (String name : this.comServerProxyMap.keySet())
      {
         tempObjectName = oenRegistrar.getObjectName(OenContext.class, name);

         if (tempObjectName != null)
         {
            objectNames.add(tempObjectName);
         }
      }

      return objectNames.toArray(new ObjectName[objectNames.size()]);
   }

   public ObjectName getComChannelObjectName(String name)
   {
      if (comChannelProxyMap.containsKey(name))
      {
         return oenRegistrar.getObjectName(ComChannel.class, name);
      }

      if (log.isWarnEnabled())
      {
         log.warn(OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.NoObjectName.no_proxy_found", name, "ComChannel"));
      }

      return null;
   }

   public ObjectName getEndpointObjectName(final String name)
   {
      if (endpointProxyMap.containsKey(name))
      {
         return oenRegistrar.getObjectName(Endpoint.class, name);
      }

      if (log.isWarnEnabled())
      {
         log.warn(OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.NoObjectName.no_proxy_found", name, "Endpoint"));
      }

      return null;
   }

   /**
    * @param endpointDao
    */
   public void setEndpointDao(EndpointDao endpointDao)
   {
      this.endpointDao = endpointDao;
   }

   /**
    * 
    */
   protected void clearStatDataStorage()
   {
      // Clear all config.
      oenConfig.clear();

      // Clear registry.
      oenRegistrar.clear();

      // Clear all storage.
      comChannelStatsMap.clear();
      endpointStatsMap.clear();
      comserverChannelStatsMap.clear();
      comserverEndpointStatsMap.clear();
      comChannelEndpointStatsMap.clear();
      managedQueueConnectionEndpointMap.clear();
      rmiRemoteManagedQueueListenerProxyMap.clear();
      comServerMbeanUrlMap.clear();
      endpointMBeanMap.clear();
      comServerMBeanMap.clear();
      comChannelMBeanMap.clear();
      stepMBeanMap.clear();
      endpointBelongsToComchannelsMap.clear();
      allEndpointMap.clear();
      allComChannelMap.clear();
      allOenContextMap.clear();
      endpointProxyMap.clear();
      comServerProxyMap.clear();
      comChannelProxyMap.clear();
      stepProxyMap.clear();
      rmiRemoteManagedEndpointKeyObjectMap.clear();
      stepObjectNameMap.clear();
      registeredManagedQueueListenerProxyArray.clear();

   }

   /**
    * @return
    */
   protected JmxResource[] getAllJmxResources()
   {
      return comServerMbeanUrlMap.values().toArray(new JmxResource[comServerMbeanUrlMap.size()]);
   }

   /**
    * @return
    */
   protected ComChannelStats[] getAllComChannelStats()
   {
      return comChannelStatsMap.values().toArray(new ComChannelStats[comChannelStatsMap.size()]);
   }

   protected EndpointStats[] getAllEndpointStats()
   {
      return endpointStatsMap.values().toArray(new EndpointStats[endpointStatsMap.size()]);
   }

   protected EndpointStats[] getAllEndpointStatsForComChannel(final String name)
   {
      if (comChannelEndpointStatsMap.containsKey(name))
      {
         Collection<EndpointStats> statsCollection = comChannelEndpointStatsMap.get(name);
         return statsCollection.toArray(new EndpointStats[statsCollection.size()]);
      }

      return new EndpointStats[0];
   }

   protected EndpointStats[] getAllEndpointStatsForComServer(final String name)
   {
      if (comserverEndpointStatsMap.containsKey(name))
      {
         Collection<EndpointStats> statsCollection = comserverEndpointStatsMap.get(name);
         return statsCollection.toArray(new EndpointStats[statsCollection.size()]);
      }

      return new EndpointStats[0];
   }

   protected ComChannelStats getComChannelStats(final String name)
   {
      return comChannelStatsMap.get(name);
   }

   protected ComChannelStats[] getAllComChannelStatforComServer(final String name)
   {
      if (comserverChannelStatsMap.containsKey(name))
      {
         return comserverChannelStatsMap.get(name).toArray(new ComChannelStats[comserverChannelStatsMap.get(name).size()]);
      }

      return new ComChannelStats[0];
   }

   protected EndpointStats getEndpointStats(final String name)
   {
      return endpointStatsMap.get(name);
   }

   protected void refreshAllComChannelStats()
   {
      Iterator<String> itr = allComChannelMap.keySet().iterator();

      while (itr.hasNext())
      {
         refreshComChannelStats(itr.next());
      }
   }

   protected void refreshComChannelStats(final String name)
   {
      ComChannelStats stat = comChannelStatsMap.get(name);
      if (stat != null)
      {
         refreshComChannelStatsHelper(stat);
      }
   }

   protected void refreshAllEndpointStats()
   {
      // Check each endpoint objectInstance for if it is ManagedQueueEndpoint and if so get number
      // of queued transactions.
      // else just get the status, last message time in, last message time out.
      Iterator<String> itr = allEndpointMap.keySet().iterator();
      while (itr.hasNext())
      {
         // Pass false as we are using endpoint names from the end point MBean Map itself there is
         // no need to check the
         // Existence of the bean again.
         refreshEndpointStats(itr.next(), false);
      }
   }

   protected void refreshStatsForComServer(final String serverName)
   {
      Collection<ComChannelStats> channelStatCollection = comserverChannelStatsMap.get(serverName);
      for (ComChannelStats stats : channelStatCollection.toArray(new ComChannelStats[channelStatCollection.size()]))
      {
         refreshComChannelStatsHelper(stats);
      }

      Collection<EndpointStats> endpointStatCollection = comserverEndpointStatsMap.get(serverName);
      for (EndpointStats stats : endpointStatCollection.toArray(new EndpointStats[endpointStatCollection.size()]))
      {
         refreshEndpointStats(stats.getName(), false);
      }
   }

   protected void createComServer(final String comserverName, final String jmxServiceUrl, final String resourceGroup,
         final String launchParameter) throws MalformedURLException
   {
      if (comServerProxyMap.containsKey(comserverName))
      {
         if (log.isInfoEnabled())
         {
            String message = OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.createcomServer.already_exists", comserverName);
            log.error(message);

            throw new IllegalStateException(message);
         }
      }

      // try
      // {
      generateJMXResourceAndMBeanResourceForComServer(comserverName, jmxServiceUrl);

      // JmxResource tempJmxResource = OenControllerUtil.createJMXResource(jmxServiceUrl,
      // comserverName, oenController);
      //
      // if (tempJmxResource != null)
      // {
      // comServerMbeanUrlMap.put(comserverName, tempJmxResource);
      // }
      // else
      // {
      // comServerMbeanUrlMap.put(comserverName, new JmxResource(jmxServiceUrl, null));
      // }

      createNewOenContext(comserverName, jmxServiceUrl, resourceGroup, launchParameter);
      // }
      // catch (MalformedURLException e)
      // {
      // if (log.isErrorEnabled())
      // {
      // log.error(OenControllerI18n.get(
      // "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.createcomServer.malformatedjmxurl",
      // comserverName, jmxServiceUrl), e);
      // throw e;
      // }
      // }
   }

   private void createNewOenContext(final String comserverName, final String jmxServiceUrl, final String nodeName,
         final String launchParameters)
   {
      contextConfig.newSnapshot();
      OenContext tempContext = contextConfig.create(comserverName, jmxServiceUrl, nodeName, launchParameters);
      contextConfig.registerNew(tempContext);

      try
      {
         oenDefaultConfig.load(tempContext);
      }
      catch (Exception e)
      {
         contextConfig.undoSnapshot();
         throw new IllegalStateException(e);
      }

      contextConfig.commitNew();
      contextConfig.save(tempContext);
      oenConfig.load(tempContext.getName());

      // Now update our memory with information.
      allOenContextMap.put(comserverName, tempContext);
      comserverEndpointStatsMap.put(comserverName, new ArrayList<EndpointStats>());
      comserverChannelStatsMap.put(comserverName, new ArrayList<ComChannelStats>());

      try
      {
         oenRegistrar.registerComserverMBean(tempContext);
      }
      catch (NotCompliantMBeanException e)
      {
         throw new IllegalStateException(e);
      }
      catch (JMException e)
      {
         throw new IllegalStateException(e);
      }
   }

   public void createStep(final String stepType, Map<String, String> stepPropertyMap)
   {
      Step step = oenConfig.getStepConfig().create(null, classMappings.get(Step.class, stepType), stepPropertyMap);

      try
      {
         oenRegistrar.registerStepMBean(step);
      }
      catch (JMException e)
      {
         throw new IllegalStateException(e);
      }
   }

   /**
    * Method to re-register the controller to receive notification from Communication Server. Either
    * Endpoint, ComChannel or Comserver can request to re-register and can be identified using the
    * clazz.
    * 
    * @param clazz
    *           - Identifies either Endpont.class or ComChannel.class or OenContext.class is
    *           requesting to re-register.
    * @param name
    *           - Name of the entity requesting to re-register. Endpoint.getName()... and so on.
    */
   public void reRegisterForNotification(Class<?> clazz, String name)
   {
      if (clazz != null && name != null && name.length() > 0)
      {
         // If the class passed is not oencontext we first need to find out which context we need to
         // use.
         if (clazz.equals(OenContext.class))
         {
            oenController.registerForNotification(name);
         }
         else if (clazz.equals(Endpoint.class))
         {
            if (allEndpointMap.containsKey(name))
            {
               String contextName = allEndpointMap.get(name).getOenContext().getName();
               oenController.registerForNotification(contextName);
            }
         }
         else if (clazz.equals(ComChannel.class))
         {
            if (allComChannelMap.containsKey(name))
            {
               String contextName = allComChannelMap.get(name).getOenContext().getName();
               oenController.registerForNotification(contextName);
            }
         }
         else
         {
            // Invalid class is requesting to re-register, just log message and neglect the request.
            if (log.isWarnEnabled())
            {
               log.warn(OenControllerI18n.get(
                     "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.invalid_class_requesting_notification_registration",
                     clazz.getSimpleName()));
            }
         }
      }
   }

   protected ObjectName getStepObjectName(String name)
   {
      Step step = oenConfig.getStepConfig().get(name);

      if (step != null)
      {
         if (stepProxyMap.containsKey(step.getName()))
         {
            return oenRegistrar.getObjectName(Step.class, step.getName());
         }

         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.NoObjectName.no_proxy_found", step.getName(),
                  "Step"));
         }
      }

      return null;
   }

   /**
    * Returns the objectName of the step identified by type of step and step properties. If such a
    * step is not in database, this will return null.
    * 
    * @param stepType
    *           String representation of name of the class the step is.
    * @param stepPropertyMap
    *           {@link Map} identifying properties of the step.
    */
   protected ObjectName getStepObjectName(String stepType, Map<String, String> stepPropertyMap)
   {
      Step step = oenConfig.getStepConfig().get(classMappings.get(Step.class, stepType), stepPropertyMap);

      // If step doesn't already exists return null
      if (step != null)
      {
         if (stepProxyMap.containsKey(step.getName()))
         {
            return oenRegistrar.getObjectName(Step.class, step.getName());
         }

         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.NoObjectName.no_proxy_found", step.getName(),
                  "Step"));
         }
      }

      if (log.isDebugEnabled())
      {
         String properties = "";
         if (!stepPropertyMap.isEmpty())
         {
            for (Entry<String, String> entry : stepPropertyMap.entrySet())
            {
               properties += entry.getKey() + "=" + entry.getValue() + " ";
            }
         }
         log.debug(OenControllerI18n.get(
               "com.cerner.fsi.oen.controller.jmx.impl.oencontrollerdatastorage.NoObjectName.no_step_found", stepType, properties));
      }

      return null;
   }

   protected JmxResource createNewJmxResource(String jmxURL, String contextName) throws MalformedURLException
   {
      return OenControllerUtil.createJMXResource(jmxURL, contextName, oenController);
   }

   protected void refreshEndpointStats(final String name)
   {
      refreshEndpointStats(name, true);
   }

   protected Map<String, ComChannelStats> getComChannelStatsMap()
   {
      return comChannelStatsMap;
   }

   protected Map<String, EndpointStats> getEndpointStatsMap()
   {
      return endpointStatsMap;
   }

   protected Map<String, Collection<ComChannelStats>> getComserverChannelStatsMap()
   {
      return comserverChannelStatsMap;
   }

   protected Map<String, Collection<EndpointStats>> getComserverEndpointStatsMap()
   {
      return comserverEndpointStatsMap;
   }

   protected Map<String, Collection<EndpointStats>> getComChannelEndpointStatsMap()
   {
      return comChannelEndpointStatsMap;
   }

   protected Map<String, EndpointStats> getManagedQueueConnectionEndpointMap()
   {
      return managedQueueConnectionEndpointMap;
   }

   protected Map<String, ProxyRmiRemoteManagedQueueListener> getRmiRemoteManagedQueueListenerProxyMap()
   {
      return rmiRemoteManagedQueueListenerProxyMap;
   }

   protected Map<String, ProxyEndpointMBeanFacade> getEndpointProxyMap()
   {
      return endpointProxyMap;
   }

   protected Map<String, ProxyComChannelMBeanFacade> getComChannelProxyMap()
   {
      return comChannelProxyMap;
   }

   protected Map<String, ProxyComServerMBeanFacade> getComServerProxyMap()
   {
      return comServerProxyMap;
   }

   protected Map<String, JmxResource> getComServerMbeanUrlMap()
   {
      return comServerMbeanUrlMap;
   }

   protected Map<String, MBeanConnectionResource> getEndpointMBeanMap()
   {
      return endpointMBeanMap;
   }

   protected Map<String, MBeanConnectionResource> getComChannelMBeanMap()
   {
      return comChannelMBeanMap;
   }

   protected Map<String, MBeanConnectionResource> getComServerMBeanMap()
   {
      return comServerMBeanMap;
   }

   protected Map<String, Endpoint> getAllEndpointMap()
   {
      return allEndpointMap;
   }

   protected Map<String, ComChannel> getAllComChannelMap()
   {
      return allComChannelMap;
   }

   protected Map<String, OenContext> getAllOenContextMap()
   {
      return allOenContextMap;
   }

   protected Map<String, Set<String>> getEndpointBelogsToComchannelsMap()
   {
      return endpointBelongsToComchannelsMap;
   }

   protected ListenerDo getListenerDo()
   {
      return listenerDo;
   }

   protected OenContextDao getOenContextDao()
   {
      return oenContextDao;
   }

   protected QueueListenerDao<?> getQueueListenerDao()
   {
      return queueListenerDao;
   }

   protected QueueEntryDao<?> getQueueEntryDao()
   {
      return queueEntryDao;
   }

   protected RemotingManager getRemotingManager()
   {
      return remotingManager;
   }

   protected EndpointDao getEndpointDao()
   {
      return endpointDao;
   }

   protected EndpointConfig getEndpointConfig()
   {
      return endpointConfig;
   }

   protected ComChannelDao getComChannelDao()
   {
      return comChannelDao;
   }

   protected ComChannelConfig getComChannelConfig()
   {
      return comChannelConfig;
   }

   protected OenContextConfig getContextConfig()
   {
      return contextConfig;
   }

   public void addEndpointToComChannel(final String comChannelName, final String endpointName)
   {
      Set<String> comChannels = endpointBelongsToComchannelsMap.get(endpointName);
      comChannels.add(comChannelName);
   }

   public void removeEndpointFromComChannel(final String comChannelName, final String endpointName)
   {
      Set<String> comChannels = endpointBelongsToComchannelsMap.get(endpointName);
      comChannels.remove(comChannelName);
   }

   /**
    * Call to delete and remove communication server, endpoint or communication channel destroy
    * event is received this method is called by controller with appropriate type.
    * 
    * @param type
    * @param names
    */
   public void removeFromStorage(ConfigType type, Collection<String> names)
   {
      switch (type)
      {
         case OEN_CONTEXT:

            for (String name : names)
            {
               removeOenContextFromMaps(name);
            }

            break;

         case ENDPOINT:

            for (String name : names)
            {
               removeEndpointFromMaps(name);
            }

            break;

         case COMCHANNEL:

            for (String name : names)
            {
               removeComChannelFromMaps(name);
            }

            break;

         case STEP:
            // We manage no data for step so nothing to remove.
            break;

         default:
            // We don't know what as asked to be removed so do nothing.
            break;
      }
   }

   public void removeEndpoint(String name)
   {
      if (allEndpointMap.containsKey(name))
      {
         removeEndpointFromMaps(name);
      }
   }

   public void removeComChannel(String name)
   {
      if (allComChannelMap.containsKey(name))
      {
         removeComChannelFromMaps(name);
      }
   }

   private void removeOenContextFromMaps(String name)
   {
      allOenContextMap.remove(name);
      comserverChannelStatsMap.remove(name);
      comserverEndpointStatsMap.remove(name);
      comServerMbeanUrlMap.remove(name);
      comServerProxyMap.remove(name);
   }

   private void removeEndpointFromMaps(String name)
   {
      EndpointStats stat = endpointStatsMap.get(name);
      endpointMBeanMap.remove(name);
      endpointProxyMap.remove(name);
      endpointStatsMap.remove(name);
      endpointBelongsToComchannelsMap.remove(name);

      Endpoint endpoint = allEndpointMap.get(name);
      String contextName = endpoint.getOenContext().getName();

      if (comserverEndpointStatsMap.containsKey(contextName))
      {
         comserverEndpointStatsMap.get(contextName).remove(stat);
      }

      Set<ComChannel> channelSet = endpoint.getRegisteredComChannels();

      for (ComChannel channel : channelSet)
      {
         if (comChannelEndpointStatsMap.containsKey(channel.getName()))
         {
            comChannelEndpointStatsMap.get(channel.getName()).remove(name);
         }
      }

      // If endpoint is managed queue listener connection remove it from the corresponding map.
      if (managedQueueConnectionEndpointMap.containsKey(name))
      {
         managedQueueConnectionEndpointMap.remove(name);
         // If endpoint was off-line we might have the proxy, remove it if we have one.
         if (rmiRemoteManagedQueueListenerProxyMap.containsKey(name))
         {
            rmiRemoteManagedQueueListenerProxyMap.remove(name);
         }

         try
         {
            remotingManager.unregisterObject(rmiRemoteManagedEndpointKeyObjectMap.get(name));
            rmiRemoteManagedEndpointKeyObjectMap.remove(name);
         }
         catch (RemoteException e)
         {
            // Do nothing
         }
      }

      allEndpointMap.remove(name);
   }

   private void removeComChannelFromMaps(String name)
   {
      ComChannelStats stat = comChannelStatsMap.get(name);
      comChannelStatsMap.remove(name);
      comChannelEndpointStatsMap.remove(name);
      comChannelMBeanMap.remove(name);
      comChannelProxyMap.remove(name);
      ComChannel channel = allComChannelMap.get(name);

      // Remove the relationship with endpoint.
      for (Endpoint endpoint : channel.getDestinationEndpoints())
      {
         if (endpointBelongsToComchannelsMap.containsKey(endpoint.getName()))
         {
            endpointBelongsToComchannelsMap.get(endpoint.getName()).remove(name);

            if (endpoint.isDedicated())
            {
               removeEndpoint(endpoint.getName());
            }
         }
      }

      for (Endpoint endpoint : channel.getSourceEndpoints())
      {
         if (endpointBelongsToComchannelsMap.containsKey(endpoint.getName()))
         {
            endpointBelongsToComchannelsMap.get(endpoint.getName()).remove(name);

            if (endpoint.isDedicated())
            {
               removeEndpoint(endpoint.getName());
            }
         }
      }

      // Remove the relationship with Communication Server.
      String contextName = channel.getOenContext().getName();

      if (comserverChannelStatsMap.containsKey(contextName))
      {
         comserverChannelStatsMap.get(contextName).remove(stat);
      }

      // Remove finally the actual channel object
      allComChannelMap.remove(name);
   }

   private String getListenerAlias(Endpoint endpoint)
   {
      // If this is endpoint that might not have registered channel.
      if (endpoint.getRegisteredComChannels().size() != 0)
      {
         return ManagedQueueListenerUtil.deriveListenerAlias(endpoint);
      }

      return null;
   }

   public void setOnlineOverRideFlagForProxy(Class<?> clazz, String name, boolean b)
   {
      if (clazz.equals(ComChannel.class))
      {
         comChannelProxyMap.get(name).setIsOnLineOverRideFlag(b);
      }
      else if (clazz.equals(Endpoint.class))
      {
         endpointProxyMap.get(name).setIsOnLineOverRideFlag(b);
      }
      else if (clazz.equals(OenContext.class))
      {
         comServerProxyMap.get(name).setIsOnLineOverRideFlag(b);
      }

   }
}
