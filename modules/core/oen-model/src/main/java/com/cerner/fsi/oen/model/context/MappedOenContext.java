package com.cerner.fsi.oen.model.context;

public class MappedOenContext extends BaseOenContext
{
   public MappedOenContext(String name)
   {
      super(name);
   }
   
   protected <T> T doGetContextObject(Class<T> expectedClass, String name)
   {
      return null;
   }
}
