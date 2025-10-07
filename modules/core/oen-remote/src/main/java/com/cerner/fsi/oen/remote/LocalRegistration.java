package com.cerner.fsi.oen.remote;

import java.rmi.Remote;

public class LocalRegistration extends RemoteObjectKey
{
   private static final long serialVersionUID = 8753446450093106524L;

   final int remotePriority;

   final transient Remote object;

   LocalRegistration(RemoteObjectKey key)
   {
      super(key.toBindName());
      this.remotePriority = -1;
      this.object = null;
   }

   LocalRegistration(RemoteObjectKey key, int remotePriority)
   {
      this(key, remotePriority, null);
   }

   LocalRegistration(RemoteObjectKey key, int remotePriority, Remote object)
   {
      super(key.toBindName());
      this.remotePriority = remotePriority;
      this.object = object;
   }

   @Override
   public String toString()
   {
      return "{bind name = " + toBindName() + ", priority = " + remotePriority + "}";
   }
}
