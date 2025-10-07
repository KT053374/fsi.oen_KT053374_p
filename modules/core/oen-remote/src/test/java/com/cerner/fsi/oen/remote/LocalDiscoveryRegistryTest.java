package com.cerner.fsi.oen.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.util.Assert.isTrue;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.rmi.AccessException;
import java.rmi.AlreadyBoundException;
import java.rmi.ConnectException;
import java.rmi.RemoteException;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.oen.remote.RegistryInfoLookup.RegistryInfo;

@Ignore
public class LocalDiscoveryRegistryTest extends BaseRemoteTest
{
   @Test
   public void testCreateLocalDiscoveryRegistry_definedPortAndHost() throws RemoteException, AlreadyBoundException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      assertInitializedDiscoveryRegistry(dr, host, port);
   }

   @Test
   public void testCreateLocalDiscoveryRegistry_wildcardPortAndHost() throws RemoteException, AlreadyBoundException,
         UnknownHostException
   {
      int unknownPort = newPort();
      String unknownHost = LOCALHOST;
      String host = "0.0.0.0";
      int port = 0;
      createRmiRegistry(unknownPort);

      RegistryInfoDirectory rid = Mockito.mock(RegistryInfoDirectory.class);
      when(rid.lookupRegistryInfo(DiscoveryRegistry.class)).thenReturn(
            Collections.singletonList(new RegistryInfo(unknownHost, unknownPort)));

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port, rid);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      assertInitializedDiscoveryRegistry(dr, unknownHost, unknownPort);
   }

   @Test
   public void testCreateLocalDiscoveryRegistry_wildcardPortAndHost_noInfo() throws RemoteException, AlreadyBoundException
   {
      String host = "0.0.0.0";
      int port = 0;
      createRmiRegistry(newPort());

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port);

      ConnectException expectedException = null;
      try
      {
         drf.create(host, port);
      }
      catch (ConnectException e)
      {
         expectedException = e;
      }
      assertNotNull(expectedException);
   }

   @Test
   public void testCreateLocalDiscoveryRegistry_wildcardHostOnly_noInfo() throws RemoteException, AlreadyBoundException,
         UnknownHostException
   {
      String host = "0.0.0.0";
      int port = newPort();
      createRmiRegistry(port);

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      String actualLocalHost = InetAddress.getLocalHost().getCanonicalHostName();

      assertInitializedDiscoveryRegistry(dr, actualLocalHost, port);
   }

   @Test
   public void testRefreshLocalDiscoveryRegistry_NoDiscovered() throws RemoteException, AlreadyBoundException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      dr.refresh();

      // Refreshing is done.
      assertFalse(dr.isRefreshing());
   }

   @Test
   public void testRefreshLocalDiscoveryRegistry_SelfDiscoveredOnlySkipSelf() throws RemoteException, AlreadyBoundException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      RegistryInfoDirectory rid = Mockito.mock(RegistryInfoDirectory.class);
      when(rid.lookupRegistryInfo(DiscoveredRemotingManager.class)).thenReturn(
            Collections.singletonList(new RegistryInfo(host, port)));

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port, rid);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      dr.refresh();

      // Refreshing is done.
      assertFalse(dr.isRefreshing());
   }

   @Test
   public void testRefreshLocalDiscoveryRegistry_MultipleDiscovered() throws RemoteException, AlreadyBoundException,
         InterruptedException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      int[] remotePorts = createPorts(3);

      DiscoveredRemotingManager[] discovered = createMockDiscoveredManagers(remotePorts.length);

      bindDiscoveredManager(discovered[0], remotePorts[0]);
      bindDiscoveredManager(discovered[1], remotePorts[1]);
      bindDiscoveredManager(discovered[2], remotePorts[2]);

      RegistryInfoDirectory rid = Mockito.mock(RegistryInfoDirectory.class);
      when(rid.lookupRegistryInfo(DiscoveredRemotingManager.class)).thenReturn(createRegistryInfos(remotePorts));

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port, rid);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      dr.refresh();

      // Refreshing is ongoing.
      assertTrue(dr.isRefreshing());

      // Can only get local registrations when refreshing is completed.
      dr.getLocalRegistrations();
      assertFalse(dr.isRefreshing());

      // Refresh was successfully called once per each Discovered Manager.
      verify(discovered[0]).refreshDiscoveryRegistry(host, port);
      verify(discovered[1]).refreshDiscoveryRegistry(host, port);
      verify(discovered[2]).refreshDiscoveryRegistry(host, port);
   }

   @Test
   public void testRefreshLocalDiscoveryRegistry_MultipleDiscovered_RegistryNotFound() throws RemoteException,
         AlreadyBoundException, InterruptedException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      int[] remotePorts = createPorts(2);
      int notFoundPort = newPort();

      DiscoveredRemotingManager[] discovered = createMockDiscoveredManagers(remotePorts.length + 1);

      // Bind only two Discovered Managers, leaving one unbound, and no registry running at the
      // port.
      bindDiscoveredManager(discovered[0], remotePorts[0]);
      bindDiscoveredManager(discovered[2], remotePorts[1]);

      RegistryInfoDirectory rid = Mockito.mock(RegistryInfoDirectory.class);
      when(rid.lookupRegistryInfo(DiscoveredRemotingManager.class)).thenReturn(
            createRegistryInfos(new int[] { remotePorts[0], notFoundPort, remotePorts[1] }));

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port, rid);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      dr.refresh();

      // Refreshing is ongoing.
      assertTrue(dr.isRefreshing());

      // Can only get local registrations when refreshing is completed.
      dr.getLocalRegistrations();
      assertFalse(dr.isRefreshing());

      // Refresh was successfully called once per each Discovered Manager.
      verify(discovered[0]).refreshDiscoveryRegistry(host, port);
      verify(discovered[2]).refreshDiscoveryRegistry(host, port);

      // The unconnected Discovered Manager was never interacted with.
      verifyZeroInteractions(discovered[1]);
   }

   @Test
   public void testRefreshLocalDiscoveryRegistry_MultipleDiscovered_MultipleErrors() throws RemoteException, AlreadyBoundException,
         InterruptedException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      int[] remotePorts = createPorts(4);

      DiscoveredRemotingManager[] discovered = createMockDiscoveredManagers(remotePorts.length);

      // Bind only every other Discovered Manager, just create Registries for the others.
      createRmiRegistry(remotePorts[0]);
      bindDiscoveredManager(discovered[1], remotePorts[1]);
      createRmiRegistry(remotePorts[2]);
      bindDiscoveredManager(discovered[3], remotePorts[3]);

      RegistryInfoDirectory rid = Mockito.mock(RegistryInfoDirectory.class);
      when(rid.lookupRegistryInfo(DiscoveredRemotingManager.class)).thenReturn(createRegistryInfos(remotePorts));

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port, rid);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      dr.refresh();

      // Refreshing is ongoing.
      assertTrue(dr.isRefreshing());

      // Can only get local registrations when refreshing is completed.
      dr.getLocalRegistrations();
      assertFalse(dr.isRefreshing());

      // Refresh was successfully called once per each Discovered Manager.
      verify(discovered[1]).refreshDiscoveryRegistry(host, port);
      verify(discovered[3]).refreshDiscoveryRegistry(host, port);

      // The unconnected Discovered Managers were never interacted with.
      verifyZeroInteractions(discovered[0]);
      verifyZeroInteractions(discovered[2]);
   }

   @Test
   public void testRefreshLocalDiscoveryRegistry_MultipleDiscovered_RecoveredErrors() throws RemoteException,
         AlreadyBoundException, InterruptedException
   {
      String host = LOCALHOST;
      int port = newPort();
      createRmiRegistry(port);

      int[] remotePorts = createPorts(4);

      DiscoveredRemotingManager[] discovered = createMockDiscoveredManagers(remotePorts.length);

      // First Discovered Manager should always succeed.

      // Second Discovered Manager should fail once then succeed.
      doThrow(new RemoteException("Discovered 2 failed")).doNothing().when(discovered[1]).refreshDiscoveryRegistry(host, port);

      // Third Discovered Manager should fail 1 less than the max attempts then succeed.
      doAnswer(new Answer<Void>()
      {
         int count;

         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            if (++count < DiscoveryRegistryFactory.DEFAULT_MAX_REFRESH_ATTEMPTS - 1)
               throw new RemoteException("Discovered 3 failed: Exception #" + count);
            return null;
         }
      }).when(discovered[2]).refreshDiscoveryRegistry(host, port);

      // Fourth Discovered Manager should always fail.
      doThrow(new RemoteException("Discovered 4 failed")).when(discovered[3]).refreshDiscoveryRegistry(host, port);

      // Bind all Discovered Managers.
      bindDiscoveredManager(discovered[0], remotePorts[0]);
      bindDiscoveredManager(discovered[1], remotePorts[1]);
      bindDiscoveredManager(discovered[2], remotePorts[2]);
      bindDiscoveredManager(discovered[3], remotePorts[3]);

      RegistryInfoDirectory rid = Mockito.mock(RegistryInfoDirectory.class);
      when(rid.lookupRegistryInfo(DiscoveredRemotingManager.class)).thenReturn(createRegistryInfos(remotePorts));

      DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(host, port, rid);
      LocalDiscoveryRegistry dr = drf.create(host, port);

      dr.refresh();

      // Can only get local registrations when refreshing is completed.
      dr.getLocalRegistrations();
      assertFalse(dr.isRefreshing());

      // First Discovered Manager never failed to refresh, so called once.
      verify(discovered[0]).refreshDiscoveryRegistry(host, port);

      // Second Discovered Manager failed once, so called twice.
      verify(discovered[1], times(2)).refreshDiscoveryRegistry(host, port);

      // Third Discovered Manager failed until next to last attempt, so called one less than max
      // times.
      verify(discovered[2], times(DiscoveryRegistryFactory.DEFAULT_MAX_REFRESH_ATTEMPTS - 1)).refreshDiscoveryRegistry(host, port);

      // Fourth Discovered Manager always failed, so called max times.
      verify(discovered[3], times(DiscoveryRegistryFactory.DEFAULT_MAX_REFRESH_ATTEMPTS)).refreshDiscoveryRegistry(host, port);
   }

   private int[] createPorts(int count)
   {
      int[] ports = new int[count];
      for (int i = 0; i < ports.length; i++)
      {
         ports[i] = newPort();
      }
      return ports;
   }

   private static DiscoveredRemotingManager[] createMockDiscoveredManagers(int count)
   {
      DiscoveredRemotingManager[] discovered = new DiscoveredRemotingManager[count];
      for (int i = 0; i < count; i++)
      {
         discovered[i] = createMockDiscoveredManager();
      }
      return discovered;
   }

   private static DiscoveredRemotingManager createMockDiscoveredManager()
   {
      DiscoveredRemotingManager discovered = mock(DiscoveredRemotingManager.class);
      return discovered;
   }

   private void bindDiscoveredManager(DiscoveredRemotingManager discovered, int port) throws AccessException, RemoteException,
         AlreadyBoundException
   {
      Registry registry = createRmiRegistry(port);

      RemoteObjectKey key = RegistryUtils.buildRemoteObjectKey(LOCALHOST, port, DiscoveredRemotingManager.class);
      UnicastRemoteObject.exportObject(discovered, port);
      registry.bind(key.toBindName(), discovered);
   }

   private static void assertInitializedDiscoveryRegistry(LocalDiscoveryRegistry dr, String host, int port) throws RemoteException
   {
      isTrue(dr.isInit());
      assertEquals(host, dr.getLocalRemoteHost());
      assertEquals(port, dr.getLocalRemotePort());
      assertNotNull(dr.getLocalRegistry());
   }

   private static Collection<RegistryInfo> createRegistryInfos(int... ports)
   {
      Collection<RegistryInfo> registryInfos = new ArrayList<RegistryInfo>(ports != null ? ports.length : 0);
      if (ports != null)
      {
         for (int port : ports)
         {
            registryInfos.add(new RegistryInfo(LOCALHOST, port));
         }
      }
      return registryInfos;
   }
}
