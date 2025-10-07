package com.cerner.fsi.oen.millennium.ejs.service;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.*;

import javax.security.auth.Subject;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;
import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.controller.millennium.service.ChannelProcessingStat;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo.ComChannelInfo;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo.EndpointInfo;
import com.cerner.fsi.oen.controller.millennium.service.ControllerService.ScanResult;
import com.cerner.fsi.oen.controller.millennium.service.ControllerServiceRegistry;
import com.cerner.fsi.oen.millennium.ejs.OenEjs;
import com.cerner.fsi.oen.millennium.ejs.service.i18n.OenComServiceEjsI18n;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;
import com.cerner.system.enterprise.security.jaas.EnterpriseUserPrincipal;
import com.cerner.system.enterprise.security.jaas.Subjects;
import com.cerner.system.enterprise.server.Server;
import com.cerner.system.enterprise.server.ServerConfig;
import com.cerner.system.enterprise.server.ServerException;
import com.cerner.system.enterprise.server.ServerReply;
import com.cerner.system.enterprise.server.ServerRequest;

/**
 * <p>
 * <i>OenControl</i> is an Enterprise Server implementation for the OenControl.
 * </p>
 * 
 * @author com.cerner.system.enterprise.tools.server.ServerGenerator (Revision: 53533)
 */
public class OenControl extends Server
{
   private static final String MANAGE_QUEUE_REPLAY_ACTION = "replay";
   private static final String MANAGE_QUEUE_SKIP_ACTION = "skip";
   private static final String MANAGE_QUEUE_SUSPEND_ACTION = "suspend";
   private static final String MANAGE_QUEUE_NUKE_ACTION = "nuke";
   private static final Logger log = LoggerFactory.getLogger(OenControl.class);
   private static final Object lock = new Object();
   private static volatile boolean isStarted;

   private static String SERVICE_URL = null;
   private static String SERVICE_HOST = null;
   private static Integer SERVICE_PORT = null;

   @Override
   protected void destroy() throws ServerException
   {
      OenEjs.getInstance().terminate();
      super.destroy();
   }

   @SuppressWarnings("unchecked")
   @Override
   protected void init(ServerConfig config) throws ServerException
   {
      super.init(config);

      boolean started;

      synchronized (lock)
      {
         started = isStarted;

         if (!started)
         {
            isStarted = true;
         }
      }

      OenEjs ejs = OenEjs.getInstance();

      if (!started && !ejs.isTerminated())
      {
         try
         {
            ejs.registerEjsService(this);
            ejs.start(config.getInitializationParameters());
         }
         catch (RuntimeException e)
         {
            e.printStackTrace();
            destroy();

            Runtime.getRuntime().exit(1);
            return;
         }

         URI serviceUrl = ejs.getServiceUrl();
         int remotePort = ejs.getRemotePort();

         if (serviceUrl == null)
         {
            throw new IllegalStateException("serviceUrl not defined");
         }
         if (remotePort < 0)
         {
            throw new IllegalStateException("remotePort not defined");
         }

         // replace localhost/wildcard with the real host name.
         URI resolvedServiceUrl = resolveServiceUrl(serviceUrl);

         OenControl.SERVICE_URL = resolvedServiceUrl.toString();
         OenControl.SERVICE_HOST = JmxUtils.getServiceUrlHost(resolvedServiceUrl.toString());
         OenControl.SERVICE_PORT = remotePort;

         if (log.isTraceEnabled())
         {
            log.trace("OenControl.SERVICE_URL = " + OenControl.SERVICE_URL);
            log.trace("OenControl.SERVICE_HOST = " + OenControl.SERVICE_HOST);
            log.trace("OenControl.SERVICE_PORT = " + OenControl.SERVICE_PORT);
         }
      }
   }

   private URI resolveServiceUrl(URI serviceUrl)
   {
      String resolvedServiceUrl = serviceUrl.toString();

      String hostName;
      try
      {
         hostName = InetAddress.getLocalHost().getCanonicalHostName();
      }
      catch (UnknownHostException e)
      {
         throw new RuntimeException(e);
      }

      resolvedServiceUrl = resolvedServiceUrl.replaceAll("(?i)loopback", hostName);
      resolvedServiceUrl = resolvedServiceUrl.replaceAll("(?i)localhost\\.localdomain", hostName);
      resolvedServiceUrl = resolvedServiceUrl.replaceAll("(?i)localhost", hostName);
      resolvedServiceUrl = resolvedServiceUrl.replaceAll("127.0.0.1", hostName);
      resolvedServiceUrl = resolvedServiceUrl.replaceAll("0.0.0.0", hostName);

      return URI.create(resolvedServiceUrl);
   }

   /**
    * <p>
    * Handler for the OenGetChannelInfo messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct channelInfoRequest
    * {
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct channelInfoReply
    * {
    *     list (comserver) comservers;
    * }
    * </pre>
    */
   public void handleOenGetChannelInfo(ServerRequest request, ServerReply reply) throws ServerException
   {
      Map<String, ComserverInfo> map = ControllerServiceRegistry.getService().retrieveChannelTopography();

      if (map != null)
      {
         Sequence comservers = reply.getData().getList(I_OenControl.channelInfoReply.COMSERVERS);
         for (ComserverInfo comserverInfo : map.values())
         {
            Instance comserver = comservers.add();

            comserver.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMSERVER_NAME, comserverInfo.getName());
            comserver.setString(I_OenControl.channelInfoReply.COMSERVERS_.CURRENT_NODE, comserverInfo.getCurrentNode());
            comserver.setString(I_OenControl.channelInfoReply.COMSERVERS_.RESOURCE_GROUP, comserverInfo.getResourceGroup());
            comserver.setLong(I_OenControl.channelInfoReply.COMSERVERS_.SCP_ID, comserverInfo.getScpId());
            comserver.setLong(I_OenControl.channelInfoReply.COMSERVERS_.PRIMARY_SCP_ID, comserverInfo.getPrimaryScpId());

            Sequence channels = comserver.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS);
            for (ComChannelInfo channelInfo : comserverInfo.getChannels())
            {
               Instance channel = channels.add();
               channel.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME, channelInfo.getName());
               if (channelInfo.getConnectionType() != null)
               {
                  channel.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE,
                        channelInfo.getConnectionType());
               }
               channel.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION, channelInfo.getDescription());
               channel.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION, channelInfo.getDirection());
               channel.setDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID, channelInfo.getId());

               Sequence endpoints = channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS);
               for (EndpointInfo endpointInfo : channelInfo.getSourceEndpoints())
               {
                  Instance endpoint = endpoints.add();
                  endpoint.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME,
                        endpointInfo.getEndpointName());
                  endpoint.setDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID,
                        endpointInfo.getEndpointId());
               }

               endpoints = channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS);
               for (EndpointInfo endpointInfo : channelInfo.getDestinationEndpoints())
               {
                  Instance endpoint = endpoints.add();
                  endpoint.setString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME,
                        endpointInfo.getEndpointName());
                  endpoint.setDouble(
                        I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID,
                        endpointInfo.getEndpointId());
               }

            }
         }
      }

   }

   /**
    * <p>
    * Handler for the OenGetChannelStats messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct statsRequest
    * {
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct statsReply
    * {
    *     list (comchannel_stats) comchannels;
    * }
    * </pre>
    */
   public void handleOenGetChannelStats(ServerRequest request, ServerReply reply) throws ServerException
   {
      List<ChannelProcessingStat> channelProcStats = ControllerServiceRegistry.getService().retrieveProcessingStats();
      Sequence stats = reply.getData().getList(I_OenControl.statsReply.COMCHANNELS);
      for (ChannelProcessingStat procStats : channelProcStats)
      {
         Instance stat = stats.add();
         stat.setString(I_OenControl.statsReply.COMCHANNELS_.COMCHANNEL_NAME, procStats.getChannelName());
         stat.setShort(I_OenControl.statsReply.COMCHANNELS_.ERROR_IND, procStats.isInError() ? 1 : 0);
         stat.setDate(I_OenControl.statsReply.COMCHANNELS_.LAST_RECEIVED_DT_TM, procStats.getLastReceivedDateTime());
         stat.setDate(I_OenControl.statsReply.COMCHANNELS_.LAST_SENT_DT_TM, procStats.getLastSendDateTime());
         stat.setLong(I_OenControl.statsReply.COMCHANNELS_.MESSAGES_PENDING, procStats.getNbrMessagesPending());
         stat.setLong(I_OenControl.statsReply.COMCHANNELS_.MESSAGES_PROCESSED, procStats.getNbrMessagesProcessed());
         stat.setString(I_OenControl.statsReply.COMCHANNELS_.STATE, procStats.getState());
         stat.setDate(I_OenControl.statsReply.COMCHANNELS_.LAST_COMPLETE_DT_TM, procStats.getLastCompletedDateTime());
         stat.setDate(I_OenControl.statsReply.COMCHANNELS_.LAST_SUBMIT_DT_TM, procStats.getLastSubmitDateTime());
      }
   }

   /**
    * <p>
    * Handler for the OenGetControlUri messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct getServiceUriRequest
    * {
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct getServiceUriReply
    * {
    *     string serviceUri;
    *     string serviceHost;
    *     long servicePort;
    * </pre>
    */
   public void handleOenGetControlUri(ServerRequest request, ServerReply reply) throws ServerException
   {
      if (OenControl.SERVICE_URL != null)
      {
         reply.getData().setString(I_OenControl.getServiceUriReply.SERVICEURI, OenControl.SERVICE_URL);
      }

      if (OenControl.SERVICE_HOST != null)
      {
         reply.getData().setString(I_OenControl.getServiceUriReply.SERVICEHOST, OenControl.SERVICE_HOST);
      }

      if (OenControl.SERVICE_PORT != null)
      {
         reply.getData().setLong(I_OenControl.getServiceUriReply.SERVICEPORT, OenControl.SERVICE_PORT);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[getServiceUriReply = " + reply + "]");
      }
   }

   /**
    * <p>
    * Handler for the OenManageQueue messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct modifyQueueRequest
    * {
    *     string comchannel_name;
    *     long action;
    *     list (queue_entry) queue_entries;
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct modifyQueueReply
    * {
    *     long status;
    *     string error_text;
    * }
    * </pre>
    */
   public void handleOenManageQueue(ServerRequest request, ServerReply reply) throws ServerException
   {
      Instance req = request.getData();
      Instance rep = reply.getData();

      rep.setLong(I_OenControl.modifyQueueReply.STATUS, 0);
      final String channelName = req.getString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME);
      int action = (int) req.getLong(I_OenControl.modifyQueueRequest.ACTION);
      Sequence entries = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);

      if (channelName != null && channelName.trim().length() > 0)
      {
         List<Long> triggerIds = new ArrayList<Long>(entries.size());
         @SuppressWarnings("unchecked")
         Iterator<Instance> iterator = entries.iterator();
         while (iterator.hasNext())
         {
            long triggerId = (long) iterator.next().getDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID);
            if (triggerId > 0)
            {
               triggerIds.add(triggerId);
            }
         }

         if (triggerIds.size() > 0)
         {
            switch (action)
            {
               case 1:
                  logManageQueueAudit(getCallerUsername(request.getCallerSubject()), channelName, triggerIds,
                        MANAGE_QUEUE_NUKE_ACTION);
                  populateManageQueueReply(
                        rep,
                        triggerIds,
                        ControllerServiceRegistry.getService().nukeTriggers(channelName,
                              ArrayUtils.toPrimitive((Long[]) triggerIds.toArray(new Long[triggerIds.size()]))),
                        MANAGE_QUEUE_NUKE_ACTION);
                  break;
               case 2:
                  logManageQueueAudit(getCallerUsername(request.getCallerSubject()), channelName, triggerIds,
                        MANAGE_QUEUE_SUSPEND_ACTION);
                  populateManageQueueReply(
                        rep,
                        triggerIds,
                        ControllerServiceRegistry.getService().suspendTriggers(channelName,
                              ArrayUtils.toPrimitive((Long[]) triggerIds.toArray(new Long[triggerIds.size()]))),
                        MANAGE_QUEUE_SUSPEND_ACTION);
                  break;
               case 3:
                  logManageQueueAudit(getCallerUsername(request.getCallerSubject()), channelName, triggerIds,
                        MANAGE_QUEUE_SKIP_ACTION);
                  populateManageQueueReply(
                        rep,
                        triggerIds,
                        ControllerServiceRegistry.getService().skipTriggers(channelName,
                              ArrayUtils.toPrimitive((Long[]) triggerIds.toArray(new Long[triggerIds.size()]))),
                        MANAGE_QUEUE_SKIP_ACTION);
                  break;
               case 4:
                  logManageQueueAudit(getCallerUsername(request.getCallerSubject()), channelName, triggerIds,
                        MANAGE_QUEUE_REPLAY_ACTION);
                  populateManageQueueReply(
                        rep,
                        triggerIds,
                        ControllerServiceRegistry.getService().replayTriggers(channelName,
                              ArrayUtils.toPrimitive((Long[]) triggerIds.toArray(new Long[triggerIds.size()]))),
                        MANAGE_QUEUE_REPLAY_ACTION);
                  break;
               default:
                  String text = OenComServiceEjsI18n.get("oen.controller.err.invalid.action", action);
                  log.warn(text);
                  rep.setString(I_OenControl.modifyQueueReply.ERROR_TEXT, text);
                  break;
            }
         }
         else
         {
            String text = OenComServiceEjsI18n.get("oen.controller.err.no.queue.entries");
            log.warn(text);
            rep.setString(I_OenControl.modifyQueueReply.ERROR_TEXT, text);
         }
      }
      else
      {
         String text = OenComServiceEjsI18n.get("oen.controller.err.manage.queue.no.channel");
         log.warn(text);
         rep.setString(I_OenControl.modifyQueueReply.ERROR_TEXT, text);
      }
   }

   /**
    * Helper method to fill out the reply.
    * 
    * @param rep
    * @param triggerIds
    * @param successfulTriggers
    * @param actionName
    */
   private void populateManageQueueReply(Instance rep, List<Long> triggerIds, long[] successfulTriggers, String actionName)
   {
      if (successfulTriggers != null && successfulTriggers.length == triggerIds.size())
      {
         rep.setLong(I_OenControl.modifyQueueReply.STATUS, 1);
      }
      else
      {
         String text = "";
         if (successfulTriggers == null || successfulTriggers.length == 0)
         {
            text = OenComServiceEjsI18n.get("oen.controller.err." + actionName + ".complete.fail");
         }
         else
         {
            rep.setLong(I_OenControl.modifyQueueReply.STATUS, 2);
            text = OenComServiceEjsI18n.get("oen.controller.err." + actionName + ".partial.fail");
         }

         rep.setString(I_OenControl.modifyQueueReply.ERROR_TEXT, text);

         if (successfulTriggers != null)
         {
            // Remove all of the successful triggers from the list to leave just the unsuccessful
            // ones.
            Iterator<Long> iterator = triggerIds.iterator();
            while (iterator.hasNext())
            {
               Long triggerId = iterator.next();
               if (ArrayUtils.indexOf(successfulTriggers, triggerId) != -1)
               {
                  iterator.remove();
               }
            }
         }

         Sequence sequence = rep.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES);
         for (Long triggerId : triggerIds)
         {
            sequence.add().setDouble(I_OenControl.modifyQueueReply.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
         }
      }

   }

   /**
    * Used to log out the user that has requested to modify the queue.
    * 
    * @param userName
    * @param channelName
    * @param triggerIds
    * @param actionName
    */
   private void logManageQueueAudit(String userName, String channelName, List<Long> triggerIds, String actionName)
   {
      log.info(OenComServiceEjsI18n.get("oen.controller." + actionName + ".audit", userName, channelName));
      if (log.isTraceEnabled())
      {
         log.trace("The user " + userName + " has requested to " + actionName + "the trigger ids " + triggerIds.toString());
      }
   }

   /**
    * <p>
    * Handler for the OenPeekQueue messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct peekRequest
    * {
    *     double cqm_queue_id;
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct peekReply
    * {
    *     asis headers;
    *     asis payload;
    *     string payload_format;
    *     string payload_char_set;
    *     long status;
    *     string error_text;
    * }
    * </pre>
    */
   public void handleOenPeekQueue(ServerRequest request, ServerReply reply) throws ServerException
   {
      // TODO: Implement handler for the OenPeekQueue message.
   }

   /**
    * <p>
    * Handler for the OenStartChannel messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct cycleChannelRequest
    * {
    *     list (comchannel) comchannels;
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct cycleChannelReply
    * {
    * }
    * </pre>
    */
   public void handleOenStartChannel(ServerRequest request, ServerReply reply) throws ServerException
   {
      Sequence channels = request.getData().getList(I_OenControl.cycleChannelRequest.COMCHANNELS);
      if (channels.size() > 0)
      {
         List<String> channelsToStart = new ArrayList<String>(channels.size());
         @SuppressWarnings("unchecked")
         Iterator<Instance> iterator = channels.iterator();
         while (iterator.hasNext())
         {
            String channelName = iterator.next().getString(I_OenControl.cycleChannelRequest.COMCHANNELS_.CHANNEL_NAME);
            if (channelName != null && channelName.length() > 0)
            {
               channelsToStart.add(channelName);
            }
         }

         if (log.isTraceEnabled())
         {
            String username = getCallerUsername(request.getCallerSubject());
            if (username != null)
            {
               log.trace("The user " + username + "requested to start the following channels: " + channelsToStart);
            }
            else
            {
               log.trace("An unknown user has requested to start the following channels: " + channelsToStart);
            }
         }
         ControllerServiceRegistry.getService().startChannels(channelsToStart);
      }

   }

   /**
    * <p>
    * Handler for the OenStopChannel messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct cycleChannelRequest
    * {
    *     list (comchannel) comchannels;
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct cycleChannelReply
    * {
    * }
    * </pre>
    */
   public void handleOenStopChannel(ServerRequest request, ServerReply reply) throws ServerException
   {
      Sequence channels = request.getData().getList(I_OenControl.cycleChannelRequest.COMCHANNELS);
      if (channels.size() > 0)
      {
         List<String> channelsToStop = new ArrayList<String>(channels.size());
         @SuppressWarnings("unchecked")
         Iterator<Instance> iterator = channels.iterator();
         while (iterator.hasNext())
         {
            String channelName = iterator.next().getString(I_OenControl.cycleChannelRequest.COMCHANNELS_.CHANNEL_NAME);
            if (channelName != null && channelName.length() > 0)
            {
               channelsToStop.add(channelName);
            }
         }

         if (channelsToStop.size() > 0)
         {
            if (log.isTraceEnabled())
            {
               String username = getCallerUsername(request.getCallerSubject());
               if (username != null)
               {
                  log.trace("The user " + username + "requested to stop the following channels: " + channelsToStop);
               }
               else
               {
                  log.trace("An unknown user has requested to stop the following channels: " + channelsToStop);
               }
            }

            ControllerServiceRegistry.getService().stopChannels(channelsToStop);
         }
      }
   }

   private String getCallerUsername(Subject subject)
   {
      if (subject != null)
      {
         // If I have gotten to this point, I already know that I have a signed in user. These
         // checks are just for sanity.
         EnterpriseUserPrincipal[] principals = Subjects.getEnterpriseUserPrincipals(subject);
         if (principals != null && principals.length > 0)
         {
            return principals[0].getUserName();
         }
      }

      return null;
   }

   /**
    * <p>
    * Handler for the OenPortScan messages.
    * </p>
    * <p>
    * Request -
    * </p>
    * 
    * <pre>
    * struct portScanRequest
    * {
    *    string host;
    *    long port_range_low;
    *    long port_range_high;
    *    long start_port
    *    short scan_strategy;
    *    short max_available;
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    * 
    * <pre>
    * struct portScanReply
    * {
    *    string host;
    *    long port_range_low;
    *    long port_range_high;
    *    long start_port
    *    short scan_strategy;
    *    short max_available;
    *    list (portInfo) port_infos
    * }
    * </pre>
    * 
    * @throws UnknownHostException
    */
   public void handleOenPortScan(ServerRequest request, ServerReply reply) throws ServerException, UnknownHostException
   {
      Instance req = request.getData();
      Instance rep = reply.getData();

      String host = req.getString(I_OenControl.portScanRequest.HOST);
      int portRangeLow = (int) req.getLong(I_OenControl.portScanRequest.PORT_RANGE_LOW);
      int portRangeHigh = (int) req.getLong(I_OenControl.portScanRequest.PORT_RANGE_HIGH);
      int startPort = (int) req.getLong(I_OenControl.portScanRequest.START_PORT);
      int maxAvailable = req.getShort(I_OenControl.portScanRequest.MAX_AVAILABLE);
      int scanStrategy = req.getShort(I_OenControl.portScanRequest.SCAN_STRATEGY);

      ScanResult[] scanInfos = ControllerServiceRegistry.getService().scanPorts(host, portRangeLow, portRangeHigh, startPort,
            maxAvailable, scanStrategy);

      rep.setString(I_OenControl.portScanReply.HOST, host);
      rep.setLong(I_OenControl.portScanReply.PORT_RANGE_LOW, portRangeLow);
      rep.setLong(I_OenControl.portScanReply.PORT_RANGE_HIGH, portRangeHigh);
      rep.setLong(I_OenControl.portScanReply.START_PORT, startPort);
      rep.setShort(I_OenControl.portScanReply.SCAN_STRATEGY, scanStrategy);
      rep.setShort(I_OenControl.portScanReply.MAX_AVAILABLE, maxAvailable);

      Sequence portInfoReply = reply.getData().getList(I_OenControl.portScanReply.PORT_INFOS);
      for (int i = 0; i < scanInfos.length; i++)
      {
         Instance portInfoInstance = portInfoReply.add();

         portInfoInstance.setLong(I_OenControl.portScanReply.PORT_INFOS_.PORT, scanInfos[i].port);
         portInfoInstance.setString(I_OenControl.portScanReply.PORT_INFOS_.STATUS, scanInfos[i].status);
      }
   }

   /**
    * <p>
    * Handler for the OenMsgview messages.
    * </p>
    * <p>
    * Request -
    * </p>
    *
    * <pre>
    * struct retrieveMsgviewRecordsRequest
    * {
    *     list (scp_entries) scp_entries;
    * }
    *
    * struct scp_entries
    * {
    *     int scp_entry_id;
    * }
    * </pre>
    * <p>
    * Reply -
    * </p>
    *
    * <pre>
    * struct retrieveMsgviewRecordsReply
    * {
    *     list (msgview_records) msgview_records;
    * }
    *
    * struct msgview_records
    * {
    *     int number;
    *     date date;
    *     string user;
    *     string location;
    *     string source;
    *     string source_ref;
    *     string event;
    *     short level;
    *     string data;
    *     string server_name;
    *     int scp_entry_id;
    * }
    * </pre>
    */
   public void handleOenMsgview(ServerRequest request, ServerReply reply) throws ServerException
   {
      Sequence scpEntryIds = request.getData().getList(I_OenControl.retrieveMsgviewRecordsRequest.SCP_ENTRIES);
      int[] serverIds = new int[scpEntryIds.size()];
      if (scpEntryIds.size() > 0)
      {
         for (int i = 0; i < scpEntryIds.size(); i++)
         {
            Instance scpEntryId = scpEntryIds.get(i);
            serverIds[i] = scpEntryId.getShort(I_OenControl.retrieveMsgviewRecordsRequest.SCP_ENTRIES_.SCP_ENTRY_ID);
         }
      }

      //
      // Construct filter criteria.
      //
      FilterCriteria.Builder filterCriteria = new FilterCriteria.Builder();

      // Max records.
      int maxRecords = request.getData().getShort(I_OenControl.retrieveMsgviewRecordsRequest.MAX_RECORDS);
      filterCriteria.maxRecords(maxRecords);

      // Min and Max Date filter criteria.
      Date minDate = request.getData().getDate(I_OenControl.retrieveMsgviewRecordsRequest.MIN_DATE);
      Date maxDate = request.getData().getDate(I_OenControl.retrieveMsgviewRecordsRequest.MAX_DATE);
      filterCriteria.minDate(minDate);
      filterCriteria.maxDate(maxDate);

      // Data filter criteria.
      String data = request.getData().getString(I_OenControl.retrieveMsgviewRecordsRequest.DATA);
      filterCriteria.data(data);

      // Event filter criteria.
      String event = request.getData().getString(I_OenControl.retrieveMsgviewRecordsRequest.EVENT);
      filterCriteria.event(event);

      // Log Level filter criteria.
      Sequence logLevels = request.getData().getList(I_OenControl.retrieveMsgviewRecordsRequest.LOG_LEVELS);
      if (logLevels.size() > 0)
      {
         MsgviewRecord.MsgLevel[] levels = new MsgviewRecord.MsgLevel[logLevels.size()];
         for (int i = 0; i < logLevels.size(); i++)
         {
            Instance logLevel = logLevels.get(i);
            MsgviewRecord.MsgLevel level = MsgviewRecord.MsgLevel.valueOf(logLevel.getShort(I_OenControl.retrieveMsgviewRecordsRequest.LOG_LEVELS_.LEVEL));
            if (level != null)
            {
               levels[i] = level;
            }
         }
         filterCriteria.levels(levels);
      }

      List<MsgviewRecord> records = ControllerServiceRegistry.getService().listAllForServers(serverIds, filterCriteria.build());

      Sequence msgviewRecords = reply.getData().getList(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS);
      for (MsgviewRecord record : records)
      {
         Instance msgviewRecord = msgviewRecords.add();
         msgviewRecord.setLong(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.NUMBER, record.getNumber());
         msgviewRecord.setDate(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.DATE, new Date(record.getDate()));
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.USER, record.getUser());
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.LOCATION, record.getLocation());
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SOURCE, record.getSource());
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SOURCE_REF, record.getSourceRef());
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.EVENT, record.getEvent());
         msgviewRecord.setShort(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.LEVEL, record.getLevel().getVal());
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.DATA, record.getData());
         msgviewRecord.setString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SERVER_NAME, record.getServerName());
         msgviewRecord.setShort(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SCP_ENTRY_ID, record.getServerId());
      }
   }
}
