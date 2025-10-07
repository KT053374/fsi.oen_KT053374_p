package com.cerner.fsi.oen.millennium.ejs;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.logging.Handler;
import java.util.logging.Logger;

import javax.naming.Context;
import javax.naming.NamingException;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.xbean.spring.jndi.SpringInitialContextFactory;

import com.cerner.foundation.middleware.MLGHandler;
import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.common.net.NetUtils;
import com.cerner.fsi.oen.common.util.ObservableProperties;
import com.cerner.fsi.oen.common.util.PropertiesUtil;
import com.cerner.fsi.oen.millennium.common.jdbc.ConnectionManagerProxyDataSource;
import com.cerner.fsi.oen.millennium.ejs.client.GetServiceUriDelegate;
import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventListener;
import com.cerner.fsi.oen.osgi.launcher.OenOsgiLauncher;
import com.cerner.fsi.oen.osgi.launcher.OenOsgiLauncher.ServerType;
import com.cerner.fsi.oen.osgi.launcher.util.LauncherUtils;
import com.cerner.system.enterprise.agent.Agent;
import com.cerner.system.enterprise.client.ConnectionFactory;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.enterprise.server.Server;
import com.cerner.system.enterprise.server.ServerException;
import com.cerner.system.instrument.logging.ErrorReporter;
import com.cerner.system.instrument.logging.ErrorReporterManager;
import com.cerner.system.instrument.logging.Tracer;
import com.cerner.system.instrument.logging.TracerManager;

public class OenEjs
{
   public static final String OEN_ARGS = OenOsgiLauncher.OEN_PREFIX;

   public static final String JNDI_PREFIX = "java:comp/env/jdbc/";

   public static final String ARG_SERVER = "server";

   public static final String ARG_RMI_PORT = "rmiPort";

   public static final String ARG_JMX_SERVICE_URL = "jmxServiceUrl";

   public static final String ARG_TYPE = "type";

   public static final String ARG_CONSOLE = "console";

   public static final String ARG_WAREHOUSE_OSGI_CONFIG = "warehouseOsgiConfig";

   public static final String ARG_WORK_DIR = "workDir";

   public static final String PROPERTIES_PATH = "properties";

   public static final String FRAMEWORK_PATH = OenOsgiLauncher.DEFAULT_FRAMEWORK_PATH;

   public static final String PLUGINS_PATH = OenOsgiLauncher.DEFAULT_PLUGINS_PATH;

   public static final String SETUP_FILE_PATH = PROPERTIES_PATH + File.separator + OenOsgiLauncher.DEFAULT_SETUP_FILE_PATH;

   public static final String OSGI_CONFIG_PATH_BASE = "osgi" + File.separator + "config" + File.separator;

   public static final String OSGI_PLUGINS_PATH_BASE = "osgi" + File.separator + "plugins" + File.separator;

   public static final String PROP_OEN_MILLENNIUM_DOMAIN = "oen.millennium.domain";

   public static final String PROP_OEN_MILLENNIUM_USERNAME = "oen.millennium.username";

   public static final String PROP_OEN_MILLENNIUM_PASSWORD = "oen.millennium.password";

   public static final String PROP_OEN_MILLENNIUM_TIMEZONE = "oen.millennium.timezone";

   public static final String PROP_OEN_DAO_JDBC_JNDI_NAME = "oen.dao.jdbc.jndi.name";

   public static final String PROP_OEN_EJS_STARTUP_TIMEOUT = "oen.ejs.startup.timeout";

   public static final String PROP_OEN_EJS_STARTUP_OVERRIDE_SINGLE_INSTANCE = "oen.ejs.startup.override_single_instance";

   public static final String ENV_CER_DATA_DATA = "CER_DATA_DATA";

   public static final String OSGI_SYSTEM_PACKAGES_EXTRA_FILENAME = "oen-osgi-system-packages-extra.properties";

   public static final long DEFAULT_EJS_STARTUP_TIMEOUT = 600000; // 5 minutes

   private static final String THREAD_NAME_LAUNCHER = "oen-launch-ejs";

   private static final int SERVER_EXIT_STARTUP_ERROR = 1;

   private static final int SERVER_EXIT_INIT_PLUGIN_ERROR = 3;

   private static final Tracer TRACER = TracerManager.getManager().getTracer(OenEjs.class.getName());

   private static final ErrorReporter ERROR_REPORTER = ErrorReporterManager.getManager().getErrorReporter(OenEjs.class.getName());

   private volatile boolean started;

   private volatile boolean terminated;

   private OenOsgiLauncher launcher;

   private URI serviceUrl;

   private int remotePort;

   private final Set<Server> ejsServices = Collections.synchronizedSet(new HashSet<Server>());

   private final Set<Agent> ejsAgents = Collections.synchronizedSet(new HashSet<Agent>());

   private static final OenEjs _instance = new OenEjs();
   
   private static Map<String, String> ejsProperties;

   /**
    * Initializes the singleton <code>OenEjs</code> object instance.
    */
   private OenEjs()
   {
      super();
   }

   /**
    * Get the singleton object instance of <code>OenEjs</code>.
    * 
    * @return Singleton object instance
    */
   public static synchronized OenEjs getInstance()
   {
      return _instance;
   }

   public void start(final Map<String, String> ejsProperties)
   {
      TRACER.trace("Server properties: " + ejsProperties);
      OenEjs.ejsProperties = ejsProperties;

      synchronized (this)
      {
         if (terminated)
         {
            throw new IllegalStateException("OEN EJS bootstrapper is terminated.");
         }

         if (started)
         {
            TRACER.trace("OEN EJS bootstrapper already initialized.");
            return;
         }

         started = true;
      }

      overrideLoggingConfig();

      final Map<String, String> oenArgs = extractOenArgs(ejsProperties);

      final String domain = (String) ejsProperties.get("Cadence.Domain");
      final int serverEntryId = NumberUtils.toInt((String) ejsProperties.get("Cadence.EntryId"));

      String serverName = oenArgs.get(ARG_SERVER);
      String type = oenArgs.get(ARG_TYPE);

      // SCP 394 is the "OEN Management Server" so missing server type/name configs can be
      // defaulted.
      if (serverEntryId == 394)
      {
         if (StringUtils.isBlank(serverName))
         {
            serverName = "controller";
         }
         if (StringUtils.isBlank(type))
         {
            type = "controller";
         }
      }

      // Kill the server if it is a singleton (the Controller) and another instance exists.
      enforceSingleInstance(LauncherUtils.determineServerType(type), domain);

      String remotePort = oenArgs.get(ARG_RMI_PORT);
      String serviceUrl = oenArgs.get(ARG_JMX_SERVICE_URL);
      final boolean console = oenArgs.containsKey(ARG_CONSOLE);
      final boolean useWarehouseDirOsgiConfig = "true".equalsIgnoreCase(oenArgs.get(ARG_WAREHOUSE_OSGI_CONFIG));
      final String workDir = oenArgs.get(ARG_WORK_DIR);

      final URL classesUrl = getClassesUrl();
      final URL jarsUrl = getJarsUrl();
      final URL propertiesUrl = getPropertiesUrl();

      TRACER.trace("Jars URL: " + jarsUrl.toString());
      TRACER.trace("Properties URL: " + propertiesUrl.toString());

      final String classesPath = convertUrlToAbsolutePath(classesUrl);
      final String propertiesPath = convertUrlToAbsolutePath(propertiesUrl);
      final String jarsPath = convertUrlToAbsolutePath(jarsUrl);
      final String jarsPluginsPath = jarsPath + PLUGINS_PATH;
      final String frameworkPath = jarsPath + FRAMEWORK_PATH;
      final String sharedConfigurationPath = propertiesPath;
      final String configurationPath = (useWarehouseDirOsgiConfig ? propertiesPath : getDataDir()) + OSGI_CONFIG_PATH_BASE + domain
            + File.separator + serverEntryId;
      final String instancePath = workDir != null ? workDir : classesPath;
      final String externalPluginsPath = classesPath + OSGI_PLUGINS_PATH_BASE + domain + File.separator + serverEntryId;

      launcher = new OenOsgiLauncher(serverName, remotePort, serviceUrl, type);

      launcher.setFrameworkPath(frameworkPath);
      launcher.setSetupFilePath(SETUP_FILE_PATH);
      launcher.setPropertiesNamespace(domain);
      launcher.setSharedConfigurationPath(sharedConfigurationPath);
      launcher.setConfigurationPath(configurationPath);
      launcher.setInstancePath(instancePath);

      // Add the properties/plugins path to the front of the list of acceptable plugin paths.
      // Plugins in this directory will take precedence over the other plugin directories.
      final List<String> pluginsPaths = new LinkedList<String>();
      pluginsPaths.add(externalPluginsPath);
      pluginsPaths.add(jarsPluginsPath);
      launcher.setPluginsPaths(pluginsPaths);

      Properties launcherProperties = initLauncherProperties(ejsProperties);

      blockIllegalProperties(launcherProperties);
      blockIllegalProperties(System.getProperties());

      // Set other launcher properties, such as Millennium domain login/pass info.
      launcher.setLauncherProperties(launcherProperties);

      // Bind a Spring-based JNDI context.
      Context context = SpringInitialContextFactory.makeInitialContext();
      try
      {
         context.bind(JNDI_PREFIX + domain, new ConnectionManagerProxyDataSource(OenEjs.class, domain));
      }
      catch (NamingException e)
      {
         // Write exception to System.err and abort.
         e.printStackTrace();
         return;
      }

      launcher.getLauncherProperties().setProperty("java.naming.factory.initial",
            SpringInitialContextFactory.class.getCanonicalName());

      // Add system-enterprise-messaging to the system bundles, to avoid duplication of classes that
      // publish services in their class initialization (CountingMBean).
      Properties systemPackagesExtraProperties;
      try
      {
         systemPackagesExtraProperties = PropertiesUtil.loadProperties(getClass().getClassLoader().getResource(
               OSGI_SYSTEM_PACKAGES_EXTRA_FILENAME));

         Set<Object> systemPackagesExtraNames = systemPackagesExtraProperties.keySet();
         for (Object systemPackage : systemPackagesExtraNames)
         {
            launcher.getSystemPackagesExtra().add(String.valueOf(systemPackage));
         }
      }
      catch (IOException e)
      {
         // Write exception to System.err and abort.
         e.printStackTrace();
         return;
      }

      ServerType serverType = LauncherUtils.determineServerType(type);

      // Set a plugin event listener to activate server/agent kill switches when launching OSGi
      // fails.
      registerKillSwitches();

      launcher.load(console);

      // Global System Properties might be lazy loaded by the OSGi container during bootstrap.
      LazyLoadedProperties lazyLoadedSystemProperties = initLazyLoadedSystemProperties(serverType);

      long bootstrapStartTime = System.currentTimeMillis();

      launcher.bootstrap();

      long bootstrapStopTime = System.currentTimeMillis();
      long bootstrapTotalTime = bootstrapStopTime - bootstrapStartTime;
      long ejsStartupTimeout = getEjsStartupTimeout() - bootstrapTotalTime;

      setAfterBootstrapProperties(lazyLoadedSystemProperties, serverType, ejsStartupTimeout);

      // Start a new thread for Open Engine framework components separate from any
      // other EJS services that are being initialized in this server container. This will allow
      // other EJS services to initialize asynchronously of the core OEN services.
      new Thread(THREAD_NAME_LAUNCHER)
      {
         public void run()
         {
            try
            {
               launcher.start();
            }
            catch (Exception e)
            {
               e.printStackTrace();
               killServer(SERVER_EXIT_STARTUP_ERROR);
            }
         }
      }.start();
   }

   private Properties initLauncherProperties(Map<String, String> ejsProperties)
   {
      Properties launcherProperties = new Properties();

      String domain = (String) ejsProperties.get("Cadence.Domain");
      String username = (String) ejsProperties.get("Cadence.Username");
      String password = (String) ejsProperties.get("Cadence.Password");
      String timezone = (String) ejsProperties.get("Cadence.TimeZone");

      launcherProperties.setProperty(PROP_OEN_MILLENNIUM_DOMAIN, domain);
      launcherProperties.setProperty(PROP_OEN_MILLENNIUM_USERNAME, username);
      launcherProperties.setProperty(PROP_OEN_MILLENNIUM_PASSWORD, password);
      launcherProperties.setProperty(PROP_OEN_MILLENNIUM_TIMEZONE, timezone);

      launcherProperties.setProperty(PROP_OEN_DAO_JDBC_JNDI_NAME, domain);

      return launcherProperties;
   }

   public void terminate()
   {
      // May have already been set by killServer().
      terminated = true;

      if (launcher != null)
      {
         launcher.shutdown();
      }
   }

   public boolean isTerminated()
   {
      return terminated;
   }

   public boolean isStarted()
   {
      return started;
   }

   public void registerEjsService(Server ejsService)
   {
      if (terminated)
      {
         throw new IllegalStateException("OEN EJS bootstrapper is terminated.");
      }

      ejsServices.add(ejsService);
   }

   public void registerEjsAgent(Agent ejsAgent)
   {
      if (terminated)
      {
         throw new IllegalStateException("OEN EJS bootstrapper is terminated.");
      }

      ejsAgents.add(ejsAgent);
   }

   private static Map<String, String> extractOenArgs(Map<String, String> properties)
   {
      Map<String, String> oenArgs = new HashMap<String, String>();

      for (Entry<String, String> entry : properties.entrySet())
      {
         String key = entry.getKey();
         if (key.startsWith(OEN_ARGS))
         {
            String argKey = key.substring(OEN_ARGS.length());
            oenArgs.put(argKey, entry.getValue());
         }
      }

      return oenArgs;
   }

   private static URL getClassesUrl()
   {
      URL classesUrl = OenAgent.class.getClassLoader().getResource(".");
      if (classesUrl == null)
      {
    	  TRACER.trace("'$cer_wh/java/server_0394/classes/' directory does not exist or is not visible due to permissions.");

          String javaDir = ejsProperties.get("Cadence.JavaDir");

          try {
             return new URL("file:" + javaDir + "server_0394/classes");
          } catch (MalformedURLException e) {
             throw new RuntimeException(e);
          }
        }

      return classesUrl;
   }

   private static URL getJarsUrl()
   {
      URL classesUrl = getClassesUrl();

      // Replace 'classes' with 'jars' in the URL to get the path to the jars directory.
      String classesUrlString = ensureTrailingSeparator(classesUrl.toExternalForm());
      String jarsUrlString = classesUrlString.replace("classes", "jars");

      URL jarsUrl;
      try
      {
         jarsUrl = new URL(jarsUrlString);
      }
      catch (MalformedURLException murle)
      {
         throw new IllegalStateException(murle);
      }

      // Verify that the resource identified by the jars URL exists.
      try
      {
         jarsUrl.openStream().close();
      }
      catch (IOException e)
      {
         // Try the uppercase variation.
         jarsUrlString = jarsUrlString.replace("jars", "JARS");
         try
         {
            jarsUrl = new URL(jarsUrlString);
         }
         catch (MalformedURLException murle)
         {
            throw new IllegalStateException(murle);
         }

         // See if the uppercase variation exists.
         try
         {
            jarsUrl.openStream().close();
         }
         catch (IOException e2)
         {
            throw new IllegalStateException("Cannot find jars directory.");
         }
      }

      return jarsUrl;
   }

   private static URL getPropertiesUrl()
   {
      URL classesUrl = getClassesUrl();
      String classesUrlString = ensureTrailingSeparator(classesUrl.toExternalForm());
      String propertiesUrlString = classesUrlString + PROPERTIES_PATH + File.separator;

      URL propertiesUrl;
      try
      {
         propertiesUrl = new URL(propertiesUrlString);
      }
      catch (MalformedURLException murle)
      {
         throw new IllegalStateException(murle);
      }

      return propertiesUrl;
   }

   private static String convertUrlToAbsolutePath(URL url)
   {
      try
      {
         return new File(url.toURI()).getAbsolutePath() + File.separator;
      }
      catch (URISyntaxException e)
      {
         throw new RuntimeException(e);
      }
   }

   private static String getTempDir()
   {
      String tempDir = System.getProperty("java.io.tmpdir");
      return ensureTrailingSeparator(tempDir);
   }

   private static String getDataDir()
   {
      String dataDir = System.getenv(ENV_CER_DATA_DATA);
      return ensureTrailingSeparator(dataDir);
   }

   public int getRemotePort()
   {
      return remotePort > 0 ? remotePort : launcher.getRemotePort();
   }

   public URI getServiceUrl()
   {
      return serviceUrl != null ? serviceUrl : launcher.getServiceUrl();
   }

   private static String ensureTrailingSeparator(String path)
   {
      if (path.charAt(path.length() - 1) != File.separatorChar)
      {
         path += File.separator;
      }
      return path;
   }

   private void overrideLoggingConfig()
   {
      Logger rootLogger = Logger.getLogger("");

      // Remove MLGHandler.
      Handler[] handlers = rootLogger.getHandlers();
      for (int i = 0; i < handlers.length; ++i)
      {
         if (handlers[i] instanceof MLGHandler)
         {
            rootLogger.removeHandler(handlers[i]);
         }
      }
   }

   private void registerKillSwitches()
   {
      launcher.registerPluginEventListener(new PluginEventListener()
      {
         @Override
         public void onPluginEvent(PluginEvent event)
         {
            if (PluginEventType.INIT_FAIL == event.eventType)
            {
               killServer(SERVER_EXIT_INIT_PLUGIN_ERROR);
            }
         }
      });
   }

   private static final void blockIllegalProperties(Properties properties)
   {
      // Some system engineers have insisted on using this property as a potential workaround,
      // although it exposes potential hacking on older JVMs.
      if (properties.containsKey("sun.security.ssl.allowUnsafeRenegotiation"))
      {
         System.err.println("Attempted to use illegal property: 'sun.security.ssl.allowUnsafeRenegotiation'. Will not allow; disabling.");
         properties.setProperty("sun.security.ssl.allowUnsafeRenegotiation", String.valueOf(false));
      }
   }

   private void killServer(int errorCode)
   {
      terminated = true;

      final Set<Server> ejsServices = new HashSet<Server>(this.ejsServices);
      final Set<Agent> ejsAgents = new HashSet<Agent>(this.ejsAgents);

      for (Server server : ejsServices)
      {
         try
         {
            server.shutdown();
         }
         catch (ServerException e)
         {
            ERROR_REPORTER.report("", e);
         }
      }

      for (Agent agent : ejsAgents)
      {
         try
         {
            agent.terminate();
         }
         catch (RuntimeException e)
         {
            ERROR_REPORTER.report("", e);
         }
      }

      Runtime.getRuntime().exit(errorCode);
   }

   private LazyLoadedProperties initLazyLoadedSystemProperties(ServerType serverType)
   {
      LazyLoadedProperties lazyLoadedSystemProperties = new LazyLoadedProperties(System.getProperties());

      int remotePort = getRemotePort();
      if (!NetUtils.isValuedPort(remotePort))
      {
         lazyLoadedSystemProperties.flagLazyLoaded(OenOsgiLauncher.PROP_OEN_REMOTE_RMI_PORT);
      }

      final String serviceUrlPropName = ServerType.CONTROLLER.equals(serverType) ? OenOsgiLauncher.PROP_OEN_CONTROLLER_JMX_SERVICE_URL
            : OenOsgiLauncher.PROP_OEN_COMSERVER_JMX_SERVICE_URL;

      URI serviceUrl = getServiceUrl();
      if (serviceUrl == null || JmxUtils.isIncompleteServiceUrl(serviceUrl.toString()))
      {
         lazyLoadedSystemProperties.flagLazyLoaded(serviceUrlPropName);
      }

      System.setProperties(lazyLoadedSystemProperties);

      return lazyLoadedSystemProperties;
   }

   private void setAfterBootstrapProperties(LazyLoadedProperties lazyLoadedSystemProperties, ServerType serverType, long timeout)
   {
      Properties afterBootstrapProperties = lazyLoadedSystemProperties.waitForProperties(timeout);

      int remotePort = getRemotePort();

      if (!NetUtils.isValuedPort(remotePort))
      {
         int afterBootstrapRemotePort = NumberUtils.toInt((String) afterBootstrapProperties.get(OenOsgiLauncher.PROP_OEN_REMOTE_RMI_PORT));

         if (!NetUtils.isValuedPort(afterBootstrapRemotePort))
         {
            throw new IllegalStateException(afterBootstrapRemotePort + " is not a valid remote port.");
         }

         this.remotePort = afterBootstrapRemotePort;
      }

      URI serviceUrl = getServiceUrl();
      if (serviceUrl == null || JmxUtils.isIncompleteServiceUrl(serviceUrl.toString()))
      {
         final String serviceUrlPropName = ServerType.CONTROLLER.equals(serverType) ? OenOsgiLauncher.PROP_OEN_CONTROLLER_JMX_SERVICE_URL
               : OenOsgiLauncher.PROP_OEN_COMSERVER_JMX_SERVICE_URL;

         String afterBootstrapServiceUrl = (String) afterBootstrapProperties.get(serviceUrlPropName);
         try
         {
            this.serviceUrl = new URI(afterBootstrapServiceUrl);
         }
         catch (URISyntaxException e)
         {
            throw new IllegalStateException(afterBootstrapServiceUrl + " is not a valid service url.");
         }
      }
   }

   private long getEjsStartupTimeout()
   {
      long ejsStartupTimeout = DEFAULT_EJS_STARTUP_TIMEOUT;
      try
      {
         ejsStartupTimeout = Long.valueOf(System.getProperty(PROP_OEN_EJS_STARTUP_TIMEOUT));
      }
      catch (NumberFormatException e)
      {
      }
      return ejsStartupTimeout;
   }

   @SuppressWarnings("unchecked")
   private void enforceSingleInstance(ServerType serverType, String domain)
   {
      if (!ServerType.CONTROLLER.equals(serverType))
      {
         return;
      }

      boolean overrideSingleInstance = "true".equalsIgnoreCase(System.getProperty(PROP_OEN_EJS_STARTUP_OVERRIDE_SINGLE_INSTANCE));
      if (overrideSingleInstance)
      {
         return;
      }

      try
      {
         ConnectionFactory.getInstance()
               .getConnection(domain)
               .getServiceCall(GetServiceUriDelegate.REQUEST_NUMBER, new GetServiceUriDelegate())
               .call();

         // Can successfully call another OenControl so kill.
         killServer(0);
      }
      catch (DomainCallException e)
      {
      }
   }

   @SuppressWarnings("serial")
   private static class LazyLoadedProperties extends ObservableProperties
   {
      private final Map<String, CountDownLatch> lazyLoadedPropertiesLatches = new ConcurrentHashMap<String, CountDownLatch>();

      public LazyLoadedProperties(Properties defaultProperties)
      {
         super(defaultProperties);
         putAll(defaultProperties);

         addPropertyChangeListener(new PropertyChangeListener()
         {
            @Override
            public void propertyChange(PropertyChangeEvent evt)
            {
               String propName = evt.getPropertyName();

               CountDownLatch countDownLatch = lazyLoadedPropertiesLatches.get(propName);
               if (countDownLatch != null)
               {
                  TRACER.trace("Property [" + evt.getPropertyName() + "] set to [" + evt.getNewValue() + "]");

                  countDownLatch.countDown();
               }
            }
         });
      }

      public void flagLazyLoaded(String propName)
      {
         lazyLoadedPropertiesLatches.put(propName, new CountDownLatch(1));
      }

      public Properties waitForProperties(long timeout)
      {
         final Properties properties = new Properties();
         final String[] propertyNames = lazyLoadedPropertiesLatches.keySet().toArray(new String[0]);

         for (String propName : propertyNames)
         {
            timeout = timeout > 0 ? timeout : 0;

            CountDownLatch countDownLatch = lazyLoadedPropertiesLatches.get(propName);
            if (countDownLatch == null)
            {
               throw new IllegalArgumentException(propName + " does not identify a lazy-loaded property.");
            }

            final long startWaitTime = System.currentTimeMillis();

            try
            {
               countDownLatch.await(timeout, TimeUnit.MILLISECONDS);
            }
            catch (InterruptedException e)
            {
               throw new RuntimeException(e);
            }

            final long stopWaitTime = System.currentTimeMillis();

            timeout -= (stopWaitTime - startWaitTime);

            properties.put(propName, getProperty(propName));
         }

         return properties;
      }
   }
}