//package com.cerner.fsi.oen.test.functional;
//
//import javax.annotation.PostConstruct;
//import javax.management.MBeanServerConnection;
//import javax.sql.DataSource;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//
//import com.cerner.fsi.oen.comserver.jmx.ComChannelMBean;
//import com.cerner.fsi.oen.comserver.jmx.ComserverMBean;
//import com.cerner.fsi.oen.comserver.jmx.EndpointMBean;
//import com.cerner.fsi.oen.controller.jmx.OenControllerMBean;
//import com.cerner.fsi.oen.stats.ComChannelStats.ChannelState;
//import com.cerner.fsi.oen.test.common.util.JdbcTestUtils;
//import com.cerner.fsi.oen.test.common.util.StatementUtil;
//import com.cerner.fsi.oen.test.functional.util.ComChannelMBeanTestGroup;
//import com.cerner.fsi.oen.test.functional.util.TestOenConfigurationMaintainer;
//
//public abstract class BaseOenTestingEnvironment
//{
//   /*
//    * Common Test Environment Properties
//    */
//
//   @Value("${oen.test.context_name}")
//   protected String contextName;
//
//   @Value("${oen.test.comserver_launch_entry}")
//   protected String comserverLaunchEntry;
//
//   @Value("${oen.test.cycle_servers}")
//   protected boolean cycleServers;
//
//   @Value("${oen.test.clear_queues}")
//   protected boolean clearQueues;
//
//   @Value("${oen.test.test_harness_enabled}")
//   protected boolean testHarnessEnabled;
//
//   @Value("${oen.test.jmx_enabled:true}")
//   protected boolean jmxEnabled;
//
//   @Value("${oen.test.wait_for_comchannel_timeout}")
//   protected long waitForComChannelTimeout;
//
//   @Value("${oen.test.remote_host}")
//   protected String remoteTestHarnessHost;
//
//   @Value("${oen.test.verify_endpoints}")
//   protected boolean verifyTestHarnessEndpoints;
//
//   /* MBeans */
//
//   @Autowired
//   protected OenControllerMBean oenControllerMBean;
//
//   @Autowired
//   protected ComserverMBean comserverMBean;
//
//   @Autowired
//   @Qualifier("controllerConnector")
//   protected MBeanServerConnection controllerConnector;
//
//   @Autowired
//   @Qualifier("comserverConnector")
//   protected MBeanServerConnection comserverConnector;
//
//   /* Other Setup */
//
//   private ComChannelMBeanTestGroup comChannelMBeanTestGroup;
//
//   private TestOenConfigurationMaintainer testOenConfigurationMaintainer;
//
//   protected JdbcTestUtils jdbcTestUtils;
//
//   @Autowired
//   public void setDataSource(DataSource dataSource)
//   {
//      this.jdbcTestUtils = new JdbcTestUtils(dataSource);
//   }
//
//   // Initialization flag
//   private boolean init;
//
//   @PostConstruct
//   public void init()
//   {
//      if (init)
//      {
//         return;
//      }
//
//      cycleServers();
//
//      // JMX is automatically enabled when test harness is enabled.
//      jmxEnabled |= testHarnessEnabled;
//
//      if (isJmxEnabled())
//      {
//         comChannelMBeanTestGroup = new ComChannelMBeanTestGroup(comserverConnector, contextName, getTestComChannelMBeans());
//         testOenConfigurationMaintainer = new TestOenConfigurationMaintainer();
//      }
//
//      ensureComChannelConnections();
//
//      init = true;
//   }
//
//   public boolean isInit()
//   {
//      return init;
//   }
//
//   protected abstract String[] getTestComChannelNames();
//
//   protected abstract ComChannelMBean[] getTestComChannelMBeans();
//
//   protected abstract EndpointMBean[] getTestEndpointMBeans();
//
//   public void cycleServers()
//   {
//      if (isCycleServers())
//      {
//         doCycleServers();
//
//         System.out.println("Servers cycled.");
//      }
//   }
//
//   protected abstract void doCycleServers();
//
//   public void clearQueues()
//   {
//      if (isClearQueues())
//      {
//         String[] comChannelNames = getTestComChannelNames();
//
//         jdbcTestUtils.jdbcUpdate(
//               StatementUtil.expand(
//                     "delete from cqm_oeninterface_tr_1 t where t.listener_id in (select l.listener_id from cqm_listener_config l where l.listener_alias in (?))",
//                     1, comChannelNames.length), (Object[]) comChannelNames);
//      }
//   }
//
//   public void setupMockServices()
//   {
//      if (isTestHarnessEnabled())
//      {
//         doSetupMockServices();
//      }
//   }
//
//   protected abstract void doSetupMockServices();
//
//   public void ensureComChannelConnections()
//   {
//      if (isJmxEnabled())
//      {
//         // Identify Comchannels to ensure communications are established.
//         if (!comChannelMBeanTestGroup.identifyComChannels())
//         {
//            throw new RuntimeException("Could not establish communications with Comchannels. Check logs for errors.");
//         }
//      }
//   }
//
//   public void setupTestConfiguration() throws Exception
//   {
//      if (isTestHarnessEnabled())
//      {
//         setupTestConfiguration(testOenConfigurationMaintainer);
//         testOenConfigurationMaintainer
//         // Set endpoints urls to
//         .endpoints(getTestEndpointMBeans())
//               .remoteHost(getRemoteTestHarnessHost())
//               .verifyEndpoints(isVerifyTestHarnessEndpoints())
//               // setup
//               .init();
//
//         testOenConfigurationMaintainer.configureMockEndpointUrls();
//      }
//   }
//
//   protected abstract void setupTestConfiguration(TestOenConfigurationMaintainer testOenConfigurationMaintainer);
//
//   public void restoreConfiguration() throws Exception
//   {
//      if (isTestHarnessEnabled())
//      {
//         testOenConfigurationMaintainer.restoreEndpointUrls();
//      }
//   }
//
//   public void tearDownTestHarness()
//   {
//      if (isTestHarnessEnabled())
//      {
//         doTearDownTestHarness();
//      }
//   }
//
//   protected abstract void doTearDownTestHarness();
//
//   public void closeComChannels()
//   {
//      if (isJmxEnabled())
//      {
//         if (!comChannelMBeanTestGroup.closeComChannels())
//         {
//            throw new RuntimeException("Could not close Comchannels. The Comserver may not be running.");
//         }
//
//         comChannelMBeanTestGroup.waitForComChannelState(ChannelState.CLOSED, waitForComChannelTimeout);
//      }
//   }
//
//   public void openComChannels()
//   {
//      if (isJmxEnabled())
//      {
//         if (!comChannelMBeanTestGroup.openComChannels())
//         {
//            throw new RuntimeException("Could not open Comchannels. The Comserver may not be running.");
//         }
//
//         comChannelMBeanTestGroup.waitForComChannelState(ChannelState.OPEN, waitForComChannelTimeout);
//      }
//   }
//
//   public boolean isCycleServers()
//   {
//      return cycleServers;
//   }
//
//   public void setCycleServers(boolean cycleServers)
//   {
//      this.cycleServers = cycleServers;
//   }
//
//   public boolean isClearQueues()
//   {
//      return clearQueues;
//   }
//
//   public void setClearQueues(boolean clearQueues)
//   {
//      this.clearQueues = clearQueues;
//   }
//
//   public boolean isTestHarnessEnabled()
//   {
//      return testHarnessEnabled;
//   }
//
//   public void setTestHarnessEnabled(boolean testHarnessEnabled)
//   {
//      this.testHarnessEnabled = testHarnessEnabled;
//   }
//
//   public boolean isJmxEnabled()
//   {
//      return jmxEnabled;
//   }
//
//   public void setJmxEnabled(boolean jmxEnabled)
//   {
//      this.jmxEnabled = jmxEnabled;
//   }
//
//   public long getWaitForComChannelTimeout()
//   {
//      return waitForComChannelTimeout;
//   }
//
//   public void setWaitForComChannelTimeout(long waitForComChannelTimeout)
//   {
//      this.waitForComChannelTimeout = waitForComChannelTimeout;
//   }
//
//   public String getRemoteTestHarnessHost()
//   {
//      return remoteTestHarnessHost;
//   }
//
//   public void setRemoteTestHarnessHost(String remoteTestHarnessHost)
//   {
//      this.remoteTestHarnessHost = remoteTestHarnessHost;
//   }
//
//   public boolean isVerifyTestHarnessEndpoints()
//   {
//      return verifyTestHarnessEndpoints;
//   }
//
//   public void setVerifyTestHarnessEndpoints(boolean verifyTestHarnessEndpoints)
//   {
//      this.verifyTestHarnessEndpoints = verifyTestHarnessEndpoints;
//   }
//
//   public String getContextName()
//   {
//      return contextName;
//   }
//
//   public void setContextName(String contextName)
//   {
//      this.contextName = contextName;
//   }
//
//   public String getComserverLaunchEntry()
//   {
//      return comserverLaunchEntry;
//   }
//
//   public void setComserverLaunchEntry(String comserverLaunchEntry)
//   {
//      this.comserverLaunchEntry = comserverLaunchEntry;
//   }
//
//   public OenControllerMBean getOenControllerMBean()
//   {
//      return oenControllerMBean;
//   }
//
//   public void setOenControllerMBean(OenControllerMBean oenControllerMBean)
//   {
//      this.oenControllerMBean = oenControllerMBean;
//   }
//
//   public ComserverMBean getComserverMBean()
//   {
//      return comserverMBean;
//   }
//
//   public void setComserverMBean(ComserverMBean comserverMBean)
//   {
//      this.comserverMBean = comserverMBean;
//   }
//
//   public MBeanServerConnection getControllerConnector()
//   {
//      return controllerConnector;
//   }
//
//   public void setControllerConnector(MBeanServerConnection controllerConnector)
//   {
//      this.controllerConnector = controllerConnector;
//   }
//
//   public MBeanServerConnection getComserverConnector()
//   {
//      return comserverConnector;
//   }
//
//   public void setComserverConnector(MBeanServerConnection comserverConnector)
//   {
//      this.comserverConnector = comserverConnector;
//   }
//
//}
