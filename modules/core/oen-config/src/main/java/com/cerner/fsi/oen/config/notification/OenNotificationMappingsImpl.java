package com.cerner.fsi.oen.config.notification;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;

public class OenNotificationMappingsImpl implements OenNotificationMappings
{
   public static final String DEFAULT_NOTIFICATION_MAPPINGS_FILENAME = "oen-notification-mappings.properties";
   
   public static final String DEFAULT_NOTIFICATION_MAPPING = "oen.refresh";

   private final Map<Class<?>, String> notificationMappings = new HashMap<Class<?>, String>();

   private String notificationMappingsFilename = DEFAULT_NOTIFICATION_MAPPINGS_FILENAME;
   
   public OenNotificationMappingsImpl()
   {
   }

   public void load() throws IOException, ClassNotFoundException
   {
      load(getClass().getClassLoader().getResource(notificationMappingsFilename));
   }

   public void load(URL notificationMappingPropertiesURL) throws IOException, ClassNotFoundException
   {
      if (notificationMappingPropertiesURL == null)
      {
         return;
      }
      
      Properties properties = loadProperties(notificationMappingPropertiesURL);

      for (Entry<Object, Object> entry : properties.entrySet())
      {
         String key = (String) entry.getKey();
         String value = (String) entry.getValue();

         Class<?> eventClass = Class.forName(key);

         notificationMappings.put(eventClass, value);
      }
      
      notificationMappings.put(null, DEFAULT_NOTIFICATION_MAPPING);
   }

   public void clear()
   {
      notificationMappings.clear();
   }

   public String get(OpenEngineEvent event)
   {
      final Class<?> eventClass = event.getClass();

      String notificationType = notificationMappings.get(eventClass);

      if (notificationType != null)
      {
         return notificationType;
      }
      
      return DEFAULT_NOTIFICATION_MAPPING;
   }

   public Collection<String> getAll()
   {
      return notificationMappings.values();
   }
   
   public void setNotificationMappingsFilename(String notificationMappingsFilename)
   {
      this.notificationMappingsFilename = notificationMappingsFilename;
   }

   private Properties loadProperties(URL url) throws IOException
   {
      Properties properties = new Properties();

      InputStream input = url.openStream();
      
      if (input == null)
      {
         throw new IllegalStateException();
      }
      
      properties.load(input);
      input.close();

      return properties;
   }
}
