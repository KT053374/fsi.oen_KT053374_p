package com.cerner.fsi.oen.queue.cqm.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.core.support.JdbcDaoSupport;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.dao.Incrementer;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;

public class CqmQueueEntryJdbcDao extends JdbcDaoSupport implements CqmQueueEntryDao
{
   private static final String SQL_FRAGMENT_SELECT_ALL_FIELDS = "select " + //
         /* 1 */"t.trigger_id," +
         /* 2 */"t.listener_id," +
         /* 3 */"t.create_dt_tm," +
         /* 4 */"t.process_start_dt_tm," +
         /* 5 */"t.process_stop_dt_tm," +
         /* 6 */"t.schedule_dt_tm," +
         /* 7 */"t.priority," +
         /* 8 */"t.active_ind," +
         /* 9 */"t.debug_ind," +
         /* 10 */"t.verbosity_flag," +
         /* 11 */"t.number_of_retries," +
         /* 12 */"t.last_retry_dt_tm," +
         /* 13 */"t.process_status_flag," +
         /* 14 */"t.trigger_status_text," +
         /* 15 */"t.l_r_process_status_flag," +
         /* 16 */"t.l_r_trigger_status_text," +
         /* 17 */"t.completion_sequence_id," +
         /* 18 */"t.updt_dt_tm," +
         /* 19 */"t.updt_id," +
         /* 20 */"t.updt_task," +
         /* 21 */"t.updt_cnt," +
         /* 22 */"t.updt_applctx," +
         /* 23 */"t.message_sequence," +
         /* 24 */"q.queue_id," +
         /* 25 */"q.contributor_id," +
         /* 26 */"q.create_dt_tm," +
         /* 27 */"q.contributor_refnum," +
         /* 28 */"q.contributor_event_dt_tm," +
         /* 29 */"q.process_status_flag," +
         /* 30 */"q.priority," +
         /* 31 */"q.create_return_flag," +
         /* 32 */"q.create_return_text," +
         /* 33 */"q.trig_module_identifier," +
         /* 34 */"q.trig_create_start_dt_tm," +
         /* 35 */"q.trig_create_end_dt_tm," +
         /* 36 */"q.active_ind," +
         /* 37 */"q.param_list_ind," +
         /* 38 */"q.class," +
         /* 39 */"q.type," +
         /* 40 */"q.subtype," +
         /* 41 */"q.subtype_detail," +
         /* 42 */"q.debug_ind," +
         /* 43 */"q.verbosity_flag," +
         /* 44 */"q.message," +
         /* 45 */"q.message_len," +
         /* 46 */"q.updt_dt_tm," +
         /* 47 */"q.updt_id," +
         /* 48 */"q.updt_task," +
         /* 49 */"q.updt_cnt," +
         /* 50 */"q.updt_applctx," +
         /* 51 */"l.listener_alias," +
         /* 52 */"c.contributor_alias " + //
         "from cqm_oeninterface_tr_1 t " + //
         "join cqm_oeninterface_que q on t.queue_id = q.queue_id " + //
         "join cqm_listener_config l on t.listener_id = l.listener_id " + //
         "join cqm_contributor_config c on q.contributor_id = c.contributor_id ";

   private static final String SQL_UPDATE_TR_1_BY_TRIGGER_ID = "update cqm_oeninterface_tr_1 set " + //
         "listener_id = ?," + //
         "create_dt_tm = ?," + //
         "process_start_dt_tm = ?," + //
         "process_stop_dt_tm = ?," + //
         "schedule_dt_tm = ?," + //
         "priority = ?," + //
         "active_ind = ?," + //
         "debug_ind = ?," + //
         "verbosity_flag = ?," + //
         "number_of_retries = ?," + //
         "last_retry_dt_tm = ?," + //
         "process_status_flag = ?," + //
         "trigger_status_text = ?," + //
         "l_r_process_status_flag = ?," + //
         "l_r_trigger_status_text = ?," + //
         "completion_sequence_id = ?," + //
         "updt_dt_tm = ?," + //
         "updt_id = ?," + //
         "updt_task = ?," + //
         "updt_cnt = ?," + //
         "updt_applctx = ?," + //
         "message_sequence = ? " + //
         "where trigger_id = ?";

   private static final String SQL_UPDATE_QUE_BY_QUEUE_ID = "update cqm_oeninterface_que set " + //
         "contributor_id = ?," + //
         "create_dt_tm = ?," + //
         "contributor_refnum = ?," + //
         "contributor_event_dt_tm = ?," + //
         "process_status_flag = ?," + //
         "priority = ?," + //
         "create_return_flag = ?," + //
         "create_return_text = ?," + //
         "trig_module_identifier = ?," + //
         "trig_create_start_dt_tm = ?," + //
         "trig_create_end_dt_tm = ?," + //
         "active_ind = ?," + //
         "param_list_ind = ?," + //
         "class = ?," + //
         "type = ?," + //
         "subtype = ?," + //
         "subtype_detail = ?," + //
         "debug_ind = ?," + //
         "verbosity_flag = ?," + //
         "message = ?," + //
         "message_len = ?," + //
         "updt_dt_tm = ?," + //
         "updt_id = ?," + //
         "updt_task = ?," + //
         "updt_cnt = ?," + //
         "updt_applctx = ? " + //
         "where queue_id = ?";

   private static final String SQL_DELETE_TR_1_BY_TRIGGER_ID = "delete from cqm_oeninterface_tr_1 where trigger_id = ?";

   private static final String SQL_DELETE_QUE_BY_QUEUE_ID = "delete from cqm_oeninterface_que where queue_id = ?";

   private static final String SQL_FIND_BY_TRIGGER_ID = SQL_FRAGMENT_SELECT_ALL_FIELDS + "where t.trigger_id = ?";

   private static final String SQL_FIND_BY_LISTENER_ID = SQL_FRAGMENT_SELECT_ALL_FIELDS
         + "where t.listener_id = ? and t.process_status_flag = ? order by t.message_sequence, t.trigger_id";

   private static final String SQL_FIND_TRIGGER_BY_LISTENER_ID = "select t.trigger_id " + //
         "from cqm_oeninterface_tr_1 t " + //
         // "join cqm_oeninterface_que q on t.queue_id = q.queue_id " + //
         // "join cqm_listener_config l on t.listener_id = l.listener_id " + //
         // "join cqm_contributor_config c on q.contributor_id = c.contributor_id " + //
         "where t.listener_id = ? and t.process_status_flag = ? order by t.message_sequence, t.trigger_id";

   private static final String SQL_FLAG_BY_TRIGGER_ID = "update cqm_oeninterface_tr_1 " + //
         "set process_status_flag = ?," + //
         "process_stop_dt_tm = ? " + //
         "where trigger_id = ?";

   private static final String SQL_FLAG_BY_TRIGGER_ID_WITH_DEFERRED_TIME = "update cqm_oeninterface_tr_1 " + //
         "set process_status_flag = ?," + //
         "process_stop_dt_tm = ?," + //
         "last_retry_dt_tm = ?," + //
         "schedule_dt_tm = ?" + //
         "where trigger_id = ?";

   private static final String SQL_FLAG_BY_TRIGGER_ID_WITH_START_DT_TM_DEFERRED_TIME = "update cqm_oeninterface_tr_1 " + //
         "set process_status_flag = ?," + //
         "process_stop_dt_tm = ?," + //
         "last_retry_dt_tm = ?," + //
         "schedule_dt_tm = ?," + //
         "process_start_dt_tm = ? " + //
         "where trigger_id = ?";

   private static final String SQL_COUNT_BY_LISTENER_ID = "select count(*) from cqm_oeninterface_tr_1 t " + //
         "join cqm_oeninterface_que q on t.queue_id = q.queue_id " + //
         "where t.listener_id = ? and t.process_status_flag = ?";

   private SimpleJdbcInsert insertCqmQueueEntry;

   private SimpleJdbcInsert insertCqmMessagePayload;

   private OenIncrementerFactory oenIncrementerFactory;

   private Incrementer queueEntryIncrementer;

   private Incrementer messagePayloadIncrementer;

   private TimeZoneRetriever timeZoneRetriever;

   private TimeZone timeZone;

   private Calendar calendar;

   @Override
   protected void initDao() throws Exception
   {
      insertCqmQueueEntry = new SimpleJdbcInsert(getDataSource()).withTableName("cqm_oeninterface_tr_1");

      insertCqmMessagePayload = new SimpleJdbcInsert(getDataSource()).withTableName("cqm_oeninterface_que");

      queueEntryIncrementer = oenIncrementerFactory.createIncrementer(CqmQueueEntryDo.SEQUENCE_NAME);
      messagePayloadIncrementer = oenIncrementerFactory.createIncrementer(CqmMessagePayloadDo.SEQUENCE_NAME);

      timeZone = timeZoneRetriever.getTimeZone();
      calendar = Calendar.getInstance(timeZone);
   }

   @Override
   public CqmQueueEntryDo findByTriggerId(long id)
   {
      return (CqmQueueEntryDo) getJdbcTemplate().queryForObject(SQL_FIND_BY_TRIGGER_ID, new Object[] { id },
            new CqmQueueEntryDoRowMapper(calendar));
   }

   @Override
   @SuppressWarnings("unchecked")
   public List<CqmQueueEntryDo> findEntriesByListenerId(long listenerId, int processStatusFlag)
   {
      return getJdbcTemplate().query(SQL_FIND_BY_LISTENER_ID, new Object[] { listenerId, processStatusFlag },
            new CqmQueueEntryDoRowMapper(calendar));
   }

   @Override
   @SuppressWarnings("unchecked")
   public List<Long> findEntryIdsByListenerId(long listenerId, int processStatusFlag)
   {
      return getJdbcTemplate().query(SQL_FIND_TRIGGER_BY_LISTENER_ID, new Object[] { listenerId, processStatusFlag },
            new CqmQueueEntryIdRowMapper());
   }

   @Override
   public Number add(CqmQueueEntryDo queueEntryDo)
   {
      Number queueId = null;

      CqmMessagePayloadDo messagePayloadDo = queueEntryDo.getMessagePayload();
      if (messagePayloadDo != null)
      {
         queueId = add(messagePayloadDo);
      }

      CqmListenerDo listenerDo = queueEntryDo.getListener();

      Number triggerId = queueEntryIncrementer.executeInsert(
            insertCqmQueueEntry,
            "trigger_id",
            new MapSqlParameterSource().addValue("listener_id", listenerDo == null ? null : listenerDo.getListenerId())
                  .addValue("queue_id", queueId == null ? null : queueId.longValue())
                  .addValue("create_dt_tm", queueEntryDo.getCreateDtTm())
                  .addValue("process_start_dt_tm", queueEntryDo.getProcessStartDtTm())
                  .addValue("process_stop_dt_tm", queueEntryDo.getProcessStopDtTm())
                  .addValue("schedule_dt_tm", queueEntryDo.getScheduleDtTm())
                  .addValue("priority", queueEntryDo.getPriority())
                  .addValue("active_ind", queueEntryDo.getActiveInd())
                  .addValue("debug_ind", queueEntryDo.getDebugInd())
                  .addValue("verbosity_flag", queueEntryDo.getVerbosityFlag())
                  .addValue("number_of_retries", queueEntryDo.getNumberOfRetries())
                  .addValue("last_retry_dt_tm", queueEntryDo.getLastRetryDtTm())
                  .addValue("process_status_flag", queueEntryDo.getProcessStatusFlag())
                  .addValue("trigger_status_text", queueEntryDo.getTriggerStatusText())
                  .addValue("l_r_process_status_flag", queueEntryDo.getLRProcessStatusFlag())
                  .addValue("l_r_trigger_status_text", queueEntryDo.getLRTriggerStatusText())
                  .addValue("completion_sequence_id", queueEntryDo.getCompletionSequenceId())
                  .addValue("updt_dt_tm", queueEntryDo.getUpdtDtTm())
                  .addValue("updt_id", queueEntryDo.getUpdtId())
                  .addValue("updt_task", queueEntryDo.getUpdtTask())
                  .addValue("updt_cnt", queueEntryDo.getUpdtCnt())
                  .addValue("updt_applctx", queueEntryDo.getUpdtApplCtx())
                  .addValue("message_sequence", queueEntryDo.getMessageSequence()));

      queueEntryDo.setTriggerId(triggerId.longValue());

      return triggerId;
   }

   @Override
   public Number add(CqmMessagePayloadDo messagePayloadDo)
   {
      CqmContributorDo contributorDo = messagePayloadDo.getContributor();

      Number queueId = messagePayloadIncrementer.executeInsert(insertCqmMessagePayload, "queue_id",
            new MapSqlParameterSource().addValue("contributor_id", contributorDo == null ? null : contributorDo.getContributorId())
                  .addValue("create_dt_tm", messagePayloadDo.getCreateDtTm())
                  .addValue("contributor_refnum", messagePayloadDo.getContributorRefnum())
                  .addValue("contributor_event_dt_tm", messagePayloadDo.getContributorEventDtTm())
                  .addValue("process_status_flag", messagePayloadDo.getProcessStatusFlag())
                  .addValue("priority", messagePayloadDo.getPriority())
                  .addValue("create_return_flag", messagePayloadDo.getCreateReturnFlag())
                  .addValue("create_return_text", messagePayloadDo.getCreateReturnText())
                  .addValue("trig_module_identifier", messagePayloadDo.getTrigModuleIdentifier())
                  .addValue("trig_create_start_dt_tm", messagePayloadDo.getTrigCreateStartDtTm())
                  .addValue("trig_create_end_dt_tm", messagePayloadDo.getTrigCreateEndDtTm())
                  .addValue("active_ind", messagePayloadDo.getActiveInd())
                  .addValue("param_list_ind", messagePayloadDo.getParamListInd())
                  .addValue("class", messagePayloadDo.getCqmClass())
                  .addValue("type", messagePayloadDo.getCqmType())
                  .addValue("subtype", messagePayloadDo.getCqmSubtype())
                  .addValue("subtype_detail", messagePayloadDo.getCqmSubtypeDetail())
                  .addValue("debug_ind", messagePayloadDo.getDebugInd())
                  .addValue("verbosity_flag", messagePayloadDo.getVerbosityFlag())
                  .addValue("message", messagePayloadDo.getMessage(), Types.BINARY)
                  .addValue("message_len", messagePayloadDo.getMessageLen())
                  .addValue("updt_dt_tm", messagePayloadDo.getUpdtDtTm())
                  .addValue("updt_id", messagePayloadDo.getUpdtId())
                  .addValue("updt_task", messagePayloadDo.getUpdtTask())
                  .addValue("updt_cnt", messagePayloadDo.getUpdtCnt())
                  .addValue("updt_applctx", messagePayloadDo.getUpdtApplCtx()));

      messagePayloadDo.setQueueId(queueId.longValue());

      return queueId;
   }

   @Override
   public void update(CqmQueueEntryDo queueEntryDo)
   {
      CqmMessagePayloadDo messagePayloadDo = queueEntryDo.getMessagePayload();
      if (messagePayloadDo != null)
      {
         update(messagePayloadDo);
      }

      getJdbcTemplate().update(
            SQL_UPDATE_TR_1_BY_TRIGGER_ID,
            new Object[] {
                  // update set
                  queueEntryDo.getListenerId(), queueEntryDo.getCreateDtTm(), queueEntryDo.getProcessStartDtTm(),
                  queueEntryDo.getProcessStopDtTm(), queueEntryDo.getScheduleDtTm(), queueEntryDo.getPriority(),
                  queueEntryDo.getActiveInd(), queueEntryDo.getDebugInd(), queueEntryDo.getVerbosityFlag(),
                  queueEntryDo.getNumberOfRetries(), queueEntryDo.getLastRetryDtTm(), queueEntryDo.getProcessStatusFlag(),
                  queueEntryDo.getTriggerStatusText(), queueEntryDo.getLRProcessStatusFlag(),
                  queueEntryDo.getLRTriggerStatusText(), queueEntryDo.getCompletionSequenceId(), queueEntryDo.getUpdtDtTm(),
                  queueEntryDo.getUpdtId(), queueEntryDo.getUpdtTask(), queueEntryDo.getUpdtCnt(), queueEntryDo.getUpdtApplCtx(),
                  queueEntryDo.getMessageSequence(),
                  // where
                  queueEntryDo.getTriggerId() });
   }

   @Override
   public void update(CqmMessagePayloadDo messagePayloadDo)
   {
      getJdbcTemplate().update(
            SQL_UPDATE_QUE_BY_QUEUE_ID,
            new Object[] {
                  // update set
                  messagePayloadDo.getContributorId(), messagePayloadDo.getCreateDtTm(), messagePayloadDo.getContributorRefnum(),
                  messagePayloadDo.getContributorEventDtTm(), messagePayloadDo.getProcessStatusFlag(),
                  messagePayloadDo.getPriority(), messagePayloadDo.getCreateReturnFlag(), messagePayloadDo.getCreateReturnText(),
                  messagePayloadDo.getTrigModuleIdentifier(), messagePayloadDo.getTrigCreateStartDtTm(),
                  messagePayloadDo.getTrigCreateEndDtTm(), messagePayloadDo.getActiveInd(), messagePayloadDo.getParamListInd(),
                  messagePayloadDo.getCqmClass(), messagePayloadDo.getCqmType(), messagePayloadDo.getCqmSubtype(),
                  messagePayloadDo.getCqmSubtypeDetail(), messagePayloadDo.getDebugInd(), messagePayloadDo.getVerbosityFlag(),
                  messagePayloadDo.getMessage(), messagePayloadDo.getMessageLen(), messagePayloadDo.getUpdtDtTm(),
                  messagePayloadDo.getUpdtId(), messagePayloadDo.getUpdtTask(), messagePayloadDo.getUpdtCnt(),
                  messagePayloadDo.getUpdtApplCtx(),
                  // where
                  messagePayloadDo.getQueueId() });
   }

   @Override
   public void delete(CqmQueueEntryDo queueEntryDo)
   {
      getJdbcTemplate().update(SQL_DELETE_TR_1_BY_TRIGGER_ID, new Object[] { queueEntryDo.getTriggerId() });

      CqmMessagePayloadDo messagePayloadDo = queueEntryDo.getMessagePayload();
      if (messagePayloadDo != null)
      {
         delete(messagePayloadDo);
      }
   }

   @Override
   public void delete(CqmMessagePayloadDo messagePayloadDo)
   {
      getJdbcTemplate().update(SQL_DELETE_QUE_BY_QUEUE_ID, new Object[] { messagePayloadDo.getQueueId() });
   }

   @Override
   public void flagEntryByTriggerId(long triggerId, int processStatusFlag, long processStopTime)
   {
      Calendar processStopDtTmCal = Calendar.getInstance(timeZone);
      processStopDtTmCal.setTimeInMillis(processStopTime);

      getJdbcTemplate().update(SQL_FLAG_BY_TRIGGER_ID, new Object[] { processStatusFlag, processStopDtTmCal, triggerId });
   }

   public void flagEntriesByTriggerIds(long[] triggerIds, int processStatusFlag, long processStopTime)
   {
      final long[] triggers = triggerIds;
      final int procStatusFlag = processStatusFlag;
      final Calendar processStopDtTmCal = Calendar.getInstance(timeZone);
      processStopDtTmCal.setTimeInMillis(processStopTime);

      getJdbcTemplate().batchUpdate(SQL_FLAG_BY_TRIGGER_ID, new BatchPreparedStatementSetter()
      {
         @Override
         public void setValues(PreparedStatement ps, int i) throws SQLException
         {
            ps.setInt(1, procStatusFlag);
            ps.setDate(2, new Date(processStopDtTmCal.getTimeInMillis()), processStopDtTmCal);
            ps.setLong(3, triggers[i]);
         }

         @Override
         public int getBatchSize()
         {
            return triggers.length;
         }
      });
   }

   @Override
   public int countByListenerId(long listenerId)
   {
      return getJdbcTemplate().queryForObject(SQL_COUNT_BY_LISTENER_ID, Integer.class,
            new Object[] { listenerId, CqmConstants.PROCESS_STATUS_UNPROCESSED });
   }

   private static class CqmQueueEntryDoRowMapper implements RowMapper
   {
      private final Calendar calendar;

      CqmQueueEntryDoRowMapper(Calendar calendar)
      {
         this.calendar = calendar;
      }

      @Override
      public CqmQueueEntryDo mapRow(ResultSet rs, int rowNum) throws SQLException
      {
         CqmQueueEntryDo queueEntryDo = new CqmQueueEntryDo();

         queueEntryDo.setTriggerId(rs.getLong(1));
         queueEntryDo.setListenerId(rs.getLong(2));

         Timestamp timestamp;
         Calendar cal;

         timestamp = rs.getTimestamp(3, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            queueEntryDo.setCreateDtTm(cal);
         }

         timestamp = rs.getTimestamp(4, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            queueEntryDo.setProcessStartDtTm(cal);
         }

         timestamp = rs.getTimestamp(5, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            queueEntryDo.setProcessStopDtTm(cal);
         }

         timestamp = rs.getTimestamp(6, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            queueEntryDo.setScheduleDtTm(cal);
         }

         queueEntryDo.setPriority(rs.getInt(7));
         queueEntryDo.setActiveInd(rs.getShort(8));
         queueEntryDo.setDebugInd(rs.getShort(9));
         queueEntryDo.setVerbosityFlag(rs.getShort(10));
         queueEntryDo.setNumberOfRetries(rs.getInt(11));

         timestamp = rs.getTimestamp(12, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            queueEntryDo.setLastRetryDtTm(cal);
         }

         queueEntryDo.setProcessStatusFlag(rs.getShort(13));
         queueEntryDo.setTriggerStatusText(rs.getString(14));
         queueEntryDo.setLRProcessStatusFlag(rs.getShort(15));
         queueEntryDo.setLRTriggerStatusText(rs.getString(16));
         queueEntryDo.setCompletionSequenceId(rs.getLong(17));

         timestamp = rs.getTimestamp(18, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            queueEntryDo.setUpdtDtTm(cal);
         }

         queueEntryDo.setUpdtId(rs.getLong(19));
         queueEntryDo.setUpdtTask(rs.getInt(20));
         queueEntryDo.setUpdtCnt(rs.getInt(21));
         queueEntryDo.setUpdtApplCtx(rs.getInt(22));
         queueEntryDo.setMessageSequence(rs.getLong(23));

         CqmMessagePayloadDo messagePayloadDo = new CqmMessagePayloadDo();

         messagePayloadDo.setQueueId(rs.getLong(24));
         messagePayloadDo.setContributorId(rs.getLong(25));

         timestamp = rs.getTimestamp(26, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            messagePayloadDo.setCreateDtTm(cal);
         }

         messagePayloadDo.setContributorRefnum(rs.getString(27));

         timestamp = rs.getTimestamp(28, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            messagePayloadDo.setContributorEventDtTm(cal);
         }

         messagePayloadDo.setProcessStatusFlag(rs.getShort(29));
         messagePayloadDo.setPriority(rs.getInt(30));
         messagePayloadDo.setCreateReturnFlag(rs.getInt(31));
         messagePayloadDo.setCreateReturnText(rs.getString(32));
         messagePayloadDo.setTrigModuleIdentifier(rs.getString(33));

         timestamp = rs.getTimestamp(34, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            messagePayloadDo.setTrigCreateStartDtTm(cal);
         }

         timestamp = rs.getTimestamp(35, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            messagePayloadDo.setTrigCreateEndDtTm(cal);
         }

         messagePayloadDo.setActiveInd(rs.getShort(36));
         messagePayloadDo.setParamListInd(rs.getShort(37));
         messagePayloadDo.setCqmClass(rs.getString(38));
         messagePayloadDo.setCqmType(rs.getString(39));
         messagePayloadDo.setCqmSubtype(rs.getString(40));
         messagePayloadDo.setCqmSubtypeDetail(rs.getString(41));
         messagePayloadDo.setDebugInd(rs.getShort(42));
         messagePayloadDo.setVerbosityFlag(rs.getShort(43));
         messagePayloadDo.setMessage(rs.getBytes(44));
         messagePayloadDo.setMessageLen(rs.getInt(45));

         timestamp = rs.getTimestamp(46, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            messagePayloadDo.setUpdtDtTm(cal);
         }

         messagePayloadDo.setUpdtId(rs.getLong(47));
         messagePayloadDo.setUpdtTask(rs.getInt(48));
         messagePayloadDo.setUpdtCnt(rs.getInt(49));
         messagePayloadDo.setUpdtApplCtx(rs.getLong(50));

         CqmListenerDo listenerDo = new CqmListenerDo();
         listenerDo.setListenerAlias(rs.getString(51));

         queueEntryDo.setListener(listenerDo);

         CqmContributorDo contributorDo = new CqmContributorDo();
         contributorDo.setContributorAlias(rs.getString(52));

         messagePayloadDo.setContributor(contributorDo);

         queueEntryDo.setMessagePayload(messagePayloadDo);

         return queueEntryDo;
      }
   }

   private static class CqmQueueEntryIdRowMapper implements RowMapper
   {
      CqmQueueEntryIdRowMapper()
      {
      }

      @Override
      public Long mapRow(ResultSet rs, int rowNum) throws SQLException
      {
         return rs.getLong(1);
      }
   }

   public void setOenIncrementerFactory(OenIncrementerFactory oenIncrementerFactory)
   {
      this.oenIncrementerFactory = oenIncrementerFactory;
   }

   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }

   @Override
   public void flagEntryByTriggerId(long triggerId, int processStatusFlag, long processStopTime, long scheduledTime,
         long lastRetryTime)
   {
      Calendar processStopDtTmCal = Calendar.getInstance(timeZone);
      processStopDtTmCal.setTimeInMillis(processStopTime);

      Calendar retryDtTmCal = Calendar.getInstance(timeZone);
      retryDtTmCal.setTimeInMillis(lastRetryTime);

      Calendar scheduledDtTmCal = Calendar.getInstance(timeZone);
      scheduledDtTmCal.setTimeInMillis(scheduledTime);

      getJdbcTemplate().update(SQL_FLAG_BY_TRIGGER_ID_WITH_DEFERRED_TIME,
            new Object[] { processStatusFlag, processStopDtTmCal, retryDtTmCal, scheduledDtTmCal, triggerId });

   }
   
   @Override
   public void flagEntryByTriggerId(long triggerId, int processStatusFlag, long processStopTime, long scheduledTime,
         long lastRetryTime, long updateStartDateTime)
   {
      Calendar processStopDtTmCal = Calendar.getInstance(timeZone);
      processStopDtTmCal.setTimeInMillis(processStopTime);

      Calendar retryDtTmCal = Calendar.getInstance(timeZone);
      retryDtTmCal.setTimeInMillis(lastRetryTime);

      Calendar scheduledDtTmCal = Calendar.getInstance(timeZone);
      scheduledDtTmCal.setTimeInMillis(scheduledTime);
      
      Calendar processStartDtTmCal = Calendar.getInstance(timeZone);
      processStartDtTmCal.setTimeInMillis(updateStartDateTime);

      getJdbcTemplate().update(SQL_FLAG_BY_TRIGGER_ID_WITH_START_DT_TM_DEFERRED_TIME,
            new Object[] { processStatusFlag, processStopDtTmCal, retryDtTmCal, scheduledDtTmCal, processStartDtTmCal, triggerId });

   }
}
