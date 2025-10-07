/**
 * 
 */
package com.cerner.fsi.oen.controller.service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Rule;
import org.junit.Test;

import org.junit.Assert;

import com.cerner.fsi.oen.comserver.jmx.ComserverMBean.ComserverState;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannel.ChannelState;
import com.cerner.fsi.oen.model.controller.MockConnectionAdapter;
import com.cerner.fsi.oen.model.controller.MockDestinationEndpoint;
import com.cerner.fsi.oen.model.controller.MockOenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint.EndpointState;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.controller.millennium.service.ChannelProcessingStat;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo;
import com.cerner.fsi.oen.controller.millennium.service.ComserverInfo.ComChannelInfo;
import com.cerner.fsi.oen.controller.millennium.service.ControllerServiceRegistry;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.EndpointStats;
import org.junit.rules.ExpectedException;

/**
 * @author SS6485
 */
public class ControllerServiceTest
{
   @Rule
   public ExpectedException expectedException = ExpectedException.none();
   
   @Test
   public void stopChannelTest() throws IOException, InterruptedException
   {
      Map<String, MockProxyComChannelMBean> map = new HashMap<String, MockProxyComChannelMBean>();
      MockProxyComChannelMBean bean = new MockProxyComChannelMBean("StopMe", true, true, ChannelState.OPEN, ChannelState.CLOSED,
            true, false, 0);
      map.put("StopMe", bean);
      setupServiceForStopComchannel(map);

      List<String> channels = new ArrayList<String>();
      channels.add("StopMe");
      ControllerServiceRegistry.getService().stopChannels(channels);

      Thread.sleep(100);

      Assert.assertEquals(ChannelState.CLOSED.ordinal(), bean.getChannelState());
      Assert.assertEquals(1, bean.getCallsToClose());
      Assert.assertFalse(bean.isOpen());
   }

   @Test
   public void stopChannelChannelAlreadyStoppedTest() throws IOException, InterruptedException
   {
      Map<String, MockProxyComChannelMBean> map = new HashMap<String, MockProxyComChannelMBean>();
      MockProxyComChannelMBean bean = new MockProxyComChannelMBean("StopMe", true, false, ChannelState.CLOSED, ChannelState.CLOSED,
            false, false, 0);
      map.put("StopMe", bean);
      setupServiceForStopComchannel(map);

      List<String> channels = new ArrayList<String>();
      channels.add("StopMe");
      ControllerServiceRegistry.getService().stopChannels(channels);

      Thread.sleep(100);
      Assert.assertEquals(ChannelState.CLOSED.ordinal(), bean.getChannelState());
      Assert.assertFalse(bean.isOpen());
   }

   @Test
   public void stopChannelChannelNotOnlineTest() throws IOException, InterruptedException
   {
      Map<String, MockProxyComChannelMBean> map = new HashMap<String, MockProxyComChannelMBean>();
      MockProxyComChannelMBean bean = new MockProxyComChannelMBean("StopMe", false, true, ChannelState.OPEN, ChannelState.CLOSED,
            false, false, 0);
      map.put("StopMe", bean);
      setupServiceForStopComchannel(map);

      List<String> channels = new ArrayList<String>();
      channels.add("StopMe");
      ControllerServiceRegistry.getService().stopChannels(channels);

      Thread.sleep(100);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), bean.getChannelState());
      Assert.assertTrue(bean.isOpen());
   }

   @Test
   public void stopNonExistingChannelTest() throws IOException, InterruptedException
   {
      Map<String, MockProxyComChannelMBean> map = new HashMap<String, MockProxyComChannelMBean>();
      MockProxyComChannelMBean bean = new MockProxyComChannelMBean("StopMe", true, true, ChannelState.OPEN, ChannelState.OPEN,
            false, false, 0);
      map.put("StopMe", bean);
      setupServiceForStopComchannel(map);

      List<String> channels = new ArrayList<String>();
      channels.add("StopMe2");
      ControllerServiceRegistry.getService().stopChannels(channels);

      Thread.sleep(100);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), bean.getChannelState());
      Assert.assertTrue(bean.isOpen());
   }

   @Test
   public void startChannelInStartedServerTest() throws URISyntaxException, IOException, InterruptedException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("RunningComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, true, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("RunningComserver", true, 0, ComserverState.STARTED,
            ComserverState.STARTED, false, false, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("RunningComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(100);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
      Assert.assertTrue(channelMBean.isOpen());

   }

   @Test
   public void startChannelInStartingServerTest() throws InterruptedException, URISyntaxException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1, new MockOenContext("StartingComserver", "running", 2,
            "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, true, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("StartingComserver", true, 1000, ComserverState.STARTED,
            ComserverState.LOADED, false, true, null);

      comserverMBean.startServices();

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("StartingComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(1200);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
      Assert.assertTrue(channelMBean.isOpen());
      Assert.assertTrue(channelMBean.isOnline());

      Assert.assertEquals(ComserverState.STARTED.ordinal(), comserverMBean.getState());
      Assert.assertTrue(comserverMBean.isOnline());
      Assert.assertEquals(1, comserverMBean.getCallsToStartServices());
   }

   @Test
   public void startAutoStartChannelInStoppedServerTest() throws InterruptedException, IOException, URISyntaxException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("StoppedComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, true, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("StoppedComserver", true, 1000, ComserverState.STARTED,
            ComserverState.STOPPED, false, true, channelMBean);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("StoppedComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(1200);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
      Assert.assertTrue(channelMBean.isOpen());
      Assert.assertTrue(channelMBean.isOnline());
      Assert.assertEquals(1, channelMBean.getCallsToOpen());

      Assert.assertEquals(ComserverState.STARTED.ordinal(), comserverMBean.getState());
      Assert.assertTrue(comserverMBean.isOnline());
   }

   @Test
   public void startChannelInLoadedServerTest() throws InterruptedException, IOException, URISyntaxException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("LoadedComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, true, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("LoadedComserver", true, 1000, ComserverState.STARTED,
            ComserverState.LOADED, false, true, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("LoadedComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(1200);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
      Assert.assertTrue(channelMBean.isOpen());
      Assert.assertTrue(channelMBean.isOnline());

      Assert.assertEquals(ComserverState.STARTED.ordinal(), comserverMBean.getState());
      Assert.assertTrue(comserverMBean.isOnline());
   }

   @Test
   public void startChannelInStoppingServerTest() throws URISyntaxException, InterruptedException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1, new MockOenContext("StoppingComserver", "running", 2,
            "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, false, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("StoppingComserver", true, 1000, ComserverState.STARTED,
            ComserverState.STOPPING, false, false, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("StoppingComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(1200);

      Assert.assertEquals(ChannelState.CLOSED.ordinal(), channelMBean.getChannelState());
      Assert.assertFalse(channelMBean.isOpen());
      Assert.assertTrue(channelMBean.isOnline());

      Assert.assertEquals(ComserverState.STOPPING.ordinal(), comserverMBean.getState());
      Assert.assertTrue(comserverMBean.isOnline());
   }

   @Test
   public void startChannelInStoppedServerTest() throws URISyntaxException, InterruptedException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("StoppedComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, true, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("StoppedComserver", true, 1000, ComserverState.STARTED,
            ComserverState.STOPPED, false, true, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("StoppedComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(1200);

      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
      Assert.assertTrue(channelMBean.isOpen());
      Assert.assertTrue(channelMBean.isOnline());

      Assert.assertEquals(ComserverState.STARTED.ordinal(), comserverMBean.getState());
      Assert.assertTrue(comserverMBean.isOnline());
   }

   @Test
   public void startChannelInFailingServerTest() throws URISyntaxException, InterruptedException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1, new MockOenContext("DyingComserver", "running", 2, "Junk"),
            sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", false, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, false, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("DyingComserver", true, 1000, ComserverState.STOPPED,
            ComserverState.STOPPED, false, true, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("DyingComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(1200);

      Assert.assertEquals(ChannelState.CLOSED.ordinal(), channelMBean.getChannelState());
      Assert.assertFalse(channelMBean.isOpen());
      Assert.assertFalse(channelMBean.isOnline());

      Assert.assertEquals(ComserverState.STOPPED.ordinal(), comserverMBean.getState());
      Assert.assertTrue(comserverMBean.isOnline());
   }

   @Test
   public void startChannelInOfflineServerTest() throws URISyntaxException, InterruptedException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("StoppedComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", false, false, ChannelState.CLOSED,
            ChannelState.OPEN, false, false, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("StoppedComserver", false, 0, ComserverState.STARTED,
            ComserverState.STOPPED, false, false, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("StoppedComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(100);

      Assert.assertEquals(ChannelState.CLOSED.ordinal(), channelMBean.getChannelState());
      Assert.assertFalse(channelMBean.isOpen());
      Assert.assertFalse(channelMBean.isOnline());

      Assert.assertEquals(ComserverState.STOPPED.ordinal(), comserverMBean.getState());
      Assert.assertFalse(comserverMBean.isOnline());
   }

   @Test
   public void startClosingChannelTest() throws URISyntaxException, InterruptedException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("RunningComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.OPENING,
            ChannelState.OPENING, false, false, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("RunningComserver", true, 0, ComserverState.STARTED,
            ComserverState.STARTED, false, false, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("RunningComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(100);

      Assert.assertEquals(ChannelState.OPENING.ordinal(), channelMBean.getChannelState());
      Assert.assertFalse(channelMBean.isOpen());
   }

   @Test
   public void startOpeningChannelTest() throws URISyntaxException, IOException, InterruptedException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("RunningComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, false, ChannelState.OPENING,
            ChannelState.OPENING, false, false, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("RunningComserver", true, 0, ComserverState.STARTED,
            ComserverState.STARTED, false, false, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("RunningComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(100);
      Assert.assertEquals(ChannelState.OPENING.ordinal(), channelMBean.getChannelState());
      Assert.assertFalse(channelMBean.isOpen());
   }

   @Test
   public void startRunningChannelTest() throws URISyntaxException, InterruptedException, IOException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null, null)),
            "endpoint", "endpoint", 2));
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "junk", 80, null, null,
            null)), "endpoint", "endpoint", 2));
      ComChannel channel = new MockComChannel("StartMe", "Start me", 1,
            new MockOenContext("RunningComserver", "running", 2, "Junk"), sourceEndpoints, destinationEndpoints);

      MockProxyComChannelMBean channelMBean = new MockProxyComChannelMBean("StartMe", true, true, ChannelState.OPEN,
            ChannelState.OPEN, false, false, 0);
      MockProxyComserverMBean comserverMBean = new MockProxyComserverMBean("RunningComserver", true, 0, ComserverState.STARTED,
            ComserverState.STARTED, false, false, null);

      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      channelBeanMap.put("StartMe", channelMBean);
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put("StartMe", channel);
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();
      comserverBeanMap.put("RunningComserver", comserverMBean);

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("StartMe");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(100);
      Assert.assertEquals(ChannelState.OPEN.ordinal(), channelMBean.getChannelState());
      Assert.assertTrue(channelMBean.isOpen());
   }

   @Test
   public void startNonExistingChannelTest() throws InterruptedException
   {
      HashMap<String, MockProxyComChannelMBean> channelBeanMap = new HashMap<String, MockProxyComChannelMBean>();
      HashMap<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      HashMap<String, MockProxyComserverMBean> comserverBeanMap = new HashMap<String, MockProxyComserverMBean>();

      setupServiceForStartingChannel(channelBeanMap, channelMap, comserverBeanMap);

      ArrayList<String> list = new ArrayList<String>();
      list.add("Invalid");
      ControllerServiceRegistry.getService().startChannels(list);

      Thread.sleep(100);
   }

   @Test
   public void getChannelInfoTest() throws URISyntaxException
   {
      setupComChannelsForChannelInfoTest();

      Map<String, ComserverInfo> map = ControllerServiceRegistry.getService().retrieveChannelTopography();
      Assert.assertEquals(3, map.size());

      ComserverInfo comserverInfo = map.get("server1");
      Assert.assertEquals("node1", comserverInfo.getCurrentNode());
      Assert.assertEquals("server1", comserverInfo.getName());
      Assert.assertEquals(245, comserverInfo.getPrimaryScpId());
      Assert.assertEquals("node1", comserverInfo.getResourceGroup());
      Assert.assertEquals(245, comserverInfo.getScpId());

      boolean channel1Found = false;
      boolean channel2Found = false;
      boolean channel3Found = false;
      boolean channel4Found = false;
      boolean channel5Found = false;
      boolean channel6Found = false;
      boolean channel7Found = false;

      Assert.assertEquals(3, comserverInfo.getChannels().size());
      for (ComChannelInfo channelInfo : comserverInfo.getChannels())
      {
         if (!channel1Found && "bidirectional".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("bidirectional", channelInfo.getDescription());
            Assert.assertEquals("BiDirectional", channelInfo.getDirection());
            Assert.assertEquals(1, channelInfo.getId());
            channel1Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint1", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(2, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint2", channelInfo.getDestinationEndpoints().get(0).getEndpointName());

         }         
         else if (!channel2Found && "outboundfromcqm".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("outboundfromcqm", channelInfo.getDescription());
            Assert.assertEquals("Outbound", channelInfo.getDirection());
            Assert.assertEquals(2, channelInfo.getId());
            channel2Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(3, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint3", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(2, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint2", channelInfo.getDestinationEndpoints().get(0).getEndpointName());
         }
         else if (!channel3Found && "outboundfromservice".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("outboundfromservice", channelInfo.getDescription());
            Assert.assertEquals("Outbound", channelInfo.getDirection());
            Assert.assertEquals(3, channelInfo.getId());
            channel3Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(5, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint5", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(2, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint2", channelInfo.getDestinationEndpoints().get(0).getEndpointName());
         }
         else
         {
            Assert.fail();
         }
      }

      comserverInfo = map.get("server2");
      Assert.assertEquals("node2", comserverInfo.getCurrentNode());
      Assert.assertEquals("server2", comserverInfo.getName());
      Assert.assertEquals(246, comserverInfo.getPrimaryScpId());
      Assert.assertEquals("node1", comserverInfo.getResourceGroup());
      Assert.assertEquals(270, comserverInfo.getScpId());

      Assert.assertEquals(3, comserverInfo.getChannels().size());
      for (ComChannelInfo channelInfo : comserverInfo.getChannels())
      {
         if (!channel4Found && "inboundtocqm".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("inboundtocqm", channelInfo.getDescription());
            Assert.assertEquals("Inbound", channelInfo.getDirection());
            Assert.assertEquals(4, channelInfo.getId());
            channel4Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint1", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(4, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint4", channelInfo.getDestinationEndpoints().get(0).getEndpointName());
         }
         else if (!channel5Found && "inboundtoservice".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("inboundtoservice", channelInfo.getDescription());
            Assert.assertEquals("Inbound", channelInfo.getDirection());
            Assert.assertEquals(5, channelInfo.getId());
            channel5Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint1", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(6, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint6", channelInfo.getDestinationEndpoints().get(0).getEndpointName());
         }
         else if (!channel6Found && "inboundtolegacy".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("inboundtolegacy", channelInfo.getDescription());
            Assert.assertEquals("Inbound", channelInfo.getDirection());
            Assert.assertEquals(6, channelInfo.getId());
            channel6Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint1", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(7, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint7", channelInfo.getDestinationEndpoints().get(0).getEndpointName());
         }
         else
         {
            Assert.fail();
         }

      }

      comserverInfo = map.get("server3");
      Assert.assertEquals("node1", comserverInfo.getCurrentNode());
      Assert.assertEquals("server3", comserverInfo.getName());
      Assert.assertEquals(247, comserverInfo.getPrimaryScpId());
      Assert.assertEquals("node1", comserverInfo.getResourceGroup());
      Assert.assertEquals(247, comserverInfo.getScpId());

      Assert.assertEquals(1, comserverInfo.getChannels().size());
      for (ComChannelInfo channelInfo : comserverInfo.getChannels())
      {
         if (!channel7Found && "internalbidirectional".equals(channelInfo.getName()))
         {
            Assert.assertEquals("", channelInfo.getConnectionType());
            Assert.assertEquals("internalbidirectional", channelInfo.getDescription());
            Assert.assertEquals("BiDirectional", channelInfo.getDirection());
            Assert.assertEquals(7, channelInfo.getId());
            channel7Found = true;
            Assert.assertEquals(1, channelInfo.getSourceEndpoints().size());
            Assert.assertEquals(3, channelInfo.getSourceEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint3", channelInfo.getSourceEndpoints().get(0).getEndpointName());
            Assert.assertEquals(1, channelInfo.getDestinationEndpoints().size());
            Assert.assertEquals(6, channelInfo.getDestinationEndpoints().get(0).getEndpointId());
            Assert.assertEquals("endpoint6", channelInfo.getDestinationEndpoints().get(0).getEndpointName());
         }
         else
         {
            Assert.fail();
         }
      }
   }

   
   private void setupComChannelsForChannelInfoTest() throws URISyntaxException
   {
      Set<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
      Set<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();

      sourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("tcp", null, "host", 80, null, null, null)),
            "endpoint1", "endpoint1", 1));
      destinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("tcp", null, "host2", 81, null, null,
            null)), "endpoint2", "endpoint2", 2));

      Set<DestinationEndpoint> cqmDestinationEndpoints = new HashSet<DestinationEndpoint>();
      Set<SourceEndpoint> cqmSourceEndpoints = new HashSet<SourceEndpoint>();

      cqmSourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("comchannel", null, "host", 80, null, null,
            null)), "endpoint3", "endpoint3", 3));
      cqmDestinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("comchannel", null, "host2", 81,
            null, null, null)), "endpoint4", "endpoint4", 4));

      Set<DestinationEndpoint> serviceDestinationEndpoints = new HashSet<DestinationEndpoint>();
      Set<SourceEndpoint> serviceSourceEndpoints = new HashSet<SourceEndpoint>();

      serviceSourceEndpoints.add(new MockSourceEndpoint(new MockConnectionAdapter(new URI("comservice", null, "host", 80, null,
            null, null)), "endpoint5", "endpoint5", 5));
      serviceDestinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("comservice", null, "host2",
            81, null, null, null)), "endpoint6", "endpoint6", 6));

      Set<DestinationEndpoint> legacyDestinationEndpoints = new HashSet<DestinationEndpoint>();
      legacyDestinationEndpoints.add(new MockDestinationEndpoint(new MockConnectionAdapter(new URI("legacycom", null, "host2", 81,
            null, null, null)), "endpoint7", "endpoint7", 7));

      // Normal biDirection channel
      ComChannel bidirectional = new MockComChannel("bidirectional", "bidirectional", 1, new MockOenContext("server1", "Server1",
            1, "node1"), sourceEndpoints, destinationEndpoints);

      // Outbound from CQM
      ComChannel outboundCqm = new MockComChannel("outboundfromcqm", "outboundfromcqm", 2, new MockOenContext("server1", "Server1",
            1, "node1"), cqmSourceEndpoints, destinationEndpoints);
      // Outbound from Service
      ComChannel outboundService = new MockComChannel("outboundfromservice", "outboundfromservice", 3, new MockOenContext(
            "server1", "Server1", 1, "node1"), serviceSourceEndpoints, destinationEndpoints);

      // Inbound to CQM
      ComChannel inboundToCqm = new MockComChannel("inboundtocqm", "inboundtocqm", 4, new MockOenContext("server2", "Server2", 2,
            "node1"), sourceEndpoints, cqmDestinationEndpoints);

      // Inbound to Service
      ComChannel inboundToService = new MockComChannel("inboundtoservice", "inboundtoservice", 5, new MockOenContext("server2",
            "Server2", 2, "node1"), sourceEndpoints, serviceDestinationEndpoints);

      // Inbound to legacy
      ComChannel inboundTolegacy = new MockComChannel("inboundtolegacy", "inboundtolegacy", 6, new MockOenContext("server2",
            "Server2", 2, "node1"), sourceEndpoints, legacyDestinationEndpoints);

      // Internal bidirectional.
      ComChannel internalBiDirectional = new MockComChannel("internalbidirectional", "internalbidirectional", 7,
            new MockOenContext("server3", "Server3", 3, "node1"), cqmSourceEndpoints, serviceDestinationEndpoints);

      Map<String, ComChannel> channelMap = new HashMap<String, ComChannel>();
      channelMap.put(bidirectional.getName(), bidirectional);
      channelMap.put(outboundCqm.getName(), outboundCqm);
      channelMap.put(outboundService.getName(), outboundService);
      channelMap.put(inboundToCqm.getName(), inboundToCqm);
      channelMap.put(inboundToService.getName(), inboundToService);
      channelMap.put(inboundTolegacy.getName(), inboundTolegacy);
      channelMap.put(internalBiDirectional.getName(), internalBiDirectional);

      OenContextDao contextDao = new MockOenContextDao();
      OenContextDo contextDo = new OenContextDo();
      contextDo.setCurrentNode(null);
      contextDo.setDescription("Server1");
      contextDo.setFailoverLaunchEntry(null);
      contextDo.setId((long) 1);
      contextDo.setLaunchEntry("245");
      contextDo.setLaunchEntryType("SCP");
      contextDo.setLaunchParameters("JUNK");
      contextDo.setName("server1");
      contextDo.setResourceGroup("node1");
      contextDo.setServiceUrl("url");
      contextDao.add(contextDo);

      contextDo = new OenContextDo();
      contextDo.setCurrentNode("node2");
      contextDo.setDescription("Server2");
      contextDo.setFailoverLaunchEntry("270");
      contextDo.setId((long) 2);
      contextDo.setLaunchEntry("246");
      contextDo.setLaunchEntryType("SCP");
      contextDo.setLaunchParameters("JUNK");
      contextDo.setName("server2");
      contextDo.setResourceGroup("node1");
      contextDo.setServiceUrl("url");
      contextDao.add(contextDo);

      contextDo = new OenContextDo();
      contextDo.setCurrentNode("");
      contextDo.setDescription("Server3");
      contextDo.setFailoverLaunchEntry(" ");
      contextDo.setId((long) 3);
      contextDo.setLaunchEntry("247");
      contextDo.setLaunchEntryType("SCP");
      contextDo.setLaunchParameters("JUNK");
      contextDo.setName("server3");
      contextDo.setResourceGroup("node2");
      contextDo.setServiceUrl("url");
      contextDao.add(contextDo);

      ControllerServiceImpl controllerService = new ControllerServiceImpl();
      controllerService.setOenContextDao(contextDao);
      controllerService.setChannelMap(channelMap);
      ControllerServiceRegistry.register(controllerService);
   }

   @Test
   public void getChannelInfoNullChannel()
   {
      expectedException.expect(IllegalArgumentException.class);
      expectedException
            .expectMessage("The provided comserver name [server1] did not match any of the comservers listed in si_oen_context.");

      ComChannel testComChannel = new MockComChannel("test", "test", 1, new MockOenContext("server1", "Server1", 1, "node1"), null,
            null);
      ControllerServiceImpl controllerService = new ControllerServiceImpl();
      Map<String, ComChannel> channelMap = new HashMap<>();
      channelMap.put("test", testComChannel);
      controllerService.setOenContextDao(new MockOenContextDao());
      controllerService.setChannelMap(channelMap);
      ControllerServiceRegistry.register(controllerService);
      ControllerServiceRegistry.getService().retrieveChannelTopography();
   }

   @Test
   public void getStatsTest()
   {
      Map<String, ComChannelStats> channelMap = buildChannelStatsMap();
      Map<String, EndpointStats> endpointMap = buildEndpointStatsMap();
      ControllerServiceImpl controllerService = new ControllerServiceImpl();
      controllerService.setChannelMap(buildComChannelMapForStatsTest());
      controllerService.setComChannelProxyMap(null);
      controllerService.setComChannelStatsMap(channelMap);
      controllerService.setComServerProxyMap(null);
      controllerService.setEndpointStatsMap(endpointMap);
      controllerService.setOenContextDao(null);
      ControllerServiceRegistry.register(controllerService);

      List<ChannelProcessingStat> list = ControllerServiceRegistry.getService().retrieveProcessingStats();

      validateStatsList(list, endpointMap, channelMap);
   }

   private void validateStatsList(List<ChannelProcessingStat> procStats, Map<String, EndpointStats> endpointMap,
         Map<String, ComChannelStats> channelMap)
   {
      boolean[] verifyArray = new boolean[1000];
      for (int i = 0; i < 1000; i++)
      {
         verifyArray[i] = false;
      }

      for (ChannelProcessingStat stats : procStats)
      {
         ComChannelStats channelStats = channelMap.get(stats.getChannelName());
         if (channelStats != null)
         {
            int index = stats.getNbrMessagesProcessed();
            Assert.assertEquals(channelStats.getNumMessageProcessed(), index);
            if (verifyArray[index])
            {
               Assert.fail();
            }

            verifyArray[index] = true;
            String expectedState = null;
            if (channelStats.getState() == com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSED.ordinal())
            {
               expectedState = com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSED.name();
            }
            else if (channelStats.getState() == com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSING.ordinal())
            {
               expectedState = com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSING.name();
            }
            else if (channelStats.getState() == com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPEN.ordinal())
            {
               expectedState = com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPEN.name();
            }
            if (channelStats.getState() == com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPENING.ordinal())
            {
               expectedState = com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPENING.name();
            }

            Assert.assertEquals(expectedState, stats.getState());
            Assert.assertEquals(new Date(channelStats.getLastSubmittedTime()), stats.getLastSubmitDateTime());
            Assert.assertEquals(new Date(channelStats.getLastCompletedTime()), stats.getLastCompletedDateTime());

            long lastReceivedTime = -1;
            long lastSendTime = -1;
            int queueDepth = 0;
            for (int i = 0; i < index % 5; i++)
            {
               EndpointStats sourceStats = endpointMap.get("SourceEndpoint_" + index + "_" + i);
               if (sourceStats.getPendingMessagesCount() > 0)
               {
                  queueDepth += sourceStats.getPendingMessagesCount();
               }
               lastReceivedTime = sourceStats.getLastReceivedTime();

               EndpointStats destinationStats = endpointMap.get("DestinationEndpoint_" + index + "_" + i);
               lastSendTime = destinationStats.getLastSentTime();
            }

            if (lastReceivedTime == -1)
            {
               Assert.assertNull(stats.getLastReceivedDateTime());
            }
            else
            {
               Assert.assertEquals(new Date(lastReceivedTime), stats.getLastReceivedDateTime());
            }

            if (lastSendTime == -1)
            {
               Assert.assertNull(stats.getLastSendDateTime());
            }
            else
            {
               Assert.assertEquals(new Date(lastSendTime), stats.getLastSendDateTime());
            }

            Assert.assertEquals(queueDepth, stats.getNbrMessagesPending());
         }
         else
         {
            Assert.fail();
         }
      }
   }

   private Map<String, ComChannelStats> buildChannelStatsMap()
   {
      Map<String, ComChannelStats> map = new HashMap<String, ComChannelStats>();

      for (int i = 0; i < 1000; i++)
      {
         ComChannelStats channelStats = new ComChannelStats();
         channelStats.setError((i % 2 == 0) ? true : false);
         channelStats.setLastCompletedTime(System.currentTimeMillis());
         channelStats.setLastSubmittedTime(System.currentTimeMillis());
         channelStats.setName(("Channel_" + i));
         channelStats.setNumMessageProcessed(i);
         channelStats.setState((i % 2 == 0) ? com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.OPEN.ordinal()
               : com.cerner.fsi.oen.stats.ComChannelStats.ChannelState.CLOSED.ordinal());
         map.put(channelStats.getName(), channelStats);
      }

      return map;
   }

   private Map<String, EndpointStats> buildEndpointStatsMap()
   {
      Map<String, EndpointStats> map = new HashMap<String, EndpointStats>();

      for (int i = 0; i < 1000; i++)
      {
         for (int x = 0; x < (i % 5); x++)
         {
            EndpointStats endpointStats = new EndpointStats();
            endpointStats.setActiveState(true);
            endpointStats.setError(false);
            endpointStats.setLastReceivedTime(System.currentTimeMillis());
            endpointStats.setLastSentTime(0);
            endpointStats.setListenerId(x);
            endpointStats.setName("SourceEndpoint_" + i + "_" + x);
            endpointStats.setPendingMessagesCount(i + x);
            endpointStats.setState(EndpointState.ACTIVE.ordinal());
            map.put(endpointStats.getName(), endpointStats);
         }

         for (int x = 0; x < (i % 5); x++)
         {
            EndpointStats endpointStats = new EndpointStats();
            endpointStats.setActiveState(true);
            endpointStats.setError(false);
            endpointStats.setLastSentTime(System.currentTimeMillis());
            endpointStats.setLastReceivedTime(0);
            endpointStats.setListenerId(x);
            endpointStats.setName("DestinationEndpoint_" + i + "_" + x);
            endpointStats.setPendingMessagesCount(0);
            endpointStats.setState(EndpointState.ACTIVE.ordinal());
            map.put(endpointStats.getName(), endpointStats);
         }
      }

      return map;
   }

   private Map<String, ComChannel> buildComChannelMapForStatsTest()
   {
      Map<String, ComChannel> map = new HashMap<String, ComChannel>();

      for (int i = 0; i < 1000; i++)
      {

         HashSet<SourceEndpoint> sourceEndpoints = new HashSet<SourceEndpoint>();
         HashSet<DestinationEndpoint> destinationEndpoints = new HashSet<DestinationEndpoint>();
         for (int x = 0; x < (i % 5); x++)
         {
            sourceEndpoints.add(new MockSourceEndpoint(null, "SourceEndpoint_" + i + "_" + x, "SourceEndpoint_" + i + "_" + x, x));
         }

         for (int x = 0; x < (i % 5); x++)
         {
            destinationEndpoints.add(new MockDestinationEndpoint(null, "DestinationEndpoint_" + i + "_" + x, "DestinationEndpoint_"
                  + i + "_" + x, x));
         }

         MockComChannel channel = new MockComChannel("Channel_" + i, "Channel_" + i, i, null, sourceEndpoints, destinationEndpoints);
         map.put(channel.getName(), channel);
      }

      return map;
   }

   private void setupServiceForStopComchannel(Map<String, MockProxyComChannelMBean> map)
   {
      ControllerServiceImpl controllerService = new ControllerServiceImpl();
      controllerService.setChannelMap(null);
      controllerService.setComChannelProxyMap(map);
      controllerService.setComChannelStatsMap(null);
      controllerService.setComServerProxyMap(null);
      controllerService.setEndpointStatsMap(null);
      controllerService.setOenContextDao(null);
      ControllerServiceRegistry.register(controllerService);
   }

   private void setupServiceForStartingChannel(HashMap<String, MockProxyComChannelMBean> channelBeanMap,
         HashMap<String, ComChannel> channelMap, HashMap<String, MockProxyComserverMBean> comserverBeanMap)
   {
      ControllerServiceImpl controllerService = new ControllerServiceImpl();
      controllerService.setChannelMap(channelMap);
      controllerService.setComChannelProxyMap(channelBeanMap);
      controllerService.setComChannelStatsMap(null);
      controllerService.setComServerProxyMap(comserverBeanMap);
      controllerService.setEndpointStatsMap(null);
      controllerService.setOenContextDao(null);
      ControllerServiceRegistry.register(controllerService);
   }
}
