package com.cerner.fsi.oen.controller.jmx.impl;

/*
 * File - OenController.java
 * Created May 28, 2009
 * ***************************** MOD BLOCK *****************************
 * MOD # FEATURE #   DATE           NAME     DESCRIPTION
 * 000              May 28, 2009    JS011247 Initial Creation
 * ***************************** MOD BLOCK *****************************
 */
/**
 * <br/>
 * Copyright (c) 2009 Cerner Corporation
 * 
 * @author JS011247 Shah,Jigar [FSI Engineering]
 */

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.Map;

import javax.management.MBeanServer;
import javax.management.MBeanServerConnection;
import javax.management.NotCompliantMBeanException;
import javax.management.Notification;
import javax.management.NotificationListener;
import javax.management.ObjectInstance;
import javax.management.ObjectName;
import javax.management.StandardMBean;

import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewAccess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.net.scan.OenPortScanner;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.endpoint.EndpointDao;
import com.cerner.fsi.oen.config.defaults.OenDefaultLaunchParameters;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.controller.i18n.OenControllerI18n;
import com.cerner.fsi.oen.controller.jmx.OenControllerMBean;
import com.cerner.fsi.oen.controller.millennium.service.ControllerServiceRegistry;
import com.cerner.fsi.oen.controller.notification.NotificationWorker;
import com.cerner.fsi.oen.controller.service.ControllerServiceImpl;
import com.cerner.fsi.oen.controller.util.MBeanConnectionResource;
import com.cerner.fsi.oen.controller.util.OenControllerUtil;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;
import com.cerner.fsi.oen.queue.dao.QueueListenerDao;
import com.cerner.fsi.oen.remote.RemotingManager;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.script.dao.ScriptDao;
import com.cerner.fsi.oen.script.manager.ScriptManager;
import com.cerner.fsi.oen.stats.ComChannelStats;
import com.cerner.fsi.oen.stats.EndpointStats;
import com.cerner.fsi.oen.work.Work;
import com.cerner.fsi.oen.work.WorkManager;
import com.cerner.fsi.oen.work.WorkPool;
import com.cerner.fsi.oen.work.WorkPoolDescriptor;

/**
 * <p>
 * OenController class is MBean acting as entry point for controller. This server uses
 * oenStatDataStorage as the mechanism to maintain and store statistics for Endpoint, ComChannel and
 * ComServer. Another usage of this class is to assist Java Open View to configure new ComServer
 * along with updating existing ComServer, starting and stopping comserver.
 * </p>
 * <p>
 * Controller also act as a gateway to the ComServer, ComChannel and Endpoint MBeans it provide on
 * time and correct information about configuration and properties on Open Engine configuration to
 * Open View. This is achieved via proxy objects in {@link com.cerner.fsi.oen.controller.proxy}
 * package.
 * </p>
 * Every ComServer upon starting up has to register with controller, this is the only way the
 * existence of the comserver is made known to Open View.
 * 
 * @author Jigar Shah
 */
public class OenController extends StandardMBean implements OenControllerMBean, NotificationListener
{
   private static final Logger log = LoggerFactory.getLogger(OenController.class);

   // Boolean variable to identify if controller is started and accepting commands.
   private boolean isStarted = false;

   // JMX server
   private MBeanServer server;

   private OenDefaultConfig oenDefaultConfig;

   private OenDefaultLaunchParameters oenDefaultLaunchParameters;

   private OenConfig oenConfig;

   private EndpointConfig endpointConfig;

   private ComChannelConfig comChannelConfig;

   private OenContextConfig contextConfig;

   private StepConfig stepConfig;

   private ScriptManager scriptManager;

   private OenControllerDataStorage statDataStorage;

   private WorkManager<OenWork> workManager = new WorkManager<OenWork>();

   private WorkPool notificationWorkPool;

   private WorkPool registrationWorkPool;

   private WorkPoolDescriptor notificationWorkPoolDescriptor = null;

   private WorkPoolDescriptor registrationWorkPoolDescriptor;

   private RemotingManager remotingManager;

   private QueueListenerDao<?> queueListenerDao;

   private EndpointDao endpointDao;

   private QueueEntryDao<?> queueEntryDao;

   private ScriptDao scriptDao;

   private ClassMappings oenClassMappings;

   private OenPluginRegistry oenPluginRegistry;

   private long jmxConnectionTimeOut = 4000;

   private OenContextDao oenContextDao;

   private OenPortScanner oenPortScanner;

   private MsgviewAccess oenMsgviewAccess;

   /**
    * Constructor
    * 
    * @throws NotCompliantMBeanException
    */
   public OenController() throws NotCompliantMBeanException
   {
      super(OenControllerMBean.class);
   }

   /**
    * Returns statistics for all ComChannels.
    * 
    * @return ComChannelStats [] Returns empty array if no communication channel stats available or
    *         if method is called before calling start on the server.
    */
   @Override
   public synchronized ComChannelStats[] getAllComChannelStats()
   {
      try
      {
         if (isStarted)
         {
            ComChannelStats[] comChannelStats = statDataStorage.getAllComChannelStats();

            if (log.isTraceEnabled())
            {
               log.trace("[comChannelStats = " + Arrays.toString(comChannelStats) + "]");
            }

            return comChannelStats;
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "getAllComChannelStats()"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getAllComChannelStats()"), e);
         }
      }
      return new ComChannelStats[0];
   }

   /**
    * Returns statistics for all Endpoints.
    * 
    * @return EndpointStats [] Returns empty array if no Endpoint stats available or if method is
    *         called before calling start on the server.
    */
   @Override
   public synchronized EndpointStats[] getAllEndpointStats()
   {
      try
      {
         if (isStarted)
         {
            EndpointStats[] endpointStats = statDataStorage.getAllEndpointStats();

            if (log.isTraceEnabled())
            {
               log.trace("[endpointStats = " + Arrays.toString(endpointStats) + "]");
            }

            return endpointStats;
         }

         if (log.isInfoEnabled())
         {
            log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                  "getAllEndpointStats()"));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getAllEndpointStats()"), e);
         }
      }
      return new EndpointStats[0];
   }

   /**
    * Retrieves statistics for communication channel identified by name.
    * 
    * @param name
    *           String representing ComChannel name
    * @return ComChannelStats instance that contains statistics for communication channel named by
    *         parameter name. Returns null if name not found or server start not executed before
    *         calling this method.
    */
   @Override
   public synchronized ComChannelStats getComChannelStats(String name)
   {
      try
      {
         if (isStarted)
         {
            ComChannelStats comChannelStats = statDataStorage.getComChannelStats(name);

            if (log.isTraceEnabled())
            {
               log.trace("[comChannelStats = " + String.valueOf(comChannelStats) + "]");
            }

            return comChannelStats;
         }

         if (log.isInfoEnabled())
         {
            log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                  "getComChannelStats(String name)"));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getComChannelStats(String name)"), e);
         }
      }
      return null;
   }

   /**
    * Retrieves statistics for end point identified by name.
    * 
    * @param name
    *           String representing end point name.
    * @return EndpointStats instance that contains statistics for end point named by parameter name.
    *         Returns null if name is not found or server start not executed before calling this
    *         method.
    */
   @Override
   public synchronized EndpointStats getEndpointStats(String name)
   {
      try
      {
         if (isStarted)
         {
            EndpointStats endpointStats = statDataStorage.getEndpointStats(name);

            if (log.isTraceEnabled())
            {
               log.trace("[endpointStats = " + String.valueOf(endpointStats) + "]");
            }

            return endpointStats;
         }

         if (log.isInfoEnabled())
         {
            log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                  "getEndpointStats(String name)"));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getEndpointStats(String name)"), e);
         }
      }
      return null;
   }

   /**
    * Retrieves statistics for all com channel that belongs to comserver identified by comServerName
    * 
    * @param comserverName
    *           Name of ComServer
    * @return ComChannelStats [] Returns empty array if comserver has no channels associated or
    *         server start not executed before calling this method.
    */
   @Override
   public synchronized ComChannelStats[] getAllComChannelStatsForComserver(String comserverName)
   {
      try
      {
         if (isStarted)
         {
            ComChannelStats[] comChannelStats = statDataStorage.getAllComChannelStatforComServer(comserverName);

            if (log.isTraceEnabled())
            {
               log.trace("[comChannelStats = " + Arrays.toString(comChannelStats) + "]");
            }

            return comChannelStats;
         }

         if (log.isInfoEnabled())
         {
            log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                  "getAllComChannelStatsForComserver(String comserverName)"));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getAllComChannelStatsForComserver(String comserverName)"), e);
         }
      }
      return new ComChannelStats[0];
   }

   /**
    * Retrieves statistics for all endpoint that belongs to com channel identified by comChannelName
    * 
    * @param comChannelName
    *           Name of comchannel
    * @return EndpointStats[] Returns empty array if comserver has no Endpoint associated or server
    *         start not executed before calling this method.
    */
   @Override
   public synchronized EndpointStats[] getAllEndpointStatsForComChannel(String comChannelName)
   {
      try
      {
         if (isStarted)
         {
            EndpointStats[] endpointStats = statDataStorage.getAllEndpointStatsForComChannel(comChannelName);

            if (log.isTraceEnabled())
            {
               log.trace("[endpointStats = " + Arrays.toString(endpointStats) + "]");
            }

            return endpointStats;
         }

         if (log.isInfoEnabled())
         {
            log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                  "getAllEndpointStatsForComChannel(String comChannelName)"));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getAllEndpointStatsForComChannel(String comChannelName)"), e);
         }
      }
      return new EndpointStats[0];
   }

   /**
    * Retrieves {@link EndpointStats}s for all Endpoints that belong to comserver identified by
    * comServerName.
    * 
    * @param comserverName
    *           Name of ComServer
    * @return EndpointStats[]
    */
   @Override
   public synchronized EndpointStats[] getAllEndpointStatsForComserver(String comserverName)
   {
      try
      {
         if (isStarted)
         {
            EndpointStats[] endpointStats = statDataStorage.getAllEndpointStatsForComServer(comserverName);

            if (log.isTraceEnabled())
            {
               log.trace("[endpointStats = " + Arrays.toString(endpointStats) + "]");
            }

            return endpointStats;
         }

         if (log.isInfoEnabled())
         {
            log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                  "getAllEndpointStatsForComserver(String comserverName)"));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getAllEndpointStatsForComserver(String comserverName)"), e);
         }
      }
      return new EndpointStats[0];
   }

   /**
    * Refreshes statistics for all end points and communication channels.
    */
   @Override
   public synchronized void refreshAll()
   {
      try
      {
         if (isStarted)
         {
            statDataStorage.refreshAll();
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "refreshAll()"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(
                  OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception", "refreshAll()"),
                  e);
         }
      }
   }

   /**
    * Refreshes statistics for all communication channels.
    */
   @Override
   public synchronized void refreshAllComChannelStats()
   {
      try
      {
         if (isStarted)
         {
            statDataStorage.refreshAllComChannelStats();
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "refreshAllComChannelStats()"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "refreshAllComChannelStats()"), e);
         }
      }
   }

   /**
    * Refreshes statistics for all end points.
    */
   @Override
   public synchronized void refreshAllEndpointStats()
   {
      try
      {
         if (isStarted)
         {
            statDataStorage.refreshAllEndpointStats();
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "refreshAllEndpointStats()"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "refreshAllEndpointStats()"), e);
         }
      }
   }

   /**
    * Refreshes statistics for a communication channel.
    * 
    * @param name
    *           a string that represent communication channel name.
    */
   @Override
   public synchronized void refreshComChannelStats(String name)
   {
      try
      {
         if (isStarted)
         {
            statDataStorage.refreshComChannelStats(name);
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "refreshComChannelStats(String name)"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "refreshComChannelStats(String name)"), e);
         }
      }
   }

   /**
    * Refreshes statistics for a end point.
    * 
    * @param name
    *           a string that represent end point name.
    */
   @Override
   public synchronized void refreshEndpointStats(String name)
   {
      try
      {
         if (isStarted)
         {
            statDataStorage.refreshEndpointStats(name);
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "refreshEndpointStats(String name)"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "refreshEndpointStats(String name)"), e);
         }
      }
   }

   /**
    * Retrieves {@link ObjectName}s for all comserver.
    * 
    * @return ObjectName []
    */
   @Override
   public synchronized ObjectName[] getAllComservers()
   {
      try
      {
         if (isStarted)
         {
            return statDataStorage.getAllComserverObjectNames();
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "getAllComservers()"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getAllComservers()"), e);
         }
      }

      return new ObjectName[0];
   }

/**
    * Retrieves {@link ObjectName} for comserver represented by name
    * @param comServerName A String representing comServer
    */
   @Override
   public synchronized ObjectName getComserver(String comServerName)
   {
      try
      {
         if (isStarted)
         {
            return statDataStorage.getComserverObjectName(comServerName);
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "getComserver(String name)"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getComserver(String comServerName)"), e);
         }
      }
      return null;
   }

   /**
    * Retrieves {@link ObjectName} of a ComChannel identified by comChannelName
    * 
    * @param comChannelName
    */
   @Override
   public synchronized ObjectName getComChannel(String comChannelName)
   {
      try
      {
         if (isStarted)
         {
            return statDataStorage.getComChannelObjectName(comChannelName);
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "getComChannel(String name)"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getComChannel(String comChannelName)"), e);
         }
      }

      return null;
   }

   @Override
   public synchronized ObjectName getEndpoint(String name)
   {
      try
      {
         if (isStarted)
         {
            return statDataStorage.getEndpointObjectName(name);
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
                     "getEndpoint(String name)"));
            }
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                  "getComChannel(String comChannelName)"), e);
         }
      }

      return null;
   }

   /**
    * Retrieves {@link ObjectName} of a Step identified by name
    * 
    * @param name
    */
   @Override
   public ObjectName getStep(String name)
   {
      if (isStarted)
      {
         return statDataStorage.getStepObjectName(name);
      }
      else
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted", "getStep");
         if (log.isWarnEnabled())
         {
            log.warn(msg);
         }
         throw new IllegalStateException(msg);
      }
   }

   /**
    * Returns the objectName of the step identified by type of step and step properties. If such a
    * step is not in database, this will return null.
    * 
    * @param stepType
    *           String representation of name of the class the step is.
    * @param stepPropertyMap
    *           {@link Map} identifying properties of the step.
    */
   @Override
   public ObjectName getStep(String stepType, Map<String, String> stepPropertyMap)
   {
      if (isStarted)
      {
         return statDataStorage.getStepObjectName(stepType, stepPropertyMap);
      }
      else
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted", "getStep");
         if (log.isWarnEnabled())
         {
            log.warn(msg);
         }
         throw new IllegalStateException(msg);
      }
   }

   /**
    * Start of the controller. This method is responsible for following tasks.
    * <ol>
    * <li>Create
    * OenControllerDataStorage instance that keeps track of all statistics.</li>
    * <li>initialize
    * NotificationWorker.</li>
    * <li>Register to all communication channel MBean and end point MBean
    * notifications.</li>
    * <li>Register ManagedQueueListerProxy for all end points that are
    * ManagedQueueListener.,</li>
    * </ol>
    * 
    * @throws IOException
    *            if start of the controller fails.
    */
   @Override
   public synchronized void start() throws IOException
   {
      try
      {
         if (!isStarted)
         {
            if (remotingManager.connect())
            {
               statDataStorage = new OenControllerDataStorage(this);

               // initialize NotificationWorker
               workManager = new WorkManager<OenWork>();
               notificationWorkPool = workManager.createWorkPool(notificationWorkPoolDescriptor);
               registrationWorkPool = workManager.createWorkPool(registrationWorkPoolDescriptor);
               workManager.startup();

               // Register to all comserver MBeans to receive notifications.
               int size = statDataStorage.getComServerMBeanMap().values().size();
               registerToJMXNotification(statDataStorage.getComServerMBeanMap().values().toArray(new MBeanConnectionResource[size]));

               isStarted = true;

               // moving refresh to the background connection threads for better start up speed
               // refreshAll();

               ControllerServiceImpl controllerService = new ControllerServiceImpl();
               controllerService.setChannelMap(statDataStorage.getAllComChannelMap());
               controllerService.setComChannelProxyMap(statDataStorage.getComChannelProxyMap());
               controllerService.setComChannelStatsMap(statDataStorage.getComChannelStatsMap());
               controllerService.setComServerProxyMap(statDataStorage.getComServerProxyMap());
               controllerService.setEndpointStatsMap(statDataStorage.getEndpointStatsMap());
               controllerService.setOenContextDao(this.oenContextDao);
               controllerService.setRemotingManager(remotingManager);
               controllerService.setOenPortScanner(oenPortScanner);
               controllerService.setOenMsgviewAccess(oenMsgviewAccess);
               ControllerServiceRegistry.register(controllerService);

               if (log.isTraceEnabled())
               {
                  log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_started"));
               }
            }
            else
            {
               String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.start_error_remotingManager");
               if (log.isErrorEnabled())
               {
                  log.error(msg);
               }

               throw new IOException(msg);
            }
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.already_running"));
            }
         }
      }
      catch (Exception e)
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.start_error");
         if (log.isErrorEnabled())
         {
            log.error(msg, e);
         }
         isStarted = true;
         stop();
         IOException exc = new IOException(msg);
         exc.setStackTrace(e.getStackTrace());
         throw exc;

      }
   }

   /**
    * Stops controller from executing any command. This method is responsible for following tasks.
    * <ol>
    * <li>Unregister for notification from communication channel MBean and end point MBean
    * notifications.</li>
    * <li>Unregister all ManagedQueueListerProxy.</li>
    * <li>Stop
    * NotificationWorker from processing events.</li>
    * <li>Clear OenControllerDataStorage</li>
    * </ol>
    * <br>
    * <br>
    * After executing this call controller will no longer track any statistic or register any com
    * server or make any changes to configuration.<br>
    */
   @Override
   public synchronized void stop() throws IOException
   {
      try
      {
         if (isStarted)
         {
            if (statDataStorage != null)
            {
               unregisterToJMXNotification(statDataStorage.getComServerMBeanMap().values().toArray(new MBeanConnectionResource[0]));
               statDataStorage.unregisterAllManagedQueueListenerProxy();
               statDataStorage.clearStatDataStorage();
            }

            if (remotingManager.isConnected())
            {
               remotingManager.disconnect();
            }

            isStarted = false;

            if (log.isTraceEnabled())
            {
               log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.stopped"));
            }
         }
         else
         {
            if (log.isInfoEnabled())
            {
               log.info(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.already_stopped"));
            }
         }
      }
      catch (Exception e)
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.stop_error");
         if (log.isErrorEnabled())
         {
            log.error(msg, e);
         }

         IOException exc = new IOException(msg);
         exc.setStackTrace(e.getStackTrace());
         throw exc;
      }
   }

   /**
    * Registers to receive JMX notification from given JMX service URL for given attribute and type
    * of MBean.
    */
   protected void registerToJMXNotification(MBeanConnectionResource[] mbeanResourceArray)
   {
      for (MBeanConnectionResource mbeanResource : mbeanResourceArray)
      {
         if (mbeanResource.getInstance() != null)
         {
            registerForNotification(mbeanResource);
         }
      }
   }

   public void registerForNotification(String oenContextName)
   {
      // Register to all comserver MBeans to receive notifications.
      MBeanConnectionResource resource = statDataStorage.getComServerMBeanMap().get(oenContextName);

      if (log.isTraceEnabled())
      {
         log.trace("[oenContextName = " + oenContextName + "], [resource = " + resource + "]");
      }

      if (resource != null)
      {
         ObjectInstance objInstance = resource.getInstance();

         // If object instance was null when creating ProxyMBeanSupport try to create the object
         // instance for this support object.
         if (objInstance == null)
         {
            objInstance = OenControllerUtil.createObjectInstance(OenContext.class, oenContextName, resource.getJmxResource());

            if (objInstance != null)
            {
               resource.setInstance(objInstance);
            }
         }

         registerForNotification(resource);
      }
      else
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenControllerI18n.get(
                  "com.cerner.fsi.oen.controller.jmx.impl.controller.cannot_register_for_notification_noresource", oenContextName));
         }
      }
   }

   protected void registerForNotification(MBeanConnectionResource resource)
   {
      try
      {
         resource.getServerConnection().addNotificationListener(resource.getInstance().getObjectName(), this, null, null);

         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.registered_for_notification",
                  resource.getInstance().getObjectName()));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.cannot_register_for_notification",
                  resource.getInstance().getObjectName(), e.getMessage()), e);
         }
      }
   }

   /**
    * Unregister to stop receiving JMX notification from given JMX service URL for given attribute
    * and type of MBean.
    */
   private void unregisterToJMXNotification(MBeanConnectionResource[] mbeanResourceArray)
   {
      for (MBeanConnectionResource mbeanResource : mbeanResourceArray)
      {
         ObjectInstance instance = mbeanResource.getInstance();
         MBeanServerConnection serverConnection = mbeanResource.getServerConnection();
         if (instance != null && serverConnection != null)
         {
            try
            {
               serverConnection.removeNotificationListener(instance.getObjectName(), this);

               if (log.isTraceEnabled())
               {
                  log.trace(OenControllerI18n.get(
                        "com.cerner.fsi.oen.controller.jmx.impl.controller.unregistered_for_notification", instance.getObjectName()));
               }
            }
            catch (Exception e)
            {
               if (log.isErrorEnabled())
               {
                  log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.unregister_for_notification",
                        instance.getObjectName()), e);
               }
            }
         }
      }
   }

   /**
    * <p>
    * JMX method call for ComServer. Ever comserver must call this method to register itself to
    * controller. This is the only way a comserver is made known to Open View. Method queues the
    * request to register the server to the {@link WorkPool} and returns. Whenever WorkPool has a
    * worker thread available, it calls the {@code run()} method of the Work.
    * </p>
    * 
    * @param comserverName
    *           String that will be used as name of the ComServer. This name is same as of the
    *           OenContext that is associated with comserver.
    * @param jmxServiceUrl
    *           String that represents the JMX service URL for the com server. Controller uses this
    *           URL to initiate JMX calls to the ComServer.
    */
   @Override
   public synchronized void registerComserver(final String comserverName, final String jmxServiceUrl)
   {
      if (isStarted)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.oencontroller.registerComserver", comserverName));
         }

         if (!statDataStorage.allOenContextMap.containsKey(comserverName))
         {
            String message = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.unknown_comserver",
                  comserverName);
            if (log.isErrorEnabled())
            {
               log.error(message);
            }

            throw new IllegalStateException(message);
         }

         try
         {
            final OenController thisController = this;

            registrationWorkPool.getExecutor().execute(new Work()
            {
               @Override
               public void doRun()
               {
                  statDataStorage.setComServerOnlineAndRegisterForNotification(comserverName, jmxServiceUrl, thisController);
                  statDataStorage.refreshStatsForComServer(comserverName);
               }
            });
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                     "registerComserver(final String comserverName, final String jmxServiceUrl)"), e);
            }
         }
      }
      else
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
               "registerComserver");
         if (log.isWarnEnabled())
         {
            log.warn(msg);
         }
         throw new IllegalStateException(msg);
      }
   }

   /**
    * <p>
    * JMX method call to be utilized by Open View to get default launch parameters.
    * </p>
    * 
    * @return Map of the launch parameter default values, keyed by the name of the parameter.
    */
   @Override
   public Map<String, String> getDefaultLaunchParameters()
   {
      return oenDefaultLaunchParameters.get();
   }

   /**
    * <p>
    * JMX method call to be utilized by Open View to create a new comserver.
    * </p>
    * 
    * @param comserverName
    *           Name of the new comserver to be created.
    * @param jmxServiceUrl
    *           URL where JMX client can connect to obtain MBean instance for the comserver.
    * @param resourceGroup
    *           Name of the resource group on which this comserver needs to be running.
    */
   @Override
   public synchronized void createComserver(String comserverName, String jmxServiceUrl, String resourceGroup, String launchParameter)
   {
      if (isStarted)
      {
         try
         {
            statDataStorage.createComServer(comserverName, jmxServiceUrl, resourceGroup, launchParameter);
         }
         catch (MalformedURLException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                     "createComserver(String comserverName, String jmxServiceUrl, String resourceGroup, String launchParameter)"),
                     e);
            }
            throw new IllegalArgumentException(e);
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                     "createComserver(String comserverName, String jmxServiceUrl, String resourceGroup, String launchParameter)"),
                     e);
            }
         }
      }
      else
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
               "createComserver");
         if (log.isWarnEnabled())
         {
            log.warn(msg);
         }
         throw new IllegalStateException(msg);
      }
   }

   @Override
   public void createStep(String stepType, Map<String, String> stepPropertyMap)
   {
      if (isStarted)
      {
         try
         {
            statDataStorage.createStep(stepType, stepPropertyMap);
         }
         catch (Exception e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_exception",
                     "createStep(String stepType, Map<String, String> stepPropertyMap)"), e);
            }
         }
      }
      else
      {
         String msg = OenControllerI18n.get("com.cerner.fsi.oen.controller.jmx.impl.controller.controller_notStarted",
               "createComserver");
         if (log.isWarnEnabled())
         {
            log.warn(msg);
         }
         throw new IllegalStateException(msg);
      }
   }

   @Override
   public synchronized Map<String, String> getScripts(String language, String type)
   {
      try
      {
         return scriptManager.getScriptsByLanguageAndType(language, type);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e.getMessage());
      }
   }

   @Override
   public synchronized String getScript(String name)
   {
      try
      {
         return scriptManager.loadScriptByName(name);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e.getMessage());
      }
   }

   @Override
   public synchronized void saveScript(String name, String description, String language, String type, String body)
   {
      try
      {
         scriptManager.saveScript(name, description, language, type, body);
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }

         throw new RuntimeException(e.getMessage());
      }
   }

   @Override
   public void handleNotification(Notification notification, Object obj)
   {
      NotificationWorker notificationWorker = new NotificationWorker(notification, statDataStorage);
      notificationWorkPool.getExecutor().execute(notificationWorker);
   }

   public EndpointConfig getEndpointConfig()
   {
      endpointConfig.getClass().getName();
      return endpointConfig;
   }

   public void setEndpointConfig(EndpointConfig endpointConfig)
   {
      this.endpointConfig = endpointConfig;
   }

   public void setOenConfig(OenConfig oenConfig)
   {
      this.oenConfig = oenConfig;
      contextConfig = oenConfig.getOenContextConfig();
      endpointConfig = oenConfig.getEndpointConfig();
      comChannelConfig = oenConfig.getComChannelConfig();
      stepConfig = oenConfig.getStepConfig();
   }

   public OenDefaultConfig getOenDefaultConfig()
   {
      return oenDefaultConfig;
   }

   public void setOenDefaultConfig(OenDefaultConfig oenDefaultConfig)
   {
      this.oenDefaultConfig = oenDefaultConfig;
   }

   public void setOenDefaultLaunchParameters(OenDefaultLaunchParameters oenDefaultLaunchParameters)
   {
      this.oenDefaultLaunchParameters = oenDefaultLaunchParameters;
   }

   public OenConfig getOenConfig()
   {
      return oenConfig;
   }

   public ComChannelConfig getComChannelConfig()
   {
      return comChannelConfig;
   }

   public void setComChannelConfig(ComChannelConfig comChannelConfig)
   {
      this.comChannelConfig = comChannelConfig;
   }

   public OenContextConfig getContextConfig()
   {
      return contextConfig;
   }

   public void setStepCofig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   public StepConfig getStepConfig()
   {
      return stepConfig;
   }

   public void setContextConfig(OenContextConfig contextConfig)
   {
      this.contextConfig = contextConfig;
   }

   public void setRemotingManager(RemotingManager remotingManager)
   {
      this.remotingManager = remotingManager;
   }

   public MBeanServer getServer()
   {
      return server;
   }

   public void setServer(MBeanServer server)
   {
      this.server = server;
   }

   public void setQueueEntryDao(QueueEntryDao<?> queueEntryDao)
   {
      this.queueEntryDao = queueEntryDao;
   }

   public void setEndpointDao(EndpointDao endpointDao)
   {
      this.endpointDao = endpointDao;
   }

   public void setQueueListenerDao(QueueListenerDao<?> queueListenerDao)
   {
      this.queueListenerDao = queueListenerDao;
   }

   public void setScriptDao(ScriptDao scriptDao)
   {
      this.scriptDao = scriptDao;
   }

   public ScriptDao getScriptDao()
   {
      return scriptDao;
   }

   public void setScriptManager(ScriptManager scriptManager)
   {
      this.scriptManager = scriptManager;
   }

   public void setNotificationWorkPoolDescriptor(WorkPoolDescriptor notificationWorkPoolDescriptor)
   {
      this.notificationWorkPoolDescriptor = notificationWorkPoolDescriptor;
   }

   public void setRegistrationWorkPoolDescriptor(WorkPoolDescriptor registrationWorkPoolDescriptor)
   {
      this.registrationWorkPoolDescriptor = registrationWorkPoolDescriptor;
   }

   protected ClassMappings getOenClassMappings()
   {
      return oenClassMappings;
   }

   public void setOenClassMappings(ClassMappings classMappings)
   {
      this.oenClassMappings = classMappings;
   }

   protected OenPluginRegistry getOenPluginRegistry()
   {
      return oenPluginRegistry;
   }

   public void setOenPluginRegistry(OenPluginRegistry oenPluginRegistry)
   {
      this.oenPluginRegistry = oenPluginRegistry;
   }

   protected QueueListenerDao<?> getQueueListenerDao()
   {
      return queueListenerDao;
   }

   protected QueueEntryDao<?> getQueueEntryDao()
   {
      return queueEntryDao;
   }

   protected RemotingManager getRemotingManager()
   {
      return remotingManager;
   }

   protected EndpointDao getEndpointDao()
   {
      return endpointDao;
   }

   @Override
   public boolean isStarted()
   {
      return isStarted;
   }

   public void setJmxConnectionTimeOut(long milliSeconds)
   {
      jmxConnectionTimeOut = milliSeconds;
   }

   public long getjmxConnectionTimeOut()
   {
      return jmxConnectionTimeOut;
   }

   public OenContextDao getOenContextDao()
   {
      return oenContextDao;
   }

   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   protected OenPortScanner getOenPortScanner()
   {
      return oenPortScanner;
   }

   public void setOenPortScanner(OenPortScanner oenPortScanner)
   {
      this.oenPortScanner = oenPortScanner;
   }

   public MsgviewAccess getOenMsgviewAccess() {
      return oenMsgviewAccess;
   }

   public void setOenMsgviewAccess(MsgviewAccess oenMsgviewAccess) {
      this.oenMsgviewAccess = oenMsgviewAccess;
   }
}
