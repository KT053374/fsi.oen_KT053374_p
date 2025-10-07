
package com.cerner.fsi.oen.remote;


public interface RemoteAdapterFactory<O, R, U>
{
   R createRemoteAdapterForRegistration(String name, O localObject);
   
   U createRemoteAdapterForUse(String name, R registeredObject, Class<U> type);
}
