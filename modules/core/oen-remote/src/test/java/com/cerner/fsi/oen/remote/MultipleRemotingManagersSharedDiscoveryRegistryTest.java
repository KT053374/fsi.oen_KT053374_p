package com.cerner.fsi.oen.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.ArrayUtils;
import org.junit.*;

import com.cerner.fsi.oen.remote.test.MockObject;
import com.cerner.fsi.oen.remote.test.MockObjectImpl;

@Ignore
public class MultipleRemotingManagersSharedDiscoveryRegistryTest extends BaseRemoteTest
{
   private static final int REMOTING_MANAGERS_COUNT = 4;

   protected DiscoveryRegistryFactoryImpl localDrf;

   protected RegistryInfoDirectory[] rid = new RegistryInfoDirectory[REMOTING_MANAGERS_COUNT];

   protected RemotingManagerImpl[] rm = new RemotingManagerImpl[REMOTING_MANAGERS_COUNT];

   @Before
   @Override
   public void setUp()
   {
      super.setUp();

      int discoveryPort = newPort();

      for (int i = 0; i < REMOTING_MANAGERS_COUNT; i++)
      {
         rid[i] = new RegistryInfoDirectoryImpl();
      }

      // Create multiple Remoting Managers 1-4 with a shared Discovery Registry local to Remoting
      // Manager 1.
      localDrf = createDiscoveryRegistryFactory(LOCALHOST, discoveryPort, rid[0]);
      rm[0] = createRemotingManager(createRmiRegistry(discoveryPort), discoveryPort, localDrf);

      for (int i = 1; i < REMOTING_MANAGERS_COUNT; i++)
      {
         int port = newPort();

         // Create each remoting manager with a separate Discovery Registry Factory so that they
         // have separate Registry Info Directories.
         DiscoveryRegistryFactory drf = createDiscoveryRegistryFactory(LOCALHOST, discoveryPort, rid[i]);

         rm[i] = createRemotingManager(createRmiRegistry(port), port, drf);
      }
   }

   @After
   @Override
   public void tearDown() throws RemoteException, NotBoundException
   {
      disconnectAll();

      super.tearDown();
   }

   protected void connectAll() throws RemoteException
   {
      for (int i = 0; i < REMOTING_MANAGERS_COUNT; i++)
      {
         assertFalse(rm[i].isConnected());

         rm[i].connect();

         assertTrue(rm[i].isConnected());
         assertEquals(0, rm[i].getLocalRegistrations().size());
      }

      assertAllDiscovered(rm);
   }

   protected void disconnectAll()
   {
      for (int i = 0; i < REMOTING_MANAGERS_COUNT; i++)
      {
         rm[i].disconnect();
      }

      assertAllDisconnected();
   }

   /**
    * Connect several Remoting Managers, and as each is connected, ensure each is aware of the
    * others. Then, disconnect each and ensure the connected Remoting Managers are no longer aware
    * of the disconnected ones.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testConnectDisconnect() throws RemoteException, NotBoundException
   {
      // Connect the Remoting Manager hosting the local Discovery Registry first.
      rm[0].connect();
      assertTrue(rm[0].isConnected());

      // Connect each of the additional Remoting Managers.

      rm[1].connect();
      assertTrue(rm[1].isConnected());

      // RM 1 and RM 2 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[1]);
      assertDiscoveredRemotingManagers(rm[1], rm[0]);
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      rm[2].connect();
      assertTrue(rm[2].isConnected());

      // RMs 1-3 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[1], rm[2]);
      assertDiscoveredRemotingManagers(rm[1], rm[0], rm[2]);
      assertDiscoveredRemotingManagers(rm[2], rm[0], rm[1]);
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      rm[3].connect();
      assertTrue(rm[3].isConnected());

      // RMs 1-4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[1], rm[2], rm[3]);
      assertDiscoveredRemotingManagers(rm[1], rm[0], rm[2], rm[3]);
      assertDiscoveredRemotingManagers(rm[2], rm[0], rm[1], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[0], rm[1], rm[2]);

      // Same as above.
      assertAllDiscovered(rm[0], rm[1], rm[2], rm[3]);

      // Disconnect RM 3.

      rm[2].disconnect();
      assertFalse(rm[2].isConnected());

      // RMs 1, 2, and 4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[1], rm[3]);
      assertDiscoveredRemotingManagers(rm[1], rm[0], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[0], rm[1]);
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 2.

      rm[1].disconnect();
      assertFalse(rm[1].isConnected());

      // RMs 1, and 4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[0]);
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());

      // Reconnect RM 3.

      rm[2].connect();
      assertTrue(rm[2].isConnected());

      // RMs 1, 3, and 4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[2], rm[3]);
      assertDiscoveredRemotingManagers(rm[2], rm[0], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[0], rm[2]);
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 4.

      rm[3].disconnect();
      assertFalse(rm[3].isConnected());

      // RMs 1 and 3 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[2]);
      assertDiscoveredRemotingManagers(rm[2], rm[0]);
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 3.

      rm[2].disconnect();
      assertFalse(rm[2].isConnected());

      // RMs 1 remains.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      // Reconnect RM 3.

      rm[2].connect();
      assertTrue(rm[2].isConnected());

      // RMs 1 and 3 are aware of each other.
      assertDiscoveredRemotingManagers(rm[0], rm[2]);
      assertDiscoveredRemotingManagers(rm[2], rm[0]);
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 3.

      rm[2].disconnect();
      assertFalse(rm[2].isConnected());

      // RM 1 remains.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      rm[0].disconnect();
      assertFalse(rm[0].isConnected());
   }

   /**
    * Connect several Remoting Managers, without a Discovery Registry or Registry Info, and as each
    * is connected, verify the Remoting Managers are unable to become aware of each other.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testConnectDisconnect_WithDiscoveryDisconnect() throws RemoteException, NotBoundException
   {
      // Do not connect the Remoting Manager hosting the local Discovery Registry.
      assertFalse(rm[0].isConnected());

      // Connect each of the additional Remoting Managers.

      rm[1].connect();
      assertTrue(rm[1].isConnected());

      rm[2].connect();
      assertTrue(rm[2].isConnected());

      rm[3].connect();
      assertTrue(rm[3].isConnected());

      // Assert they are all unaware of each other.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());
   }

   /**
    * Connect several Remoting Managers, without a Discovery Registry but with Registry Info, and as
    * each is connected, ensure each is aware of the others. Then, disconnect each and ensure the
    * connected Remoting Managers are no longer aware of the disconnected ones.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testConnectDisconnect_WithDiscoveryDisconnect_WithRegistryInfo() throws RemoteException, NotBoundException
   {
      addRegistryInfo(rm);

      // Connect Remoting Managers 1 - 3 (but not the Remoting Manager hosting the Discovery
      // Registry).

      rm[1].connect();
      assertTrue(rm[1].isConnected());

      // RM 2 is not aware of any other RM.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      rm[2].connect();
      assertTrue(rm[2].isConnected());

      // RMs 2-3 are aware of each other.
      assertDiscoveredRemotingManagers(rm[1], rm[2]);
      assertDiscoveredRemotingManagers(rm[2], rm[1]);
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      rm[3].connect();
      assertTrue(rm[3].isConnected());

      // RMs 2-4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[1], rm[2], rm[3]);
      assertDiscoveredRemotingManagers(rm[2], rm[1], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[1], rm[2]);
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());

      // Same as above.
      assertAllDiscovered(rm[1], rm[2], rm[3]);

      // Disconnect RM 3.

      rm[2].disconnect();
      assertFalse(rm[2].isConnected());

      // RMs 2 and 4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[1], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[1]);
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 2.

      rm[1].disconnect();
      assertFalse(rm[1].isConnected());

      // RM 4 is not aware of another RM.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      // Reconnect RM 3.

      rm[2].connect();
      assertTrue(rm[2].isConnected());

      // RMs 3 and 4 are aware of each other.
      assertDiscoveredRemotingManagers(rm[2], rm[3]);
      assertDiscoveredRemotingManagers(rm[3], rm[2]);
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 4.

      rm[3].disconnect();
      assertFalse(rm[3].isConnected());

      // RM 3 is not aware of another RM.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());

      // Disconnect RM 3.

      rm[2].disconnect();
      assertFalse(rm[2].isConnected());

      // Still not aware.
      assertEquals(0, rm[0].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[1].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[2].getDiscoveredRemotingManagerBindNames().size());
      assertEquals(0, rm[3].getDiscoveredRemotingManagerBindNames().size());
   }

   /**
    * Register an object to the Remoting Manager that hosts the Discovery Registry and ensure that
    * the object can be retrieved from the other Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve();
   }

   /**
    * Register an object to the Remoting Manager that hosts the Discovery Registry and ensure that
    * the object can be retrieved from the other Remoting Managers. Allow all Remoting Managers to
    * lazily connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_LazyConnect() throws RemoteException, NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testRegisterRetrieve();
   }

   private void _testRegisterRetrieve() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();
      MockObject testObject = new MockObjectImpl(testObjectData);

      // Register the object in Remoting Manager 1 (Discovery Registry).
      registerObject(rm[0], testObjectName, testObject, DEFAULT_PRIORITY);

      // Object is local only to Remoting Manager 1, but not 2-4
      assertLocalRegistration(testObjectName, rm[0], rm[1], rm[2], rm[3]);

      // Object can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, rm);

      // Grab remote registrations before reconnection.
      RemoteRegistration[] beforeReconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[0], rm[1], rm[2],
            rm[3]);

      // Disconnect/reconnect a Remoting Manager.
      rm[3].disconnect();
      assertFalse(rm[3].isConnected());
      rm[3].connect();
      assertTrue(rm[3].isConnected());

      assertRetrievableAfterReconnect(testObjectName, testObjectData, beforeReconnectRemoteRegistrations, rm[3], null, rm[0],
            rm[1], rm[2]);
   }

   /**
    * Register an object to a Remoting Manager that does not host the Discovery Registry and ensure
    * that the other Remoting Managers can retrieve the object when the Remoting Manager that hosts
    * the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithDiscoveryDisconnect() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithDiscoveryDisconnect(false);
   }

   /**
    * Register an object to a Remoting Manager that does not host the Discovery Registry and ensure
    * that the other Remoting Managers can retrieve the object when the Remoting Manager that hosts
    * the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithDiscoveryDrop() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithDiscoveryDisconnect(true);
   }

   private void _testRegisterRetrieve_WithDiscoveryDisconnect(boolean drop) throws RemoteException, NotBoundException
   {
      String testObjectName1 = "testObject1";
      String testObjectData1 = newTestObjectData();
      MockObject testObject1 = new MockObjectImpl(testObjectData1);

      // Register the object in Remoting Manager 2 (not the Discovery Registry).
      registerObject(rm[1], testObjectName1, testObject1, DEFAULT_PRIORITY);

      // Grab remote registrations of other Remoting Managers not hosting the Discovery Registry
      // before disconnection.
      RemoteRegistration[] beforeDisconnectRemoteRegistrationsObject1 = getAllRemoteRegistrations(testObjectName1, rm[1], rm[2],
            rm[3]);

      if (drop)
      {
         disconnectRmiRegistry(rm[0]);
         assertTrue(rm[0].isConnected());
      }
      else
      {
         rm[0].disconnect();
         assertFalse(rm[0].isConnected());
      }

      assertAllRetrievableAfterDiscoveryDisconnected(drop, testObjectName1, testObjectData1,
            beforeDisconnectRemoteRegistrationsObject1, rm[0], rm[1], rm[2], rm[3]);

      // Register an additional, different object in Remoting Manager 3.

      String testObjectName2 = "testObject2";
      String testObjectData2 = newTestObjectData();
      MockObject testObject2 = new MockObjectImpl(testObjectData2);

      registerObject(rm[2], testObjectName2, testObject2, DEFAULT_PRIORITY);

      if (drop)
      {
         assertTrue(rm[0].isConnected());
      }
      else
      {
         // Remoting Manager hosting the Discovery Registry is still not connected.
         assertFalse(rm[0].isConnected());
      }

      // Registered object is retrievable from all Remoting Managers.
      assertAllRetrieveObject(testObjectName2, testObjectData2, rm[1], rm[2], rm[3]);

      //
      // Reconnect a Remoting Manager that has not registered an object.
      //

      // Grab remote registrations before reconnection.
      RemoteRegistration[] beforeReconnectRemoteRegistrationsObject1 = getAllRemoteRegistrations(testObjectName1, rm[1], rm[2],
            rm[3]);
      RemoteRegistration[] beforeReconnectRemoteRegistrationsObject2 = getAllRemoteRegistrations(testObjectName2, rm[1], rm[2],
            rm[3]);

      rm[3].disconnect();
      assertFalse(rm[3].isConnected());
      rm[3].connect();
      assertTrue(rm[3].isConnected());

      assertAllRetrievableAfterReconnectWithoutRegistryInfo(testObjectName1, testObjectData1,
            beforeReconnectRemoteRegistrationsObject1, rm[3], (drop ? rm[0] : null), rm[1], rm[2]);
      assertAllRetrievableAfterReconnectWithoutRegistryInfo(testObjectName2, testObjectData2,
            beforeReconnectRemoteRegistrationsObject2, rm[3], (drop ? rm[0] : null), rm[1], rm[2]);

      //
      // Reconnect Discovery Registry.
      //

      // Reconnect the Remoting Manager that hosts the Discovery Registry.
      if (drop)
      {
         reconnectDroppedRemotingManager(0);
      }
      else
      {
         rm[0].connect();
         assertTrue(rm[0].isConnected());
      }

      // After reconnecting Remoting Manager with Discovery Registry, Remoting Managers that were
      // reconnected are unable to find the registered object.
      assertUnretrievableObject(rm[0], testObjectName1);
      assertUnretrievableObject(rm[3], testObjectName1);
      assertUnretrievableObject(rm[0], testObjectName2);
      assertUnretrievableObject(rm[3], testObjectName2);

      // Other Remoting Managers that could still retrieve the object before are unaffected.
      assertAllRetrieveObject(testObjectName1, testObjectData1, rm[1], rm[2]);
      assertAllRetrieveObject(testObjectName2, testObjectData2, rm[1], rm[2]);

      // Even after reconnections the object data is still reflected in remote registrations
      // retrieved before the reconnections.
      assertAllRemoteRegistrationData(testObjectData1, beforeDisconnectRemoteRegistrationsObject1);
      assertAllRemoteRegistrationData(testObjectData2, beforeReconnectRemoteRegistrationsObject2);
   }

   /*
    * NOTE: no testRegisterRetrieveWithDiscoveryDisconnect_LazyConnect is needed
    * 
    * A lazy connect scenario doesn't make much sense, when there is no Discovery Registry and no
    * Registry Info Directory; Remoting Managers cannot become aware of each other [see
    * testConnectDisconnect_WithDiscoveryDisconnect()].
    */

   /**
    * Register an object to a Remoting Manager that does not host the Discovery Registry and ensure
    * that the other Remoting Managers can retrieve the object when the Remoting Manager that hosts
    * the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithDiscoveryDisconnect_WithRegistryInfo() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithDiscoveryDisconnect_WithRegistryInfo(false);
   }

   /**
    * Register an object to a Remoting Manager that does not host the Discovery Registry and ensure
    * that the other Remoting Managers can retrieve the object when the Remoting Manager that hosts
    * the Discovery Registry is disconnected. Allow all Remoting Managers to lazily connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithDiscoveryDisconnect_WithRegistryInfo_LazyConnect() throws RemoteException,
         NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testRegisterRetrieve_WithDiscoveryDisconnect_WithRegistryInfo(false);
   }

   /**
    * Register an object to a Remoting Manager that does not host the Discovery Registry and ensure
    * that the other Remoting Managers can retrieve the object when the Remoting Manager that hosts
    * the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithDiscoveryDrop_WithRegistryInfo() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithDiscoveryDisconnect_WithRegistryInfo(true);
   }

   private void _testRegisterRetrieve_WithDiscoveryDisconnect_WithRegistryInfo(boolean drop) throws RemoteException,
         NotBoundException
   {
      addRegistryInfo(rm);

      String testObjectName1 = "testObject1";
      String testObjectData1 = newTestObjectData();
      MockObject testObject1 = new MockObjectImpl(testObjectData1);

      // Register the object in Remoting Manager 2 (not the Discovery Registry).
      registerObject(rm[1], testObjectName1, testObject1, DEFAULT_PRIORITY);

      // Grab remote registrations of other Remoting Managers not hosting the Discovery Registry
      // before disconnection.
      RemoteRegistration[] beforeDisconnectRemoteRegistrationsObject1 = getAllRemoteRegistrations(testObjectName1, rm[1], rm[2],
            rm[3]);

      if (drop)
      {
         disconnectRmiRegistry(rm[0]);
         assertTrue(rm[0].isConnected());
      }
      else
      {
         rm[0].disconnect();
         assertFalse(rm[0].isConnected());
      }

      assertAllRetrievableAfterDiscoveryDisconnected(drop, testObjectName1, testObjectData1,
            beforeDisconnectRemoteRegistrationsObject1, rm[0], rm[1], rm[2], rm[3]);

      // Register an additional, different object in Remoting Manager 3.

      String testObjectName2 = "testObject2";
      String testObjectData2 = newTestObjectData();
      MockObject testObject2 = new MockObjectImpl(testObjectData2);

      registerObject(rm[2], testObjectName2, testObject2, DEFAULT_PRIORITY);

      if (!drop)
      {
         // Remoting Manager hosting the Discovery Registry is still not connected.
         assertFalse(rm[0].isConnected());
      }

      // Grab remote registrations of other Remoting Managers not hosting the Discovery Registry
      // before disconnection.
      RemoteRegistration[] beforeDisconnectRemoteRegistrationsObject2 = getAllRemoteRegistrations(testObjectName2, rm[1], rm[2],
            rm[3]);

      assertAllRetrievableAfterDiscoveryDisconnected(drop, testObjectName2, testObjectData2,
            beforeDisconnectRemoteRegistrationsObject2, rm[0], rm[1], rm[2], rm[3]);

      //
      // Reconnect a Remoting Manager that has not registered an object.
      //

      // Grab remote registrations before reconnection.
      RemoteRegistration[] beforeReconnectRemoteRegistrationsObject1 = getAllRemoteRegistrations(testObjectName1, rm[1], rm[2],
            rm[3]);
      RemoteRegistration[] beforeReconnectRemoteRegistrationsObject2 = getAllRemoteRegistrations(testObjectName2, rm[1], rm[2],
            rm[3]);

      rm[3].disconnect();
      assertFalse(rm[3].isConnected());
      rm[3].connect();
      assertTrue(rm[3].isConnected());

      assertRetrievableAfterReconnect(testObjectName1, testObjectData1, beforeReconnectRemoteRegistrationsObject1, rm[3],
            (drop ? rm[0] : null), rm[1], rm[2]);
      assertRetrievableAfterReconnect(testObjectName2, testObjectData2, beforeReconnectRemoteRegistrationsObject2, rm[3],
            (drop ? rm[0] : null), rm[1], rm[2]);

      //
      // Reconnect Discovery Registry.
      //

      // Reconnect the Remoting Manager that hosts the Discovery Registry.
      if (drop)
      {
         reconnectDroppedRemotingManager(0);
      }
      else
      {
         rm[0].connect();
         assertTrue(rm[0].isConnected());
      }

      // All Remoting Managers can still retrieve the objects.
      assertAllRetrieveObject(testObjectName1, testObjectData1, rm[0], rm[1], rm[2], rm[3]);
      assertAllRetrieveObject(testObjectName2, testObjectData2, rm[0], rm[1], rm[2], rm[3]);

      // Even after reconnections the object data is still reflected in remote registrations
      // retrieved before the reconnections.
      assertAllRemoteRegistrationData(testObjectData1, beforeDisconnectRemoteRegistrationsObject1);
      assertAllRemoteRegistrationData(testObjectData2, beforeDisconnectRemoteRegistrationsObject2);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * highest priority version of the object is retrieved from all Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithPriorities() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithPriorities();
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * highest priority version of the object is retrieved from all Remoting Managers. Allow all
    * Remoting Managers to lazily connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithPriorities_LazyConnect() throws RemoteException, NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testRegisterRetrieve_WithPriorities();
   }

   private void _testRegisterRetrieve_WithPriorities() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();
      MockObject testObject = new MockObjectImpl(testObjectData);

      // Register the object in Remoting Manager 1 (Discovery Registry).
      // Use default priority.
      registerObject(rm[0], testObjectName, testObject, DEFAULT_PRIORITY);

      // Object is local only to Remoting Manager 1.
      assertLocalRegistration(testObjectName, rm[0], rm[1], rm[2], rm[3]);

      // Object can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Grab remote registrations before new priority objects are registered.
      RemoteRegistration[] beforeNewPriorityRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[0], rm[1], rm[2],
            rm[3]);

      // Register an object with same name in Remoting Manager 2, different than the one that has
      // the existing object. Use a higher priority. This object should take precedence when
      // retrieved from all Remoting Managers.

      String higherPriorityTestObjectData = testObjectData + "-Priority" + HIGHER_PRIORITY;

      registerObject(rm[1], testObjectName, new MockObjectImpl(higherPriorityTestObjectData), HIGHER_PRIORITY);

      // Object is local only to Remoting Manager 1 and 2, but not 3-4
      assertLocalRegistration(testObjectName, rm[0], rm[2], rm[3]);
      assertLocalRegistration(testObjectName, rm[1], rm[2], rm[3]);

      // Object with higher priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, higherPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Object with higher priority is reflected in remote registrations retrieved before
      // registering the new higher priority version of the object.
      assertAllRemoteRegistrationData(higherPriorityTestObjectData, beforeNewPriorityRemoteRegistrations);

      // Register an object with same name in Remoting Manager 3, different than the one that has
      // the existing object. Use a lower priority. This object should not take precedence and be
      // ignored when attempting to retrieve from all Remoting Managers, instead the same
      // higher-priority object from before will be retrieved.

      String lesserPriorityTestObjectData = testObjectData + "-Priority" + LESSER_PRIORITY;

      registerObject(rm[2], testObjectName, new MockObjectImpl(lesserPriorityTestObjectData), LESSER_PRIORITY);

      // Object is local only to Remoting Manager 1-3, but not 4.
      assertLocalRegistration(testObjectName, rm[0], rm[3]);
      assertLocalRegistration(testObjectName, rm[1], rm[3]);
      assertLocalRegistration(testObjectName, rm[2], rm[3]);

      // Object with higher priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, higherPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Register an object with same name in Remoting Manager 4, different than the ones that have
      // the existing objects. Use the highest priority. This object should take precedence and be
      // retrieved from all Remoting Managers.

      String highestPriorityTestObjectData = testObjectData + "-Priority" + HIGHEST_PRIORITY;

      registerObject(rm[3], testObjectName, new MockObjectImpl(highestPriorityTestObjectData), HIGHEST_PRIORITY);

      // Object is local to all Remoting Managers 1-4.
      assertLocalRegistration(testObjectName, rm[0]);
      assertLocalRegistration(testObjectName, rm[1]);
      assertLocalRegistration(testObjectName, rm[2]);
      assertLocalRegistration(testObjectName, rm[3]);

      // Object with highest priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Grab remote registrations before reconnection.
      RemoteRegistration[] beforeReconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[0], rm[1], rm[2],
            rm[3]);

      // Disconnect/reconnect a Remoting Manager.
      rm[3].disconnect();
      assertFalse(rm[3].isConnected());
      rm[3].connect();
      assertTrue(rm[3].isConnected());

      // After reconnecting object with higher priority takes precedence.

      assertRetrievableAfterReconnect(testObjectName, higherPriorityTestObjectData, beforeReconnectRemoteRegistrations, rm[3],
            null, rm[0], rm[1], rm[2]);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * highest priority version of the object is retrieved from all Remoting Managers when the
    * Remoting Manager that hosts the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect(false);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * highest priority version of the object is retrieved from all Remoting Managers when the
    * Remoting Manager that hosts the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithPriorities_WithDiscoveryDrop() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect(true);
   }

   private void _testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect(boolean drop) throws RemoteException,
         NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      // Register the object in Remoting Manager 1 (Discovery Registry).
      // Use default priority.
      // (This Remoting Manager will shortly be disconnected and its registered object will be
      // unretrievable.)
      registerObject(rm[0], testObjectName, new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      // Register an object with same name in Remoting Manager 2, different than the one that has
      // the existing object. Use a higher priority. This object should take precedence when
      // retrieved from all Remoting Managers.

      String higherPriorityTestObjectData = testObjectData + "-Priority" + HIGHER_PRIORITY;

      registerObject(rm[1], testObjectName, new MockObjectImpl(higherPriorityTestObjectData), HIGHER_PRIORITY);

      // Register an object with same name in Remoting Manager 3, different than the one that has
      // the existing object. Use a lower priority. This object should not take precedence and be
      // ignored when attempting to retrieve from all Remoting Managers, instead the same
      // higher-priority object from before will be retrieved.

      String lesserPriorityTestObjectData = testObjectData + "-Priority" + LESSER_PRIORITY;

      registerObject(rm[2], testObjectName, new MockObjectImpl(lesserPriorityTestObjectData), LESSER_PRIORITY);

      // Register an object with same name in Remoting Manager 4, different than the ones that have
      // the existing objects. Use the highest priority. This object should take precedence and be
      // retrieved from all Remoting Managers.

      String highestPriorityTestObjectData = testObjectData + "-Priority" + HIGHEST_PRIORITY;

      registerObject(rm[3], testObjectName, new MockObjectImpl(highestPriorityTestObjectData), HIGHEST_PRIORITY);

      // Grab remote registrations of other Remoting Managers not hosting the Discovery Registry
      // before disconnection.
      RemoteRegistration[] beforeDisconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[1], rm[2], rm[3]);
      RemoteRegistration[] withoutInvalidAfterReconnectBeforeDisconnectRemoteRegistrations = getAllRemoteRegistrations(
            testObjectName, rm[1], rm[2]);
      RemoteRegistration[] invalidAfterReconnectBeforeDisconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName,
            rm[3]);

      // Disconnect the Discovery Registry in Remoting Manager 1.
      if (drop)
      {
         disconnectRmiRegistry(rm[0]);
         assertTrue(rm[0].isConnected());

         // Object is local to all Remoting Managers 1-4.
         assertLocalRegistration(testObjectName, rm[0]);
         assertLocalRegistration(testObjectName, rm[1]);
         assertLocalRegistration(testObjectName, rm[2]);
         assertLocalRegistration(testObjectName, rm[3]);
      }
      else
      {
         rm[0].disconnect();
         assertFalse(rm[0].isConnected());

         // Object is local to all Remoting Managers 2-4.
         assertLocalRegistration(testObjectName, rm[1], rm[0]);
         assertLocalRegistration(testObjectName, rm[2], rm[0]);
         assertLocalRegistration(testObjectName, rm[3], rm[0]);
      }

      assertAllRetrievableAfterDiscoveryDisconnected(drop, testObjectName, highestPriorityTestObjectData,
            beforeDisconnectRemoteRegistrations, rm[0], rm[1], rm[2], rm[3]);

      //
      // Reconnect the Remoting Manager that registered the highest priority.
      //

      // Grab remote registrations before reconnection.
      // Since Remoting Manager 4 registered an object and is being reconnected, its entry will be
      // stale and getting the object from the registration will result in Remote Exception because
      // it is a stale entry; otherwise a version of the object with lower priority would be
      // retrievable [see testRegisterUnregister()].
      RemoteRegistration[] beforeReconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[1], rm[2]);
      RemoteRegistration[] staleBeforeReconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[3]);

      rm[3].disconnect();
      assertFalse(rm[3].isConnected());
      rm[3].connect();
      assertTrue(rm[3].isConnected());

      assertAllRetrievableAfterReconnectWithoutRegistryInfo(testObjectName, higherPriorityTestObjectData,
            beforeReconnectRemoteRegistrations, rm[3], (drop ? rm[0] : null), rm[1], rm[2]);

      // Remote registrations grabbed before object was unregistered are now all stale.
      assertAllInvalidRemoteRegistrationData(staleBeforeReconnectRemoteRegistrations);

      //
      // Reconnect Discovery Registry.
      //

      // Reconnect the Remoting Manager that hosts the Discovery Registry.
      if (drop)
      {
         reconnectDroppedRemotingManager(0);
      }
      else
      {
         rm[0].connect();
         assertTrue(rm[0].isConnected());
      }

      // After reconnecting Remoting Manager with Discovery Registry, Remoting Managers that were
      // reconnected are unable to find the registered object.
      assertUnretrievableObject(rm[0], testObjectName);
      assertUnretrievableObject(rm[3], testObjectName);

      // Other Remoting Managers that could still retrieve the object before are unaffected.
      assertAllRetrieveObject(testObjectName, higherPriorityTestObjectData, rm[1], rm[2]);

      // The remote object data is still reflected in remote registrations retrieved before the
      // reconnections, except for the reconnected remoting manager.
      assertAllRemoteRegistrationData(higherPriorityTestObjectData, withoutInvalidAfterReconnectBeforeDisconnectRemoteRegistrations);

      // But the reconnected remoting manager has an invalid registration.
      assertAllInvalidRemoteRegistrationData(invalidAfterReconnectBeforeDisconnectRemoteRegistrations);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * highest priority version of the object is retrieved from all Remoting Managers when the
    * Remoting Manager that hosts the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect_WithRegistryInfo() throws RemoteException,
         NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect_WithRegistryInfo(false);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * highest priority version of the object is retrieved from all Remoting Managers when the
    * Remoting Manager that hosts the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_WithPriorities_WithDiscoveryDrop_WithRegistryInfo() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect_WithRegistryInfo(true);
   }

   private void _testRegisterRetrieve_WithPriorities_WithDiscoveryDisconnect_WithRegistryInfo(boolean drop) throws RemoteException,
         NotBoundException
   {
      addRegistryInfo(rm);

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      // Register the object in Remoting Manager 1 (Discovery Registry).
      // Use default priority.
      // (This Remoting Manager will shortly be disconnected and its registered object will be
      // unretrievable.)
      registerObject(rm[0], testObjectName, new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      // Register an object with same name in Remoting Manager 2, different than the one that has
      // the existing object. Use a higher priority. This object should take precedence when
      // retrieved from all Remoting Managers.

      String higherPriorityTestObjectData = testObjectData + "-Priority" + HIGHER_PRIORITY;

      registerObject(rm[1], testObjectName, new MockObjectImpl(higherPriorityTestObjectData), HIGHER_PRIORITY);

      // Register an object with same name in Remoting Manager 3, different than the one that has
      // the existing object. Use a lower priority. This object should not take precedence and be
      // ignored when attempting to retrieve from all Remoting Managers, instead the same
      // higher-priority object from before will be retrieved.

      String lesserPriorityTestObjectData = testObjectData + "-Priority" + LESSER_PRIORITY;

      registerObject(rm[2], testObjectName, new MockObjectImpl(lesserPriorityTestObjectData), LESSER_PRIORITY);

      // Register an object with same name in Remoting Manager 4, different than the ones that have
      // the existing objects. Use the highest priority. This object should take precedence and be
      // retrieved from all Remoting Managers.

      String highestPriorityTestObjectData = testObjectData + "-Priority" + HIGHEST_PRIORITY;

      registerObject(rm[3], testObjectName, new MockObjectImpl(highestPriorityTestObjectData), HIGHEST_PRIORITY);

      // Grab remote registrations of other Remoting Managers not hosting the Discovery Registry
      // before disconnection.
      RemoteRegistration[] beforeDisconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[1], rm[2], rm[3]);

      // Disconnect the Discovery Registry in Remoting Manager 1.
      if (drop)
      {
         disconnectRmiRegistry(rm[0]);
         assertTrue(rm[0].isConnected());

         // Object is local to all Remoting Managers 1-4.
         assertLocalRegistration(testObjectName, rm[0]);
         assertLocalRegistration(testObjectName, rm[1]);
         assertLocalRegistration(testObjectName, rm[2]);
         assertLocalRegistration(testObjectName, rm[3]);
      }
      else
      {
         rm[0].disconnect();
         assertFalse(rm[0].isConnected());

         // Object is local to all Remoting Managers 2-4.
         assertLocalRegistration(testObjectName, rm[1], rm[0]);
         assertLocalRegistration(testObjectName, rm[2], rm[0]);
         assertLocalRegistration(testObjectName, rm[3], rm[0]);
      }

      assertAllRetrievableAfterDiscoveryDisconnected(drop, testObjectName, highestPriorityTestObjectData,
            beforeDisconnectRemoteRegistrations, rm[0], rm[1], rm[2], rm[3]);

      //
      // Reconnect the Remoting Manager that registered the highest priority.
      //

      // Grab remote registrations before reconnection.
      RemoteRegistration[] beforeReconnectRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[1], rm[2], rm[3]);

      rm[3].disconnect();
      assertFalse(rm[3].isConnected());
      rm[3].connect();
      assertTrue(rm[3].isConnected());

      assertRetrievableAfterReconnect(testObjectName, higherPriorityTestObjectData, beforeReconnectRemoteRegistrations, rm[3],
            (drop ? rm[0] : null), rm[1], rm[2]);

      //
      // Reconnect Discovery Registry.
      //

      // Reconnect the Remoting Manager that hosts the Discovery Registry.
      if (drop)
      {
         reconnectDroppedRemotingManager(0);
      }
      else
      {
         rm[0].connect();
         assertTrue(rm[0].isConnected());
      }

      // All Remoting Managers can still retrieve the objects.
      assertAllRetrieveObject(testObjectName, higherPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Even after reconnections the object data is still reflected in remote registrations
      // retrieved before the reconnections.
      assertAllRemoteRegistrationData(higherPriorityTestObjectData, beforeDisconnectRemoteRegistrations);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities, at once without
    * retrieving any before registering to all, and ensure that the highest priority version of the
    * object is retrieved from all Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_AtOnce_WithPriorities_AllPermutations() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      Collection<List<Integer>> allPriorities = CollectionUtils.permutations(Arrays.asList(DEFAULT_PRIORITY, HIGHER_PRIORITY,
            LESSER_PRIORITY, HIGHEST_PRIORITY));

      for (List<Integer> priorities : allPriorities)
      {
         connectAll();

         registerObjectWithPriorities(testObjectName, testObjectData, ArrayUtils.toPrimitive(priorities.toArray(new Integer[0])),
               rm[0], rm[1], rm[2], rm[3]);

         disconnectAll();
      }
   }

   /**
    * Register an object to different Remoting Managers with varying priorities, at once without
    * retrieving any before registering to all, and ensure that the highest priority version of the
    * object is retrieved from all Remoting Managers. Allow all Remoting Managers to lazily connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_AtOnce_WithPriorities_AllPermutations_LazyConnect() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      Collection<List<Integer>> allPriorities = CollectionUtils.permutations(Arrays.asList(DEFAULT_PRIORITY, LESSER_PRIORITY,
            HIGHEST_PRIORITY, HIGHER_PRIORITY));

      for (List<Integer> priorities : allPriorities)
      {
         assertAllDisconnected();

         registerObjectWithPriorities(testObjectName, testObjectData, ArrayUtils.toPrimitive(priorities.toArray(new Integer[0])),
               rm[0], rm[1], rm[2], rm[3]);

         disconnectAll();
      }
   }

   /**
    * Register an object to different Remoting Managers with varying priorities, at once without
    * retrieving any before registering to all, and ensure that the highest priority version of the
    * object is retrieved from all Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_AtOnce_WithPriorities_AllPermutations_WithDiscoveryDisconnect() throws RemoteException,
         NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      Collection<List<Integer>> allPriorities = CollectionUtils.permutations(Arrays.asList(DEFAULT_PRIORITY, HIGHER_PRIORITY,
            LESSER_PRIORITY, HIGHEST_PRIORITY));

      for (List<Integer> priorities : allPriorities)
      {
         connectAll();

         // Disconnect the Discovery Registry in Remoting Manager 1.
         rm[0].disconnect();

         registerObjectWithPriorities(testObjectName, testObjectData, ArrayUtils.toPrimitive(priorities.toArray(new Integer[0])),
               rm[1], rm[2], rm[3]);

         disconnectAll();
      }
   }

   public void testRegisterRetrieve_AtOnce_WithPriorities_AllPermutations_WithDiscoveryDisconnect_LazyConnect()
         throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      Collection<List<Integer>> allPriorities = CollectionUtils.permutations(Arrays.asList(DEFAULT_PRIORITY, HIGHER_PRIORITY,
            LESSER_PRIORITY, HIGHEST_PRIORITY));

      for (List<Integer> priorities : allPriorities)
      {
         assertAllDisconnected();

         registerObjectWithPriorities(testObjectName, testObjectData, ArrayUtils.toPrimitive(priorities.toArray(new Integer[0])),
               rm[1], rm[2], rm[3]);

         disconnectAll();
      }
   }

   /**
    * Register an object to different Remoting Managers and ensure that the object can be changed
    * and that the change is reflected in all Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_ChangeObjectData();
   }

   /**
    * Register an object to different Remoting Managers and ensure that the object can be changed
    * and that the change is reflected in all Remoting Managers. Allow all Remoting Managers to
    * lazily connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData_LazyConnect() throws RemoteException, NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testRegisterRetrieve_ChangeObjectData();
   }

   private void _testRegisterRetrieve_ChangeObjectData() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();
      MockObject testObject = new MockObjectImpl(testObjectData);

      // Register the object in Remoting Manager 1 (Discovery Registry).
      registerObject(rm[0], testObjectName, testObject, DEFAULT_PRIORITY);

      // Object is local only to Remoting Manager 1, but not 2-4
      assertLocalRegistration(testObjectName, rm[0], rm[1], rm[2], rm[3]);

      // Object can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Object is changeable.
      assertChangeableObject(testObjectName, testObject, rm[0], rm[1], rm[0], rm[1], rm[2], rm[3]);
   }

   /**
    * Register an object to different Remoting Managers and ensure that the object can be changed
    * and that the change is reflected in all Remoting Managers when the Remoting Manager that hosts
    * the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData_WithDiscoveryDisconnect() throws RemoteException, NotBoundException
   {
      connectAll();

      String testObjectName1 = "testObject1";
      String testObjectData1 = newTestObjectData();
      MockObject testObject1 = new MockObjectImpl(testObjectData1);

      // Register the object in Remoting Manager 2 (not the Discovery Registry).
      registerObject(rm[1], testObjectName1, testObject1, DEFAULT_PRIORITY);

      // Object is local only to Remoting Manager 2, but not 1, 3, or 4.
      assertLocalRegistration(testObjectName1, rm[1], rm[0], rm[2], rm[3]);

      // Disconnect the Discovery Registry in Remoting Manager 1.
      rm[0].disconnect();

      // Cannot retrieve object from the disconnected Remoting Manager.
      assertUnretrievableObject(rm[0], testObjectName1);

      // Even with the disconnection of the Discovery Registry, the object can be retrieved from all
      // other Remoting Managers.
      assertAllRetrieveObject(testObjectName1, testObjectData1, rm[1], rm[2], rm[3]);

      // Even with the disconnection of the Discovery Registry, objects registered before the
      // disconnection can be changed.
      assertChangeableObject(testObjectName1, testObject1, rm[1], rm[2], rm[1], rm[2], rm[3]);

      // Register an additional, different object in Remoting Manager 3, after the disconnection.

      String testObjectName2 = "testObject2";
      String testObjectData2 = newTestObjectData();
      MockObject testObject2 = new MockObjectImpl(testObjectData2);

      registerObject(rm[2], testObjectName2, testObject2, DEFAULT_PRIORITY);

      // Even with the disconnection of the Discovery Registry, new objects registered after the
      // disconnection can be changed.
      assertChangeableObject(testObjectName2, testObject2, rm[2], rm[3], rm[1], rm[2], rm[3]);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * object can be changed and that the change is reflected in all Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData_WithPriorities() throws RemoteException, NotBoundException
   {
      connectAll();

      _testRegisterRetrieve_ChangeObjectData_WithPriorities();
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * object can be changed and that the change is reflected in all Remoting Managers. Allow all
    * Remoting Managers to lazily connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData_WithPriorities_LazyConnect() throws RemoteException, NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testRegisterRetrieve_ChangeObjectData_WithPriorities();
   }

   private void _testRegisterRetrieve_ChangeObjectData_WithPriorities() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();
      MockObject testObject = new MockObjectImpl(testObjectData);

      // Register the object in Remoting Manager 1 (Discovery Registry).
      // Use default priority.
      rm[0].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), testObject, DEFAULT_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 2.
      // Use lower priority.
      String lesserPriorityTestObjectData = testObjectData + "-Priority" + LESSER_PRIORITY;
      MockObject lesserPriorityTestObject = new MockObjectImpl(lesserPriorityTestObjectData);
      rm[1].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), lesserPriorityTestObject, LESSER_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 3.
      // Use highest priority.
      String highestPriorityTestObjectData = testObjectData + "-Priority" + HIGHEST_PRIORITY;
      MockObject highestPriorityTestObject = new MockObjectImpl(highestPriorityTestObjectData);
      rm[2].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), highestPriorityTestObject, HIGHEST_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 4.
      // Use higher priority.
      String higherPriorityTestObjectData = testObjectData + "-Priority" + HIGHER_PRIORITY;
      MockObject higherPriorityTestObject = new MockObjectImpl(higherPriorityTestObjectData);
      rm[3].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), higherPriorityTestObject, HIGHER_PRIORITY);

      waitForAllDiscoveries();

      // Object is local to Remoting Managers 1-4.
      assertEquals(1, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(1, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      // Object with highest priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Object is changeable.
      assertChangeableObjectWithPriorities(testObjectName, new MockObject[] { lesserPriorityTestObject, testObject,
            higherPriorityTestObject, highestPriorityTestObject }, 1, rm[1], rm[0], rm[3], rm[2]);
   }

   /**
    * Register an object to different Remoting Managers with varying priorities and ensure that the
    * object can be changed and that the change is reflected in all Remoting Managers when the
    * Remoting Manager that hosts the Discovery Registry is disconnected.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData_WithPriorities_WithDiscoveryDisconnect() throws RemoteException,
         NotBoundException
   {
      connectAll();

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();
      MockObject testObject = new MockObjectImpl(testObjectData);

      // Register the object in Remoting Manager 1 (Discovery Registry).
      // Use default priority.
      rm[0].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), testObject, DEFAULT_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 2.
      // Use lower priority.
      String lesserPriorityTestObjectData = testObjectData + "-Priority" + LESSER_PRIORITY;
      MockObject lesserPriorityTestObject = new MockObjectImpl(lesserPriorityTestObjectData);
      rm[1].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), lesserPriorityTestObject, LESSER_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 3.
      // Use highest priority.
      String highestPriorityTestObjectData = testObjectData + "-Priority" + HIGHEST_PRIORITY;
      MockObject highestPriorityTestObject = new MockObjectImpl(highestPriorityTestObjectData);
      rm[2].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), highestPriorityTestObject, HIGHEST_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 4.
      // Use higher priority.
      String higherPriorityTestObjectData = testObjectData + "-Priority" + HIGHER_PRIORITY;
      MockObject higherPriorityTestObject = new MockObjectImpl(higherPriorityTestObjectData);
      rm[3].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), higherPriorityTestObject, HIGHER_PRIORITY);

      waitForAllDiscoveries();

      // Disconnect the Discovery Registry in Remoting Manager 1.
      rm[0].disconnect();

      // Object is local to all Remoting Managers 2-4.
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(1, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      // Cannot retrieve object from the disconnected Remoting Manager.
      assertUnretrievableObject(rm[0], testObjectName);

      // Even with the disconnection of the Discovery Registry, objects registered before the
      // disconnection can be changed.
      assertChangeableObjectWithPriorities(testObjectName, new MockObject[] { lesserPriorityTestObject, testObject,
            higherPriorityTestObject, highestPriorityTestObject }, 0, rm[1], rm[3], rm[2]);

      // Unregister the last remaining object, the lesser priority object.
      rm[1].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));

      // Register an additional, different object in Remoting Manager 3.

      String testObjectName2 = "testObject2";
      String testObjectData2 = newTestObjectData();
      MockObject testObject2 = new MockObjectImpl(testObjectData2);

      // Register the object with same name, different data in Remoting Manager 2.
      // Use highest priority.
      String highestPriorityTestObjectData2 = testObjectData + "-Priority" + HIGHEST_PRIORITY;
      MockObject highestPriorityTestObject2 = new MockObjectImpl(highestPriorityTestObjectData2);
      rm[1].registerObject(new RemoteObjectKey(testObjectName2, MockObject.class), highestPriorityTestObject2, HIGHEST_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 3.
      // Use lesser priority.
      String lesserPriorityTestObjectData2 = testObjectData + "-Priority" + LESSER_PRIORITY;
      MockObject lesserPriorityTestObject2 = new MockObjectImpl(lesserPriorityTestObjectData2);
      rm[2].registerObject(new RemoteObjectKey(testObjectName2, MockObject.class), lesserPriorityTestObject2, LESSER_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 4.
      // Use higher priority.
      String higherPriorityTestObjectData2 = testObjectData2 + "-Priority" + HIGHER_PRIORITY;
      MockObject higherPriorityTestObject2 = new MockObjectImpl(higherPriorityTestObjectData2);
      rm[3].registerObject(new RemoteObjectKey(testObjectName2, MockObject.class), higherPriorityTestObject2, HIGHER_PRIORITY);

      waitForAllDiscoveries();

      // Object is local to all Remoting Managers 2-4.
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(1, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      // Even with the disconnection of the Discovery Registry, new objects registered after the
      // disconnection can be changed on the originally registered reference, and re-retrieving the
      // object reflects the change in all Remoting Managers.

      assertChangeableObjectWithPriorities(testObjectName2, new MockObject[] { lesserPriorityTestObject2, testObject2,
            higherPriorityTestObject2, highestPriorityTestObject2 }, 0, rm[2], rm[3], rm[1]);
   }

   /**
    * Register an object to the Remoting Manager that hosts the Discovery Registry and ensure that
    * the object can be retrieved from the other Remoting Managers, then unregister the same object
    * and re-register it under the same priority with different data and ensure the object with new
    * data can be retrieved from all Remoting Managers.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testUnregisterReRegister() throws RemoteException, NotBoundException
   {
      connectAll();

      _testUnregisterReRegister();
   }

   /**
    * Register an object to the Remoting Manager that hosts the Discovery Registry and ensure that
    * the object can be retrieved from the other Remoting Managers, then unregister the same object
    * and re-register it under the same priority with different data and ensure the object with new
    * data can be retrieved from all Remoting Managers. Allow all Remoting Managers to lazily
    * connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testUnregisterReRegister_LazyConnect() throws RemoteException, NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testUnregisterReRegister();
   }

   private void _testUnregisterReRegister() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      // Register the object in Remoting Manager 1 (Discovery Registry).
      rm[0].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData),
            DEFAULT_PRIORITY);

      waitForAllDiscoveries();

      // Object is local only to Remoting Manager 1, but not 2.
      assertEquals(1, rm[0].getLocalRegistrations().size());
      assertEquals(0, rm[1].getLocalRegistrations().size());

      // Object can be retrieved from all Remoting Managers.
      assertRetrieveObject(rm[0], testObjectName, testObjectData);
      assertRetrieveObject(rm[1], testObjectName, testObjectData);

      // Grab remote registrations before the object is unregistered.
      RemoteRegistration[] beforeUnregisteredRemoteRegistrations = getAllRemoteRegistrations(testObjectName, rm[0], rm[1]);

      // Object can be unregistered.
      rm[0].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(0, rm[0].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Remote registrations grabbed before object was unregistered are now all stale and invalid.
      assertAllInvalidRemoteRegistrationData(beforeUnregisteredRemoteRegistrations);

      // Register object with same name, different data, same Remoting Manager with which it was
      // originally registered.

      testObjectData = newTestObjectData();

      rm[0].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData),
            DEFAULT_PRIORITY);

      waitForAllDiscoveries();

      // Object is local only to Remoting Manager 1, but not 2.
      assertEquals(1, rm[0].getLocalRegistrations().size());
      assertEquals(0, rm[1].getLocalRegistrations().size());

      // Object can be retrieved from all Remoting Managers.
      assertRetrieveObject(rm[0], testObjectName, testObjectData);
      assertRetrieveObject(rm[1], testObjectName, testObjectData);

      // Object can be unregistered.

      rm[0].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertUnretrievableObject(rm[0], testObjectName);
      assertUnretrievableObject(rm[1], testObjectName);

      // Register object with same name, different data, different Remoting Manager than the one
      // with which it was originally registered.

      testObjectData = newTestObjectData();

      rm[1].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData),
            DEFAULT_PRIORITY);

      // Object is local only to Remoting Manager 2, but not 1.
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());

      // Object can be retrieved from all Remoting Managers.
      assertRetrieveObject(rm[0], testObjectName, testObjectData);
      assertRetrieveObject(rm[1], testObjectName, testObjectData);

      // Disconnecting the Remoting Manager with the registered object unregisters the object.
      rm[1].disconnect();
      assertEquals(0, rm[1].getLocalRegistrations().size());

      assertUnretrievableObject(rm[0], testObjectName);
      assertUnretrievableObject(rm[1], testObjectName);
   }

   @Test
   public void testUnregisterReRegister_WithPriorities() throws RemoteException, NotBoundException
   {
      connectAll();

      _testUnregisterReRegister_WithPriorities();
   }

   @Test
   public void testUnregisterReRegister_WithPriorities_LazyConnect() throws RemoteException, NotBoundException
   {
      // No connectAll() to allow for lazy connect on retrieve.
      assertAllDisconnected();

      _testUnregisterReRegister_WithPriorities();
   }

   private void _testUnregisterReRegister_WithPriorities() throws RemoteException, NotBoundException
   {
      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      // Register the object in Remoting Manager 1 (Discovery Registry).
      // Use default priority.
      rm[0].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData),
            DEFAULT_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 2.
      // Use lower priority.
      String lesserPriorityTestObjectData = testObjectData + "-Priority" + LESSER_PRIORITY;
      rm[1].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(lesserPriorityTestObjectData),
            LESSER_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 3.
      // Use highest priority.
      String highestPriorityTestObjectData = testObjectData + "-Priority" + HIGHEST_PRIORITY;
      rm[2].registerObject(new RemoteObjectKey(testObjectName, MockObject.class),
            new MockObjectImpl(highestPriorityTestObjectData), HIGHEST_PRIORITY);

      // Register the object with same name, different data in Remoting Manager 4.
      // Use higher priority.
      String higherPriorityTestObjectData = testObjectData + "-Priority" + HIGHER_PRIORITY;
      rm[3].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(higherPriorityTestObjectData),
            HIGHER_PRIORITY);

      waitForAllDiscoveries();

      // Object is local to Remoting Managers 1-4.
      assertEquals(1, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(1, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      // Object with highest priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Unregister the object with highest priority from Remoting Manager 3. The object with
      // higher, not highest priority will take precedence.

      rm[2].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(1, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(0, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with higher, not highest priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, higherPriorityTestObjectData, rm[1], rm[2], rm[3]);

      // Unregister the object with higher priority from Remoting Manager 4. The object with default
      // priority will take precedence.

      rm[3].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(1, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(0, rm[2].getLocalRegistrations().size());
      assertEquals(0, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with default priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Unregister the object with default priority from Remoting Manager 1. The object with lesser
      // priority will take precedence.

      rm[0].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(0, rm[2].getLocalRegistrations().size());
      assertEquals(0, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with lesser priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, lesserPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Re-register the object with default priority in Remoting Manager 3. The object with default
      // priority will take precedence.

      rm[2].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData),
            DEFAULT_PRIORITY);
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(1, rm[2].getLocalRegistrations().size());
      assertEquals(0, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with default priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Re-register the object with highest priority in Remoting Manager 4. The object with
      // highest priority will take precedence.

      rm[3].registerObject(new RemoteObjectKey(testObjectName, MockObject.class),
            new MockObjectImpl(highestPriorityTestObjectData), HIGHEST_PRIORITY);
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(1, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with highest priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Unregister the object with default priority from Remoting Manager 3. The object with
      // highest priority will still take precedence.

      rm[2].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(0, rm[2].getLocalRegistrations().size());
      assertEquals(1, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with highest priority can still be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Unregister the object with highest priority from Remoting Manager 4. The object with
      // lesser priority will now take precedence.

      rm[3].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());
      assertEquals(0, rm[2].getLocalRegistrations().size());
      assertEquals(0, rm[3].getLocalRegistrations().size());

      waitForAllDiscoveries();

      // Object with lesser priority is now retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, lesserPriorityTestObjectData, rm[0], rm[1], rm[2], rm[3]);

      // Disconnecting the Remoting Manager with the registered object unregisters the object.
      rm[1].disconnect();

      assertEquals(0, rm[1].getLocalRegistrations().size());
      assertUnretrievableObject(rm[0], testObjectName);
      assertUnretrievableObject(rm[1], testObjectName);
      assertUnretrievableObject(rm[2], testObjectName);
      assertUnretrievableObject(rm[3], testObjectName);
   }

   /**
    * Register an object to a Remoting Manager, then attempt to register the object from a different
    * remoting manager that can retrieve the same object. The object can only be unregistered from
    * the Remoting Manager with which it was originally registered, but attempting to unregister it
    * from a different one causes no error, just nothing happens.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testUnknownObjectNames() throws RemoteException, NotBoundException
   {
      connectAll();

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();
      MockObject testObject = new MockObjectImpl(testObjectData);

      // Register the object in Remoting Manager 2 (non-Discovery Registry).
      rm[1].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), testObject, DEFAULT_PRIORITY);

      waitForAllDiscoveries();

      // Object is local only to Remoting Manager 2, but not 1.
      assertEquals(0, rm[0].getLocalRegistrations().size());
      assertEquals(1, rm[1].getLocalRegistrations().size());

      // Object can be retrieved from all Remoting Managers.
      assertRetrieveObject(rm[0], testObjectName, testObjectData);
      assertRetrieveObject(rm[1], testObjectName, testObjectData);

      // Cannot unregister the object except from the Remoting Manager with which it was originally
      // registered. It will be unknown to the other Remoting Manager.

      // No error is thrown, but nothing happens.
      rm[0].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));

      waitForAllDiscoveries();

      assertEquals(1, rm[1].getLocalRegistrations().size());

      // Object can be retrieved from all Remoting Managers.
      assertRetrieveObject(rm[0], testObjectName, testObjectData);
      assertRetrieveObject(rm[1], testObjectName, testObjectData);

      // Unregistered automatically when disconnected.
      rm[1].disconnect();

      assertEquals(0, rm[1].getLocalRegistrations().size());
      assertUnretrievableObject(rm[0], testObjectName);
      assertUnretrievableObject(rm[1], testObjectName);

      // Disconnect the Remoting Manager with the Discovery Registry.
      rm[0].disconnect();
   }

   private void assertAllDisconnected()
   {
      for (RemotingManagerImpl rm : this.rm)
      {
         assertFalse(rm.isConnected());
      }
   }

   private void registerObject(RemotingManager rm, String testObjectName, MockObject testObject, int priority)
         throws RemoteException
   {
      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), testObject, priority);

      waitForAllDiscoveries();
   }

   private void registerObjectWithPriorities(String testObjectName, String testObjectData, int priorities[],
         RemotingManagerImpl... rms) throws RemoteException, NotBoundException
   {
      MockObject[] testObjects = new MockObject[rms.length];

      int highestPriorityIndex = 0;

      for (int i = 0; i < rms.length; i++)
      {
         int priority = priorities[i];

         if (priority < priorities[highestPriorityIndex])
            highestPriorityIndex = i;

         String priorityTestObjectData = testObjectData + "-Priority-" + priority;

         testObjects[i] = new MockObjectImpl(priorityTestObjectData);

         rms[i].registerObject(new RemoteObjectKey(testObjectName, MockObject.class), testObjects[i], priority);
      }

      waitForAllDiscoveries();

      for (int i = 0; i < rms.length; i++)
      {
         // Object is local to Remoting Managers 1-4.
         assertEquals(1, rms[i].getLocalRegistrations().size());
      }

      // Object with highest priority can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjects[highestPriorityIndex].getData(), rms);
   }

   private static RemoteRegistration[] getAllRemoteRegistrations(String testObjectName, RemotingManagerImpl... rms)
         throws RemoteException
   {
      List<RemoteRegistration> remoteRegistrations = new ArrayList<RemoteRegistration>(rms.length);
      for (RemotingManagerImpl rm : rms)
      {
         remoteRegistrations.add(getRemoteRegistration(rm, testObjectName));
      }
      return remoteRegistrations.toArray(new RemoteRegistration[0]);
   }

   private void addRegistryInfo(final RemotingManagerImpl... rms)
   {
      for (int i = 0; i < REMOTING_MANAGERS_COUNT; i++)
      {
         rid[i].registerRegistryInfoLookup(new RegistryInfoLookup<DiscoveredRemotingManager>()
         {
            @SuppressWarnings("unchecked")
            @Override
            public Class<? extends DiscoveredRemotingManager>[] getRegistryTypes()
            {
               return new Class[] { DiscoveredRemotingManager.class };
            }

            @Override
            public Collection<RegistryInfo> lookupRegistryInfo()
            {
               Collection<RegistryInfo> registryInfos = new LinkedList<RegistryInfo>();
               if (rms != null)
               {
                  for (RemotingManagerImpl rm : rms)
                  {
                     registryInfos.add(new RegistryInfo(rm.getLocalRemoteHost(), rm.getLocalRemotePort()));
                  }
               }
               return registryInfos;
            }
         });
      }
   }

   private void reconnectDroppedRemotingManager(int index) throws RemoteException
   {
      rm[index] = createRemotingManager(createRmiRegistry(rm[index].localRemotePort), rm[index].localRemotePort,
            createDiscoveryRegistryFactory(LOCALHOST, rm[index].localRemotePort, rid[index]));

      rm[index].connect();
      assertTrue(rm[index].isConnected());
   }

   private static void assertAllRetrieveObject(String testObjectName, String testObjectData, RemotingManagerImpl... rms)
         throws RemoteException
   {
      for (RemotingManagerImpl rm : rms)
      {
         assertRetrieveObject(rm, testObjectName, testObjectData);
      }
   }

   private static void assertLocalRegistration(String testObjectName, RemotingManagerImpl local, RemotingManagerImpl... nonlocals)
   {
      assertLocalRegistrations(new String[] { testObjectName }, local, nonlocals);
   }

   private static void assertLocalRegistrations(String[] testObjectNames, RemotingManagerImpl local,
         RemotingManagerImpl... nonlocals)
   {
      RemoteObjectKey[] keys = new RemoteObjectKey[testObjectNames.length];
      for (int i = 0; i < testObjectNames.length; i++)
      {
         keys[i] = new RemoteObjectKey(testObjectNames[i], MockObject.class);
      }

      assertEquals(testObjectNames.length, local.getLocalRegistrations().size());
      assertEquals(new HashSet<RemoteObjectKey>(Arrays.asList(keys)), local.getLocalRegistrations());

      if (nonlocals != null)
      {
         for (RemotingManagerImpl nonlocal : nonlocals)
         {
            assertEquals(0, nonlocal.getLocalRegistrations().size());
         }
      }
   }

   private static void assertChangeableObject(String testObjectName, MockObject testObject,
         RemotingManagerImpl changeableOriginallyRegistered, RemotingManagerImpl changeableOtherRetrieveable,
         RemotingManagerImpl... allRetrievable) throws RemoteException
   {
      // Object data can be changed on the originally registered reference, and re-retrieving the
      // object reflects the change in all Remoting Managers.

      String testObjectData = newTestObjectData();
      testObject.setData(testObjectData);

      assertAllRetrieveObject(testObjectName, testObjectData, allRetrievable);

      // Object data can be changed on a reference retrieved from the Remoting Manager with which it
      // was originally registered, and re-retrieving the object reflects the change in all Remoting
      // Managers.

      RemoteRegistration registration = changeableOriginallyRegistered.retrieveObject(new RemoteObjectKey(testObjectName,
            MockObject.class));
      assertNotNull(registration);
      testObject = (MockObject) registration.getRegisteredObject();
      testObjectData = newTestObjectData();
      testObject.setData(testObjectData);

      assertAllRetrieveObject(testObjectName, testObjectData, allRetrievable);

      // Object data can be changed on a reference retrieved from a different Remoting Manager than
      // the one with which it was originally registered, and re-retrieving the object reflects the
      // change in all Remoting Managers.

      registration = changeableOtherRetrieveable.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      assertNotNull(registration);
      testObject = (MockObject) registration.getRegisteredObject();
      testObjectData = newTestObjectData();
      testObject.setData(testObjectData);

      assertAllRetrieveObject(testObjectName, testObjectData, allRetrievable);
   }

   private static void assertChangeableObjectWithPriorities(String testObjectName, MockObject[] testObjectByPriority,
         int lastRemainingPriorityIndex, RemotingManagerImpl... changeableByPriority) throws RemoteException
   {
      final int objLen = testObjectByPriority.length;
      final int rmLen = changeableByPriority.length;

      String higherPriorityTestObjectData = testObjectByPriority[objLen - HIGHER_PRIORITY].getData();
      String highestPriorityTestObjectData = testObjectByPriority[objLen - HIGHEST_PRIORITY].getData();

      // Object data can be changed on the originally registered reference, but since these versions
      // of the object are the one registered with default priority, and the one registered with
      // lower priority, changing either of them doesn't affect the object registered with highest
      // priority.

      String testObjectData = newTestObjectData();
      testObjectByPriority[objLen - DEFAULT_PRIORITY].setData(testObjectData);

      String lesserPriorityTestObjectData = newTestObjectData();
      testObjectByPriority[objLen - LESSER_PRIORITY].setData(lesserPriorityTestObjectData);

      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, changeableByPriority);

      // Changing the object with highest priority though causes the changed data to be retrieved.

      highestPriorityTestObjectData = newTestObjectData();
      testObjectByPriority[objLen - HIGHEST_PRIORITY].setData(highestPriorityTestObjectData);

      assertAllRetrieveObject(testObjectName, highestPriorityTestObjectData, changeableByPriority);

      // If the highest priority object is unregistered, the unchanged higher priority object is
      // retrieved.

      changeableByPriority[rmLen - HIGHEST_PRIORITY].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));

      for (int i = 0; i < rmLen - HIGHEST_PRIORITY; i++)
         assertEquals(1, changeableByPriority[i].getLocalRegistrations().size());
      assertEquals(0, changeableByPriority[rmLen - HIGHEST_PRIORITY].getLocalRegistrations().size());

      assertAllRetrieveObject(testObjectName, higherPriorityTestObjectData, changeableByPriority);

      // If the higher priority object is unregistered, the changed default priority object is
      // retrieved.

      changeableByPriority[rmLen - HIGHER_PRIORITY].unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));

      for (int i = 0; i < rmLen - HIGHER_PRIORITY; i++)
         assertEquals(1, changeableByPriority[i].getLocalRegistrations().size());
      assertEquals(0, changeableByPriority[rmLen - HIGHER_PRIORITY].getLocalRegistrations().size());
      assertEquals(0, changeableByPriority[rmLen - HIGHEST_PRIORITY].getLocalRegistrations().size());

      assertAllRetrieveObject(testObjectName, testObjectByPriority[lastRemainingPriorityIndex].getData(), changeableByPriority);
   }

   private static void assertAllRetrievableAfterDiscoveryDisconnected(boolean drop, String testObjectName, String testObjectData,
         RemoteRegistration[] beforeDisconnectRemoteRegistrations, RemotingManagerImpl discovery,
         RemotingManagerImpl... otherRetrievable) throws RemoteException
   {
      // The object can be retrieved from all Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, otherRetrievable);

      // Disconnect the Discovery Registry.
      if (drop)
      {
         disconnectRmiRegistry(discovery);
         assertTrue(discovery.isConnected());
      }
      else
      {
         discovery.disconnect();
         assertFalse(discovery.isConnected());
         assertEquals(0, discovery.getLocalRegistrations().size());
      }

      // Even with the disconnection of the Discovery Registry, the object can be retrieved from all
      // other Remoting Managers.
      assertAllRetrieveObject(testObjectName, testObjectData, otherRetrievable);

      // Even with the disconnection of the Discovery Registry, the object data is still reflected
      // in remote registrations retrieved before the disconnection.
      assertAllRemoteRegistrationData(testObjectData, beforeDisconnectRemoteRegistrations);
   }

   private static void assertAllRetrievableAfterReconnectWithoutRegistryInfo(String testObjectName, String testObjectData,
         RemoteRegistration[] beforeReconnectRemoteRegistrations, RemotingManagerImpl reconnected, RemotingManagerImpl dropped,
         RemotingManagerImpl... otherRetrievable) throws RemoteException
   {
      //
      // Reconnect a Remoting Manager.
      //

      // Disconnect/reconnect a Remoting Manager.
      reconnected.disconnect();
      assertFalse(reconnected.isConnected());
      reconnected.connect();
      assertTrue(reconnected.isConnected());

      // Even though the Remoting Manager reconnects, it is unable to find any other Remoting
      // Managers or their registered objects.
      assertTrue(reconnected.isConnected());
      assertEquals(0, reconnected.getDiscoveredRemotingManagerBindNames().size());

      // // Other Remoting Managers are still aware of each other.
      // // Note: If a Remoting Manager was dropped rather than disconnected, others will still be
      // // aware of it, but objects won't be retrievable from it.
      // RemotingManagerImpl[] allDiscoverable = dropped != null ? (RemotingManagerImpl[])
      // ArrayUtils.add(otherRetrievable, dropped)
      // : otherRetrievable;
      //
      // assertAllDiscoveredExcept(new RemotingManagerImpl[] { reconnected, dropped },
      // allDiscoverable);
      // assertDiscoveredRemotingManagers(reconnected, otherRetrievable);

      // Objects registered by other Remoting Manager can't be found by reconnected Remoting
      // Manager.
      assertEquals(0, reconnected.getLocalRegistrations().size());
      assertUnretrievableObject(reconnected, testObjectName);

      // Even with the reconnection of the Remoting Manager, the object data is still reflected
      // in remote registrations retrieved before the reconnection.
      assertAllRemoteRegistrationData(testObjectData, beforeReconnectRemoteRegistrations);

      // Other Remoting Managers that were not reconnected are unaffected.
      assertAllRetrieveObject(testObjectName, testObjectData, otherRetrievable);
   }

   private static void assertRetrievableAfterReconnect(String testObjectName, String testObjectData,
         RemoteRegistration[] beforeReconnectRemoteRegistrations, RemotingManagerImpl reconnected, RemotingManagerImpl dropped,
         RemotingManagerImpl... otherRetrievable) throws RemoteException
   {
      //
      // Reconnect a Remoting Manager.
      //

      // Disconnect/reconnect a Remoting Manager while the Discovery Registry is offline.
      reconnected.disconnect();
      assertFalse(reconnected.isConnected());
      reconnected.connect();
      assertTrue(reconnected.isConnected());

      RemotingManagerImpl[] allRetrievable = (RemotingManagerImpl[]) ArrayUtils.add(otherRetrievable, reconnected);

      // // Other Remoting Managers are still aware of each other.
      // // Note: If a Remoting Manager was dropped rather than disconnected, others will still be
      // // aware of it, but objects won't be retrievable from it.
      // RemotingManagerImpl[] allDiscoverable = dropped != null ? (RemotingManagerImpl[])
      // ArrayUtils.add(allRetrievable, dropped)
      // : allRetrievable;
      //
      // assertAllDiscoveredExcept(new RemotingManagerImpl[] { reconnected }, allDiscoverable);
      // assertDiscoveredRemotingManagers(reconnected, otherRetrievable);

      // Even with the reconnection of the Remoting Manager, the object data is still reflected
      // in remote registrations retrieved before the reconnection.
      assertAllRemoteRegistrationData(testObjectData, beforeReconnectRemoteRegistrations);

      // All Remoting Managers that were not reconnected are unaffected.
      assertAllRetrieveObject(testObjectName, testObjectData, allRetrievable);
   }

   // Assert that all remoting managers have discovered one another.
   protected static void assertAllDiscovered(RemotingManagerImpl... rms)
   {
      for (RemotingManagerImpl discovering : rms)
      {
         List<RemotingManagerImpl> discovered = new LinkedList<RemotingManagerImpl>(Arrays.asList(rms));
         discovered.remove(discovering);

         assertDiscoveredRemotingManagers(discovering, discovered.toArray(new RemotingManagerImpl[rms.length]));
      }
   }

   // Assert that all remoting managers have discovered one another.
   protected static void assertAllDiscoveredExcept(RemotingManagerImpl[] except, RemotingManagerImpl... rms)
   {
      for (RemotingManagerImpl discovering : rms)
      {
         if (ArrayUtils.contains(except, discovering))
         {
            continue;
         }

         List<RemotingManagerImpl> discovered = new LinkedList<RemotingManagerImpl>(Arrays.asList(rms));
         discovered.remove(discovering);

         assertDiscoveredRemotingManagers(discovering, discovered.toArray(new RemotingManagerImpl[rms.length]));
      }
   }

   protected static void assertDiscoveredRemotingManagers(RemotingManagerImpl discovering, RemotingManagerImpl... discovered)
   {
      Set<String> discoveredBindNames = discovered != null ? new HashSet<String>(discovered.length) : new HashSet<String>(0);

      if (discovered != null)
      {
         for (RemotingManager rm : discovered)
         {
            if (rm != null)
            {
               discoveredBindNames.add(rm.getBindName());
            }
         }
      }

      waitForDiscoveries(discovering);
      assertEquals(discovering + " did not have expected bind names", discoveredBindNames,
            discovering.getDiscoveredRemotingManagerBindNames());
   }

   protected void waitForAllDiscoveries()
   {
      for (RemotingManagerImpl rm : this.rm)
      {
         if (rm.isConnected())
         {
            waitForDiscoveries(rm);
         }
      }
   }

   // Discovery of other Remoting Managers is handled asynchronously in order to avoid deadlocks.
   protected static void waitForDiscoveries(RemotingManagerImpl rm)
   {
      RemoteDiscoveryRequestProcessor<?> qp = rm.remoteDiscoveryRequestProcessor;
      if (qp != null)
      {
         try
         {
            qp.waitForEmptyDiscoveryRequestQueue();
         }
         catch (InterruptedException e)
         {
            Assert.fail();
         }
      }
   }
}
