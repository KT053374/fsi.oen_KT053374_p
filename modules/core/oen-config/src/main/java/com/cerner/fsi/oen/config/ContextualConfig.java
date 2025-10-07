package com.cerner.fsi.oen.config;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

/**
 * A {@link NameableConfig} that isolates {@link Nameable} domain objects into separate named
 * contexts.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface ContextualConfig<O extends Nameable & OenContextual, D extends NameableDo, X extends NameableType> extends
      NameableConfig<O, D, X>
{
   /**
    * Similar to {@link NameableConfig#load()} but only loads {@link Nameable} domain objects for
    * the given context.
    * 
    * @param oenContext
    *           context for which to load
    * @return number of contextually loaded objects
    */
   @Transactional
   int load(OenContext oenContext);

   /**
    * Requires only the context name.
    * 
    * @see ContextualConfig#clear()
    * @param contextName
    *           context for which to load
    * @return number of contextually loaded objects
    */
   @Transactional
   int load(String contextName);

   /**
    * Similar to {@link NameableConfig#clear()} but only loads {@link Nameable} domain objects for
    * the given context.
    * 
    * @param oenContext
    *           context for which to clear objects
    */
   void clear(OenContext oenContext);

   /**
    * Requires only the context name.
    * 
    * @see ContextualConfig#clear()
    * @param contextName
    *           context for which to clear objects
    */
   void clear(String contextName);

   /**
    * Create a new business tier {@link Nameable} object from its associated {@link NameableType}.
    * 
    * @param nameableType
    *           nameable XML object
    * @return nameable
    */
   O create(X nameableType, String contextName);

   /**
    * Requires only the context name.
    * 
    * @see ContextualConfig#create(NameableType, OenContext)
    * @param nameableType
    *           nameable XML object
    * @param oenContext
    * @return nameable
    */
   O create(X nameableType, OenContext oenContext);

   /**
    * Get a {@link NameableRegistry} associated with the given context for this configuration
    * domain. These objects must have been loaded via a call to {@link NameableConfig#load()} or
    * {@link ContextualConfig#load(OenContext)}. Returns null if load has not been called for the
    * given context.
    * 
    * @param oenContext
    * @return registry of nameable objects for this configuration domain and context or null if one
    *         does not exist
    */
   @Transactional(readOnly = true)
   NameableRegistry<O, D, X> get(OenContext oenContext);

   /**
    * Requires only the context name.
    * 
    * @see ContextualConfig#get(String)
    * @param contextName
    * @return registry of nameable objects for this configuration domain and context or null if one
    *         does not exist
    */
   @Transactional(readOnly = true)
   NameableRegistry<O, D, X> get(String contextName);

   /**
    * Check whether objects for this configuration domain and the given context have been loaded.
    * 
    * @param contextName
    * @return true if the given context has been loaded.
    */
   boolean isLoaded(String contextName);
}