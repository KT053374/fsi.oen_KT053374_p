package com.cerner.fsi.oen.remote;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteRegistration extends Remote, Serializable
{
   Remote getRegisteredObject() throws RemoteException;
}
