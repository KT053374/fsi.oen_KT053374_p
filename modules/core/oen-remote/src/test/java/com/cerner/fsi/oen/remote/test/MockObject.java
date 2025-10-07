package com.cerner.fsi.oen.remote.test;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MockObject extends Remote
{
   String getData() throws RemoteException;
   
   void setData(String data) throws RemoteException;
}
