package com.cerner.fsi.oen.config;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Stack;

import com.cerner.fsi.oen.common.state.Nameable;

/**
 * A storage API for a specific type of {@link Nameable} object. The store is capable of saving snapshots of its state. The
 * snapshots identify which objects have been added and may be committed or rolled back.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class NameableObjectSnapshotStore<O extends Nameable>
{
   private final Map<String, O> all = new HashMap<String, O>();

   private final Stack<Collection<O>> snapshots = new Stack<Collection<O>>();

   public NameableObjectSnapshotStore()
   {
      newSnapshot();
   }

   /**
    * Add the given {@link Nameable} object to the current snapshot. An object with a particular name can only be stored once.
    * 
    * @param o
    */
   public void add(O o)
   {
      final String name = o.getName();
      if (!all.containsKey(name))
      {
         all.put(name, o);
         snapshots.lastElement().add(o);
      }
   }

   /**
    * Remove the given {@link Nameable} object from the store. This applies to all snapshots.
    * 
    * @param o
    */
   public void remove(O o)
   {
      remove(o.getName());
   }

   /**
    * Similar to {@link NameableObjectSnapshotStore#remove(Nameable)} but requires only the name.
    * 
    * @param name
    */
   public void remove(String name)
   {
      if (all.containsKey(name))
      {
         O o = all.remove(name);
         for (Collection<O> snapshot : snapshots)
            snapshot.remove(o);
      }
   }

   /**
    * Get the {@link Nameable} object from the store by its name.
    * 
    * @param name
    * @return nameable
    */
   public O get(String name)
   {
      return all.get(name);
   }

   /**
    * Whether the {@link Nameable} object with the given name is stored.
    * 
    * @param name
    * @return true if the nameable object with the given name is stored
    */
   public boolean contains(String name)
   {
      return all.containsKey(name);
   }

   /**
    * Get all stored {@link Nameable} objects.
    * 
    * @return nameable objects
    */
   public Collection<O> getAll()
   {
      return all.values();
   }

   /**
    * Get all stored {@link Nameable} objects that belong to uncommitted snapshots.
    * 
    * @return nameable objects
    */
   public Collection<O> getAllNew()
   {
      Collection<O> allNew = new HashSet<O>();
      for (Collection<O> snapshot : snapshots)
         allNew.addAll(snapshot);

      return allNew;
   }

   /**
    * Get all stored {@link Nameable} objects that belong to committed snapshots.
    * 
    * @return nameable objects
    */
   public Collection<O> getAllNotNew()
   {
      Collection<O> allNotNew = new HashSet<O>(getAll());
      allNotNew.remove(getAllNew());

      return allNotNew;
   }

   /**
    * Prepare a new snapshot. This pushes a snapshot onto a pop-able stack of snapshots.
    */
   public void newSnapshot()
   {
      snapshots.push(new HashSet<O>());
   }

   /**
    * Undo the current snapshot and return the collection of {@link Nameable} objects that were added to that snapshot via
    * {@link NameableObjectSnapshotStore#add(Nameable)}. Note that the objects are not removed from the store, only the snapshot is
    * popped off the stack of snapshots.
    * 
    * @return nameable objects that belong to the current snapshot
    */
   public Collection<O> undoSnapshot()
   {
      Collection<O> snapshot = snapshots.pop();
      if (snapshots.size() == 0)
         newSnapshot();

      return snapshot;
   }

   /**
    * Similar to {@link NameableObjectSnapshotStore#undoSnapshot()} but also removes the {@link Nameable} objects that belong to the
    * snapshot from the store.
    * 
    * @return nameable objects that belong to the current snapshot and were removed
    */
   public Collection<O> undoSnapshotAndRemoveObjects()
   {
      Collection<O> snapshot = undoSnapshot();
      for (O o : snapshot)
         remove(o);

      return snapshot;
   }

   /**
    * Commit the current snapshot. The last snapshot will be removed and any objects added to it will be merged into the previous
    * snapshot if there is one; otherwise the objects will no longer be part of any snapshot and will no longer be considered new (@see
    * {@link NameableObjectSnapshotStore#getAllNew()}).
    * 
    * @return nameable objects that were committed.
    */
   public Collection<O> commitSnapshot()
   {
      Collection<O> snapshot = snapshots.pop();
      if (snapshots.size() == 0)
      {
         newSnapshot();
      }
      else
      {
         // Collapse the committed snapshot onto the next one in case of nesting.
         snapshots.peek().addAll(snapshot);
      }

      return snapshot;
   }

   /**
    * Commit the given object such that it won't be returned or removed as part of a undo'ed snapshot.
    * 
    * @param o
    */
   public void commit(O o)
   {
      commit(o.getName());
   }

   /**
    * Similar to {@link NameableObjectSnapshotStore#commit(Nameable)} but requires only the name.
    * 
    * @param name
    */
   public void commit(String name)
   {
      if (all.containsKey(name))
      {
         O o = all.get(name);
         for (Collection<O> snapshot : snapshots)
            snapshot.remove(o);
      }
   }

   /**
    * Clear all stored objects and snapshots.
    */
   public void clear()
   {
      all.clear();
      snapshots.clear();
      newSnapshot();
   }

   /**
    * Get the number of objects contained by the store whether committed or within snapshots.
    * 
    * @return number of objects
    */
   public int size()
   {
      return all.size();
   }
}
