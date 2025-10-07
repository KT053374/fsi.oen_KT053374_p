package com.cerner.fsi.oen.config.notification;

import java.io.IOException;
import java.net.URL;
import java.util.Collection;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;

/**
 * Mappings for Open Engine notifications. These are String labels of specific events within Open Engine that are intended to be
 * broadcasted by some means (e.g. JMX).
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface OenNotificationMappings
{
   /**
    * Load the notification mappings from the default location.
    * 
    * @throws IOException
    * @throws ClassNotFoundException
    */
   void load() throws IOException, ClassNotFoundException;

   /**
    * Load the notification mappings from the given file URL.
    * 
    * @param notificationMappingPropertiesURL
    * @throws IOException
    * @throws ClassNotFoundException
    */
   void load(URL notificationMappingPropertiesURL) throws IOException, ClassNotFoundException;

   /**
    * Clear the notification mappings.
    */
   void clear();

   /**
    * Get notification mappings for the given event.
    * 
    * @param event
    * @return A notification mapping.
    */
   String get(OpenEngineEvent event);

   /**
    * Get all notification mappings.
    * 
    * @return notification mappings
    */
   Collection<String> getAll();
}