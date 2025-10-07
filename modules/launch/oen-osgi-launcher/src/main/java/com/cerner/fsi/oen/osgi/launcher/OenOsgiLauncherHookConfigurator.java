package com.cerner.fsi.oen.osgi.launcher;

import java.io.FileNotFoundException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Properties;

import org.eclipse.osgi.internal.hookregistry.HookConfigurator;
import org.eclipse.osgi.internal.hookregistry.HookRegistry;
import org.eclipse.osgi.storage.BundleInfo.Generation;
import org.eclipse.osgi.storage.bundlefile.BundleEntry;
import org.eclipse.osgi.internal.loader.BundleLoader;
import org.eclipse.osgi.internal.loader.ModuleClassLoader;
import org.eclipse.osgi.internal.loader.classpath.ClasspathEntry;
import org.eclipse.osgi.internal.loader.classpath.ClasspathManager;
import org.eclipse.osgi.internal.framework.EquinoxConfiguration;
import org.eclipse.osgi.internal.hookregistry.ClassLoaderHook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.PropertiesUtil;

public class OenOsgiLauncherHookConfigurator implements HookConfigurator
{
   @Override
   public void addHooks(HookRegistry hookRegistry)
   {
      hookRegistry.addClassLoaderHook(new OenOsgiClassLoaderDelegateHook());
      hookRegistry.addClassLoaderHook(new OenOsgiClassLoadingHook());
   }

   @SuppressWarnings("rawtypes")
   private static class OenOsgiClassLoaderDelegateHook extends ClassLoaderHook
   {
      private static final Logger log = LoggerFactory.getLogger(OenOsgiClassLoaderDelegateHook.class);

      private static final String overrideClassesPropertyFile = "oen-osgi-override-classes.properties";

      private static final String fallbackClassesPropertyFile = "oen-osgi-fallback-classes.properties";

      private static final Properties overrideClassesProperties;

      private static final Properties fallbackClassesProperties;

      private static final ClassLoader hookClassLoader;

      static
      {
         hookClassLoader = Thread.currentThread().getContextClassLoader();

         overrideClassesProperties = PropertiesUtil.loadProperties(hookClassLoader, overrideClassesPropertyFile, log);
         fallbackClassesProperties = PropertiesUtil.loadProperties(hookClassLoader, fallbackClassesPropertyFile, log);
      }

      @Override
      public Class<?> preFindClass(String name, ModuleClassLoader classLoader) throws ClassNotFoundException
      {
         Class<?> overrideClass = null;

         String overrideName = getEnclosingClassName(name);

         if (overrideClassesProperties.containsKey(overrideName))
         {
            overrideClass = hookClassLoader.loadClass(name);
         }

         return overrideClass;
      }

      @Override
      public Class<?> postFindClass(String name, ModuleClassLoader classLoader) throws ClassNotFoundException
      {
         Class<?> fallbackClass = null;

         String fallbackName = getEnclosingClassName(name);

         if (fallbackClassesProperties.containsKey(fallbackName))
         {
            fallbackClass = hookClassLoader.loadClass(name);
         }

         return fallbackClass;
      }

      private static String getEnclosingClassName(String className)
      {
         String enclosingClassName;

         int dollarIdx = className.indexOf('$');
         if (dollarIdx > -1)
         {
            enclosingClassName = className.substring(0, dollarIdx);
         }
         else
         {
            enclosingClassName = className;
         }

         return enclosingClassName;
      }

      @Override
      public URL preFindResource(String name, ModuleClassLoader classLoader) throws FileNotFoundException
      {
         return null;
      }

      @Override
      public URL postFindResource(String name, ModuleClassLoader classLoader) throws FileNotFoundException
      {
         return null;
      }

      @Override
      public Enumeration<URL> preFindResources(String name, ModuleClassLoader classLoader) throws FileNotFoundException
      {
         return null;
      }

      @Override
      public Enumeration<URL> postFindResources(String name, ModuleClassLoader classLoader)
            throws FileNotFoundException
      {
         return null;
      }

      @Override
      public String preFindLibrary(String name, ModuleClassLoader classLoader) throws FileNotFoundException
      {
         return null;
      }

      @Override
      public String postFindLibrary(String name, ModuleClassLoader classLoader)
      {
         return null;
      }

   }

   @SuppressWarnings("rawtypes")
   public static class OenOsgiClassLoadingHook extends ClassLoaderHook
   {
      private static final ClassLoader hookClassLoader;

      static
      {
         hookClassLoader = Thread.currentThread().getContextClassLoader();
      }

      @Override
      public byte[] processClass(String name, byte[] classbytes, ClasspathEntry classpathEntry, BundleEntry entry,
            ClasspathManager manager)
      {
         return null;
      }

      @Override
      public boolean addClassPathEntry(ArrayList cpEntries, String cp, ClasspathManager hostmanager, Generation sourceGeneration)
      {
         return false;
      }

      @Override
      public String findLocalLibrary(Generation generation, String libName)
      {
         return null;
      }

      @Override
      public ClassLoader getModuleClassLoaderParent(EquinoxConfiguration configuration)
      {
         return hookClassLoader;
      }

      @Override
      public ModuleClassLoader createClassLoader(ClassLoader parent, EquinoxConfiguration configuration, BundleLoader delegate, Generation generation)
      {
         return null;
      }

   }

}
