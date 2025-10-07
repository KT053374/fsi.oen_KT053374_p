package com.cerner.fsi.oen.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Enumeration;
import java.util.Map.Entry;
import java.util.Properties;

import org.slf4j.Logger;

public class PropertiesUtil
{
   /**
    * Load the passed properties object with the properties file located at the passed URL.
    * 
    * @param properties
    *           properties object
    * @param url
    *           the property file to load
    * @throws IOException
    *            if there is a problem opening the passed URL
    */
   public static void loadProperties(Properties properties, URL url) throws IOException
   {
      if (properties == null)
      {
         throw new NullPointerException("properties");
      }

      InputStream input = null;
      try
      {
         input = url.openStream();
         properties.load(input);
      }
      finally
      {
         if (input != null)
         {
            try
            {
               input.close();
            }
            catch (IOException e)
            {
               // Do nothing.
            }
         }
      }
   }

   /**
    * Create a new properties object and load it with the properties file located at the passed URL.
    * 
    * @see PropertiesUtil#loadProperties(Properties, URL)
    * @param url
    *           the property file to load
    * @return properties object representing the loaded file
    * @throws IOException
    *           if there is a problem opening the passed URL
    */
   public static Properties loadProperties(URL url) throws IOException
   {
      return loadProperties(url, true);
   }

   /**
    * Optionally create a new properties object and load it with the properties file located at the
    * passed URL. If create is true, a new properties object will be created even if the properties
    * file is not found.
    * 
    * @see PropertiesUtil#loadProperties(Properties, URL)
    * @param url
    *           the property file to load
    * @param create
    *           true to ensure a properties object is returned
    * @return properties object representing the loaded file, or potentially null.
    * @throws IOException
    *           if there is a problem opening the passed URL
    */
   public static Properties loadProperties(URL url, boolean create) throws IOException
   {
      if (!create && url == null)
      {
         return null;
      }

      final Properties properties = new Properties();

      loadProperties(properties, url);

      return properties;
   }

   /**
    * Load the passed properties object with the properties file(s) located at the passed name.
    * 
    * @param properties
    *           properties object to be loaded
    * @param classLoader
    *            the ClassLoader to use
    * @param name
    *           name of the properties file to load
    * @param log
    *           optional Logger used to log errors locating/loading the property files; may be null
    */
   public static void loadProperties(Properties properties, ClassLoader classLoader, String name, Logger log)
   {
      if (properties == null)
      {
         throw new NullPointerException("properties");
      }

      Enumeration<URL> urls = null;
      try
      {
         urls = classLoader.getResources(name);
      }
      catch (IOException e)
      {
         if (log != null)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
      }

      loadProperties(properties, urls, log);
   }

   /**
    * Load the passed properties object with the properties file(s) located at the passed URLs.
    * 
    * @param properties
    *           properties object to be loaded
    * @param urls
    *           url(s) of the properties file(s) to load
    * @param log
    *           optional Logger used to log errors locating/loading the property files; may be null
    */
   public static void loadProperties(Properties properties, Enumeration<URL> urls, Logger log)
   {
      if (properties == null)
      {
         throw new NullPointerException("properties");
      }

      if (urls != null)
      {
         while (urls.hasMoreElements())
         {
            final URL url = urls.nextElement();

            try
            {
               PropertiesUtil.loadProperties(properties, url);
            }
            catch (IOException e)
            {
               if (log != null)
               {
                  if (log.isErrorEnabled())
                  {
                     log.error("", e);
                  }
               }
            }
         }
      }
   }

   /**
    * Create a new properties object and load it with the properties file(s) located at the passed
    * URL(s).
    * 
    * @see PropertiesUtil#loadProperties(Properties, ClassLoader, String, Logger)
    * @param urls
    *           locations of the properties files to load
    * @param log
    *           optional Logger used to log errors locating/loading the property files; may be null
    * @return properties object representing the loaded file(s)
    */
   public static Properties loadProperties(Enumeration<URL> urls, Logger log)
   {
      return loadProperties(urls, true, log);
   }

   /**
    * Optionally create a new properties object and load it with the properties file(s) located at
    * the passed URL(s). If create is true, a new properties object will be created even if no
    * properties file is found.
    * 
    * @see PropertiesUtil#loadProperties(Properties, ClassLoader, String, Logger)
    * @param urls
    *          locations of the properties files to load
    * @param create
    *           true to ensure a properties object is returned
    * @param log
    *           optional Logger used to log errors locating/loading the property files; may be null
    * @return properties object representing the loaded file(s)
    */
   public static Properties loadProperties(Enumeration<URL> urls, boolean create, Logger log)
   {
      if (!create && (urls == null || !urls.hasMoreElements()))
      {
         return null;
      }

      final Properties properties = new Properties();

      loadProperties(properties, urls, log);

      return properties;
   }

   /**
    * Create a new properties object and load it with the properties file(s) located at the passed
    * resource name.
    * 
    * @see PropertiesUtil#loadProperties(Properties, ClassLoader, String, Logger)
    * @param classLoader
    *           class loader used to locate the resource with the passed name.
    * @param name
    *           name of the properties file to load
    * @param log
    *           optional Logger used to log errors locating/loading the property files; may be null
    * @return properties object representing the loaded file(s)
    */
   public static Properties loadProperties(ClassLoader classLoader, String name, Logger log)
   {
      return loadProperties(classLoader, name, true, log);
   }

   /**
    * Optionally create a new properties object and load it with the properties file(s) located at
    * the passed resource name. If create is true, a new properties object will be created even if
    * the properties file is not found.
    * 
    * @see PropertiesUtil#loadProperties(Properties, ClassLoader, String, Logger)
    * @param classLoader
    *           class loader used to locate the resource with the passed name.
    * @param name
    *           name of the properties file to load
    * @param create
    *           true to ensure a properties object is returned *
    * @param log
    *           optional Logger used to log errors locating/loading the property files; may be null
    * @return properties object representing the loaded file(s)
    */
   public static Properties loadProperties(ClassLoader classLoader, String name, boolean create, Logger log)
   {
      Enumeration<URL> urls = null;
      try
      {
         urls = classLoader.getResources(name);
      }
      catch (IOException e)
      {
         if (log != null)
         {
            if (log.isErrorEnabled())
            {
               log.error("", e);
            }
         }
      }

      return loadProperties(urls, create, log);
   }

   /**
    * Merge properties.
    * 
    * @param mergedProps
    *           Properties merged with the other passed properties. Properties already defined will
    *           not be overwritten.
    * @param props
    *           Properties to be merged, will not overwrite the merged properties.
    */
   public static void mergeProperties(Properties mergedProps, Properties props)
   {
      for (Entry<Object, Object> propEntry : props.entrySet())
      {
         String key = (String) propEntry.getKey();
         String value = (String) propEntry.getValue();

         if (mergedProps.getProperty(key) == null)
         {
            mergedProps.setProperty(key, value);
         }
      }
   }

   /**
    * Trim properties key/value pairs.
    * 
    * @param props
    *           Properties to be trimmed by calling {@link String#trim()} on all the keys and
    *           values.
    * @return version of Properties with all key/value pairs trimmed.
    */
   public static Properties trimProperties(Properties props)
   {
      Properties trimmedProps = new Properties();

      for (Entry<Object, Object> propEntry : props.entrySet())
      {
         String key = (String) propEntry.getKey();
         String value = (String) propEntry.getValue();

         String trimmedKey = key.trim();
         String trimmedValue = value.trim();
         
         trimmedProps.put(trimmedKey, trimmedValue);
      }

      return trimmedProps;
   }
}
