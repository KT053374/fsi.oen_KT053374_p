/**
 * 
 */
package com.cerner.fsi.oen.controller.service;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.comserver.jmx.ComserverMBean.ComserverState;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.proxy.ProxyComChannelMBean;
import com.cerner.fsi.oen.controller.proxy.ProxyComserverMBean;
import com.cerner.fsi.oen.model.comchannel.ComChannel.ChannelState;
import com.cerner.fsi.oen.work.Work;

/**
 * Runnable class for opening a comchannel in a separate thread so that a caller of the service does
 * not have to wait for the remote calls to complete. Especially since the logic may have to want
 * for the comserver to load and startup.
 * 
 * @author SS6485
 */
public class OpenComChannelWorker extends Work
{
   private static final Logger log = LoggerFactory.getLogger(OpenComChannelWorker.class);

   final private ProxyComChannelMBean channelMBeanFacade;
   final private ProxyComserverMBean comServerMBeanFacade;
   private final String channelName;
   private final String comserverName;

   /**
    * Constructor
    * 
    * @param channelMBeanFacade
    *           - the channel to start
    * @param comServerMBeanFacade
    *           - the comserver the channel is hosted in
    */
   public OpenComChannelWorker(ProxyComChannelMBean channelMBeanFacade, ProxyComserverMBean comServerMBeanFacade)
   {
      this.channelMBeanFacade = channelMBeanFacade;
      this.comServerMBeanFacade = comServerMBeanFacade;

      channelName = channelMBeanFacade != null ? channelMBeanFacade.getName() : "";
      comserverName = comServerMBeanFacade != null ? comServerMBeanFacade.getName() : "";
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.work.Work#doRun()
    */
   @Override
   protected void doRun()
   {
      if (channelMBeanFacade != null)
      {
         log.trace("Attempting to open comchannel " + channelName);

         if (channelMBeanFacade.isOnline())
         {
            log.trace("ComChannel " + channelName + "is already online.  Just need to open it.");
            try
            {
               int channelState = channelMBeanFacade.getChannelState();
               if (channelState == ChannelState.OPEN.ordinal() || channelState == ChannelState.OPENING.ordinal())
               {
                  log.trace("Channel " + channelName + " is already open.");
                  return;
               }
            }
            catch (IOException e)
            {
               log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".communication.fail", channelName), e);
            }
         }

         log.trace("Comchannel " + channelName + " is not open.  Checking the state of the comserver it is hosted in.");
         if (comServerMBeanFacade != null)
         {
            if (comServerMBeanFacade.isOnline()) // Need to check this just to ensure the service is running.  The Controller mocks the JMX when the comserver is down.
            {
               log.trace("Comserver " + comserverName + "is online.  Preparing to start services on it.");

               try
               {
                  int state = comServerMBeanFacade.getState();
                  if (state == ComserverState.STOPPING.ordinal())
                  {
                     log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".comserver.stopping", comserverName,
                           channelName));
                     return;
                  }
                  else if (state != ComserverState.STARTED.ordinal() && state != ComserverState.STARTING.ordinal())
                  {
                     log.trace("Calling startServices on comserver " + comserverName);
                     comServerMBeanFacade.startServices();
                     log.trace("Call to startServices on comserver " + comserverName + " completed.");
                  }

                  int count = 0;
                  state = comServerMBeanFacade.getState();
                  while ((state == ComserverState.STARTING.ordinal() || state == ComserverState.LOADING.ordinal() || state == ComserverState.LOADED.ordinal())
                        && count < 200) // stop after 20 seconds ?????
                  {
                     log.trace("Waiting for comserver " + comserverName + " to reach a started state.");
                     Thread.sleep(100); // sleep for .1 seconds.
                     state = comServerMBeanFacade.getState();
                     if (state == ComserverState.STOPPING.ordinal() || state == ComserverState.STOPPED.ordinal())
                     {
                        log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".comserver.stopping",
                              comserverName, channelName));
                        return;
                     }
                     count++;
                  }

                  if (comServerMBeanFacade.getState() == ComserverState.STARTED.ordinal())
                  {
                     log.trace("Comserver " + comserverName + " is in a started state.");
                     int channelState = channelMBeanFacade.getChannelState();
                     if (channelState != ChannelState.OPEN.ordinal() && channelState != ChannelState.OPENING.ordinal())
                     {
                        log.trace("Calling open on comchannel " + channelName);
                        channelMBeanFacade.open();
                        log.trace("Finished calling open on comchannel " + channelName);
                     }
                     else
                     {
                        log.trace("Comchannal " + channelName + " is already being opened.");
                     }
                  }
                  else
                  {
                     log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".comserver.slow", comserverName,
                           channelName));
                  }
               }
               catch (IOException e)
               {
                  log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".communication.fail", channelName), e);
               }
               catch (InterruptedException e)
               {
                  log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".interrupted", channelName), e);
               }
            }
            else
            {
               log.warn(OenControllerI18n.get(OpenComChannelWorker.class.getName() + ".not.running", comserverName));
            }
         }
      }
   }
}
