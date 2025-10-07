package com.cerner.fsi.oen.webservice.client;

public abstract class ObjectType<B>
{
   private final B dataBinding;

   public ObjectType(B dataBinding)
   {
      this.dataBinding = dataBinding;
   }

   public B getDataBinding()
   {
      return dataBinding;
   }
}
