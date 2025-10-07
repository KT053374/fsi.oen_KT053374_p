///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service;
//
//import java.io.IOException;
//import java.rmi.NotBoundException;
//import java.rmi.Remote;
//import java.rmi.RemoteException;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Iterator;
//import java.util.List;
//import java.util.Set;
//import java.util.TimeZone;
//
//import org.junit.Assert;
//
//import org.junit.After;
//import org.junit.AfterClass;
//import org.junit.Before;
//import org.junit.BeforeClass;
//import org.junit.Test;
//
//import com.cerner.fsi.oen.common.util.SerializationUtils;
//import com.cerner.fsi.oen.controller.proxy.ProxyRmiRemoteManagedQueueListener;
//import com.cerner.fsi.oen.controller.service.ControllerServiceImpl;
//import com.cerner.fsi.oen.queue.cqm.CqmQueueEntry;
//import com.cerner.fsi.oen.queue.cqm.dao.CqmConstants;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
//import com.cerner.fsi.oen.queue.cqm.dao.mock.CqmQueueContributorMockDao;
//import com.cerner.fsi.oen.queue.cqm.dao.mock.CqmQueueEntryMockDao;
//import com.cerner.fsi.oen.queue.cqm.dao.mock.CqmQueueListenerMockDao;
//import com.cerner.fsi.oen.queue.model.QueueException;
//import com.cerner.fsi.oen.queue.remote.RemoteManagedQueueListener;
//import com.cerner.fsi.oen.remote.LocalRegistration;
//import com.cerner.fsi.oen.remote.RemoteObjectKey;
//import com.cerner.fsi.oen.remote.RemoteRegistration;
//import com.cerner.fsi.oen.remote.RemoteRegistrationImpl;
//import com.cerner.fsi.oen.remote.RemotingManager;
//import com.cerner.fsi.oen.controller.millennium.service.ControllerServiceRegistry;
//import com.cerner.fsi.oen.stats.EndpointStats;
//import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
//import com.cerner.junit.madhatter.enterprise.server.EnterpriseServerJunitHost;
//import com.cerner.system.enterprise.data.Instance;
//import com.cerner.system.enterprise.data.Sequence;
//import com.cerner.system.enterprise.server.ServerException;
//
///**
// * @author SS6485
// */
//public class OenControlServiceManageQueueTest
//{
//   private final static String AUTHORITY = "surround.ip.devcerner.net";
//
//   private final EnterpriseServerJunitHost host = new EnterpriseServerJunitHost("OenControlMock");
//
//   CqmQueueEntryMockDao queueEntryMockDao = new CqmQueueEntryMockDao(TimeZone.getDefault());
//   CqmQueueContributorMockDao contributorMockDao = new CqmQueueContributorMockDao();
//   CqmQueueListenerMockDao listenerMockDao = new CqmQueueListenerMockDao();
//   CqmContributorDo contributorDo;
//   CqmListenerDo listenerDo;
//   CqmMessagePayloadDo messagePayloadDo;
//   List<Long> unprocessedEntries = new ArrayList<Long>();
//   List<Long> processedEntries = new ArrayList<Long>();
//   List<Long> suspendedEntries = new ArrayList<Long>();
//   List<Long> skippedEntries = new ArrayList<Long>();
//   List<Long> manualSkipEntries = new ArrayList<Long>();
//   EndpointStats stats;
//
//   @Test
//   public void testBasicNuke() throws QueueException, InterruptedException, ServerException
//   {
//      final String request = "1244006";
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         processedEntries.add(nukeTriggers[idx]);
//      }
//
//      Instance req = host.createRequestInstance(request);
//
//      req.setString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME, "MyTestChannel");
//      req.setLong(I_OenControl.modifyQueueRequest.ACTION, 1);
//      Sequence sequence = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);
//      for (long triggerId : nukeTriggers)
//      {
//         sequence.add().setDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
//      }
//
//      Instance reply = host.executeOnServer(request, req);
//
//      Assert.assertEquals(1, reply.getLong(I_OenControl.modifyQueueReply.STATUS));
//      Assert.assertEquals(0, reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES).size());
//
//      validateQueueState();
//   }
//
//   @Test
//   public void testBasicSuspend() throws QueueException, InterruptedException, ServerException
//   {
//      final String request = "1244006";
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         suspendedEntries.add(nukeTriggers[idx]);
//      }
//
//      Instance req = host.createRequestInstance(request);
//
//      req.setString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME, "MyTestChannel");
//      req.setLong(I_OenControl.modifyQueueRequest.ACTION, 2);
//      Sequence sequence = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);
//      for (long triggerId : nukeTriggers)
//      {
//         sequence.add().setDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
//      }
//
//      Instance reply = host.executeOnServer(request, req);
//
//      Assert.assertEquals(1, reply.getLong(I_OenControl.modifyQueueReply.STATUS));
//      Assert.assertEquals(0, reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES).size());
//
//      validateQueueState();
//   }
//
//   @Test
//   public void testBasicManualSkip() throws QueueException, InterruptedException, ServerException
//   {
//      final String request = "1244006";
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         manualSkipEntries.add(nukeTriggers[idx]);
//      }
//
//      Instance req = host.createRequestInstance(request);
//
//      req.setString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME, "MyTestChannel");
//      req.setLong(I_OenControl.modifyQueueRequest.ACTION, 3);
//      Sequence sequence = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);
//      for (long triggerId : nukeTriggers)
//      {
//         sequence.add().setDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
//      }
//
//      Instance reply = host.executeOnServer(request, req);
//
//      Assert.assertEquals(1, reply.getLong(I_OenControl.modifyQueueReply.STATUS));
//      Assert.assertEquals(0, reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES).size());
//
//      validateQueueState();
//   }
//
//   @Test
//   public void testBasicReplay() throws QueueException, InterruptedException, ServerException
//   {
//      final String request = "1244006";
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = processedEntries.get(0);
//         processedEntries.remove(0);
//         unprocessedEntries.add(nukeTriggers[idx]);
//      }
//
//      Instance req = host.createRequestInstance(request);
//
//      req.setString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME, "MyTestChannel");
//      req.setLong(I_OenControl.modifyQueueRequest.ACTION, 4);
//      Sequence sequence = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);
//      for (long triggerId : nukeTriggers)
//      {
//         sequence.add().setDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
//      }
//
//      Instance reply = host.executeOnServer(request, req);
//
//      Assert.assertEquals(1, reply.getLong(I_OenControl.modifyQueueReply.STATUS));
//      Assert.assertEquals(0, reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES).size());
//
//      validateQueueState();
//   }
//
//   @Test
//   public void testPartialFailure() throws QueueException, InterruptedException, ServerException
//   {
//      final String request = "1244006";
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = processedEntries.get(0);
//         processedEntries.remove(0);
//      }
//
//      Instance req = host.createRequestInstance(request);
//
//      req.setString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME, "MyTestChannel2");
//      req.setLong(I_OenControl.modifyQueueRequest.ACTION, 4);
//      Sequence sequence = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);
//      for (long triggerId : nukeTriggers)
//      {
//         sequence.add().setDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
//      }
//
//      Instance reply = host.executeOnServer(request, req);
//
//      Assert.assertEquals(2, reply.getLong(I_OenControl.modifyQueueReply.STATUS));
//      Assert.assertEquals(7, reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES).size());
//
//      for (int idx = 3; idx < 10; idx++)
//      {
//         Assert.assertEquals(nukeTriggers[idx], (long) reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES)
//               .get(idx-3)
//               .getDouble(I_OenControl.modifyQueueReply.QUEUE_ENTRIES_.TRIGGER_ID));
//      }
//
//   }
//
//   @Test
//   public void testCompleteFailure() throws QueueException, InterruptedException, ServerException
//   {
//      final String request = "1244006";
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = processedEntries.get(0);
//         processedEntries.remove(0);
//      }
//
//      Instance req = host.createRequestInstance(request);
//
//      req.setString(I_OenControl.modifyQueueRequest.COMCHANNEL_NAME, "MyTestChannel3");
//      req.setLong(I_OenControl.modifyQueueRequest.ACTION, 4);
//      Sequence sequence = req.getList(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES);
//      for (long triggerId : nukeTriggers)
//      {
//         sequence.add().setDouble(I_OenControl.modifyQueueRequest.QUEUE_ENTRIES_.TRIGGER_ID, triggerId);
//      }
//
//      Instance reply = host.executeOnServer(request, req);
//
//      Assert.assertEquals(0, reply.getLong(I_OenControl.modifyQueueReply.STATUS));
//      Assert.assertEquals(10, reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES).size());
//
//      for (int idx = 0; idx < 10; idx++)
//      {
//         Assert.assertEquals(nukeTriggers[idx], (long) reply.getList(I_OenControl.modifyQueueReply.QUEUE_ENTRIES)
//               .get(idx)
//               .getDouble(I_OenControl.modifyQueueReply.QUEUE_ENTRIES_.TRIGGER_ID));
//      }
//   }
//
//   @Before
//   public void setup() throws IOException
//   {
//      contributorDo = createContributor();
//      listenerDo = createListener();
//      messagePayloadDo = createPayload(contributorDo);
//      createTriggers(100, 100, 100, 100, 100);
//
//      stats = new EndpointStats();
//      stats.setName("MyTestEndpoint");
//      stats.setListenerId(listenerDo.getListenerId());
//      stats.setPendingMessagesCount(100);
//
//      ControllerServiceImpl controllerService = new ControllerServiceImpl();
//      controllerService.setChannelMap(null);
//      controllerService.setComChannelProxyMap(null);
//      controllerService.setComChannelStatsMap(null);
//      controllerService.setComServerProxyMap(null);
//      controllerService.setEndpointStatsMap(null);
//      controllerService.setOenContextDao(null);
//      controllerService.setRemotingManager(new RemotingManager()
//      {
//
//         @Override
//         public void unregisterObject(RemoteObjectKey key) throws RemoteException
//         {
//            Assert.fail();
//         }
//
//         @Override
//         public void registerObject(RemoteObjectKey key, Remote object, int remotePriority) throws RemoteException
//         {
//            Assert.fail();
//         }
//
//         @Override
//         public void registerObject(RemoteObjectKey key, Remote object) throws RemoteException
//         {
//            Assert.fail();
//         }
//
//         @Override
//         public int getLocalRemotePort() throws RemoteException
//         {
//            Assert.fail();
//            return 0;
//         }
//
//         @Override
//         public Set<LocalRegistration> getLocalRegistrations() throws RemoteException
//         {
//            Assert.fail();
//            return null;
//         }
//
//         @Override
//         public void clearLocalRegistrations() throws RemoteException
//         {
//            Assert.fail();
//         }
//
//         @Override
//         public RemoteRegistration retrieveObject(RemoteObjectKey key) throws RemoteException
//         {
//            RemoteObjectKey key2 = new RemoteObjectKey("MyTestChannel", RemoteManagedQueueListener.class);
//            RemoteObjectKey key3 = new RemoteObjectKey("MyTestChannel2", RemoteManagedQueueListener.class);
//            RemoteObjectKey key4 = new RemoteObjectKey("MyTestChannel3", RemoteManagedQueueListener.class);
//            if (key2.equals(key))
//            {
//               ProxyRmiRemoteManagedQueueListener listener = new ProxyRmiRemoteManagedQueueListener(stats, queueEntryMockDao);
//
//               RemoteRegistrationImpl impl = new RemoteRegistrationImpl(listener);
//
//               return impl;
//            }
//            else if (key3.equals(key))
//            {
//               RemoteManagedQueueListener listener = new RemoteManagedQueueListener()
//               {
//
//                  @Override
//                  public boolean trigger(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return false;
//                  }
//
//                  @Override
//                  public long[] suspendTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return null;
//                  }
//
//                  @Override
//                  public long[] skipTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return null;
//                  }
//
//                  @Override
//                  public long[] replayTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     return new long[] { triggerIds[0], triggerIds[1], triggerIds[2] };
//                  }
//
//                  @Override
//                  public boolean openContributorContext(String contributorName) throws RemoteException
//                  {
//                     Assert.fail();
//                     return false;
//                  }
//
//                  @Override
//                  public long[] nukeTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return null;
//                  }
//
//                  @Override
//                  public int getSize() throws RemoteException
//                  {
//                     Assert.fail();
//                     return 0;
//                  }
//
//                  @Override
//                  public boolean closeContributorContext(String contributorName) throws RemoteException
//                  {
//                     Assert.fail();
//                     return false;
//                  }
//               };
//               RemoteRegistrationImpl impl = new RemoteRegistrationImpl(listener);
//
//               return impl;
//            }
//            else if (key4.equals(key))
//            {
//               RemoteManagedQueueListener listener = new RemoteManagedQueueListener()
//               {
//
//                  @Override
//                  public boolean trigger(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return false;
//                  }
//
//                  @Override
//                  public long[] suspendTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return null;
//                  }
//
//                  @Override
//                  public long[] skipTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return null;
//                  }
//
//                  @Override
//                  public long[] replayTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     return new long[0];
//                  }
//
//                  @Override
//                  public boolean openContributorContext(String contributorName) throws RemoteException
//                  {
//                     Assert.fail();
//                     return false;
//                  }
//
//                  @Override
//                  public long[] nukeTriggers(long[] triggerIds) throws RemoteException
//                  {
//                     Assert.fail();
//                     return null;
//                  }
//
//                  @Override
//                  public int getSize() throws RemoteException
//                  {
//                     Assert.fail();
//                     return 0;
//                  }
//
//                  @Override
//                  public boolean closeContributorContext(String contributorName) throws RemoteException
//                  {
//                     Assert.fail();
//                     return false;
//                  }
//               };
//               RemoteRegistrationImpl impl = new RemoteRegistrationImpl(listener);
//
//               return impl;
//            }
//
//            return null;
//         }
//
//         @Override
//         public boolean isHostingDiscoveryRegistry()
//         {
//            Assert.fail();
//            return false;
//         }
//
//         @Override
//         public boolean isConnected()
//         {
//            Assert.fail();
//            return false;
//         }
//
//         @Override
//         public Set<String> getDiscoveredRemotingManagerBindNames()
//         {
//            Assert.fail();
//            return null;
//         }
//
//         @Override
//         public String getBindName()
//         {
//            Assert.fail();
//            return null;
//         }
//
//         @Override
//         public void disconnect() throws RemoteException, NotBoundException
//         {
//            Assert.fail();
//         }
//
//         @Override
//         public boolean connect() throws RemoteException
//         {
//            Assert.fail();
//            return false;
//         }
//      });
//
//      ControllerServiceRegistry.register(controllerService);
//
//   }
//
//   @After
//   public void reset()
//   {
//      queueEntryMockDao.clear();
//      contributorMockDao.clear();
//      listenerMockDao.clear();
//      unprocessedEntries.clear();
//      processedEntries.clear();
//      skippedEntries.clear();
//      suspendedEntries.clear();
//      manualSkipEntries.clear();
//   }
//
//   private CqmListenerDo createListener()
//   {
//      CqmListenerDo listenerDo = new CqmListenerDo();
//      listenerDo.setApplicationName("oenjava");
//      listenerDo.setChunkSize(5000);
//      listenerDo.setCommParams("");
//      listenerDo.setCompressionLevel(1);
//      listenerDo.setCreateDtTm(Calendar.getInstance(TimeZone.getDefault()));
//      listenerDo.setListenerAlias("MyCqmChannel");
//      listenerDo.setListenerImageName("");
//      listenerDo.setListenerImageOptions("chunk=5000;level=0;");
//      listenerDo.setListenerProperty("chunk", "5000");
//      listenerDo.setListenerProperty("level", "0");
//      listenerDo.setListenerTriggerTableExt("");
//      listenerDo.setUpdtApplCtx(0);
//      listenerDo.setUpdtCnt(0);
//      listenerDo.setUpdtDtTm(Calendar.getInstance(TimeZone.getDefault()));
//      listenerDo.setUpdtId(0);
//      listenerDo.setUpdtTask(0);
//
//      listenerMockDao.add(listenerDo);
//
//      return listenerMockDao.findByAlias("MyCqmChannel");
//   }
//
//   private CqmContributorDo createContributor()
//   {
//      CqmContributorDo contributorDo = new CqmContributorDo();
//      contributorDo.setApplicationName("oenjava");
//      contributorDo.setContributorAlias("MyCqmChannel");
//      contributorDo.setCreateDtTm(Calendar.getInstance(TimeZone.getDefault()));
//      contributorDo.setDebugInd(0);
//      contributorDo.setTargetPriority(0);
//      contributorDo.setUpdtApplCtx(0);
//      contributorDo.setUpdtCnt(0);
//      contributorDo.setUpdtDtTm(Calendar.getInstance(TimeZone.getDefault()));
//      contributorDo.setUpdtId(0);
//      contributorDo.setUpdtTask(0);
//      contributorDo.setVerbosityFlag(0);
//
//      contributorMockDao.add(contributorDo);
//
//      return contributorMockDao.findByAlias("MyCqmChannel");
//   }
//
//   private CqmMessagePayloadDo createPayload(CqmContributorDo contributorDo) throws IOException
//   {
//      CqmMessagePayloadDo cqmMessagePayloadDo = new CqmMessagePayloadDo();
//      cqmMessagePayloadDo.setActiveInd(1);
//      cqmMessagePayloadDo.setContributor(contributorDo);
//      cqmMessagePayloadDo.setContributorEventDtTm(Calendar.getInstance());
//      cqmMessagePayloadDo.setContributorId(contributorDo.getContributorId());
//      cqmMessagePayloadDo.setContributorRefnum("refnum");
//      cqmMessagePayloadDo.setCqmClass("class");
//      cqmMessagePayloadDo.setCqmSubtype("subtype");
//      cqmMessagePayloadDo.setCqmSubtypeDetail("subtypedetail");
//      cqmMessagePayloadDo.setCqmType("type");
//      cqmMessagePayloadDo.setCreateDtTm(Calendar.getInstance());
//      cqmMessagePayloadDo.setCreateReturnFlag(0);
//      cqmMessagePayloadDo.setCreateReturnText("");
//      cqmMessagePayloadDo.setDebugInd(0);
//
//      CqmQueueEntry queueEntry = new CqmQueueEntry();
//      queueEntry.setContributorName(contributorDo.getContributorAlias());
//      queueEntry.setContributorRefNum("refnum");
//      queueEntry.setListenerEndpointName("MyCqmChannel");
//      queueEntry.setPayload("THIS IS MY PAYLOAD");
//      queueEntry.setQueueClass("class");
//      queueEntry.setQueueSubtype("subtype");
//      queueEntry.setQueueSubtypeDetail("subtypedetail");
//      queueEntry.setQueueType("type");
//      queueEntry.setSplitCount(1);
//      queueEntry.setSplitIndex(1);
//
//      cqmMessagePayloadDo.setMessage(SerializationUtils.serialize(queueEntry));
//      cqmMessagePayloadDo.setMessageLen(cqmMessagePayloadDo.getMessage().length);
//      cqmMessagePayloadDo.setParamListInd(0);
//      cqmMessagePayloadDo.setPriority(0);
//      cqmMessagePayloadDo.setProcessStatusFlag(90);
//      cqmMessagePayloadDo.setTrigCreateEndDtTm(Calendar.getInstance());
//      cqmMessagePayloadDo.setTrigCreateStartDtTm(Calendar.getInstance());
//      cqmMessagePayloadDo.setTrigModuleIdentifier("");
//      cqmMessagePayloadDo.setUpdtApplCtx(0);
//      cqmMessagePayloadDo.setUpdtCnt(0);
//      cqmMessagePayloadDo.setUpdtDtTm(Calendar.getInstance());
//      cqmMessagePayloadDo.setUpdtId(0);
//      cqmMessagePayloadDo.setUpdtTask(0);
//      cqmMessagePayloadDo.setVerbosityFlag(0);
//
//      Long queueId = (Long) queueEntryMockDao.add(cqmMessagePayloadDo);
//      cqmMessagePayloadDo.setQueueId(queueId);
//
//      return cqmMessagePayloadDo;
//   }
//
//   private long createEntryDo(CqmListenerDo listener, CqmMessagePayloadDo messagePayload, int processStatusFlag)
//   {
//      CqmQueueEntryDo queueEntryDo = new CqmQueueEntryDo();
//      queueEntryDo.setActiveInd(1);
//      queueEntryDo.setCompletionSequenceId(0);
//      queueEntryDo.setCreateDtTm(Calendar.getInstance());
//      queueEntryDo.setDebugInd(0);
//      queueEntryDo.setLastRetryDtTm(Calendar.getInstance());
//      queueEntryDo.setListener(listener);
//      queueEntryDo.setListenerId(listener.getListenerId());
//      queueEntryDo.setLRProcessStatusFlag(0);
//      queueEntryDo.setLRTriggerStatusText("");
//      queueEntryDo.setMessagePayload(messagePayload);
//      queueEntryDo.setMessageSequence(System.currentTimeMillis());
//      queueEntryDo.setNumberOfRetries(0);
//      queueEntryDo.setPriority(0);
//      queueEntryDo.setProcessStartDtTm(Calendar.getInstance());
//      queueEntryDo.setProcessStatusFlag(processStatusFlag);
//      queueEntryDo.setProcessStopDtTm(Calendar.getInstance());
//      queueEntryDo.setScheduleDtTm(Calendar.getInstance());
//      queueEntryDo.setTriggerStatusText("");
//      queueEntryDo.setUpdtApplCtx(0);
//      queueEntryDo.setUpdtCnt(0);
//      queueEntryDo.setUpdtDtTm(Calendar.getInstance());
//      queueEntryDo.setUpdtId(0);
//      queueEntryDo.setUpdtTask(0);
//      queueEntryDo.setVerbosityFlag(0);
//
//      return (Long) queueEntryMockDao.add(queueEntryDo);
//   }
//
//   private void createTriggers(int numUnprocessed, int numProcessed, int numSkipped, int numSuspended, int numManualSkip)
//   {
//      for (int idx = 0; idx < numUnprocessed; idx++)
//      {
//         unprocessedEntries.add(createEntryDo(listenerDo, messagePayloadDo, CqmConstants.PROCESS_STATUS_UNPROCESSED));
//      }
//
//      for (int idx = 0; idx < numProcessed; idx++)
//      {
//         processedEntries.add(createEntryDo(listenerDo, messagePayloadDo, CqmConstants.PROCESS_STATUS_PROCESSED));
//      }
//
//      for (int idx = 0; idx < numSkipped; idx++)
//      {
//         skippedEntries.add(createEntryDo(listenerDo, messagePayloadDo, CqmConstants.PROCESS_STATUS_IGNORE));
//      }
//
//      for (int idx = 0; idx < numSuspended; idx++)
//      {
//         suspendedEntries.add(createEntryDo(listenerDo, messagePayloadDo, CqmConstants.PROCESS_STATUS_ERROR));
//      }
//
//      for (int idx = 0; idx < numManualSkip; idx++)
//      {
//         manualSkipEntries.add(createEntryDo(listenerDo, messagePayloadDo, CqmConstants.PROCESS_STATUS_MANUAL_SKIP));
//      }
//   }
//
//   private void validateQueueState()
//   {
//      List<Long> list = queueEntryMockDao.findEntryIdsByListenerId(listenerDo.getListenerId(), CqmConstants.PROCESS_STATUS_ERROR);
//      Iterator<Long> iterator = suspendedEntries.iterator();
//      while (iterator.hasNext())
//      {
//         Long triggerId = iterator.next();
//         if (list.indexOf(triggerId) != -1)
//         {
//            list.remove(list.indexOf(triggerId));
//         }
//         else
//         {
//            Assert.fail("The suspended queue list was missing trigger id: " + triggerId);
//         }
//      }
//
//      if (list.size() > 0)
//      {
//         Assert.fail("The suspended queue list had more entries than it should have.");
//      }
//
//      list = queueEntryMockDao.findEntryIdsByListenerId(listenerDo.getListenerId(), CqmConstants.PROCESS_STATUS_IGNORE);
//      iterator = skippedEntries.iterator();
//      while (iterator.hasNext())
//      {
//         Long triggerId = iterator.next();
//         if (list.indexOf(triggerId) != -1)
//         {
//            list.remove(list.indexOf(triggerId));
//         }
//         else
//         {
//            Assert.fail("The skipped queue list was missing trigger id: " + triggerId);
//         }
//      }
//
//      if (list.size() > 0)
//      {
//         Assert.fail("The skipped queue list had more entries than it should have.");
//      }
//
//      list = queueEntryMockDao.findEntryIdsByListenerId(listenerDo.getListenerId(), CqmConstants.PROCESS_STATUS_MANUAL_SKIP);
//      iterator = manualSkipEntries.iterator();
//      while (iterator.hasNext())
//      {
//         Long triggerId = iterator.next();
//         if (list.indexOf(triggerId) != -1)
//         {
//            list.remove(list.indexOf(triggerId));
//         }
//         else
//         {
//            Assert.fail("The manually skipped queue list was missing trigger id: " + triggerId);
//         }
//      }
//
//      if (list.size() > 0)
//      {
//         Assert.fail("The manually skipped queue list had more entries than it should have.");
//      }
//
//      list = queueEntryMockDao.findEntryIdsByListenerId(listenerDo.getListenerId(), CqmConstants.PROCESS_STATUS_PROCESSED);
//      iterator = processedEntries.iterator();
//      while (iterator.hasNext())
//      {
//         Long triggerId = iterator.next();
//         if (list.indexOf(triggerId) != -1)
//         {
//            list.remove(list.indexOf(triggerId));
//         }
//         else
//         {
//            Assert.fail("The processed queue list was missing trigger id: " + triggerId);
//         }
//      }
//
//      if (list.size() > 0)
//      {
//         Assert.fail("The processed queue list had more entries than it should have.");
//      }
//
//      list = queueEntryMockDao.findEntryIdsByListenerId(listenerDo.getListenerId(), CqmConstants.PROCESS_STATUS_UNPROCESSED);
//      iterator = unprocessedEntries.iterator();
//      while (iterator.hasNext())
//      {
//         Long triggerId = iterator.next();
//         if (list.indexOf(triggerId) != -1)
//         {
//            list.remove(list.indexOf(triggerId));
//         }
//         else
//         {
//            Assert.fail("The unprocessed queue list was missing trigger id: " + triggerId);
//         }
//      }
//
//      if (list.size() > 0)
//      {
//         Assert.fail("The unprocessed queue list had more entries than it should have.");
//      }
//   }
//
//   @BeforeClass
//   public static void init()
//   {
//      MockManager.addDomain(AUTHORITY, "FSIAUTOTESTUSER");
//   }
//
//   @AfterClass
//   public static void tearDown()
//   {
//      MockManager.clearDomains();
//   }
//}
