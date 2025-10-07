package com.cerner.fsi.oen.osgi.launcher;

import java.io.File;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;

import org.apache.commons.lang.StringUtils;
import org.eclipse.core.runtime.adaptor.EclipseStarter;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleEvent;
import org.osgi.framework.BundleException;
import org.osgi.framework.BundleListener;
import org.osgi.framework.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.common.net.NetUtils;
import com.cerner.fsi.oen.common.util.PropertiesUtil;
import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry;
import com.cerner.fsi.oen.osgi.compat.lifecycle.OenOsgiLifecycleListenerRegistry.OenOsgiLifecycle;
import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventBroadcaster;
import com.cerner.fsi.oen.osgi.compat.plugin.PluginEventListener;
import com.cerner.fsi.oen.osgi.launcher.i18n.OenOsgiLauncherI18n;
import com.cerner.fsi.oen.osgi.launcher.util.LauncherUtils;

public class OenOsgiLauncher
{
   public enum LaunchPhase
   {
      UNINITIALIZED(-1),
      LOAD(0),
      BOOTSTRAP(1),
      // OSGi start levels could enable additional levels around the "bootstrap" and "startup"
      // phases in the future. These "phases" are just a degenerate form of the same concept as
      // system init levels.
      STARTUP(5),
      SHUTDOWN(9);

      int phase;

      LaunchPhase(int phase)
      {
         this.phase = phase;
      }
   }

   private static final Logger log = LoggerFactory.getLogger(OenOsgiLauncher.class);

   public static final String OEN_PREFIX = "oen.";

   public static final String DEFAULT_SETUP_FILE_PATH = "oen-setup.properties";

   public static final String DEFAULT_PLUGINS_PATH = "plugins";

   public static final String DEFAULT_FRAMEWORK_PATH = "plugins" + File.separator + "framework";

   public static final String DEFAULT_CONFIGURATION_PATH = "config";

   public static final String DEFAULT_SHARED_CONFIGURATION_PATH = DEFAULT_CONFIGURATION_PATH;

   public static final String DEFAULT_INSTANCE_PATH = "@none";

   public static final String DEFAULT_FRAMEWORK_ARTIFACT = "org.eclipse.osgi";

   public static final String PROP_OEN_COMSERVER_CONTEXT_NAME = "oen.comserver.context.name";

   public static final String PROP_OEN_COMSERVER_JMX_SERVICE_URL = "oen.comserver.jmx.service_url";

   public static final String PROP_OEN_COMSERVER_CONTROLLER_JMX_SERVICE_URL = "oen.comserver.jmx.controller.service_url";

   public static final String PROP_OEN_CONTROLLER_JMX_SERVICE_URL = "oen.controller.jmx.service_url";

   public static final String PROP_OEN_REMOTE_RMI_PORT = "oen.remote.rmi.port";

   public static final String PROP_OEN_REMOTE_DISCOVERY_RMI_HOST = "oen.remote.discovery.rmi.host";

   public static final String PROP_OEN_REMOTE_DISCOVERY_RMI_PORT = "oen.remote.discovery.rmi.port";

   public static final String PROP_OSGI_INSTALL_AREA = "osgi.install.area";

   public static final String PROP_OSGI_CONFIGURATION_AREA = "osgi.configuration.area";

   public static final String PROP_OSGI_SHARED_CONFIGURATION_AREA = "osgi.sharedConfiguration.area";

   public static final String PROP_OSGI_USER_AREA = "osgi.user.area";

   public static final String PROP_OSGI_INSTANCE_AREA = "osgi.instance.area";

   public static final String PROP_OSGI_FRAMEWORK = "osgi.framework";

   public static final String PROP_OSGI_FRAMEWORK_SYSTEM_PACKAGES_EXTRA = "org.osgi.framework.system.packages.extra";

   public static final String PROP_OSGI_JAVA_PROFILE = "osgi.java.profile";

   public static final String PROP_OSGI_CLEAN = "osgi.clean";
   
   public static final String DEFAULT_JAVA_PROFILE = "oen-1.0.profile";

   private final Properties launcherProperties = new Properties();

   private BundleContext systemBundleContext;

   private final List<Bundle> bundles = new LinkedList<Bundle>();

   private final Map<Integer, List<BundleEventListener>> bundleEventListeners = new HashMap<Integer, List<BundleEventListener>>();

   private final List<PluginEventListener> pluginEventListeners = new LinkedList<PluginEventListener>();

   private String setupFilePath = DEFAULT_SETUP_FILE_PATH;

   private final List<String> pluginsPaths = new LinkedList<String>(Collections.singletonList(DEFAULT_PLUGINS_PATH));

   private String frameworkPath = DEFAULT_FRAMEWORK_PATH;

   private final String frameworkArtifact = DEFAULT_FRAMEWORK_ARTIFACT;

   private String configurationPath = DEFAULT_CONFIGURATION_PATH;

   private String sharedConfigurationPath = DEFAULT_SHARED_CONFIGURATION_PATH;

   private String instancePath = DEFAULT_INSTANCE_PATH;

   private final List<String> systemPackagesExtra = new LinkedList<String>();

   private String serverName;

   private int remotePort;

   private URI serviceUrl;

   private String remoteDiscoveryHost;

   private int remoteDiscoveryPort;

   private URI controllerServiceUrl;

   private ServerType serverType;

   private String propertiesNamespace;

   private final String canonicalLocalHost;

   private LaunchPhase launchPhase = LaunchPhase.UNINITIALIZED;

   public static enum ServerType
   {
      COMSERVER,
      CONTROLLER;
   }

   public OenOsgiLauncher(String serverName, String remotePortString, String serviceUrlString, String serverTypeString)
   {
      try
      {
         canonicalLocalHost = InetAddress.getLocalHost().getCanonicalHostName();
      }
      catch (UnknownHostException e)
      {
         throw new RuntimeException(e);
      }

      int remotePort;
      URI serviceUrl;
      ServerType serverType;

      serverTypeString = StringUtils.trim(serverTypeString);
      remotePortString = StringUtils.trim(remotePortString);
      serviceUrlString = StringUtils.trim(serviceUrlString);

      serverType = LauncherUtils.determineServerType(serverTypeString);

      try
      {
         remotePort = StringUtils.isBlank(remotePortString) ? 0 : Integer.valueOf(remotePortString);
      }
      catch (NumberFormatException nfe)
      {
         throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.remotePortRequired", nfe));
      }

      serviceUrl = StringUtils.isBlank(serviceUrlString) ? null : URI.create(serviceUrlString);

      // Required args
      if (StringUtils.isBlank(serverName))
      {
         throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.serverNameRequired"));
      }

      this.serverName = serverName;
      this.remotePort = remotePort;
      this.serviceUrl = serviceUrl;
      this.serverType = serverType;
   }

   public void launch(boolean console)
   {
      load(console);
      bootstrap();
      start();
   }

   public void load(boolean console)
   {
      if (isCurrentLaunchPhase(LaunchPhase.LOAD) || isLaunchPhaseComplete(LaunchPhase.LOAD))
      {
         return;
      }

      launchPhase = LaunchPhase.LOAD;

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.load"));
      }

      Properties properties = new Properties();

      Properties setupProperties = loadSetupProperties();

      // Merge setup file properties with empty.
      PropertiesUtil.mergeProperties(properties, setupProperties);

      // Merge setup file properties with launcher properties. Setup file properties take
      // precedence.
      PropertiesUtil.mergeProperties(properties, getLauncherProperties());

      // First determine ports.
      initRemotePortProperty(properties);
      initDiscoveryRemoteProperties(properties);

      // May derive urls from ports.
      initServiceUrlProperty(properties);
      initControllerServiceUrlProperty(properties);

      // May also derive ports from urls.
      initRemotePortProperty(properties);
      initDiscoveryRemoteProperties(properties);

      // Massage hosts used for binding into standard form.
      canonicalizeHosts(properties);

      switch (serverType)
      {
         case COMSERVER:

            properties.setProperty(PROP_OEN_COMSERVER_CONTEXT_NAME, serverName);
            properties.setProperty(PROP_OEN_COMSERVER_CONTROLLER_JMX_SERVICE_URL, controllerServiceUrl.toString());

            break;

         case CONTROLLER:

            // A controller must have equal remote port and remote discovery port values.
            if (remotePort > 0 && remoteDiscoveryPort > 0 && remotePort != remoteDiscoveryPort)
            {
               throw new IllegalStateException(OenOsgiLauncherI18n.get("oen.launcher.err.remotePortDiscoveryPortMismatch",
                     remotePort, remoteDiscoveryPort));
            }

            break;
      }

      // Trim all properties except for system properties.
      properties = PropertiesUtil.trimProperties(properties);

      initSystemProperties(properties);

      loadPlatform(console);

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.load.complete"));
      }
   }

   public void bootstrap()
   {
      if (isCurrentLaunchPhase(LaunchPhase.BOOTSTRAP) || isLaunchPhaseComplete(LaunchPhase.BOOTSTRAP))
      {
         return;
      }

      load(false);

      launchPhase = LaunchPhase.BOOTSTRAP;

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.bootstrap"));
      }

      startBundles();

      // Require a listener to hook into the after STARTUP phase, wait for up to 5 minutes.
      OenOsgiLifecycleListenerRegistry.get().setListenerRequired(OenOsgiLifecycle.STARTUP, 5 * 60 * 1000);

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.bootstrap.complete"));
      }
   }

   public void start()
   {
      if (isCurrentLaunchPhase(LaunchPhase.STARTUP) || isLaunchPhaseComplete(LaunchPhase.STARTUP))
      {
         return;
      }

      bootstrap();

      launchPhase = LaunchPhase.STARTUP;

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.startup"));
      }

      // Bundles with higher start levels than what is implied by the platform bootstrapping "start
      // level" could go here eventually.
      // For now, without bundle start levels, the logically higher start level is simulated by
      // calling "registered startup hooks" in the OSGi lifecycle listener registry.
      // Primarily, this is used to separate out initializing the platform with starting up the
      // actual Open Engine biz components (Comserver, ComChannels) hosted by the platform, at this
      // time.

      // Trigger registered startup hooks after actual OSGi bootstrap/startup.
      OenOsgiLifecycleListenerRegistry.get().notifyAfterStartup();

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.startup.complete"));
      }
   }

   public void shutdown()
   {
      launchPhase = LaunchPhase.SHUTDOWN;

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.shutdown"));
      }

      // Trigger registered shutdown hooks before actual OSGi shutdown.
      OenOsgiLifecycleListenerRegistry.get().notifyBeforeShutdown();

      try
      {
         EclipseStarter.shutdown();
      }
      catch (Exception e)
      {
         e.printStackTrace();

         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }

      if (log.isInfoEnabled())
      {
         log.info(OenOsgiLauncherI18n.get("oen.launcher.shutdown.complete"));
      }
   }

   private Properties loadSetupProperties()
   {
      final Properties props = PropertiesUtil.loadProperties(getClass().getClassLoader(), setupFilePath, log);

      final String propertiesNamespace = this.propertiesNamespace != null ? this.propertiesNamespace.trim() : null;

      if (propertiesNamespace != null && propertiesNamespace.length() > 0)
      {
         for (Entry<Object, Object> propEntry : new HashSet<Entry<Object, Object>>(props.entrySet()))
         {
            String key = (String) propEntry.getKey();
            String value = (String) propEntry.getValue();

            // If the key has a prefix of "oen.{namespace}.", then copy the property value to
            // another key with the "oen." prefix.
            // If a property with the new, namespace-removed key already exists, it will be
            // overwritten.
            String nsPrefix = OEN_PREFIX + propertiesNamespace + ".";
            if (key.startsWith(nsPrefix))
            {
               String newKey = key.replaceFirst(nsPrefix, OEN_PREFIX);
               props.setProperty(newKey, value);
            }
         }
      }

      return props;
   }

   private void initRemotePortProperty(Properties properties)
   {
      int remotePort = 0;
      try
      {
         remotePort = Integer.valueOf(properties.getProperty(PROP_OEN_REMOTE_RMI_PORT));
      }
      catch (NumberFormatException e)
      {
      }

      if (remotePort <= 0)
      {
         if (this.remotePort <= 0)
         {
            // May derive remote port from the service url.
            if (this.serviceUrl != null)
            {
               this.remotePort = JmxUtils.getServiceUrlPort(this.serviceUrl.toString());
            }
         }
      }
      else
      {
         if (this.remotePort > 0)
         {
            if (remotePort != this.remotePort)
            {
               throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.remotePortMismatch", remotePort,
                     this.remotePort));
            }
         }
         else
         {
            this.remotePort = remotePort;
         }
      }

      properties.setProperty(PROP_OEN_REMOTE_RMI_PORT, String.valueOf(this.remotePort));
   }

   private void initServiceUrlProperty(Properties properties)
   {
      if (ServerType.CONTROLLER == serverType)
      {
         initControllerServiceUrlProperty(properties);
         this.serviceUrl = this.controllerServiceUrl;
      }
      else
      {
         final String serviceUrlProp = properties.getProperty(PROP_OEN_COMSERVER_JMX_SERVICE_URL);

         if (StringUtils.isBlank(serviceUrlProp))
         {
            if (this.serviceUrl == null)
            {
               // May derive service url from remote port.
               if (this.remotePort > 0)
               {
                  String derivedServiceUrl = LauncherUtils.buildServiceUrl(serverType.name(), canonicalLocalHost, this.remotePort);

                  properties.setProperty(PROP_OEN_COMSERVER_JMX_SERVICE_URL, derivedServiceUrl);
                  this.serviceUrl = URI.create(derivedServiceUrl);
               }
            }
         }
         else
         {
            URI serviceUrl = URI.create(serviceUrlProp);

            if (this.serviceUrl != null)
            {
               if (!JmxUtils.isEqualServiceUrls(this.serviceUrl.toString(), serviceUrl.toString()))
               {
                  throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.serviceUrlMismatch", serviceUrl,
                        this.serviceUrl));
               }
            }
            else
            {
               this.serviceUrl = serviceUrl;
            }
         }
      }

      properties.setProperty(PROP_OEN_COMSERVER_JMX_SERVICE_URL, this.serviceUrl != null ? this.serviceUrl.toString()
            : LauncherUtils.buildServiceUrl(serverType.name(), canonicalLocalHost, 0));
   }

   private void initDiscoveryRemoteProperties(Properties properties)
   {
      final String remoteDiscoveryHostProp = properties.getProperty(PROP_OEN_REMOTE_DISCOVERY_RMI_HOST);

      if (JmxUtils.isBlankHost(remoteDiscoveryHostProp))
      {
         if (this.remoteDiscoveryHost == null)
         {
            // May derive remote discovery host from controller service url.
            if (this.controllerServiceUrl != null)
            {
               this.remoteDiscoveryHost = JmxUtils.getServiceUrlHost(this.controllerServiceUrl.toString());
            }

            // If the serverType is controller, remote discovery host may be defaulted to the local
            // host.
            if (JmxUtils.isBlankHost(this.remoteDiscoveryHost) && ServerType.CONTROLLER == serverType)
            {
               this.remoteDiscoveryHost = canonicalLocalHost;
            }
         }
      }
      else
      {
         if (this.remoteDiscoveryHost != null)
         {
            if (!remoteDiscoveryHostProp.equals(this.remoteDiscoveryHost))
            {
               throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.remoteDiscoveryHostMismatch",
                     remoteDiscoveryHostProp, this.remoteDiscoveryHost));
            }
         }
         else
         {
            this.remoteDiscoveryHost = remoteDiscoveryHostProp;
         }
      }

      properties.setProperty(PROP_OEN_REMOTE_DISCOVERY_RMI_HOST, this.remoteDiscoveryHost != null ? this.remoteDiscoveryHost
            : canonicalLocalHost);

      int remoteDiscoveryPort = 0;
      try
      {
         remoteDiscoveryPort = Integer.valueOf(properties.getProperty(PROP_OEN_REMOTE_DISCOVERY_RMI_PORT));
      }
      catch (NumberFormatException e)
      {
      }

      if (remoteDiscoveryPort <= 0)
      {
         if (this.remoteDiscoveryPort <= 0)
         {
            // If the serverType is controller, remote discovery port may be the same as remote
            // port (and by default, as this the archetypal case).
            if (ServerType.CONTROLLER == serverType && this.remotePort > 0)
            {
               this.remoteDiscoveryPort = this.remotePort;
            }
            // May derive remote discovery port from controller service url.
            else if (this.controllerServiceUrl != null)
            {
               this.remoteDiscoveryPort = JmxUtils.getServiceUrlPort(this.controllerServiceUrl.toString());
            }
         }
      }
      else
      {
         if (this.remoteDiscoveryPort > 0)
         {
            if (remoteDiscoveryPort != this.remoteDiscoveryPort)
            {
               throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.remoteDiscoveryPortMismatch",
                     remoteDiscoveryPort, this.remoteDiscoveryPort));
            }
         }
         else
         {
            this.remoteDiscoveryPort = remoteDiscoveryPort;
         }
      }

      properties.setProperty(PROP_OEN_REMOTE_DISCOVERY_RMI_PORT, String.valueOf(this.remoteDiscoveryPort));
   }

   private void initControllerServiceUrlProperty(Properties properties)
   {
      final String controllerServiceUrlPropName = ServerType.COMSERVER == serverType ? PROP_OEN_COMSERVER_CONTROLLER_JMX_SERVICE_URL
            : PROP_OEN_CONTROLLER_JMX_SERVICE_URL;

      final String controllerServiceUrlProp = properties.getProperty(controllerServiceUrlPropName);

      if (JmxUtils.isBlankServiceUrl(controllerServiceUrlProp))
      {
         if (this.controllerServiceUrl == null)
         {
            // Set to the same URL that comservers are using to communicate to the controller.
            final String comserverControllerServiceUrlProp = properties.getProperty(PROP_OEN_COMSERVER_CONTROLLER_JMX_SERVICE_URL);

            if (!JmxUtils.isBlankServiceUrl(comserverControllerServiceUrlProp))
            {
               this.controllerServiceUrl = URI.create(comserverControllerServiceUrlProp);
            }
            // May derive controller service url from remote discovery host and port.
            // The port can be dynamically determined for the controller service URL (so port of 0
            // is valid here). If discovery host is unknown, use the wildcard address, and it is up
            // to the RMI client socket implementation to determine a lookup method for a wildcard
            // host on the client-side.
            else
            {
               String derivedControllerServiceUrl = LauncherUtils.buildServiceUrl(ServerType.CONTROLLER.name(),
                     JmxUtils.isBlankHost(this.remoteDiscoveryHost) ? "0.0.0.0" : this.remoteDiscoveryHost,
                     this.remoteDiscoveryPort);

               this.controllerServiceUrl = URI.create(derivedControllerServiceUrl);
            }
         }
      }
      else
      {
         URI controllerServiceUrl = URI.create(controllerServiceUrlProp);

         if (this.controllerServiceUrl != null)
         {
            if (!JmxUtils.isEqualServiceUrls(this.controllerServiceUrl.toString(), controllerServiceUrl.toString()))
            {
               throw new IllegalArgumentException(OenOsgiLauncherI18n.get("oen.launcher.err.controllerServiceUrlMismatch",
                     controllerServiceUrl, this.controllerServiceUrl));
            }
         }
         else
         {
            this.controllerServiceUrl = controllerServiceUrl;
         }
      }

      properties.setProperty(controllerServiceUrlPropName, this.controllerServiceUrl != null ? this.controllerServiceUrl.toString()
            : LauncherUtils.buildServiceUrl(serverType.name(), "0.0.0.0", 0));
   }

   /**
    * Initialize System Properties. The passed properties, as well as the launcher's OSGi
    * properties, will be set on the System properties.
    * 
    * @param properties
    *           Properties to be merged with System properties. System properties already set take
    *           precedence and cannot be overwritten.
    */
   private void initSystemProperties(Properties properties)
   {
      final Properties systemProperties = System.getProperties();
      
      // Merge system properties with all other properties. System properties take precedence.
      PropertiesUtil.mergeProperties(systemProperties, properties);

      if (systemProperties.getProperty(PROP_OSGI_INSTALL_AREA) == null)
      {
         systemProperties.setProperty(PROP_OSGI_INSTALL_AREA, frameworkPath);
      }

      if (systemProperties.getProperty(PROP_OSGI_INSTANCE_AREA) == null)
      {
         systemProperties.setProperty(PROP_OSGI_INSTANCE_AREA, instancePath);
      }

      if (systemProperties.getProperty(PROP_OSGI_CONFIGURATION_AREA) == null)
      {
         systemProperties.setProperty(PROP_OSGI_CONFIGURATION_AREA, configurationPath);
      }

      if (systemProperties.getProperty(PROP_OSGI_SHARED_CONFIGURATION_AREA) == null)
      {
         systemProperties.setProperty(PROP_OSGI_SHARED_CONFIGURATION_AREA, sharedConfigurationPath);
      }

      if (systemProperties.getProperty(PROP_OSGI_FRAMEWORK) == null)
      {
         systemProperties.setProperty(PROP_OSGI_FRAMEWORK, getOsgiFrameworkUrl());
      }

      if (systemProperties.getProperty(PROP_OSGI_FRAMEWORK_SYSTEM_PACKAGES_EXTRA) == null)
      {
         systemProperties.setProperty(PROP_OSGI_FRAMEWORK_SYSTEM_PACKAGES_EXTRA, getSystemPackagesExtraProperty());
      }

      if (systemProperties.getProperty(PROP_OSGI_JAVA_PROFILE) == null)
      {
         systemProperties.setProperty(PROP_OSGI_JAVA_PROFILE, DEFAULT_JAVA_PROFILE);
      }

      if (systemProperties.getProperty(PROP_OSGI_CLEAN) == null)
      {
         systemProperties.setProperty(PROP_OSGI_CLEAN, "true");
      }

      if (log.isDebugEnabled())
      {
         log.debug("System Properties: " + systemProperties.toString());
      }
   }

   private void canonicalizeHosts(Properties properties)
   {
      if (ServerType.CONTROLLER == serverType)
      {
         // Only canonicalize the discovery host for a controller since it hosts the Remote
         // Discovery services.

         String discoveryHost = properties.getProperty(PROP_OEN_REMOTE_DISCOVERY_RMI_HOST);
         discoveryHost = canonicalizeHost(discoveryHost);
         properties.setProperty(PROP_OEN_REMOTE_DISCOVERY_RMI_HOST, discoveryHost);
         this.remoteDiscoveryHost = discoveryHost;
      }

      // Normalize the service url to a standard form.

      String serviceUrlProp = ServerType.CONTROLLER == serverType ? PROP_OEN_CONTROLLER_JMX_SERVICE_URL
            : PROP_OEN_COMSERVER_JMX_SERVICE_URL;
      String serviceUrl = properties.getProperty(serviceUrlProp);
      String serviceUrlHost = JmxUtils.getServiceUrlHost(serviceUrl);
      serviceUrlHost = NetUtils.canonicalizeHost(serviceUrlHost);
      serviceUrl = LauncherUtils.buildServiceUrl(serverType.name(), serviceUrlHost,
            JmxUtils.getServiceUrlPort(serviceUrl.toString()));
      properties.setProperty(serviceUrlProp, serviceUrl);
      this.serviceUrl = URI.create(serviceUrl);
   }

   private static String canonicalizeHost(String host)
   {
      if (JmxUtils.isBlankHost(host))
      {
         throw new IllegalStateException("Host must not be blank or wildcard [" + host + "]");
      }

      if (NetUtils.isLoopbackAddress(host))
      {
         host = "localhost";
      }
      else
      {
         host = NetUtils.canonicalizeHost(host);
         if (host == null)
         {
            throw new RuntimeException("Could not canonicalize host [" + host + "]");
         }
      }

      return host;
   }

   private void loadPlatform(boolean console)
   {
      String[] eclipseArgs;
      if (console)
      {
         eclipseArgs = new String[] { "-console" };
      }
      else
      {
         eclipseArgs = new String[0];
      }

      try
      {
         systemBundleContext = EclipseStarter.startup(eclipseArgs, null);
         
         systemBundleContext.addBundleListener(new BundleListener()
         {
            @Override
            public void bundleChanged(BundleEvent bundleEvent)
            {
               int eventType = bundleEvent.getType();

               List<BundleEventListener> listeners = bundleEventListeners.get(eventType);
               if (listeners != null)
               {
                  for (BundleEventListener listener : listeners)
                  {
                     listener.onBundleEvent(bundleEvent.getBundle());
                  }
               }
            }
         });
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }

      installPluginBundles();

      PluginEventBroadcaster.getInstance().getListeners().addAll(pluginEventListeners);
   }

   private void installPluginBundles()
   {
      for (String pluginsPath : pluginsPaths)
      {
         installBundles(pluginsPath);
         installBundles(pluginsPath + File.separator + serverType.name().toLowerCase());
      }
   }

   private void installBundles(String pluginsPath)
   {
      File directory = new File(pluginsPath);

      // Find bundles
      List<File> jars = new LinkedList<File>();
      findJars(directory, jars);

      List<Bundle> installedBundles = new ArrayList<Bundle>(jars.size());

      // Install bundles
      for (File jar : jars)
      {
         System.out.println("Installing bundle from jar file " + jar.getName() + " ...");

         try
         {
            installedBundles.add(systemBundleContext.installBundle(jar.toURI().toURL().toString()));
         }
         catch (Exception e)
         {
            throw new RuntimeException(e);
         }
      }

      bundles.addAll(installedBundles);
   }

   private void startBundles()
   {
      // Divide bundles into three groups: lib, core, and plugin.

      List<Bundle> libBundles = new ArrayList<Bundle>(bundles.size());
      List<Bundle> coreBundles = new ArrayList<Bundle>(bundles.size());
      List<Bundle> pluginBundles = new ArrayList<Bundle>(bundles.size());
      for (Bundle b : bundles)
      {
         // Do not start any fragments.
         if (b.getHeaders().get(Constants.FRAGMENT_HOST) != null)
         {
            continue;
         }

         String bundleName = b.getSymbolicName();

         if (bundleName == null)
         {
            continue;
         }
         else if (bundleName.startsWith("oen-plugin-"))
         {
            pluginBundles.add(b);
         }
         else if (bundleName.startsWith("oen-"))
         {
            coreBundles.add(b);
         }
         else
         {
            libBundles.add(b);
         }
      }

      System.out.println("Starting system bundle ...");
      Bundle systemBundle = systemBundleContext.getBundle();
      try
      {
         systemBundle.start();
      }
      catch (BundleException e)
      {
         System.err.println("Error starting the system bundle: " + bundleInfo(systemBundle));
         e.printStackTrace();
         throw new RuntimeException(e);
      }

      System.out.println("Starting library bundles ...");
      startBundles(libBundles);

      System.out.println("Starting core bundles ...");
      startBundles(coreBundles);

      System.out.println("Starting plugin bundles ...");
      startBundles(pluginBundles);
   }

   private void startBundles(List<Bundle> bundles)
   {
      List<Bundle> startedBundles = new LinkedList<Bundle>();

      // Start bundles
      for (Bundle b : bundles)
      {
         // Only start a bundle if it's not a fragment
         if (b.getHeaders().get(Constants.FRAGMENT_HOST) == null)
         {
            System.out.println("Starting bundle " + bundleInfo(b) + (Bundle.ACTIVE == b.getState() ? " [already active]" : "")
                  + " ...");

            try
            {
               b.start();
            }
            catch (Exception e)
            {
               System.err.println("Error starting bundle: " + bundleInfo(b));
               e.printStackTrace();
            }

            startedBundles.add(b);
         }
      }

      // Confirm each bundle has finished starting
      for (Bundle b : startedBundles)
      {
         // Second call to start returns after the bundle is active.
         try
         {
            b.start();

            if (b.getState() == Bundle.ACTIVE)
            {
               System.out.println("Bundle active: " + bundleInfo(b));
            }
            else
            {
               System.out.println("Bundle error: " + bundleInfo(b));
               System.err.println("Bundle error: " + bundleInfo(b));
            }
         }
         catch (Exception e)
         {
            System.err.println("Error starting bundle: " + bundleInfo(b));
            e.printStackTrace();
         }
      }

   }

   private static String bundleInfo(Bundle b)
   {
      return b.getSymbolicName() + "[" + b.getVersion() + "]" + " @ " + b.getLocation();
   }

   private String getOsgiFrameworkUrl()
   {
      File frameworkDirectory = new File(frameworkPath);

      URL osgiFrameworkUrl = null;

      for (File file : frameworkDirectory.listFiles())
      {
         String fileString = file.getName();

         if (fileString.startsWith(frameworkArtifact) && fileString.endsWith(".jar"))
         {
            try
            {
               osgiFrameworkUrl = new URL("file:" + file.getAbsolutePath());
            }
            catch (MalformedURLException murle)
            {
               throw new RuntimeException(murle);
            }

            break;
         }
      }

      if (osgiFrameworkUrl == null)
      {
         throw new IllegalStateException(frameworkDirectory.toString());
      }

      return osgiFrameworkUrl.toString();
   }

   private String getSystemPackagesExtraProperty()
   {
      StringBuilder systemPackagesExtraString = new StringBuilder();

      for (Iterator<String> speIt = systemPackagesExtra.iterator(); speIt.hasNext();)
      {
         String spe = speIt.next();
         systemPackagesExtraString.append(spe);
         systemPackagesExtraString.append("; version=0.0.0");
         if (speIt.hasNext())
            systemPackagesExtraString.append(", ");
      }

      return systemPackagesExtraString.toString();
   }

   private static void findJars(File dir, List<File> jars)
   {
      if (dir == null)
      {
         return;
      }

      File[] files = dir.listFiles();

      if (files == null)
      {
         return;
      }

      for (File file : files)
      {
         if (file.getName().endsWith(".jar"))
         {
            jars.add(file);
         }
      }
   }

   public Properties getLauncherProperties()
   {
      return launcherProperties;
   }

   public void setLauncherProperties(Properties launcherProperties)
   {
      this.launcherProperties.clear();

      if (launcherProperties != null)
      {
         for (Entry<Object, Object> prop : launcherProperties.entrySet())
         {
            this.launcherProperties.setProperty((String) prop.getKey(), (String) prop.getValue());
         }
      }
   }

   public String getSetupFilePath()
   {
      return setupFilePath;
   }

   public void setSetupFilePath(String setupFilePath)
   {
      this.setupFilePath = setupFilePath;
   }

   public List<String> getPluginsPaths()
   {
      return new ArrayList<String>(pluginsPaths);
   }

   public void setPluginsPaths(List<String> pluginsPaths)
   {
      this.pluginsPaths.clear();
      this.pluginsPaths.addAll(pluginsPaths);
   }

   public void setFrameworkPath(String frameworkPath)
   {
      this.frameworkPath = frameworkPath;
   }

   public void setConfigurationPath(String configurationPath)
   {
      this.configurationPath = configurationPath;
   }

   public void setSharedConfigurationPath(String sharedConfigurationPath)
   {
      this.sharedConfigurationPath = sharedConfigurationPath;
   }

   public void setInstancePath(String instancePath)
   {
      this.instancePath = instancePath;
   }

   public List<String> getSystemPackagesExtra()
   {
      return systemPackagesExtra;
   }

   public String getPropertiesNamespace()
   {
      return propertiesNamespace;
   }

   public void setPropertiesNamespace(String propertiesNamespace)
   {
      this.propertiesNamespace = propertiesNamespace;
   }

   public void setRemotePort(int remotePort)
   {
      this.remotePort = remotePort;
   }

   public int getRemotePort()
   {
      return remotePort;
   }

   public void setServiceUrl(URI serviceUrl)
   {
      this.serviceUrl = serviceUrl;
   }

   public URI getServiceUrl()
   {
      return serviceUrl;
   }

   public String getDiscoveryRemoteHost()
   {
      return remoteDiscoveryHost;
   }

   public void setDiscoveryRemoteHost(String discoveryRemoteHost)
   {
      this.remoteDiscoveryHost = discoveryRemoteHost;
   }

   public int getDiscoveryRemotePort()
   {
      return remoteDiscoveryPort;
   }

   public void setDiscoveryRemotePort(int discoveryRemotePort)
   {
      this.remoteDiscoveryPort = discoveryRemotePort;
   }

   public URI getControllerServiceUrl()
   {
      return controllerServiceUrl;
   }

   public void setControllerServiceUrl(URI controllerServiceUrl)
   {
      this.controllerServiceUrl = controllerServiceUrl;
   }

   public void registerBundleEventListener(BundleEventListener bundleEventListener)
   {
      int eventType = bundleEventListener.getBundleEventType();

      List<BundleEventListener> listeners = bundleEventListeners.get(eventType);
      if (listeners == null)
      {
         listeners = new LinkedList<BundleEventListener>();
         bundleEventListeners.put(eventType, listeners);
      }

      listeners.add(bundleEventListener);
   }

   public void unregisterBundleEventListener(BundleEventListener bundleEventListener)
   {
      int eventType = bundleEventListener.getBundleEventType();

      List<BundleEventListener> listeners = bundleEventListeners.get(eventType);
      if (listeners != null)
      {
         listeners.remove(bundleEventListener);
      }
   }

   public void registerPluginEventListener(PluginEventListener pluginEventListener)
   {
      pluginEventListeners.add(pluginEventListener);
   }

   public void unregisterPluginEventListener(PluginEventListener pluginEventListener)
   {
      pluginEventListeners.remove(pluginEventListener);
   }

   public boolean isCurrentLaunchPhase(LaunchPhase launchPhase)
   {
      return this.launchPhase == launchPhase;
   }

   public boolean isLaunchPhaseComplete(LaunchPhase launchPhase)
   {
      return this.launchPhase.phase > launchPhase.phase;
   }
}
