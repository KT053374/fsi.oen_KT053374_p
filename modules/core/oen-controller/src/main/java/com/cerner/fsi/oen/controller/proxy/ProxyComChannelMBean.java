package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;

public interface ProxyComChannelMBean extends ProxyMbean
{

   /**
    * <p>
    * Change the online comchannel to close state. If com channel is off-line this call has no
    * effect.
    * 
    * @throws IllegalStateException
    *            if MBean call to close fails.
    */
   public void close() throws IOException;

   /**
    * @return State of the channel {@link com.cerner.fsi.oen.stats.ComChannelStats.ChannelState}.
    *         Returns CLOSED state if ComChannel is off-line or MBean of ComChannel cannot be
    *         called.
    * @see com.cerner.fsi.oen.comserver.jmx.ComChannelMBean#getChannelState()
    */
   public int getChannelState() throws IOException;

   /**
    * @return Whether the channel is in an open state.
    * @see com.cerner.fsi.oen.comserver.jmx.ComChannelMBean#isOpen()
    */
   public boolean isOpen() throws IOException;

   public void open() throws IOException;

   public String getName();

}