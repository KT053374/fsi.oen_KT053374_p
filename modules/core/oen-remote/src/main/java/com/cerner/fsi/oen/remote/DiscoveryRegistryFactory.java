package com.cerner.fsi.oen.remote;

import java.rmi.RemoteException;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;

public interface DiscoveryRegistryFactory
{
   String DISCOVERY_REGISTRY_BIND_NAME = "oen_discovery_registry";

   int DEFAULT_MAX_ACTIVE_REFRESHES = 16;

   int DEFAULT_MAX_REFRESH_ATTEMPTS = 5;

   long DEFAULT_REFRESH_DELAY_PERIOD = 2000;

   LocalDiscoveryRegistry create(String discoveryRemoteHost, int discoveryRemotePort) throws RemoteException;

   ProxyRemoteDiscoveryRegistry lookup(String discoveryRemoteHost, int discoveryRemotePort);

   String getRemoteHost();

   int getRemotePort();

   RegistryInfo refreshRegistryInfo();

   RegistryInfoDirectory getRegistryInfoDirectory();
}
