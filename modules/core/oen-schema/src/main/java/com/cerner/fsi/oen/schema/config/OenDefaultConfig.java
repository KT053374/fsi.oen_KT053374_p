package com.cerner.fsi.oen.schema.config;

import java.io.IOException;
import java.net.URI;
import java.net.URL;

import javax.xml.bind.JAXBException;

import org.xml.sax.SAXException;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.schema.xml.bind.config.DefaultSubscriptionsType;
import com.cerner.fsi.oen.subscription.EventSubscriptionException;

/**
 * API for default Open Engine model object configuration.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
// TODO cannot add @Transactional, causes deadlock in Spring init. Need init levels?
public interface OenDefaultConfig
{
   String DEFAULT_CONFIG_RESOURCE_NAME = "oen-default-config.xml";

   /**
    * Add default configuration data that will be loaded for each context passed via a call to the
    * {@link OenDefaultConfig#load(OenContext)} method.
    * 
    * @param defaultConfigUrl
    */
   void addDefaultConfig(URL defaultConfigUrl);

   /**
    * Remove default configuration data that was added via a call to
    * {@link OenDefaultConfig#addDefaultConfig(URL)}.
    * 
    * @param defaultConfigUrl
    */
   void removeDefaultConfig(URL defaultConfigUrl);

   /**
    * Load default configuration data for the given context.
    * 
    * @param oenContext
    * @throws IOException
    * @throws SAXException
    * @throws JAXBException
    * @throws EventSubscriptionException
    */
   void load(OenContext oenContext) throws IOException, SAXException, JAXBException, EventSubscriptionException;

   /**
    * Get the default subscription registry for the given context.
    * 
    * @return subscription registry with defaulted event subscriptions
    */
   OenEventSubscriptionRegistry getSubscriptionRegistry(String contextName);

   /**
    * Clear default configuration data.
    * 
    * @param oenContext
    */
   void clear(OenContext oenContext);
}
