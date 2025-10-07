///**
// * 
// */
//package com.cerner.fsi.oen.queue.cqm;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Calendar;
//import java.util.Iterator;
//import java.util.List;
//import java.util.TimeZone;
//
//import org.apache.commons.lang.ArrayUtils;
//import org.junit.After;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//
//import com.cerner.fsi.oen.common.util.SerializationUtils;
//import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
//import com.cerner.fsi.oen.queue.cqm.dao.CqmConstants;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
//import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
//import com.cerner.fsi.oen.queue.cqm.dao.mock.CqmQueueContributorMockDao;
//import com.cerner.fsi.oen.queue.cqm.dao.mock.CqmQueueEntryMockDao;
//import com.cerner.fsi.oen.queue.cqm.dao.mock.CqmQueueListenerMockDao;
//import com.cerner.fsi.oen.queue.cqm.mock.MockEndPointReference;
//import com.cerner.fsi.oen.queue.cqm.mock.MockRemotingManager;
//import com.cerner.fsi.oen.queue.model.QueueException;
//
///**
// * @author SS6485
// */
//public class CqmManagedQueueListenerTest
//{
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
//
//   CqmManagedQueueListener managedQueueListener;
//
//   @Before
//   public void setup() throws IOException
//   {
//      contributorDo = createContributor();
//      listenerDo = createListener();
//      messagePayloadDo = createPayload(contributorDo);
//      managedQueueListener = new CqmManagedQueueListener(new MockEndPointReference(), new MockRemotingManager());
//      managedQueueListener.getManagedQueueModel().setQueueContributorDao(contributorMockDao);
//      managedQueueListener.getManagedQueueModel().setQueueEntryDao(queueEntryMockDao);
//      managedQueueListener.getManagedQueueModel().setQueueListenerDao(listenerMockDao);
//      managedQueueListener.getManagedQueueModel().setTimeZoneRetriever(new TimeZoneRetriever()
//      {
//
//         @Override
//         public TimeZone getTimeZone()
//         {
//            return TimeZone.getDefault();
//         }
//      });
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
//   @Test
//   public void testBasicNuke() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         processedEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.nukeTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//      Assert.assertEquals(90, managedQueueListener.getSize());
//      validateQueueState();
//
//   }
//
//   @Test
//   public void testBasicSuspend() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         suspendedEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.suspendTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//      
//      Assert.assertEquals(90, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testBasicManualSkip() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         manualSkipEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.skipTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//
//      Assert.assertEquals(90, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testBasicReplay() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = processedEntries.get(0);
//         processedEntries.remove(0);
//         unprocessedEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.replayTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//
//      Assert.assertEquals(110, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testReplaySuspended() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = suspendedEntries.get(0);
//         suspendedEntries.remove(0);
//         unprocessedEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.replayTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//
//      Assert.assertEquals(110, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testReplaySkipped() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = skippedEntries.get(0);
//         skippedEntries.remove(0);
//         unprocessedEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.replayTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//
//      Assert.assertEquals(110, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testReplayManuallySkipped() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = manualSkipEntries.get(0);
//         manualSkipEntries.remove(0);
//         unprocessedEntries.add(nukeTriggers[idx]);
//      }
//
//      long[] nuked = managedQueueListener.replayTriggers(nukeTriggers);
//      Assert.assertEquals(10, nuked.length);
//      for (long triggerId : nukeTriggers)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(nuked, triggerId, 0) == -1 );
//      }
//      
//      Assert.assertEquals(110, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testReplayUnprocessed() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//      }
//
//      Assert.assertEquals(0, managedQueueListener.replayTriggers(nukeTriggers).length);
//      Assert.assertEquals(100, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testNukeWithTriggersInFlight() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         if (idx > 2)
//         {
//            processedEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      unprocessedEntries.add(nukeTriggers[0]);
//      unprocessedEntries.add(nukeTriggers[1]);
//      unprocessedEntries.add(nukeTriggers[2]);
//
//      long[] inprocessTriggers = new long[3];
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[0] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[1] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[2] = managedQueueListener.dequeueNuke(10).getTriggerId();
//
//      long[] successes = managedQueueListener.nukeTriggers(nukeTriggers);
//      Assert.assertEquals(7, successes.length);
//      
//      for (int idx = 3; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(93, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testSkipWithTriggersInFlight() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         if (idx > 2)
//         {
//            manualSkipEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      unprocessedEntries.add(nukeTriggers[0]);
//      unprocessedEntries.add(nukeTriggers[1]);
//      unprocessedEntries.add(nukeTriggers[2]);
//
//      long[] inprocessTriggers = new long[3];
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[0] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[1] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[2] = managedQueueListener.dequeueNuke(10).getTriggerId();
//
//      long[] successes = managedQueueListener.skipTriggers(nukeTriggers);
//      Assert.assertEquals(7, successes.length);
//      
//      for (int idx = 3; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(93, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testSuspendWithTriggersInFlight() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         if (idx > 2)
//         {
//            suspendedEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      unprocessedEntries.add(nukeTriggers[0]);
//      unprocessedEntries.add(nukeTriggers[1]);
//      unprocessedEntries.add(nukeTriggers[2]);
//
//      long[] inprocessTriggers = new long[3];
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[0] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[1] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[2] = managedQueueListener.dequeueNuke(10).getTriggerId();
//
//      long[] successes = managedQueueListener.suspendTriggers(nukeTriggers);
//      Assert.assertEquals(7, successes.length);
//      
//      for (int idx = 3; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(93, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testReplayWithTriggersInFlight() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         if (idx <= 2)
//         {
//            nukeTriggers[idx] = unprocessedEntries.get(idx);
//
//         }
//         else
//         {
//            nukeTriggers[idx] = processedEntries.get(0);
//            processedEntries.remove(0);
//            unprocessedEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      long[] inprocessTriggers = new long[3];
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[0] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[1] = managedQueueListener.dequeueNuke(10).getTriggerId();
//      managedQueueListener.dequeuePeek(10);
//      inprocessTriggers[2] = managedQueueListener.dequeueNuke(10).getTriggerId();
//
//      long[] successes = managedQueueListener.replayTriggers(nukeTriggers);
//      Assert.assertEquals(7, successes.length);
//      
//      for (int idx = 3; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(107, managedQueueListener.getSize());
//      validateQueueState();
//   }
//   
//   @Test
//   public void testNukeWithTriggerPeeked() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         if (idx > 0)
//         {
//            processedEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      unprocessedEntries.add(nukeTriggers[0]);
//
//      long[] inprocessTriggers = new long[1];
//      inprocessTriggers[0] = managedQueueListener.dequeuePeek(10).getTriggerId();
//
//      long[] successes = managedQueueListener.nukeTriggers(nukeTriggers);
//      Assert.assertEquals(9, successes.length);
//      
//      for (int idx = 1; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(91, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testSkipWithTriggerPeeked() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         if (idx > 0)
//         {
//            manualSkipEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      unprocessedEntries.add(nukeTriggers[0]);
//
//      long[] inprocessTriggers = new long[1];
//      inprocessTriggers[0] = managedQueueListener.dequeuePeek(10).getTriggerId();
//
//      long[] successes = managedQueueListener.skipTriggers(nukeTriggers);
//      Assert.assertEquals(9, successes.length);
//      
//      for (int idx = 1; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(91, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testSuspendWithTriggerPeeked() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         nukeTriggers[idx] = unprocessedEntries.get(0);
//         unprocessedEntries.remove(0);
//         if (idx > 0)
//         {
//            suspendedEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      unprocessedEntries.add(nukeTriggers[0]);
//
//      long[] inprocessTriggers = new long[1];
//      inprocessTriggers[0] = managedQueueListener.dequeuePeek(10).getTriggerId();
//
//      long[] successes = managedQueueListener.suspendTriggers(nukeTriggers);
//      Assert.assertEquals(9, successes.length);
//      
//      for (int idx = 1; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(91, managedQueueListener.getSize());
//      validateQueueState();
//   }
//
//   @Test
//   public void testReplayWithTriggerPeeked() throws QueueException, InterruptedException
//   {
//      createTriggers(100, 100, 100, 100, 100);
//      managedQueueListener.open();
//
//      long[] nukeTriggers = new long[10];
//      for (int idx = 0; idx < 10; idx++)
//      {
//         if (idx <= 0)
//         {
//            nukeTriggers[idx] = unprocessedEntries.get(idx);
//
//         }
//         else
//         {
//            nukeTriggers[idx] = processedEntries.get(0);
//            processedEntries.remove(0);
//            unprocessedEntries.add(nukeTriggers[idx]);
//         }
//      }
//
//      long[] inprocessTriggers = new long[1];
//      inprocessTriggers[0] = managedQueueListener.dequeuePeek(10).getTriggerId();
//
//      long[] successes = managedQueueListener.replayTriggers(nukeTriggers);
//      Assert.assertEquals(9, successes.length);
//      
//      for (int idx = 1; idx < 10; idx++)
//      {
//         Assert.assertFalse(ArrayUtils.indexOf(successes, nukeTriggers[idx], 0) == -1 );
//      }
//      
//      Assert.assertEquals(109, managedQueueListener.getSize());
//      validateQueueState();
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
//}
