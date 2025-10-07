package com.cerner.fsi.oen.common.util;

import java.util.LinkedList;

public class FrozenCapacityRollingList<E> extends LinkedList<E>
{
   private static final long serialVersionUID = 841731979606152727L;

   private final int capacity;

   private final int saveToIndex;

   public FrozenCapacityRollingList(int capacity, int saveToIndex)
   {
      this.capacity = capacity;
      this.saveToIndex = saveToIndex;
   }

   public boolean add(E o)
   {
      if (size() == capacity)
      {
         remove(saveToIndex + 1);
      }

      return super.add(o);
   }
}
