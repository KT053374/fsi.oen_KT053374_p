package com.cerner.fsi.oen.common.util;

import java.util.HashMap;
import java.util.Map;

public abstract class MultiCheckoutObjectPool<K, O>
{
   private final Map<K, O> objectsCheckedOutByKey = new HashMap<K, O>();

   private final Map<K, Integer> objectCountCheckedOutByKey = new HashMap<K, Integer>();

   public MultiCheckoutObjectPool()
   {
   }
   
   public boolean contains(K key)
   {
      return objectCountCheckedOutByKey.containsKey(key);
   }
   
   public int getCheckoutCount(K key)
   {
      final Integer count = objectCountCheckedOutByKey.get(key);
      return count != null ? count : 0;
   }

   public O checkout(K key) throws Exception
   {
      Integer count = objectCountCheckedOutByKey.get(key);
      final O object;

      if (count == null || count == 0)
      {
         object = createObject(key);
         objectsCheckedOutByKey.put(key, object);
         
         newCheckoutCountBegun(key);
         objectCountCheckedOutByKey.put(key, 1);
      }
      else
      {
         object = objectsCheckedOutByKey.get(key);
         if (object == null)
         {
            throw new IllegalStateException("[key = " + key + "], [count = " + count + "], [object = null]");
         }
         
         doCheckout(key, object, count + 1);
         objectCountCheckedOutByKey.put(key, count + 1);
      }

      return object;
   }

   protected void newCheckoutCountBegun(K key) throws Exception
   {
   }
   
   protected abstract O createObject(K key) throws Exception;

   protected void doCheckout(K key, O object, int count) throws Exception
   {
   }
   
   public O get(K key)
   {
      return objectsCheckedOutByKey.get(key);
   }

   public void release(K key) throws Exception
   {
      Integer count = objectCountCheckedOutByKey.get(key);

      if (count == null)
      {
         throw new IllegalArgumentException("key = " + key);
      }

      count--;

      if (count == 0)
      {
         noCheckoutsRemainingAfterRelease(key);
         
         O object = objectsCheckedOutByKey.get(key);
         if (object == null)
         {
            throw new IllegalStateException("[key = " + key + "], [count = " + count + "], [object = null]");
         }
         
         destroyObject(key, object);
         objectsCheckedOutByKey.remove(key);
      }
      else
      {
         checkoutsRemainingAfterRelease(key, count);
      }

      objectCountCheckedOutByKey.put(key, count);
   }

   protected void noCheckoutsRemainingAfterRelease(K key) throws Exception
   {
   }
   
   protected abstract void destroyObject(K key, O object) throws Exception;

   protected void checkoutsRemainingAfterRelease(K key, int count) throws Exception
   {
   }
   
   public void clear()
   {
      objectCountCheckedOutByKey.clear();
      objectsCheckedOutByKey.clear();
   }
}
