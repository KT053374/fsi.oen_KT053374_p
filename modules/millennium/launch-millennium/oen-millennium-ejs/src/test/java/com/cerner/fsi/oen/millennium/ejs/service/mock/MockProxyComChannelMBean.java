///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.io.IOException;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean;
//import com.cerner.fsi.oen.model.comchannel.ComChannel.ChannelState;
//
///**
// * @author SS6485
// */
//public class MockProxyComChannelMBean implements ProxyComChannelMBean
//{
//   private final String name;
//   private boolean isOnline;
//   private boolean isOpen;
//   private int callsToOpen;
//   private int callsToClose;
//   private ChannelState currentState;
//   private final ChannelState finalState;
//   private final boolean allowCallsToClose;
//   private final boolean allowCallsToOpen;
//   private final int timeBeforeSwitchToFinalState;
//   private long openTime;
//   private long closeTime;
//
//   public MockProxyComChannelMBean(String name, boolean isOnline, boolean isOpen, ChannelState currentState,
//         ChannelState finalState, boolean allowCallsToClose, boolean allowCallsToOpen, int timeBeforeSwitchToFinalState)
//   {
//      super();
//      this.name = name;
//      this.isOnline = isOnline;
//      this.isOpen = isOpen;
//      this.currentState = currentState;
//      this.finalState = finalState;
//      this.allowCallsToClose = allowCallsToClose;
//      this.allowCallsToOpen = allowCallsToOpen;
//      this.callsToClose = 0;
//      this.callsToOpen = 0;
//      this.closeTime = 0;
//      this.openTime = 0;
//      this.timeBeforeSwitchToFinalState = timeBeforeSwitchToFinalState;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyMbean#isOnline()
//    */
//   @Override
//   public boolean isOnline()
//   {
//      return this.isOnline;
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
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#close()
//    */
//   @Override
//   public void close() throws IOException
//   {
//      if (allowCallsToClose)
//      {
//         this.callsToClose++;
//         this.currentState = ChannelState.CLOSING;
//         this.closeTime = System.currentTimeMillis();
//      }
//      else
//      {
//         Assert.fail("");
//      }
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#getChannelState()
//    */
//   @Override
//   public int getChannelState() throws IOException
//   {
//      if (this.openTime > 0 && (this.openTime + this.timeBeforeSwitchToFinalState) < System.currentTimeMillis())
//      {
//         this.currentState = this.finalState;
//      }
//      else if (this.closeTime > 0 && (this.closeTime + this.timeBeforeSwitchToFinalState) < System.currentTimeMillis())
//      {
//         this.currentState = this.finalState;
//      }
//
//      if (this.currentState != ChannelState.OPEN)
//      {
//         this.isOpen = false;
//      }
//      else
//      {
//         this.isOpen = true;
//      }
//
//      return currentState.ordinal();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#isOpen()
//    */
//   @Override
//   public boolean isOpen() throws IOException
//   {
//      return this.isOpen;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#open()
//    */
//   @Override
//   public void open() throws IOException
//   {
//      if (this.allowCallsToOpen)
//      {
//         this.callsToOpen++;
//         this.currentState = ChannelState.OPENING;
//         this.openTime = System.currentTimeMillis();
//      }
//      else
//      {
//         Assert.fail("");
//      }
//
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean#getName()
//    */
//   @Override
//   public String getName()
//   {
//      return this.name;
//   }
//
//   public int getCallsToOpen()
//   {
//      return callsToOpen;
//   }
//
//   public int getCallsToClose()
//   {
//      return callsToClose;
//   }
//
//}
