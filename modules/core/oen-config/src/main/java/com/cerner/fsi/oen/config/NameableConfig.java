package com.cerner.fsi.oen.config;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.Refreshable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;

/**
 * Configuration API for a specific set of analogous domain objects that implement the
 * {@link Nameable} interface in the business tier, the {@link NameableDo} interface in the data
 * tier, and the {@link NameableType} interface for XML representation. Configuration domain objects
 * must also implement the {@link IsModified}, {@link Identifiable}, and {@link Disposable}
 * interfaces. They may also optionally implement {@link Refreshable}.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface NameableConfig<O extends Nameable, D extends NameableDo, X extends NameableType> extends OptionalDataAccessConfig
{
   /**
    * Load all {@link Nameable} objects from the database. {@link NameableRegistry}.
    * 
    * @return the number of loaded objects
    */
   @Transactional
   int load();

   /**
    * Clear all loaded objects and other configuration memory.
    */
   void clear();

   /**
    * Generate a valid name for the domain object.
    * 
    * @return generated name
    */
   String generateName();

   /**
    * Generate a valid name for the domain object with the given name-base.
    * 
    * @return generated name
    */
   String generateName(String nameBase);

   /**
    * Check whether a given name is already being used by this configuration. This does not indicate
    * validity, only uniqueness, and uniqueness is not necessarily required for validity either.
    * Note that this does not verify name existence with objects from other configuration domains.
    * 
    * @param name
    * @return whether name exists
    */
   boolean isNameExisting(String name);

   /**
    * Create a new business tier {@link Nameable} object from its associated {@link NameableDo}.
    * 
    * @param nameableDo
    *           nameable data object
    * @return nameable
    */
   O create(D nameableDo);

   /**
    * Persist a business tier {@link Nameable} object.
    * 
    * @param nameable
    *           nameable object
    */
   @Transactional
   void save(O nameable);

   /**
    * Delete a business tier {@link Nameable} object.
    * 
    * @param nameable
    *           nameable object
    */
   @Transactional
   void delete(O nameable);

   /**
    * Convert a business tier {@link Nameable} to its associated {@link NameableDo}.
    * 
    * @param nameable
    * @return nameable data object
    */
   D toDataObject(O nameable);

   /**
    * Convert a business tier {@link Nameable} to its associated {@link NameableType}.
    * 
    * @param nameable
    * @return nameable XML object
    */
   X toXmlObject(O nameable, ObjectFactory objectFactory);

   /**
    * Check whether all objects for this configuration domain have been loaded.
    * 
    * @return true if the objects have been loaded from the database via a call to
    *         {@link NameableConfig#load()}
    */
   boolean isLoaded();
}