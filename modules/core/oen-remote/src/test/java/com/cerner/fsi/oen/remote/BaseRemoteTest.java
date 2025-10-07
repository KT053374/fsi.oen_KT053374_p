package com.cerner.fsi.oen.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import org.junit.After;
import org.junit.Before;

import com.cerner.fsi.oen.remote.test.MockObject;

public abstract class BaseRemoteTest
{
   protected static final int DEFAULT_PRIORITY = 3;

   protected static final int LESSER_PRIORITY = 4;

   protected static final int HIGHER_PRIORITY = 2;

   protected static final int HIGHEST_PRIORITY = 1;

   protected static final int RMI_PORT = 1090;

   protected static final String LOCALHOST = "localhost";

   protected int portIncrement = 0;

   protected final List<Registry> rmiRegistries = new LinkedList<Registry>();

   @Before
   public void setUp()
   {
   }

   @After
   public void tearDown() throws RemoteException, NotBoundException
   {
      for (Registry registry : rmiRegistries)
      {
         try
         {
            UnicastRemoteObject.unexportObject(registry, true);
         }
         catch (NoSuchObjectException e)
         {
         }
      }
   }

   protected static RemoteRegistration getRemoteRegistration(RemotingManagerImpl rm, String testObjectName) throws RemoteException
   {
      RemoteRegistration registration = rm.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertNotNull(registration);

      return registration;
   }

   protected static void disconnectRmiRegistry(RemotingManagerImpl rm)
   {
      try
      {
         UnicastRemoteObject.unexportObject(rm.selfDiscoveredRemotingManager, true);
         UnicastRemoteObject.unexportObject(rm.localRegistry, true);
      }
      catch (NoSuchObjectException e)
      {
      }

      for (LocalRegistration localRegistration : rm.localRegistrations.values())
      {
         try
         {
            UnicastRemoteObject.unexportObject(localRegistration.object, true);
         }
         catch (NoSuchObjectException e)
         {
         }
      }
   }

   protected static void assertAllRemoteRegistrationData(String testObjectData, RemoteRegistration... rrs) throws RemoteException
   {
      for (RemoteRegistration rr : rrs)
      {
         assertRemoteRegistrationData(testObjectData, rr);
      }
   }

   protected static void assertRemoteRegistrationData(String testObjectData, RemoteRegistration rr) throws RemoteException
   {
      Object mockObject = rr.getRegisteredObject();

      assertNotNull(mockObject);
      assertTrue(mockObject instanceof MockObject);
      assertEquals(testObjectData, ((MockObject) mockObject).getData());
   }

   protected static void assertAllInvalidRemoteRegistrationData(RemoteRegistration... rrs)
   {
      for (int i = 0; i < rrs.length; i++)
      {
         assertInvalidRemoteRegistrationData(rrs[i]);
      }
   }

   protected static void assertInvalidRemoteRegistrationData(RemoteRegistration rr)
   {
      Exception expectedException = null;
      try
      {
         rr.getRegisteredObject();
      }
      catch (RemoteException e)
      {
         expectedException = e;
      }
      assertNotNull(expectedException);
   }

   protected static void assertRetrieveObject(RemotingManagerImpl rm, String testObjectName, String testObjectData)
         throws RemoteException
   {
      RemoteRegistration registration = rm.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertNotNull("null registration for remoting manager " + rm, registration);
      MockObject testObject = (MockObject) registration.getRegisteredObject();

      assertEquals("unexpected data for remoting manager " + rm, testObjectData, testObject.getData());
   }

   protected static void assertUnretrievableObject(RemotingManagerImpl rm, String unknownObjectName) throws RemoteException
   {
      RemoteRegistration registration = rm.retrieveObject(new RemoteObjectKey(unknownObjectName, MockObject.class));
      assertNull(registration);
   }

   protected int newPort()
   {
      return RMI_PORT + portIncrement++;
   }

   protected static String newTestObjectData()
   {
      return UUID.randomUUID().toString();
   }

   protected Registry createRmiRegistry(int port)
   {
      Registry rmiRegistry;
      try
      {
         rmiRegistry = LocateRegistry.createRegistry(port);
      }
      catch (RemoteException e)
      {
         throw new RuntimeException(e);
      }

      rmiRegistries.add(rmiRegistry);

      return rmiRegistry;
   }

   protected RemotingManagerImpl createRemotingManager(Registry localRegistry, int localRemotePort,
         DiscoveryRegistryFactory discoveryRegistryFactory)
   {
      RemotingManagerImpl rm = new RemotingManagerImpl();

      rm.setLocalRegistry(localRegistry);
      rm.setLocalRemotePort(localRemotePort);
      rm.setDiscoveryRegistryFactory(discoveryRegistryFactory);

      return rm;
   }

   protected DiscoveryRegistryFactoryImpl createDiscoveryRegistryFactory(String remoteHost, int remotePort)
   {
      return createDiscoveryRegistryFactory(remoteHost, remotePort, null);
   }

   protected DiscoveryRegistryFactoryImpl createDiscoveryRegistryFactory(String remoteHost, int remotePort,
         RegistryInfoDirectory registryInfoDirectory)
   {
      DiscoveryRegistryFactoryImpl discoveryRegistryFactory = new DiscoveryRegistryFactoryImpl(remoteHost, remotePort);
      discoveryRegistryFactory.setRegistryInfoDirectory(registryInfoDirectory);

      return discoveryRegistryFactory;
   }
}