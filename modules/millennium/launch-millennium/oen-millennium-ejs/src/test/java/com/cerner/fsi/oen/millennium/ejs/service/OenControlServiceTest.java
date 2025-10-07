///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service;
//
//import java.io.IOException;
//import java.net.URI;
//import java.net.URISyntaxException;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.Map;
//import java.util.Set;
//
//import org.junit.Assert;
//
//import org.junit.AfterClass;
//import org.junit.BeforeClass;
//import org.junit.Test;
//
//import com.cerner.fsi.oen.comserver.jmx.ComserverMBean.ComserverState;
//import com.cerner.fsi.oen.config.dao.context.OenContextDao;
//import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
//import com.cerner.fsi.oen.controller.service.ControllerServiceImpl;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockComChannel;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockConnectionAdapter;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockDestinationEndpoint;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockOenContext;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockOenContextDao;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockProxyComChannelMBean;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockProxyComserverMBean;
//import com.cerner.fsi.oen.millennium.ejs.service.mock.MockSourceEndpoint;
//import com.cerner.fsi.oen.model.comchannel.ComChannel;
//import com.cerner.fsi.oen.model.comchannel.ComChannel.ChannelState;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
//import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
//import com.cerner.fsi.oen.model.endpoint.Endpoint.EndpointState;
//import com.cerner.fsi.oen.controller.millennium.service.ControllerServiceRegistry;
//import com.cerner.fsi.oen.stats.ComChannelStats;
//import com.cerner.fsi.oen.stats.EndpointStats;
//import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
//import com.cerner.junit.madhatter.enterprise.server.EnterpriseServerJunitHost;
//import com.cerner.system.enterprise.data.Instance;
//import com.cerner.system.enterprise.data.Sequence;
//import com.cerner.system.enterprise.server.ServerException;
//
///**
// * @author SS6485
// */
//public class OenControlServiceTest
//{
//   private final static String AUTHORITY = "surround.ip.devcerner.net";
//
//   private final EnterpriseServerJunitHost host = new EnterpriseServerJunitHost("OenControlMock");
//
//   @BeforeClass
//   public static void init()
//   {
//      MockManager.addDomain(AUTHORITY, "FSIAUTOTESTUSER");
//   }
//
//   @AfterClass
//   public static void tearDown()
//   {
//      MockManager.clearDomains();
//   }
//
//   @Test
//   public void testStats() throws ServerException
//   {
//      final String request = "1244002";
//
//      Map<String, ComChannelStats> channelMap = buildChannelStatsMap();
//      Map<String, EndpointStats> endpointMap = buildEndpointStatsMap();
//      ControllerServiceImpl controllerService = new ControllerServiceImpl();
//      controllerService.setChannelMap(buildComChannelMapForStatsTest());
//      controllerService.setComChannelProxyMap(null);
//      controllerService.setComChannelStatsMap(channelMap);
//      controllerService.setComServerProxyMap(null);
//      controllerService.setEndpointStatsMap(endpointMap);
//      controllerService.setOenContextDao(null);
//      ControllerServiceRegistry.register(controllerService);
//
//      Instance req = host.createRequestInstance(request);
//      Instance reply = host.executeOnServer(request, req);
//
//      validateStatsList(reply.getList(I_OenControl.statsReply.COMCHANNELS), endpointMap, channelMap);
//   }
//
//   private void validateStatsList(Sequence procStats, Map<String, EndpointStats> endpointMap,
//         Map<String, ComChannelStats> channelMap)
//   {
//      boolean[] verifyArray = new boolean[1000];
//      for (int i = 0; i < 1000; i++)
//      {
//         verifyArray[i] = false;
//      }
//
//      Assert.assertEquals(1000, procStats.size());
//      for (int idx = 0; idx < 1000; idx++)
//      {
//         Instance stats = procStats.get(idx);
//         ComChannelStats channelStats = channelMap.get(stats.getString(I_OenControl.statsReply.COMCHANNELS_.COMCHANNEL_NAME));
//         if (channelStats != null)
//         {
//            int index = (int) stats.getLong(I_OenControl.statsReply.COMCHANNELS_.MESSAGES_PROCESSED);
//            Assert.assertEquals(channelStats.getNumMessageProcessed(), index);
//            if (verifyArray[index])
//            {
//               Assert.fail();
//            }
//
//            Assert.assertEquals(new Date(channelStats.getLastCompletedTime()),
//                  stats.getDate(I_OenControl.statsReply.COMCHANNELS_.LAST_COMPLETE_DT_TM));
//            Assert.assertEquals(new Date(channelStats.getLastSubmittedTime()),
//                  stats.getDate(I_OenControl.statsReply.COMCHANNELS_.LAST_SUBMIT_DT_TM));
//
//            verifyArray[index] = true;
//            Assert.assertEquals((index % 2 == 0) ? com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPEN.name()
//                  : com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSED.name(),
//                  stats.getString(I_OenControl.statsReply.COMCHANNELS_.STATE));
//
//            long lastReceivedTime = -1;
//            long lastSendTime = -1;
//            int queueDepth = 0;
//            for (int i = 0; i < index % 5; i++)
//            {
//               EndpointStats sourceStats = endpointMap.get("SourceEndpoint_" + index + "_" + i);
//               if (sourceStats.getPendingMessagesCount() > 0)
//               {
//                  queueDepth += sourceStats.getPendingMessagesCount();
//               }
//               lastReceivedTime = sourceStats.getLastReceivedTime();
//
//               EndpointStats destinationStats = endpointMap.get("DestinationEndpoint_" + index + "_" + i);
//               lastSendTime = destinationStats.getLastSentTime();
//            }
//
//            if (lastReceivedTime == -1)
//            {
//               Assert.assertNull(stats.getDate(I_OenControl.statsReply.COMCHANNELS_.LAST_RECEIVED_DT_TM));
//            }
//            else
//            {
//               Assert.assertEquals(new Date(lastReceivedTime),
//                     stats.getDate(I_OenControl.statsReply.COMCHANNELS_.LAST_RECEIVED_DT_TM));
//            }
//
//            if (lastSendTime == -1)
//            {
//               Assert.assertNull(stats.getDate(I_OenControl.statsReply.COMCHANNELS_.LAST_SENT_DT_TM));
//            }
//            else
//            {
//               Assert.assertEquals(new Date(lastSendTime),
//                     stats.getDate(I_OenControl.statsReply.COMCHANNELS_.LAST_SENT_DT_TM));
//            }
//
//            Assert.assertEquals(queueDepth, stats.getLong(I_OenControl.statsReply.COMCHANNELS_.MESSAGES_PENDING));
//         }
//         else
//         {
//            Assert.fail();
//         }
//      }
//   }
//
//   private Map<String, ComChannelStats> buildChannelStatsMap()
//   {
//      Map<String, ComChannelStats> map = new HashMap<String, ComChannelStats>();
//
//      for (int i = 0; i < 1000; i++)
//      {
//         ComChannelStats channelStats = new ComChannelStats();
//         channelStats.setError((i % 2 == 0) ? true : false);
//         channelStats.setLastCompletedTime(System.currentTimeMillis());
//         channelStats.setLastSubmittedTime(System.currentTimeMillis());
//         channelStats.setName(("Channel_" + i));
//         channelStats.setNumMessageProcessed(i);
//         channelStats.setState((i % 2 == 0) ? com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPEN.ordinal()
//               : com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSED.ordinal());
//         map.put(channelStats.getName(), channelStats);
//      }
//
//      return map;
//   }
//
//   private Map<String, EndpointStats> buildEndpointStatsMap()
//   {
//      Map<String, EndpointStats> map = new HashMap<String, EndpointStats>();
//
//      for (int i = 0; i < 1000; i++)
//      {
//         for (int x = 0; x < (i % 5); x++)
//         {
//            EndpointStats endpointStats = new EndpointStats();
//            endpointStats.setActiveState(true);
//            endpointStats.setError(false);
//            endpointStats.setLastReceivedTime(System.currentTimeMillis());
//            endpointStats.setLastSentTime(0);
//            endpointStats.setListenerId(x);
//            endpointStats.setName("SourceEndpoint_" + i + "_" + x);
//            endpointStats.setPendingMessagesCount(i + x);
//            endpointStats.setState(EndpointState.ACTIVE.ordinal());
//            map.put(endpointStats.getName(), endpointStats);
//         }
//
//         for (int x = 0; x < (i % 5); x++)
//         {
//            EndpointStats endpointStats = new EndpointStats();
//            endpointStats.setActiveState(true);
//            endpointStats.setError(false);
//            endpointStats.setLastSentTime(System.currentTimeMillis());
//            endpointStats.setLastReceivedTime(0);
//            endpointStats.setListenerId(x);
//            endpointStats.setName("DestinationEndpoint_" + i + "_" + x);
//            endpointStats.setPendingMessagesCount(0);
//            endpointStats.setState(EndpointState.ACTIVE.ordinal());
//            map.put(endpointStats.getName(), endpointStats);
//         }
//      }
//
//      return map;
//   }
//
//   private Map<String, ComChannel> buildComChannelMapForStatsTest()
//   {
//      Map<String, ComChannel> map = new HashMap<String, ComChannel>();
//
//      for (int i = 0; i < 1000; i++)
//      {
//
//         HashSet<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
//         HashSet<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
//         for (int x = 0; x < (i % 5); x++)
//         {
//            sourceEndpoints.add(new MockSourceEndpoint(null, "SourceEndpoint_" + i + "_" + x, "SourceEndpoint_" + i + "_" + x, x));
//         }
//
//         for (int x = 0; x < (i % 5); x++)
//         {
//            destinationEndpoints.add(new MockDestinationEndpoint(null, "DestinationEndpoint_" + i + "_" + x, "DestinationEndpoint_"
//                  + i + "_" + x, x));
//         }
//
//         MockComChannel channel = new MockComChannel("Channel_" + i, "Channel_" + i, i, null, sourceEndpoints, destinationEndpoints);
//         map.put(channel.getName(), channel);
//      }
//
//      return map;
//   }
//
//   @Test
//   public void testGetComchannelInfo() throws ServerException, URISyntaxException
//   {
//
//      final String request = "1244001";
//
//      setupComChannelsForChannelInfoTest();
//
//      Instance req = host.createRequestInstance(request);
//      Instance reply = host.executeOnServer(request, req);
//
//      Sequence sequence = reply.getList(I_OenControl.channelInfoReply.COMSERVERS);
//      Assert.assertEquals(3, sequence.size());
//
//      boolean channel1Found = false;
//      boolean channel2Found = false;
//      boolean channel3Found = false;
//      boolean channel4Found = false;
//      boolean channel5Found = false;
//      boolean channel6Found = false;
//      boolean channel7Found = false;
//
//      for (int idx = 0; idx < 3; idx++)
//      {
//         Instance comserver = sequence.get(idx);
//
//         if ("server1".equals(comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMSERVER_NAME)))
//         {
//            Assert.assertEquals("node1", comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.CURRENT_NODE));
//            Assert.assertEquals(245, comserver.getLong(I_OenControl.channelInfoReply.COMSERVERS_.PRIMARY_SCP_ID));
//            Assert.assertEquals("node1", comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.RESOURCE_GROUP));
//            Assert.assertEquals(245, comserver.getLong(I_OenControl.channelInfoReply.COMSERVERS_.SCP_ID));
//
//            Sequence channels = comserver.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS);
//            Assert.assertEquals(3, channels.size());
//
//            for (int idx2 = 0; idx2 < 3; idx2++)
//            {
//               Instance channel = channels.get(idx2);
//               if (!channel1Found
//                     && "bidirectional".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("bidirectional",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("BiDirectional",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        1,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel1Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(1.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint1", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(2.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint2", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else if (!channel2Found
//                     && "outboundfromcqm".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("outboundfromcqm",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("Outbound",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        2,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel2Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(3.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint3", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(2.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint2", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else if (!channel3Found
//                     && "outboundfromservice".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("outboundfromservice",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("Outbound",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        3,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel3Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(5.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint5", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(2.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint2", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else
//               {
//                  Assert.fail();
//               }
//            }
//         }
//         else if ("server2".equals(comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMSERVER_NAME)))
//         {
//            Assert.assertEquals("node2", comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.CURRENT_NODE));
//            Assert.assertEquals(246, comserver.getLong(I_OenControl.channelInfoReply.COMSERVERS_.PRIMARY_SCP_ID));
//            Assert.assertEquals("node1", comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.RESOURCE_GROUP));
//            Assert.assertEquals(270, comserver.getLong(I_OenControl.channelInfoReply.COMSERVERS_.SCP_ID));
//
//            Sequence channels = comserver.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS);
//            Assert.assertEquals(3, channels.size());
//
//            for (int idx2 = 0; idx2 < 3; idx2++)
//            {
//               Instance channel = channels.get(idx2);
//               if (!channel4Found
//                     && "inboundtocqm".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("inboundtocqm",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("Inbound",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        4,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel4Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(1.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint1", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(4.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint4", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else if (!channel5Found
//                     && "inboundtoservice".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("inboundtoservice",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("Inbound",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        5,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel5Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(1.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint1", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(6.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint6", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else if (!channel6Found
//                     && "inboundtolegacy".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("inboundtolegacy",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("Inbound",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        6,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel6Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(1.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint1", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(7.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint7", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else
//               {
//                  Assert.fail();
//               }
//
//            }
//         }
//         else if ("server3".equals(comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMSERVER_NAME)))
//         {
//            Assert.assertEquals("node1", comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.CURRENT_NODE));
//            Assert.assertEquals(247, comserver.getLong(I_OenControl.channelInfoReply.COMSERVERS_.PRIMARY_SCP_ID));
//            Assert.assertEquals("node1", comserver.getString(I_OenControl.channelInfoReply.COMSERVERS_.RESOURCE_GROUP));
//            Assert.assertEquals(247, comserver.getLong(I_OenControl.channelInfoReply.COMSERVERS_.SCP_ID));
//
//            Sequence channels = comserver.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS);
//            Assert.assertEquals(1, channels.size());
//
//            for (int idx2 = 0; idx2 < 1; idx2++)
//            {
//               Instance channel = channels.get(idx2);
//               if (!channel7Found
//                     && "internalbidirectional".equals(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.COMCHANNEL_NAME)))
//               {
//                  Assert.assertTrue(channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.CONNECTION_TYPE)
//                        .isEmpty());
//                  Assert.assertEquals("internalbidirectional",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESCRIPTION));
//                  Assert.assertEquals("BiDirectional",
//                        channel.getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DIRECTION));
//                  Assert.assertEquals(
//                        7,
//                        (long) channel.getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SI_OEN_COMCHANNEL_ID));
//                  channel7Found = true;
//                  
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).size());
//                  Assert.assertEquals(3.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint3", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.SOURCE_ENDPOINTS_.ENDPOINT_NAME));
//                  Assert.assertEquals(1, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).size());
//                  Assert.assertEquals(6.0, channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getDouble(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.SI_OEN_ENDPOINT_ID));
//                  Assert.assertEquals("endpoint6", channel.getList(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS).get(0).getString(I_OenControl.channelInfoReply.COMSERVERS_.COMCHANNELS_.DESTINATION_ENDPOINTS_.ENDPOINT_NAME));
//               }
//               else
//               {
//                  Assert.fail();
//               }
//            }
//         }
//         else
//         {
//            Assert.fail();
//         }
//      }
//   }
//
//   @Test
//   public void testStartChannel() throws ServerException, URISyntaxException, InterruptedException, IOException
//   {
//      final String request = "1244003";
//
//      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
//      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
//            "endpoint", "endpoint", 2));
//      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
//      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
//            null)), "endpoint", "endpoint", 2));
//      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
//            new MockOenContext("RunningComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);
//
//      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
//            ChannelState.OPEN, false, true, 0);
//      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("RunningComserver", true, 0, ComserverState.STARTED,
//            ComserverState.STARTED, false, false, null);
//
//      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
//      channelBeanMap.put("StartMe", channelMBean);
//      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
//      channelMap.put("StartMe", channel);
//      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
//      comserverBeanMap.put("RunningComserver", comserverMBean);
//
//      ControllerServiceImpl controllerService = new ControllerServiceImpl();
//      controllerService.setChannelMap(channelMap);
//      controllerService.setComChannelProxyMap(channelBeanMap);
//      controllerService.setComChannelStatsMap(null);
//      controllerService.setComServerProxyMap(comserverBeanMap);
//      controllerService.setEndpointStatsMap(null);
//      controllerService.setOenContextDao(null);
//      ControllerServiceRegistry.register(controllerService);
//
//      Instance req = host.createRequestInstance(request);
//
//      Sequence channels = req.getList(I_OenControl.cycleChannelRequest.COMCHANNELS);
//      Instance instance = channels.add();
//      instance.setString(I_OenControl.cycleChannelRequest.COMCHANNELS_.CHANNEL_NAME, "StartMe");
//
//      @SuppressWarnings("unused")
//      Instance reply = host.executeOnServer(request, req);
//
//      Thread.sleep(100);
//
//      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
//      Assert.assertTrue(channelMBean.isOpen());
//   }
//
//   @Test
//   public void testStopChannel() throws ServerException, InterruptedException, IOException
//   {
//      final String request = "1244004";
//
//      Map<String, MockProxyComChannelMBean> map = new HashMap<String, MockProxyComChannelMBean>();
//      MockProxyComChannelMBean bean = new MockProxyComChannelMBean("StopMe", true, true, ChannelState.OPEN, ChannelState.CLOSED,
//            true, false, 0);
//      map.put("StopMe", bean);
//
//      ControllerServiceImpl controllerService = new ControllerServiceImpl();
//      controllerService.setChannelMap(null);
//      controllerService.setComChannelProxyMap(map);
//      controllerService.setComChannelStatsMap(null);
//      controllerService.setComServerProxyMap(null);
//      controllerService.setEndpointStatsMap(null);
//      controllerService.setOenContextDao(null);
//      ControllerServiceRegistry.register(controllerService);
//
//      Instance req = host.createRequestInstance(request);
//
//      Sequence channels = req.getList(I_OenControl.cycleChannelRequest.COMCHANNELS);
//      Instance instance = channels.add();
//      instance.setString(I_OenControl.cycleChannelRequest.COMCHANNELS_.CHANNEL_NAME, "StopMe");
//
//      @SuppressWarnings("unused")
//      Instance reply = host.executeOnServer(request, req);
//
//      Thread.sleep(100);
//
//      Assert.assertEquals(ChannelState.CLOSED.ordinal(), bean.getChannelState());
//      Assert.assertEquals(1, bean.getCallsToClose());
//      Assert.assertFalse(bean.isOpen());
//   }
//
//   private void setupComChannelsForChannelInfoTest() throws URISyntaxException
//   {
//      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
//      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
//
//      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "host", 80, null, null, null)),
//            "endpoint1", "endpoint1", 1));
//      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "host2", 81, null, null,
//            null)), "endpoint2", "endpoint2", 2));
//
//      Set<DestinationEndpoint> cqmDestinationEndpoints = new HashSet<DestinationEndpoint>();
//      Set<SourceEndpoint> cqmSourceEndpoints = new HashSet<SourceEndpoint>();
//
//      cqmSourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("comchannel", null, "host", 80, null, null,
//            null)), "endpoint3", "endpoint3", 3));
//      cqmDestinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("comchannel", null, "host2", 81,
//            null, null, null)), "endpoint4", "endpoint4", 4));
//
//      Set<DestinationEndpoint> serviceDestinationEndpoints = new HashSet<DestinationEndpoint>();
//      Set<SourceEndpoint> serviceSourceEndpoints = new HashSet<SourceEndpoint>();
//
//      serviceSourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("comservice", null, "host", 80, null,
//            null, null)), "endpoint5", "endpoint5", 5));
//      serviceDestinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("comservice", null, "host2",
//            81, null, null, null)), "endpoint6", "endpoint6", 6));
//
//      Set<DestinationEndpoint> legacyDestinationEndpoints = new HashSet<DestinationEndpoint>();
//      legacyDestinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("legacycom", null, "host2", 81,
//            null, null, null)), "endpoint7", "endpoint7", 7));
//
//      // Normal biDirection channel
//      ComChannel bidirectional = new MockComChannel("bidirectional", "bidirectional", 1, new MockOenContext("server1", "Server1",
//            1, "node1"), sourceEndpoints, destinationEndpoints);
//
//      // Outbound from CQM
//      ComChannel outboundCqm = new MockComChannel("outboundfromcqm", "outboundfromcqm", 2, new MockOenContext("server1", "Server1",
//            1, "node1"), cqmSourceEndpoints, destinationEndpoints);
//      // Outbound from Service
//      ComChannel outboundService = new MockComChannel("outboundfromservice", "outboundfromservice", 3, new MockOenContext(
//            "server1", "Server1", 1, "node1"), serviceSourceEndpoints, destinationEndpoints);
//
//      // Inbound to CQM
//      ComChannel inboundToCqm = new MockComChannel("inboundtocqm", "inboundtocqm", 4, new MockOenContext("server2", "Server2", 2,
//            "node1"), sourceEndpoints, cqmDestinationEndpoints);
//
//      // Inbound to Service
//      ComChannel inboundToService = new MockComChannel("inboundtoservice", "inboundtoservice", 5, new MockOenContext("server2",
//            "Server2", 2, "node1"), sourceEndpoints, serviceDestinationEndpoints);
//
//      // Inbound to legacy
//      ComChannel inboundTolegacy = new MockComChannel("inboundtolegacy", "inboundtolegacy", 6, new MockOenContext("server2",
//            "Server2", 2, "node1"), sourceEndpoints, legacyDestinationEndpoints);
//
//      // Internal bidirectional.
//      ComChannel internalBiDirectional = new MockComChannel("internalbidirectional", "internalbidirectional", 7,
//            new MockOenContext("server3", "Server3", 3, "node1"), cqmSourceEndpoints, serviceDestinationEndpoints);
//
//      Map<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
//      channelMap.put(bidirectional.getName(), bidirectional);
//      channelMap.put(outboundCqm.getName(), outboundCqm);
//      channelMap.put(outboundService.getName(), outboundService);
//      channelMap.put(inboundToCqm.getName(), inboundToCqm);
//      channelMap.put(inboundToService.getName(), inboundToService);
//      channelMap.put(inboundTolegacy.getName(), inboundTolegacy);
//      channelMap.put(internalBiDirectional.getName(), internalBiDirectional);
//
//      OenContextDao contextDao = new MockOenContextDao();
//      OenContextDo contextDo = new OenContextDo();
//      contextDo.setCurrentNode(null);
//      contextDo.setDescription("Server1");
//      contextDo.setFailoverLaunchEntry(null);
//      contextDo.setId((long) 1);
//      contextDo.setLaunchEntry("245");
//      contextDo.setLaunchEntryType("SCP");
//      contextDo.setLaunchParameters("JUNK");
//      contextDo.setName("server1");
//      contextDo.setResourceGroup("node1");
//      contextDo.setServiceUrl("url");
//      contextDao.add(contextDo);
//
//      contextDo = new OenContextDo();
//      contextDo.setCurrentNode("node2");
//      contextDo.setDescription("Server2");
//      contextDo.setFailoverLaunchEntry("270");
//      contextDo.setId((long) 2);
//      contextDo.setLaunchEntry("246");
//      contextDo.setLaunchEntryType("SCP");
//      contextDo.setLaunchParameters("JUNK");
//      contextDo.setName("server2");
//      contextDo.setResourceGroup("node1");
//      contextDo.setServiceUrl("url");
//      contextDao.add(contextDo);
//
//      contextDo = new OenContextDo();
//      contextDo.setCurrentNode("");
//      contextDo.setDescription("Server3");
//      contextDo.setFailoverLaunchEntry(null);
//      contextDo.setId((long) 3);
//      contextDo.setLaunchEntry("247");
//      contextDo.setLaunchEntryType("SCP");
//      contextDo.setLaunchParameters("JUNK");
//      contextDo.setName("server3");
//      contextDo.setResourceGroup("node2");
//      contextDo.setServiceUrl("url");
//      contextDao.add(contextDo);
//
//      ControllerServiceImpl controllerService = new ControllerServiceImpl();
//      controllerService.setOenContextDao(contextDao);
//      controllerService.setChannelMap(channelMap);
//      controllerService.setComChannelProxyMap(null);
//      controllerService.setComChannelStatsMap(null);
//      controllerService.setComServerProxyMap(null);
//      controllerService.setEndpointStatsMap(null);
//      ControllerServiceRegistry.register(controllerService);
//   }
//
//}
