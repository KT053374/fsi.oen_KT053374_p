package com.cerner.fsi.oen.controller.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.rmi.RemoteException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewAccess;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;
import org.apache.commons.lang.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.net.scan.OenPortScanner;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanProtocol;
import com.cerner.fsi.oen.common.net.scan.OenPortScanner.ScanStrategy;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.millennium.service.ChannelProcessingStat;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo.ComChannelInfo;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo.EndpointInfo;
import com.cerner.fsi.oen.controller.millennium.service.ControllerService;
import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean;
import com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptorImpl;
import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListener;
import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemoteRegistration;
import com.cerner.fsi.oen.remote.RemotingManager;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.ComChannelStats.ChannelState;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.work.Work;
import com.cerner.fsi.oen.work.WorkManager;
import com.cerner.fsi.oen.work.WorkPool;

/**
 * @author SS6485
 */
public class ControllerServiceImpl implements ControllerService
{
   private static final String SCP_LAUNCH_ENTRY_TYPE = "SCP";

   private static final String LEGACYCOM_SCHEME = "legacycom";

   private static final String COMSERVICE_SCHEME = "comservice";

   private static final String COMCHANNEL_SCHEME = "comchannel";

   private static final Logger log = LoggerFactory.getLogger(ControllerServiceImpl.class);

   private WorkManager<Work> workManager = new WorkManager<Work>();

   private WorkPool workPool;

   // This will have to be refactored once the new version of the controller is
   // completed.
   private Map<String, ComChannel> channelMap;

   // keyed by channel name
   private Map<String, ComChannelStats> comChannelStatsMap;

   // keyed by endpoint name
   private Map<String, EndpointStats> endpointStatsMap;

   private Map<String, ProxyComChannelMBean> comChannelProxyMap;

   private Map<String, ProxyComserverMBean> comServerProxyMap;

   private OenContextDao oenContextDao;

   private RemotingManager remotingManager;

   private OenPortScanner oenPortScanner;

   private MsgviewAccess oenMsgviewAccess;

   public ControllerServiceImpl()
   {
      super();
      OenWorkPoolDescriptorImpl poolDescriptor = new OenWorkPoolDescriptorImpl();
      poolDescriptor.setCorePoolSize(4);
      poolDescriptor.setKeepAliveSeconds(10);
      poolDescriptor.setMaxPoolSize(20);
      poolDescriptor.setName("ControllerStartStopPool");
      poolDescriptor.setQueueCapacity(100);

      this.workManager = new WorkManager<Work>();
      this.workPool = this.workManager.createWorkPool(poolDescriptor);
      this.workManager.startup();
   }

   public void setChannelMap(Map<String, ComChannel> channelMap)
   {
      this.channelMap = channelMap;
   }

   public void setComChannelStatsMap(Map<String, ComChannelStats> comChannelStatsMap)
   {
      this.comChannelStatsMap = comChannelStatsMap;
   }

   public void setEndpointStatsMap(Map<String, EndpointStats> endpointStatsMap)
   {
      this.endpointStatsMap = endpointStatsMap;
   }

   @SuppressWarnings("unchecked")
   public void setComChannelProxyMap(Map<String, ? extends ProxyComChannelMBean> comChannelProxyMap)
   {
      this.comChannelProxyMap = (Map<String, ProxyComChannelMBean>) comChannelProxyMap;
   }

   @SuppressWarnings("unchecked")
   public void setComServerProxyMap(Map<String, ? extends ProxyComserverMBean> comServerProxyMap)
   {
      this.comServerProxyMap = (Map<String, ProxyComserverMBean>) comServerProxyMap;
   }

   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   public void setRemotingManager(RemotingManager remotingManager)
   {
      this.remotingManager = remotingManager;
   }

   public RemotingManager getRemotingManager()
   {
      return remotingManager;
   }

   public OenPortScanner getOenPortScanner()
   {
      return oenPortScanner;
   }

   public void setOenPortScanner(OenPortScanner oenPortScanner)
   {
      this.oenPortScanner = oenPortScanner;
   }

   public void setOenMsgviewAccess(MsgviewAccess oenMsgviewAccess)
   {
      this.oenMsgviewAccess = oenMsgviewAccess;
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.controller.service.ControllerServic#retrieveProcessingStats()
    */
   @Override
   public List<ChannelProcessingStat> retrieveProcessingStats()
   {
      List<ChannelProcessingStat> channelProcStats = new ArrayList<ChannelProcessingStat>(comChannelStatsMap.values().size());
      for (ComChannelStats channelStats : comChannelStatsMap.values())
      {
         if (channelStats != null)
         {
            long lastSentTime = -1;
            long lastRecieveTime = -1;
            long lastSubmitTime = -1;
            long lastCompletedTime = -1;
            int queueDepth = 0;
            String name = null;
            int messagesProcessed = 0;
            ChannelState state = null;
            boolean isError = false;

            // Synchronize on the stats to ensure that it is not partly updated by another process
            // while I read from it.
            synchronized (channelStats)
            {
               name = channelStats.getName();
               messagesProcessed = channelStats.getNumMessageProcessed();
               lastCompletedTime = channelStats.getLastCompletedTime();
               lastSubmitTime = channelStats.getLastSubmittedTime();

               if (channelStats.getState() == ChannelState.CLOSED.ordinal())
               {
                  state = ChannelState.CLOSED;
               }
               else if (channelStats.getState() == ChannelState.CLOSING.ordinal())
               {
                  state = ChannelState.CLOSING;
               }
               else if (channelStats.getState() == ChannelState.OPEN.ordinal())
               {
                  state = ChannelState.OPEN;
               }
               else if (channelStats.getState() == ChannelState.OPENING.ordinal())
               {
                  state = ChannelState.OPENING;
               }
               else if (channelStats.getState() == ChannelState.PARTIAL_OPEN.ordinal())
               {
                  state = ChannelState.PARTIAL_OPEN;
               }

               isError = channelStats.isError();
            }

            ComChannel channel = channelMap.get(channelStats.getName());
            if (channel != null)
            {
               for (DestinationEndpoint destinationEndpoint : channel.getDestinationEndpoints())
               {
                  EndpointStats endpointStats = endpointStatsMap.get(destinationEndpoint.getName());
                  // Synchronize on the stats to ensure that it is not partly updated by another
                  // process while I read from it.
                  synchronized (endpointStats)
                  {
                     if (endpointStats.getLastSentTime() > lastSentTime)
                     {
                        lastSentTime = endpointStats.getLastSentTime();
                     }
                  }
               }

               for (SourceEndpoint sourceEndpoint : channel.getSourceEndpoints())
               {
                  EndpointStats endpointStats = endpointStatsMap.get(sourceEndpoint.getName());
                  // Synchronize on the stats to ensure that it is not partly updated by another
                  // process while I read from it.
                  synchronized (endpointStats)
                  {
                     if (endpointStats.getLastReceivedTime() > lastRecieveTime)
                     {
                        lastRecieveTime = endpointStats.getLastReceivedTime();
                     }

                     if (endpointStats.getPendingMessagesCount() > 0)
                     {
                        queueDepth += endpointStats.getPendingMessagesCount();
                     }
                  }
               }
            }

            channelProcStats.add(new ChannelProcessingStat(name, state.name(), messagesProcessed, isError, queueDepth,
                  lastRecieveTime <= 0 ? null : new Date(lastRecieveTime), lastSentTime <= 0 ? null : new Date(lastSentTime),
                  lastSubmitTime <= 0 ? null : new Date(lastSubmitTime), lastCompletedTime <= 0 ? null
                        : new Date(lastCompletedTime)));
         }
      }

      return channelProcStats;
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.controller.service.ControllerServic#retrieveChannelTopography()
    */
   @Override
   public Map<String, ComserverInfo> retrieveChannelTopography()
   {
      TreeMap<String, ComserverInfo> map = new TreeMap<String, ComserverInfo>();
      Collection<ComChannel> channels = channelMap.values();
      List<OenContextDo> contextDos = oenContextDao.findAll();

      for (ComChannel channel : channels)
      {
         OenContext context = channel.getOenContext();
         ComserverInfo info = map.get(context.getName());
         if (info == null)
         {
            info = new ComserverInfo();
            info.setName(context.getName());
            info.setResourceGroup(context.getResourceGroup());

            OenContextDo contextDo = null;
            for (OenContextDo oenContextDo : contextDos)
            {
               if (info.getName().equals(oenContextDo.getName()))
               {
                  contextDo = oenContextDo;
                  break;
               }
            }
            
            if (contextDo == null)
            {
               throw new IllegalArgumentException("The provided comserver name [" + info.getName()
                     + "] did not match any of the comservers listed in si_oen_context.");
            }

            if (SCP_LAUNCH_ENTRY_TYPE.equalsIgnoreCase(contextDo.getLaunchEntryType()) && contextDo.getLaunchEntry() != null)
            {
               info.setPrimaryScpId(NumberUtils.toInt(contextDo.getLaunchEntry(), 0));
               int scpid = NumberUtils.toInt(contextDo.getFailoverLaunchEntry(), 0);
               info.setScpId(scpid > 0 ? scpid : info.getPrimaryScpId());
            }

            info.setCurrentNode(contextDo.getCurrentNode() != null && contextDo.getCurrentNode().length() > 0 ? contextDo.getCurrentNode()
                  : info.getResourceGroup());
            map.put(context.getName(), info);
         }

         ComChannelInfo channelInfo = new ComChannelInfo();
         channelInfo.setDescription(channel.getDescription());
         channelInfo.setId(channel.getId());
         channelInfo.setName(channel.getName());

         Set<DestinationEndpoint> destinationEndpoints = channel.getDestinationEndpoints();
         Set<SourceEndpoint> sourceEndpoints = channel.getSourceEndpoints();

         boolean hasInternalSource = false;
         boolean hasInternalDestination = false;
         for (DestinationEndpoint destinationEndpoint : destinationEndpoints)
         {
            channelInfo.addDestinationEndpoints(new EndpointInfo(destinationEndpoint.getName(), destinationEndpoint.getId()));
            try
            {
               URI uri = destinationEndpoint.getConnectionAdapter().getConnectionURI();
               String scheme = uri.getScheme();
               if (COMCHANNEL_SCHEME.equals(scheme) || COMSERVICE_SCHEME.equals(scheme) || LEGACYCOM_SCHEME.equals(scheme))
               {
                  hasInternalDestination = true;
               }
            }
            catch (URISyntaxException e)
            {
               log.trace("Encounter a bad URI while checking destination endpoint schemes.", e);
            }
         }

         for (SourceEndpoint sourceEndpoint : sourceEndpoints)
         {
            channelInfo.addSourceEndpoints(new EndpointInfo(sourceEndpoint.getName(), sourceEndpoint.getId()));
            try
            {
               URI uri = sourceEndpoint.getConnectionAdapter().getConnectionURI();
               String scheme = uri.getScheme();

               if (COMCHANNEL_SCHEME.equals(scheme) || COMSERVICE_SCHEME.equals(scheme))
               {
                  hasInternalSource = true;
               }
            }
            catch (URISyntaxException e)
            {
               log.trace("Encounter a bad URI while checking source endpoint schemes.", e);
            }

         }

         channelInfo.setConnectionType(null); // TODO - how to populate this.

         if (hasInternalDestination && !hasInternalSource)
         {
            channelInfo.setDirection("Inbound");
         }
         else if (hasInternalSource && !hasInternalDestination)
         {
            channelInfo.setDirection("Outbound");
         }
         else
         {
            channelInfo.setDirection("BiDirectional");
         }

         info.getChannels().add(channelInfo);

      }

      return map;

   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.controller.service.ControllerServic#startChannels(java.util.List)
    */
   @Override
   public void startChannels(List<String> channels)
   {
      for (String channelName : channels)
      {
         log.trace("Opening channel " + channelName);
         ProxyComChannelMBean channelMBeanFacade = comChannelProxyMap.get(channelName);

         ComChannel channel = channelMap.get(channelName);
         if (channel != null)
         {
            String comserverName = channel.getOenContext().getName();
            if (comserverName != null && comserverName.length() > 0)
            {
               ProxyComserverMBean comServerMBeanFacade = comServerProxyMap.get(comserverName);
               if (comServerMBeanFacade != null)
               {
                  this.workPool.getExecutor().execute(new OpenComChannelWorker(channelMBeanFacade, comServerMBeanFacade));
               }
               else
               {
                  log.warn(OenControllerI18n.get(ControllerServiceImpl.class.getName() + ".missing.comserver", channelName,
                        comserverName));
               }
            }
            else
            {
               log.warn(OenControllerI18n.get(ControllerServiceImpl.class.getName() + ".unknown.comserver", channelName));
            }
         }
         else
         {
            log.warn(OenControllerI18n.get(ControllerServiceImpl.class.getName() + ".unknown.comchannel.open", channelName));

         }
      }
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.controller.service.ControllerServic#stopChannels(java.util.List)
    */
   @Override
   public void stopChannels(List<String> channels)
   {
      for (String channel : channels)
      {
         log.trace("Closing channel " + channel);
         ProxyComChannelMBean beanFacade = this.comChannelProxyMap.get(channel);
         if (beanFacade != null)
         {
            this.workPool.getExecutor().execute(new CloseComChannelWorker(beanFacade));
         }
         else
         {
            log.warn(OenControllerI18n.get(ControllerServiceImpl.class.getName() + ".unknown.comchannel.close", channel));
         }
      }
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] suspendTriggers(String channelName, long[] triggerIds)
   {
      RemoteObjectKey key = new RemoteObjectKey(channelName, RemoteManagedQueueListener.class);
      try
      {
         RemoteRegistration registration = remotingManager.retrieveObject(key);
         if (registration != null)
         {
            if (registration.getRegisteredObject() instanceof RemoteManagedQueueListener)
            {
               RemoteManagedQueueListener managedQueueListener = (RemoteManagedQueueListener) registration.getRegisteredObject();
               return managedQueueListener.suspendTriggers(triggerIds);
            }
         }

         log.warn(OenControllerI18n.get("oen.controller.no.managed.listener", channelName));
      }
      catch (RemoteException e)
      {
         log.error(OenControllerI18n.get("oen.controller.remote.err.suspend", channelName), e);
      }

      return triggerIds;
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] skipTriggers(String channelName, long[] triggerIds)
   {
      RemoteObjectKey key = new RemoteObjectKey(channelName, RemoteManagedQueueListener.class);
      try
      {
         RemoteRegistration registration = remotingManager.retrieveObject(key);
         if (registration != null)
         {
            if (registration.getRegisteredObject() instanceof RemoteManagedQueueListener)
            {
               RemoteManagedQueueListener managedQueueListener = (RemoteManagedQueueListener) registration.getRegisteredObject();
               return managedQueueListener.skipTriggers(triggerIds);
            }
         }

         log.warn(OenControllerI18n.get("oen.controller.no.managed.listener", channelName));
      }
      catch (RemoteException e)
      {
         log.error(OenControllerI18n.get("oen.controller.remote.err.skip", channelName), e);
      }

      return triggerIds;
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] nukeTriggers(String channelName, long[] triggerIds)
   {
      RemoteObjectKey key = new RemoteObjectKey(channelName, RemoteManagedQueueListener.class);
      try
      {
         RemoteRegistration registration = remotingManager.retrieveObject(key);
         if (registration != null)
         {
            if (registration.getRegisteredObject() instanceof RemoteManagedQueueListener)
            {
               RemoteManagedQueueListener managedQueueListener = (RemoteManagedQueueListener) registration.getRegisteredObject();
               return managedQueueListener.nukeTriggers(triggerIds);
            }
         }

         log.warn(OenControllerI18n.get("oen.controller.no.managed.listener", channelName));
      }
      catch (RemoteException e)
      {
         log.error(OenControllerI18n.get("oen.controller.remote.err.nuke", channelName), e);
      }

      return triggerIds;
   }

   /**
    * {@inheritDoc}
    */
   @Override
   public long[] replayTriggers(String channelName, long[] triggerIds)
   {
      RemoteObjectKey key = new RemoteObjectKey(channelName, RemoteManagedQueueListener.class);
      try
      {
         RemoteRegistration registration = remotingManager.retrieveObject(key);
         if (registration != null)
         {
            if (registration.getRegisteredObject() instanceof RemoteManagedQueueListener)
            {
               RemoteManagedQueueListener managedQueueListener = (RemoteManagedQueueListener) registration.getRegisteredObject();
               return managedQueueListener.replayTriggers(triggerIds);
            }
         }

         log.warn(OenControllerI18n.get("oen.controller.no.managed.listener", channelName));
      }
      catch (RemoteException e)
      {
         log.error(OenControllerI18n.get("oen.controller.remote.err.replay", channelName), e);
      }

      return triggerIds;
   }

   @Override
   public ScanResult[] scanPorts(String hostname, int portRangeLow, int portRangeHigh, int startPort, int maxAvailable,
         int scanStrategy) throws UnknownHostException
   {

      List<ScanResult> scanResults = new ArrayList<ScanResult>();

      ScanStrategy strategy = ScanStrategy.values()[scanStrategy];

      OenPortScanner.ScanInfo[] scanInfos = oenPortScanner.scan(hostname, portRangeLow, portRangeHigh, startPort, maxAvailable,
            strategy, ScanProtocol.TCP);

      for (int i = 0; i < scanInfos.length; i++)
      {
         ScanResult result = new ScanResult();
         result.port = scanInfos[i].getPort();
         result.status = scanInfos[i].getStatus().toString();
         scanResults.add(result);
      }

      return scanResults.toArray(new ScanResult[scanResults.size()]);
   }

   @Override
   public List<MsgviewRecord> listAllForServers(int[] scpEntryIds)
   {
      return oenMsgviewAccess.listAllForServers(scpEntryIds);
   }

   @Override
   public List<MsgviewRecord> listAllForServers(int[] scpEntryIds, FilterCriteria filterCriteria)
   {
      return oenMsgviewAccess.listAllForServers(scpEntryIds, filterCriteria);
   }
}
