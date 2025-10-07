/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.xml.bind;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class JaxbContextCache
{
   protected final Map<JaxbContextCacheDescriptor, JAXBContext> jaxbContexts = new HashMap<JaxbContextCacheDescriptor, JAXBContext>();

   private static final JaxbContextCache instance = new JaxbContextCache();

   protected final ClassLoader classLoader;

   private JaxbContextCache()
   {
      this.classLoader = getClass().getClassLoader();
   }

   public static JaxbContextCache get()
   {
      return instance;
   }

   public synchronized JAXBContext getOrCreateJaxbContext(String contextPath) throws JAXBException
   {
      return getOrCreateJaxbContext(contextPath, classLoader, true);
   }

   public synchronized JAXBContext getOrCreateJaxbContext(Collection<String> packageNames) throws JAXBException
   {
      return getOrCreateJaxbContext(packageNames, classLoader, true);
   }

   public synchronized JAXBContext getOrCreateJaxbContext(String contextPath, ClassLoader classLoader, boolean ignoreClassLoader)
         throws JAXBException
   {
      return getOrCreateJaxbContext(Arrays.asList(contextPath.split(":")), classLoader, ignoreClassLoader);
   }

   public synchronized JAXBContext getOrCreateJaxbContext(Collection<String> packageNames, ClassLoader classLoader,
         boolean ignoreClassLoader) throws JAXBException
   {
      JaxbContextCacheDescriptor descriptor = new JaxbContextCacheDescriptor(packageNames, ignoreClassLoader ? null : classLoader);

      JAXBContext jaxbContext = null;

      for (Entry<JaxbContextCacheDescriptor, JAXBContext> entry : jaxbContexts.entrySet())
      {
         if (entry.getKey().isMatch(descriptor))
         {
            jaxbContext = entry.getValue();
            break;
         }
      }

      if (jaxbContext == null)
      {
         descriptor.classLoader = classLoader;
         jaxbContext = JAXBContext.newInstance(JaxbUtils.buildJaxbContextPathString(packageNames), classLoader);
         jaxbContexts.put(descriptor, jaxbContext);
      }

      return jaxbContext;
   }

   public synchronized void clear()
   {
      jaxbContexts.clear();
   }

   private static class JaxbContextCacheDescriptor
   {
      Set<String> packageNames;

      ClassLoader classLoader;

      JaxbContextCacheDescriptor(Collection<String> packageNames, ClassLoader classLoader)
      {
         this.packageNames = new HashSet<String>(packageNames);
         this.classLoader = classLoader;
      }

      /**
       * Determines if this descriptor matches the passed descriptor. A match is predicated on the
       * descriptor's package names being a superset of the passed descriptor's package names, and
       * that the class loaders of both descriptors are either equal, or the passed descriptor's
       * class loader is null, indicating that a match on the class loader is unnecessary and
       * thereby ignored.
       * 
       * @param descriptor
       * @return true if descriptor is a match
       */
      boolean isMatch(JaxbContextCacheDescriptor descriptor)
      {
         return packageNames.containsAll(descriptor.packageNames)
               && (descriptor.classLoader == null || classLoader.equals(descriptor.classLoader));
      }
   }

}
