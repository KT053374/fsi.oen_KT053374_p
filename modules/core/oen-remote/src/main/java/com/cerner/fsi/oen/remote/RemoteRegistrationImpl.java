package com.cerner.fsi.oen.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public class RemoteRegistrationImpl implements RemoteRegistration
{
   private static final long serialVersionUID = -8018549289608334036L;

   private final Remote object;

   public RemoteRegistrationImpl(Remote object)
   {
      this.object = object;
   }

   public Remote getRegisteredObject() throws RemoteException
   {
      return object;
   }

   @Override
   public String toString()
   {
      return "RemoteRegistrationImpl [object=" + object + "]";
   }
}
