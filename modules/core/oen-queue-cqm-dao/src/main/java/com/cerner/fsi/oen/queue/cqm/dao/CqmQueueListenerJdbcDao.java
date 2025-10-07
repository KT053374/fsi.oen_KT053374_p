
package com.cerner.fsi.oen.queue.cqm.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.core.support.JdbcDaoSupport;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.dao.Incrementer;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;

public class CqmQueueListenerJdbcDao extends JdbcDaoSupport implements CqmQueueListenerDao
{
   private static final String SQL_FRAGMENT_SELECT_ALL_FIELDS = 
      "select " +
   /* 1 */  "l.listener_id," +
   /* 2 */  "l.application_name," +
   /* 3 */  "l.listener_alias," +
   /* 4 */  "l.listener_trigger_table_ext," +
   /* 5 */  "l.listener_image_name," +
   /* 6 */  "l.listener_image_options," +
   /* 7 */  "l.comm_params," +
   /* 8 */  "l.create_dt_tm," +
   /* 9 */  "l.updt_dt_tm," +
   /* 10 */ "l.updt_id," +
   /* 11 */ "l.updt_cnt," +
   /* 12 */ "l.updt_task," +
   /* 13 */ "l.updt_applctx ";
   
   private static final String SQL_FIND_BY_ALIAS = 
      SQL_FRAGMENT_SELECT_ALL_FIELDS +
      "from cqm_listener_config l where l.listener_alias = ? and l.application_name = ?";

   private static final String SQL_FIND_BY_ID = 
      SQL_FRAGMENT_SELECT_ALL_FIELDS +
      "from cqm_listener_config l where l.listener_id = ?";

   private static final String SQL_DELETE_BY_ID = 
      "delete from cqm_listener_config l where l.listener_id = ?";

   private static final String SQL_UPDATE_BY_ID = 
      "update cqm_listener_config l set " +
         "l.application_name = ?," +
         "l.listener_alias = ?," +
         "l.listener_trigger_table_ext = ?," +
         "l.listener_image_name = ?," +
         "l.listener_image_options = ?," +
         "l.comm_params = ?," +
         "l.create_dt_tm = ?," +
         "l.updt_dt_tm = ?," +
         "l.updt_id = ?," +
         "l.updt_cnt = ?," +
         "l.updt_task = ?," +
         "l.updt_applctx = ? " +
      "where l.listener_id = ?";
   
   private SimpleJdbcInsert insertListener;
   
   private OenIncrementerFactory oenIncrementerFactory;
   
   private Incrementer listenerIncrementer;
   
   private TimeZoneRetriever timeZoneRetriever;
   
   private Calendar calendar;
   
   @Override
   protected void initDao() throws Exception
   {
      insertListener = new SimpleJdbcInsert(getDataSource()).withTableName("cqm_listener_config");
      
      listenerIncrementer = oenIncrementerFactory.createIncrementer(CqmListenerDo.SEQUENCE_NAME);
      
      calendar = Calendar.getInstance(timeZoneRetriever.getTimeZone());
   }

   public void setOenIncrementerFactory(OenIncrementerFactory oenIncrementerFactory)
   {
      this.oenIncrementerFactory = oenIncrementerFactory;
   }
   
   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }
   
   public void add(CqmListenerDo listenerDo)
   {
      Number listenerId = listenerIncrementer.executeInsert(insertListener, "listener_id", new MapSqlParameterSource()
      .addValue("application_name", listenerDo.getApplicationName())
      .addValue("listener_alias", listenerDo.getListenerAlias())
      .addValue("create_dt_tm", listenerDo.getCreateDtTm())
      .addValue("updt_dt_tm", listenerDo.getUpdtDtTm())
      .addValue("listener_trigger_table_ext", listenerDo.getListenerTriggerTableExt())
      .addValue("listener_image_name", listenerDo.getListenerImageName())
      .addValue("listener_image_options", listenerDo.getListenerImageOptions())
      .addValue("updt_applctx", listenerDo.getUpdtApplCtx())
      .addValue("updt_cnt", listenerDo.getUpdtCnt())
      .addValue("updt_id", listenerDo.getUpdtId())
      .addValue("updt_task", listenerDo.getUpdtTask())
      .addValue("comm_params", listenerDo.getCommParams()));
   
      listenerDo.setListenerId(listenerId.longValue());
   }

   public void delete(CqmListenerDo listenerDo)
   {
      getJdbcTemplate().update(SQL_DELETE_BY_ID, new Object[]{listenerDo.getListenerId()});
   }

   public CqmListenerDo findByAlias(String alias)
   {
      return findByAlias(alias, CqmConstants.APPLICATION_NAME);
   }

   @SuppressWarnings("unchecked")
   public CqmListenerDo findByAlias(String alias, String applicationName)
   {
      List<CqmListenerDo> listenerDos = (List<CqmListenerDo>)getJdbcTemplate().query(SQL_FIND_BY_ALIAS, new Object[]{alias, applicationName}, new CqmListenerDoRowMapper(calendar));
      if (listenerDos.size() == 0)
      {
         return null;
      }

      if (listenerDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.cqm.listener.err.find_by_name.size", alias, listenerDos
               .size()));
      }

      return listenerDos.get(0);
   }

   public CqmListenerDo findById(long id)
   {
      return (CqmListenerDo) getJdbcTemplate().queryForObject(SQL_FIND_BY_ID, new Object[]{id}, new CqmListenerDoRowMapper(calendar));
   }

   public void update(CqmListenerDo listenerDo)
   {
      getJdbcTemplate().update(SQL_UPDATE_BY_ID, new Object[]{
            listenerDo.getApplicationName(),
            listenerDo.getListenerAlias(),
            listenerDo.getListenerTriggerTableExt(),
            listenerDo.getListenerImageName(),
            listenerDo.getListenerImageOptions(),
            listenerDo.getCommParams(),
            listenerDo.getCreateDtTm(),
            listenerDo.getUpdtDtTm(),
            listenerDo.getUpdtId(),
            listenerDo.getUpdtCnt(),
            listenerDo.getUpdtTask(),
            listenerDo.getUpdtApplCtx(),
            // where
            listenerDo.getListenerId()});
   }

   private static class CqmListenerDoRowMapper implements RowMapper
   {
      private Calendar calendar;
      
      CqmListenerDoRowMapper(Calendar calendar)
      {
         this.calendar = calendar;
      }
      
      public CqmListenerDo mapRow(ResultSet resultSet, int rowNum) throws SQLException
      {
         CqmListenerDo listenerDo = new CqmListenerDo();
         listenerDo.setListenerId(resultSet.getLong(1));
         listenerDo.setApplicationName(resultSet.getString(2));
         listenerDo.setListenerAlias(resultSet.getString(3));
         listenerDo.setListenerTriggerTableExt(resultSet.getString(4));
         listenerDo.setListenerImageName(resultSet.getString(5));
         listenerDo.setListenerImageOptions(resultSet.getString(6));
         listenerDo.setCommParams(resultSet.getString(7));
         
         Timestamp timestamp; 
         Calendar cal;
         
         timestamp = resultSet.getTimestamp(8, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            listenerDo.setCreateDtTm(cal);
         }

         timestamp = resultSet.getTimestamp(9, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            listenerDo.setUpdtDtTm(cal);
         }

         listenerDo.setUpdtId(resultSet.getLong(10));
         listenerDo.setUpdtCnt(resultSet.getInt(11));
         listenerDo.setUpdtTask(resultSet.getInt(12));
         listenerDo.setUpdtApplCtx(resultSet.getLong(13));
         
         return listenerDo;
      }
   }
}
