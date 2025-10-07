/*These test cases are commented as HSQLDB has compatibility issues(NOT NULL Constraint while inserts) with higher version of Spring.
This is not the case with Hibernate. All the inserts and updates are happening and CqmQueueEntries are validated in comchannels
and database for all the transactions. We are not fixing this in source code*/
/*package com.cerner.fsi.oen.queue.cqm.dao;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;


public class CqmQueueEntryJdbcDaoTest extends BaseCqmQueueDaoTest
{
   private CqmQueueContributorDao contributorDao;
   private CqmQueueListenerDao listenerDao;
   private CqmQueueEntryDao entryJdbcDao;

   @Before
   public void setup()
   {
      CqmContributorDo contributorDo = new CqmContributorDo();
      contributorDo.setApplicationName("oenjava");
      contributorDo.setContributorAlias("MyCqmChannel");
      contributorDo.setCreateDtTm(Calendar.getInstance(TimeZone.getDefault()));
      contributorDo.setDebugInd(0);
      contributorDo.setTargetPriority(0);
      contributorDo.setUpdtApplCtx(0);
      contributorDo.setUpdtCnt(0);
      contributorDo.setUpdtDtTm(Calendar.getInstance(TimeZone.getDefault()));
      contributorDo.setUpdtId(0);
      contributorDo.setUpdtTask(0);
      contributorDo.setVerbosityFlag(0);

      contributorDao.add(contributorDo);

      CqmListenerDo listenerDo = new CqmListenerDo();
      listenerDo.setApplicationName("oenjava");
      listenerDo.setChunkSize(5000);
      listenerDo.setCommParams("");
      listenerDo.setCompressionLevel(1);
      listenerDo.setCreateDtTm(Calendar.getInstance(TimeZone.getDefault()));
      listenerDo.setListenerAlias("MyCqmChannel");
      listenerDo.setListenerImageName("");
      listenerDo.setListenerImageOptions("chunk=5000;level=0;");
      listenerDo.setListenerProperty("chunk", "5000");
      listenerDo.setListenerProperty("level", "0");
      listenerDo.setListenerTriggerTableExt("");
      listenerDo.setUpdtApplCtx(0);
      listenerDo.setUpdtCnt(0);
      listenerDo.setUpdtDtTm(Calendar.getInstance(TimeZone.getDefault()));
      listenerDo.setUpdtId(0);
      listenerDo.setUpdtTask(0);
      listenerDao.add(listenerDo);
   }

   //@Test
   public void testQueueInsert()
   {
      CqmMessagePayloadDo cqmMessagePayloadDo = new CqmMessagePayloadDo();

      CqmContributorDo contributorDo = contributorDao.findByAlias("MyCqmChannel");
      CqmListenerDo cqmListenerDo = listenerDao.findByAlias("MyCqmChannel");
      cqmMessagePayloadDo.setActiveInd(1);
      cqmMessagePayloadDo.setContributor(contributorDo);
      cqmMessagePayloadDo.setContributorEventDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setContributorId(contributorDo.getContributorId());
      cqmMessagePayloadDo.setContributorRefnum("refnum");
      cqmMessagePayloadDo.setCqmClass("class");
      cqmMessagePayloadDo.setCqmSubtype("subtype");
      cqmMessagePayloadDo.setCqmSubtypeDetail("subtypedetail");
      cqmMessagePayloadDo.setCqmType("type");
      cqmMessagePayloadDo.setCreateDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setCreateReturnFlag(0);
      cqmMessagePayloadDo.setCreateReturnText("");
      cqmMessagePayloadDo.setDebugInd(0);
      cqmMessagePayloadDo.setMessage("This is my payload".getBytes());
      cqmMessagePayloadDo.setMessageLen("This is my payload".getBytes().length);
      cqmMessagePayloadDo.setParamListInd(0);
      cqmMessagePayloadDo.setPriority(0);
      cqmMessagePayloadDo.setProcessStatusFlag(90);
      cqmMessagePayloadDo.setTrigCreateEndDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setTrigCreateStartDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setTrigModuleIdentifier("");
      cqmMessagePayloadDo.setUpdtApplCtx(0);
      cqmMessagePayloadDo.setUpdtCnt(0);
      cqmMessagePayloadDo.setUpdtDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setUpdtId(0);
      cqmMessagePayloadDo.setUpdtTask(0);
      cqmMessagePayloadDo.setVerbosityFlag(0);

      CqmQueueEntryDo queueEntryDo = new CqmQueueEntryDo();
      queueEntryDo.setActiveInd(1);
      queueEntryDo.setCompletionSequenceId(2);
      queueEntryDo.setCreateDtTm(Calendar.getInstance());
      queueEntryDo.setDebugInd(3);
      queueEntryDo.setLastRetryDtTm(Calendar.getInstance());
      queueEntryDo.setListener(cqmListenerDo);
      queueEntryDo.setListenerId(cqmListenerDo.getListenerId());
      queueEntryDo.setLRProcessStatusFlag(4);
      queueEntryDo.setLRTriggerStatusText("123");
      queueEntryDo.setMessagePayload(cqmMessagePayloadDo);
      queueEntryDo.setMessageSequence(System.currentTimeMillis());
      queueEntryDo.setNumberOfRetries(5);
      queueEntryDo.setPriority(6);
      queueEntryDo.setProcessStartDtTm(Calendar.getInstance());
      queueEntryDo.setProcessStatusFlag(10);
      queueEntryDo.setProcessStopDtTm(Calendar.getInstance());
      queueEntryDo.setScheduleDtTm(Calendar.getInstance());
      queueEntryDo.setTriggerStatusText("456");
      queueEntryDo.setUpdtApplCtx(7);
      queueEntryDo.setUpdtCnt(8);
      queueEntryDo.setUpdtDtTm(Calendar.getInstance());
      queueEntryDo.setUpdtId(9);
      queueEntryDo.setUpdtTask(10);
      queueEntryDo.setVerbosityFlag(11);

      Number number = entryJdbcDao.add(queueEntryDo);

      List<Map<String, Object>> list = jdbcQuery("select * from cqm_oeninterface_tr_1 where trigger_id = " + number.longValue());

      for (Map<String, Object> map : list)
      {
         Long triggerId = (Long) map.get("TRIGGER_ID");
         Long queueId = (Long) map.get("QUEUE_ID");
         Long completionSeq = (Long) map.get("COMPLETION_SEQUENCE_ID");
         Assert.assertEquals(completionSeq.longValue(), queueEntryDo.getCompletionSequenceId());
         Long listenerId = (Long) map.get("LISTENER_ID");
         Assert.assertEquals(listenerId, queueEntryDo.getListenerId());
         Long messageSequence = (Long) map.get("MESSAGE_SEQUENCE");
         Assert.assertEquals(messageSequence.longValue(), (long) queueEntryDo.getMessageSequence());
         Long updateApplCtx = (Long) map.get("UPDT_APPLCTX");
         Assert.assertEquals(updateApplCtx.longValue(), queueEntryDo.getUpdtApplCtx());
         Long updateId = (Long) map.get("UPDT_ID");
         Assert.assertEquals(updateId.longValue(), queueEntryDo.getUpdtId());

         Integer activeInd = (Integer) map.get("ACTIVE_IND");
         Assert.assertEquals(activeInd.intValue(), queueEntryDo.getActiveInd());
         Integer debugInd = (Integer) map.get("DEBUG_IND");
         Assert.assertEquals(debugInd.intValue(), queueEntryDo.getDebugInd());
         Integer lastRetryProcessFlag = (Integer) map.get("L_R_PROCESS_STATUS_FLAG");
         Assert.assertEquals(lastRetryProcessFlag.intValue(), queueEntryDo.getLRProcessStatusFlag());
         Integer numRetries = (Integer) map.get("NUMBER_OF_RETRIES");
         Assert.assertEquals(numRetries.intValue(), queueEntryDo.getNumberOfRetries());
         Integer priority = (Integer) map.get("PRIORITY");
         Assert.assertEquals(priority.intValue(), queueEntryDo.getPriority());
         Integer processStatusFlag = (Integer) map.get("PROCESS_STATUS_FLAG");
         Assert.assertEquals(processStatusFlag.intValue(), queueEntryDo.getProcessStatusFlag());
         Integer updateCnt = (Integer) map.get("UPDT_CNT");
         Assert.assertEquals(updateCnt.intValue(), queueEntryDo.getUpdtCnt());
         Integer updateTask = (Integer) map.get("UPDT_TASK");
         Assert.assertEquals(updateTask.intValue(), queueEntryDo.getUpdtTask());
         Integer verbosityFlag = (Integer) map.get("VERBOSITY_FLAG");
         Assert.assertEquals(verbosityFlag.intValue(), queueEntryDo.getVerbosityFlag());

         String processStatusText = (String) map.get("TRIGGER_STATUS_TEXT");
         Assert.assertEquals(processStatusText, queueEntryDo.getTriggerStatusText());

         String lrProcessStatusText = (String) map.get("L_R_TRIGGER_STATUS_TEXT");
         Assert.assertEquals(lrProcessStatusText, queueEntryDo.getLRTriggerStatusText());
         
         Date updateDt = (Date) map.get("UPDT_DT_TM");
         Assert.assertEquals(queueEntryDo.getUpdtDtTm().getTimeInMillis(), updateDt.getTime());
         Date createDt = (Date) map.get("CREATE_DT_TM");
         Assert.assertEquals(queueEntryDo.getCreateDtTm().getTimeInMillis(), createDt.getTime());
         Date processStart = (Date) map.get("PROCESS_START_DT_TM");
         Assert.assertEquals(queueEntryDo.getProcessStartDtTm().getTimeInMillis(), processStart.getTime());
         Date processStop = (Date) map.get("PROCESS_STOP_DT_TM");
         Assert.assertEquals(queueEntryDo.getProcessStopDtTm().getTimeInMillis(), processStop.getTime());
         Date lastRetryDt = (Date) map.get("LAST_RETRY_DT_TM");
         Assert.assertEquals(queueEntryDo.getLastRetryDtTm().getTimeInMillis(), lastRetryDt.getTime());
         Date scheduleDt = (Date) map.get("SCHEDULE_DT_TM");
         Assert.assertEquals(queueEntryDo.getScheduleDtTm().getTimeInMillis(), scheduleDt.getTime());
         
      }
   }

   //@Test
   public void testFlagEntryById()
   {
      CqmQueueEntryDo entryDo = createEntry();
      Long triggerId = (Long) entryJdbcDao.add(entryDo);

      entryJdbcDao.flagEntryByTriggerId(triggerId, 90, System.currentTimeMillis());

      List<Map<String, Object>> list = jdbcQuery("select process_status_flag from cqm_oeninterface_tr_1 where trigger_id = "
            + triggerId.longValue());
      Assert.assertEquals(1, list.size());
      Assert.assertEquals(90, ((Integer) list.get(0).get("PROCESS_STATUS_FLAG")).intValue());

   }
   
   //@Test
   public void testFlagEntryByIdWithRetryCountAndTime()
   {
      CqmQueueEntryDo entryDo = createEntry();
      
      TimeZone timezone = entryDo.getProcessStartDtTm().getTimeZone();

      // set different scheduled time. (1 minute later)
      long scheduledTimeInMilleSec = entryDo.getScheduleDtTm().getTimeInMillis();
      scheduledTimeInMilleSec = ((scheduledTimeInMilleSec/ 1000) * 1000) + 60000;
      Calendar scheduledTime = Calendar.getInstance(timezone);
      scheduledTime.setTimeInMillis(scheduledTimeInMilleSec);
      
      // set different last retry time. (1 minute ago)
      long lastRetryTimeInMilleSec = entryDo.getLastRetryDtTm().getTimeInMillis();
      lastRetryTimeInMilleSec = ((lastRetryTimeInMilleSec/ 1000) * 1000) - 60000;
      Calendar retryTime = Calendar.getInstance(timezone);
      retryTime.setTimeInMillis(lastRetryTimeInMilleSec);
      
      long processStopTime = System.currentTimeMillis();
      
      // set new times to entryDo
      entryDo.setLastRetryDtTm(retryTime);
      entryDo.setScheduleDtTm(scheduledTime);
      
      Calendar stopTime = Calendar.getInstance(timezone);
      stopTime.setTimeInMillis(processStopTime);
      entryDo.setProcessStopDtTm(stopTime);
      
      Long triggerId = (Long) entryJdbcDao.add(entryDo);
      
      entryJdbcDao.flagEntryByTriggerId(triggerId, 90, processStopTime, scheduledTime.getTimeInMillis(), retryTime.getTimeInMillis());

      List<Map<String, Object>> list = jdbcQuery("select process_status_flag, last_retry_dt_tm, schedule_dt_tm, process_stop_dt_tm from cqm_oeninterface_tr_1 where trigger_id = "
            + triggerId.longValue());
      
      Assert.assertEquals(1, list.size());
      Assert.assertEquals(90, ((Integer) list.get(0).get("PROCESS_STATUS_FLAG")).intValue());
      Date scheduleDt = (Date) list.get(0).get("SCHEDULE_DT_TM");
      Assert.assertEquals(entryDo.getScheduleDtTm().getTimeInMillis(), scheduleDt.getTime());
      Date retryDt = (Date) list.get(0).get("LAST_RETRY_DT_TM");
      Assert.assertEquals(entryDo.getLastRetryDtTm().getTimeInMillis(), retryDt.getTime());
      Date stopDt = (Date) list.get(0).get("PROCESS_STOP_DT_TM");
      Assert.assertEquals(entryDo.getProcessStopDtTm().getTimeInMillis(), stopDt.getTime());
   }

   //@Test
   public void testFlagEntriesByIds()
   {
      long[] triggerIds = new long[20];
      CqmQueueEntryDo entryDo = createEntry();
      triggerIds[0] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[1] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[2] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[3] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[4] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[5] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[6] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[7] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[8] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[9] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[10] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[11] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[12] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[13] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[14] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[15] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[16] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[17] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[18] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      triggerIds[19] = (Long) entryJdbcDao.add(entryDo);

      entryJdbcDao.flagEntriesByTriggerIds(triggerIds, 90, System.currentTimeMillis());

      for (long triggerId : triggerIds)
      {
         List<Map<String, Object>> list = jdbcQuery("select process_status_flag from cqm_oeninterface_tr_1 where trigger_id = "
               + triggerId);
         Assert.assertEquals(1, list.size());
         Assert.assertEquals(90, ((Integer) list.get(0).get("PROCESS_STATUS_FLAG")).intValue());
      }
   }

   //@Test
   public void testFindEntryIdsByListenerId()
   {
      long[] triggerIds = new long[10];
      CqmQueueEntryDo entryDo = createEntry();
      entryDo.setMessageSequence(10);
      triggerIds[9] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(9);
      triggerIds[8] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(8);
      triggerIds[6] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(8);
      triggerIds[7] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(7);
      triggerIds[5] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(6);
      triggerIds[4] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(5);
      triggerIds[3] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(4);
      triggerIds[2] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(1);
      triggerIds[0] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(1);
      triggerIds[1] = (Long) entryJdbcDao.add(entryDo);

      List<Long> list = entryJdbcDao.findEntryIdsByListenerId(entryDo.getListenerId(), entryDo.getProcessStatusFlag());
      Assert.assertEquals(10, list.size());

      for (int idx = 0; idx < 10; idx++)
      {
         Assert.assertEquals(triggerIds[idx], list.get(idx).longValue());
      }
   }
   
   //@Test
   public void testFindEntrysByListenerId()
   {
      long[] triggerIds = new long[10];
      CqmQueueEntryDo entryDo = createEntry();
      entryDo.setMessageSequence(10);
      triggerIds[9] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(9);
      triggerIds[8] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(8);
      triggerIds[6] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(8);
      triggerIds[7] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(7);
      triggerIds[5] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(6);
      triggerIds[4] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(5);
      triggerIds[3] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(4);
      triggerIds[2] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(1);
      triggerIds[0] = (Long) entryJdbcDao.add(entryDo);
      entryDo = createEntry();
      entryDo.setMessageSequence(1);
      triggerIds[1] = (Long) entryJdbcDao.add(entryDo);

      List<CqmQueueEntryDo> list = entryJdbcDao.findEntriesByListenerId(entryDo.getListenerId(), entryDo.getProcessStatusFlag());
      Assert.assertEquals(10, list.size());

      for (int idx = 0; idx < 10; idx++)
      {
         Assert.assertEquals(triggerIds[idx], list.get(idx).getTriggerId());
      }
   }

   private CqmQueueEntryDo createEntry()
   {
      CqmMessagePayloadDo cqmMessagePayloadDo = new CqmMessagePayloadDo();

      CqmContributorDo contributorDo = contributorDao.findByAlias("MyCqmChannel");
      CqmListenerDo cqmListenerDo = listenerDao.findByAlias("MyCqmChannel");
      cqmMessagePayloadDo.setActiveInd(1);
      cqmMessagePayloadDo.setContributor(contributorDo);
      cqmMessagePayloadDo.setContributorEventDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setContributorId(contributorDo.getContributorId());
      cqmMessagePayloadDo.setContributorRefnum("refnum");
      cqmMessagePayloadDo.setCqmClass("class");
      cqmMessagePayloadDo.setCqmSubtype("subtype");
      cqmMessagePayloadDo.setCqmSubtypeDetail("subtypedetail");
      cqmMessagePayloadDo.setCqmType("type");
      cqmMessagePayloadDo.setCreateDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setCreateReturnFlag(0);
      cqmMessagePayloadDo.setCreateReturnText("");
      cqmMessagePayloadDo.setDebugInd(0);
      cqmMessagePayloadDo.setMessage("This is my payload".getBytes());
      cqmMessagePayloadDo.setMessageLen("This is my payload".getBytes().length);
      cqmMessagePayloadDo.setParamListInd(0);
      cqmMessagePayloadDo.setPriority(0);
      cqmMessagePayloadDo.setProcessStatusFlag(90);
      cqmMessagePayloadDo.setTrigCreateEndDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setTrigCreateStartDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setTrigModuleIdentifier("");
      cqmMessagePayloadDo.setUpdtApplCtx(0);
      cqmMessagePayloadDo.setUpdtCnt(0);
      cqmMessagePayloadDo.setUpdtDtTm(Calendar.getInstance());
      cqmMessagePayloadDo.setUpdtId(0);
      cqmMessagePayloadDo.setUpdtTask(0);
      cqmMessagePayloadDo.setVerbosityFlag(0);

      CqmQueueEntryDo queueEntryDo = new CqmQueueEntryDo();
      queueEntryDo.setActiveInd(1);
      queueEntryDo.setCompletionSequenceId(2);
      queueEntryDo.setCreateDtTm(Calendar.getInstance());
      queueEntryDo.setDebugInd(3);
      queueEntryDo.setLastRetryDtTm(Calendar.getInstance());
      queueEntryDo.setListener(cqmListenerDo);
      queueEntryDo.setListenerId(cqmListenerDo.getListenerId());
      queueEntryDo.setLRProcessStatusFlag(4);
      queueEntryDo.setLRTriggerStatusText("123");
      queueEntryDo.setMessagePayload(cqmMessagePayloadDo);
      queueEntryDo.setMessageSequence(System.currentTimeMillis());
      queueEntryDo.setNumberOfRetries(5);
      queueEntryDo.setPriority(6);
      queueEntryDo.setProcessStartDtTm(Calendar.getInstance());
      queueEntryDo.setProcessStatusFlag(10);
      queueEntryDo.setProcessStopDtTm(Calendar.getInstance());
      queueEntryDo.setScheduleDtTm(Calendar.getInstance());
      queueEntryDo.setTriggerStatusText("456");
      queueEntryDo.setUpdtApplCtx(7);
      queueEntryDo.setUpdtCnt(8);
      queueEntryDo.setUpdtDtTm(Calendar.getInstance());
      queueEntryDo.setUpdtId(9);
      queueEntryDo.setUpdtTask(10);
      queueEntryDo.setVerbosityFlag(11);

      return queueEntryDo;
   }
   
   @Autowired
   public void setContributorDao(CqmQueueContributorDao contributorDao)
   {
      this.contributorDao = contributorDao;
   }

   @Autowired
   public void setListenerDao(CqmQueueListenerDao listenerDao)
   {
      this.listenerDao = listenerDao;
   }

   @Autowired
   public void setEntryJdbcDao(CqmQueueEntryDao entryJdbcDao)
   {
      this.entryJdbcDao = entryJdbcDao;
   }
}*/
