///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.io.IOException;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.comserver.jmx.ComserverMBean.ComserverState;
//import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean;
//import com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean;
//
///**
// * @author SS6485
// */
//public class MockProxyComserverMBean implements ProxyComserverMBean
//{
//   private final String name;
//   private final int timeBeforeSwitchToFinalState;
//   private final ComserverState finalState;
//   private final boolean allowStopServicesCall;
//   private final boolean allowStartServicesCall;
//   private final boolean isOnline;
//   private int callsToStartServices;
//   private int callsToStopServices;
//   private ComserverState currentState;
//   private long startServicesTime;
//   private long stopServicesTime;
//   private final ProxyComChannelMBean autoStartChannel;
//
//   public MockProxyComserverMBean(String name, boolean isOnline, int timeBeforeSwitchToFinalState, ComserverState finalState,
//         ComserverState currentState, boolean allowStopServicesCall, boolean allowStartServicesCall,
//         ProxyComChannelMBean autoStartChannel)
//   {
//      super();
//      this.name = name;
//      this.isOnline = isOnline;
//      this.callsToStartServices = 0;
//      this.callsToStopServices = 0;
//      this.timeBeforeSwitchToFinalState = timeBeforeSwitchToFinalState;
//      this.finalState = finalState;
//      this.currentState = currentState;
//      this.allowStartServicesCall = allowStartServicesCall;
//      this.allowStopServicesCall = allowStopServicesCall;
//      this.autoStartChannel = autoStartChannel;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyMbean#reRegisterForNotification()
//    */
//   @Override
//   public void reRegisterForNotification()
//   {
//      Assert.fail("");
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean#loadMemory()
//    */
//   @Override
//   public void loadMemory() throws IOException
//   {
//      Assert.fail("");
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean#startServices()
//    */
//   @Override
//   public void startServices() throws IOException
//   {
//      if (this.allowStartServicesCall)
//      {
//         callsToStartServices++;
//         if (currentState == ComserverState.STARTING || currentState == ComserverState.STARTED)
//         {
//            Assert.fail("");
//         }
//
//         if (currentState == ComserverState.STOPPING)
//         {
//            Assert.fail("");
//         }
//
//         this.startServicesTime = System.currentTimeMillis();
//         if (this.autoStartChannel != null)
//         {
//            this.autoStartChannel.open();
//         }
//
//         currentState = ComserverState.STARTING;
//      }
//      else
//      {
//         Assert.fail("");
//      }
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean#stopServices()
//    */
//   @Override
//   public void stopServices() throws IOException
//   {
//      if (this.allowStopServicesCall)
//      {
//         callsToStopServices++;
//         if (currentState == ComserverState.STOPPING || currentState == ComserverState.STOPPED)
//         {
//            Assert.fail("");
//         }
//
//         this.stopServicesTime = System.currentTimeMillis();
//         this.currentState = ComserverState.STOPPING;
//      }
//      else
//      {
//         Assert.fail("");
//      }
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean#getState()
//    */
//   @Override
//   public int getState() throws IOException
//   {
//      if (this.startServicesTime > 0 && (this.startServicesTime + this.timeBeforeSwitchToFinalState) < System.currentTimeMillis())
//      {
//         this.currentState = this.finalState;
//      }
//      else if (this.stopServicesTime > 0
//            && (this.stopServicesTime + this.timeBeforeSwitchToFinalState) < System.currentTimeMillis())
//      {
//         this.currentState = this.finalState;
//      }
//
//      return currentState.ordinal();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean#isOnline()
//    */
//   @Override
//   public boolean isOnline()
//   {
//      return isOnline;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean#getName()
//    */
//   @Override
//   public String getName()
//   {
//      return name;
//   }
//
//   public int getCallsToStartServices()
//   {
//      return callsToStartServices;
//   }
//
//   public int getCallsToStopServices()
//   {
//      return callsToStopServices;
//   }
//}
