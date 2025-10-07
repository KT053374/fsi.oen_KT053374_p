package com.cerner.fsi.oen.config;

import java.util.Collection;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

/**
 * A registry for a specific set of analogous domain objects which may or may not represent all
 * objects in that domain. If it represents only a subset of objects, then the registry is likely
 * contextualized and one of many belonging to a {@link ContextualConfig}.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface NameableRegistry<O extends Nameable, D extends NameableDo, X extends NameableType>
{
   /**
    * Load all {@link Nameable} objects for this registry from the database.
    * 
    * @return the number of loaded objects
    */
   @Transactional
   int load();

   /**
    * Clear all loaded objects from the registry.
    */
   void clear();

   /**
    * Clear the loaded object with the given name from the registry.
    * 
    * @param name
    */
   void clear(String name);

   /**
    * Get a {@link Nameable} object with the given name from the registry.
    * 
    * @param name
    * @return nameable
    */
   @Transactional(readOnly = true)
   O get(String name);

   /**
    * Check whether the {@link Nameable} object with the given name has been registered.
    * 
    * @param name
    * @return true if object with the given name is registered
    */
   boolean isRegistered(String name);

   /**
    * Register the given {@link Nameable} object as a new object with the current snapshot.
    * 
    * @param nameable
    */
   void registerNew(O nameable);

   /**
    * Refresh a {@link Nameable} object with the database.
    * 
    * @param nameable
    * @return true if object was out-of-sync with the database and needed to be refreshed.
    */
   @Transactional
   boolean refresh(O nameable);

   /**
    * Commit all new {@link Nameable} objects belonging to the current snapshot.
    * 
    * @return the names of new objects that were committed.
    */
   Collection<String> commitNew();

   /**
    * Commit the given {@link Nameable} object for all snapshots.
    * 
    * @param nameable
    */
   void commitNew(O nameable);

   /**
    * Prepare a new snapshot.
    */
   void newSnapshot();

   /**
    * Undo the current snapshot. All objects loaded or created under the current snapshot will be
    * deleted.
    * 
    * @return the names of the objects that successfully undone.
    */
   Collection<String> undoSnapshot();

   /**
    * Save the given object to the database.
    * 
    * @param nameable
    */
   @Transactional
   void save(O nameable) throws RuntimeException;

   /**
    * Saves all objects in this registry to the database.
    */
   @Transactional
   void save() throws RuntimeException;

   /**
    * Delete the {@link Nameable} object with the given name from this registry and from the
    * database if saved.
    * 
    * @param name
    */
   @Transactional
   void delete(String name) throws RuntimeException;

   /**
    * Delete all objects in this registry and from the database if saved.
    * 
    * @return the names of the objects that were successfully deleted
    */
   @Transactional
   Collection<String> delete();

   /**
    * Get all {@link Nameable} registered objects.
    * 
    * @return nameable objects
    */
   @Transactional(readOnly = true)
   Collection<O> getAllRegistered();

   /**
    * Check whether the registry has been loaded.
    * 
    * @return true if loaded
    */
   boolean isLoaded();
}