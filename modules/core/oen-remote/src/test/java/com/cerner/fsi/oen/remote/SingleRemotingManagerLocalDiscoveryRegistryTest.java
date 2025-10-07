package com.cerner.fsi.oen.remote;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import com.cerner.fsi.oen.remote.test.MockObject;
import com.cerner.fsi.oen.remote.test.MockObjectImpl;

@Ignore
public class SingleRemotingManagerLocalDiscoveryRegistryTest extends BaseRemoteTest
{
   protected DiscoveryRegistryFactoryImpl drf;

   protected RemotingManagerImpl rm;

   @Before
   @Override
   public void setUp()
   {
      super.setUp();
   }

   @Override
   public void tearDown() throws RemoteException, NotBoundException
   {
      if (rm != null)
      {
         rm.disconnect();
      }

      super.tearDown();
   }

   /**
    * Connect and disconnect a Remoting Manager.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testConnectDisconnect() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      rm.connect();

      assertTrue(rm.isConnected());

      // Connecting again should have no affect.
      rm.connect();

      assertTrue(rm.isConnected());

      rm.disconnect();

      assertFalse(rm.isConnected());

      // Reconnect after disconnecting.
      rm.connect();

      assertTrue(rm.isConnected());

      rm.disconnect();

      assertFalse(rm.isConnected());

      // Disconnecting again should have no affect.
      rm.disconnect();

      assertFalse(rm.isConnected());
   }

   /**
    * Connect a Remoting Manager using a wildcard host.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    * @throws UnknownHostException
    */
   @Test
   public void testConnectWildcardHost() throws RemoteException, NotBoundException, UnknownHostException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory("0.0.0.0", port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);
      rm.setLocalRemoteHost("0.0.0.0");

      rm.connect();
      assertTrue(rm.isConnected());

      String localHost = InetAddress.getLocalHost().getCanonicalHostName();
      String expectedBindName = RegistryUtils.buildRemoteObjectKey(localHost, port, DiscoveredRemotingManager.class).toBindName();

      assertEquals(expectedBindName, rm.getBindName());
   }

   /**
    * Register an object to a Remoting Manager, then retrieve that object.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      rm.connect();

      assertEquals(0, rm.getLocalRegistrations().size());

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      assertEquals(1, rm.getLocalRegistrations().size());

      RemoteRegistration registration = rm.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      MockObject testObject = (MockObject) registration.getRegisteredObject();

      assertEquals(testObjectData, testObject.getData());

      // Unregistered automatically when disconnected.
      rm.disconnect();

      assertEquals(0, rm.getLocalRegistrations().size());
      assertUnretrievableObject(rm, testObjectName);
   }

   /**
    * Register an object to a Remoting Manager that has not yet been connected. The Remoting Manager
    * will automatically connect.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterNotConnected() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      assertEquals(0, rm.getLocalRegistrations().size());

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      // Remoting manager automatically connected.
      assertTrue(rm.isConnected());
      assertEquals(1, rm.getLocalRegistrations().size());

      // Connecting after auto-connect is fine, and it doesn't affect the registered object.
      rm.connect();
      assertEquals(1, rm.getLocalRegistrations().size());

      String testObjectName2 = "testObject2";
      String testObjectData2 = newTestObjectData();

      // Another object can be registered, since the remoting manager is connected.
      rm.registerObject(new RemoteObjectKey(testObjectName2, MockObject.class), new MockObjectImpl(testObjectData2),
            DEFAULT_PRIORITY);

      assertEquals(2, rm.getLocalRegistrations().size());

      // Unregistered automatically when disconnected.
      rm.disconnect();

      assertEquals(0, rm.getLocalRegistrations().size());
      assertUnretrievableObject(rm, testObjectName);
   }

   /**
    * Register an object to a Remoting Manager, and then attempt to re-register the same object with
    * the same or with a different priority, again. An error is expected both times.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testReRegister() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      rm.connect();

      assertEquals(0, rm.getLocalRegistrations().size());

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      assertEquals(1, rm.getLocalRegistrations().size());

      LocalRegistration localRegistration = rm.getLocalRegistrations().iterator().next();

      // Priority has been set.
      assertEquals(DEFAULT_PRIORITY, localRegistration.remotePriority);

      RemoteRegistration registration = rm.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      MockObject testObject = (MockObject) registration.getRegisteredObject();

      assertEquals(testObjectData, testObject.getData());

      // Can re-register the same object with the same priority.
      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      // Number of registered objects doesn't change.
      assertEquals(1, rm.getLocalRegistrations().size());

      // Can re-register the same object with the same name and higher priority in the same
      // remoting manager.
      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), HIGHER_PRIORITY);

      // Number of registered objects doesn't change.
      assertEquals(1, rm.getLocalRegistrations().size());

      localRegistration = rm.getLocalRegistrations().iterator().next();

      // Priority has been changed.
      assertEquals(HIGHER_PRIORITY, localRegistration.remotePriority);
   }

   /**
    * Register an object to a Remoting Manager and change the object's data. The change is reflected
    * when re-retrieving the object.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testRegisterRetrieve_ChangeObjectData() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      rm.connect();

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      assertEquals(1, rm.getLocalRegistrations().size());

      RemoteRegistration registration = rm.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      MockObject testObject = (MockObject) registration.getRegisteredObject();

      assertEquals(testObjectData, testObject.getData());

      // Object data can be changed, re-retrieving the object reflects the change.

      testObjectData = newTestObjectData();
      testObject.setData(testObjectData);
      registration = rm.retrieveObject(new RemoteObjectKey(testObjectName, MockObject.class));
      testObject = (MockObject) registration.getRegisteredObject();

      assertEquals(testObjectData, testObject.getData());
   }

   /**
    * Register an object to a Remoting Manager, then unregister the same object and re-register it
    * under the same priority.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testUnregisterReRegister() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      rm.connect();

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      assertEquals(1, rm.getLocalRegistrations().size());
      assertRetrieveObject(rm, testObjectName, testObjectData);

      // Object can be unregistered.

      rm.unregisterObject(new RemoteObjectKey(testObjectName, MockObject.class));

      assertEquals(0, rm.getLocalRegistrations().size());
      assertUnretrievableObject(rm, testObjectName);

      // Register object with same name, different data.

      testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      assertEquals(1, rm.getLocalRegistrations().size());
      assertRetrieveObject(rm, testObjectName, testObjectData);

      // Unregistered automatically when disconnected.
      rm.disconnect();

      assertEquals(0, rm.getLocalRegistrations().size());
      assertUnretrievableObject(rm, testObjectName);
   }

   /**
    * Register an object to a Remoting Manager, then attempt to register an unknown object. The
    * registered object is unaffected, and attempting to unregister an unknown object does not cause
    * any error, but nothing happens.
    * 
    * @throws RemoteException
    * @throws NotBoundException
    */
   @Test
   public void testUnknownObjectNames() throws RemoteException, NotBoundException
   {
      int port = newPort();
      drf = createDiscoveryRegistryFactory(LOCALHOST, port);
      rm = createRemotingManager(createRmiRegistry(port), port, drf);

      rm.connect();

      String testObjectName = "testObject1";
      String testObjectData = newTestObjectData();

      rm.registerObject(new RemoteObjectKey(testObjectName, MockObject.class), new MockObjectImpl(testObjectData), DEFAULT_PRIORITY);

      assertEquals(1, rm.getLocalRegistrations().size());
      assertRetrieveObject(rm, testObjectName, testObjectData);

      // Attempting to unregister an unknown object doesn't affect the registered object.

      String unknownObjectName = "unknownObject";

      // No error is thrown, but nothing happens.
      rm.unregisterObject(new RemoteObjectKey(unknownObjectName, MockObject.class));

      assertEquals(1, rm.getLocalRegistrations().size());
      assertRetrieveObject(rm, testObjectName, testObjectData);

      // Cannot retrieve an unknown object.
      assertUnretrievableObject(rm, unknownObjectName);

      // Unregistered automatically when disconnected.
      rm.disconnect();

      assertEquals(0, rm.getLocalRegistrations().size());
      assertUnretrievableObject(rm, testObjectName);
   }

}
