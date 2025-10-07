/**
 * 
 */
package com.cerner.fsi.oen.controller.service;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean;
import com.cerner.fsi.oen.work.Work;

/**
 * Simply runnable that is used to close a comchannel in a separate thread for the caller of the
 * service does not have to wait for the remote calls to complete.
 * 
 * @author SS6485
 */
public class CloseComChannelWorker extends Work
{
   private static final Logger log = LoggerFactory.getLogger(CloseComChannelWorker.class);

   private final ProxyComChannelMBean comChannelMBean;
   private final String channelName;

   /**
    * 
    */
   public CloseComChannelWorker(ProxyComChannelMBean comChannelMBean)
   {
      super();

      this.comChannelMBean = comChannelMBean;

      if (comChannelMBean != null)
      {
         this.channelName = comChannelMBean.getName();
      }
      else
      {
         this.channelName = "";
      }

   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.work.Work#doRun()
    */
   @Override
   protected void doRun()
   {
      log.trace("Attempting to close comchannel " + channelName);
      try
      {
         if (this.comChannelMBean.isOnline() && this.comChannelMBean.isOpen())
         {
            this.comChannelMBean.close();
         }
         else
         {
            log.trace("Comchannel " + channelName + " was not opened.");
         }
      }
      catch (IllegalStateException e)
      {
         log.warn(OenControllerI18n.get(CloseComChannelWorker.class.getName() + ".bad.state", channelName), e);
      }
      catch (IOException e)
      {
         log.warn(OenControllerI18n.get(CloseComChannelWorker.class.getName() + ".communication.fail", channelName), e);
      }

   }

}
