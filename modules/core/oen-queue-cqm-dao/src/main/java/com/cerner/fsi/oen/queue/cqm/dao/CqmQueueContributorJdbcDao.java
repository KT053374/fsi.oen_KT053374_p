/**
 * Created: Nov 11, 2010
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 11, 2010	SS6485         Initial Creation
 * 
 */

package com.cerner.fsi.oen.queue.cqm.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.core.support.JdbcDaoSupport;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.dao.Incrementer;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;

/**
 * @author [System Integration]
 *
 */
public class CqmQueueContributorJdbcDao extends JdbcDaoSupport implements CqmQueueContributorDao
{

   private static final String SQL_FRAGMENT_SELECT_ALL_FIELDS = 
      "select " +
   /* 1 */  "c.contributor_id," +
   /* 2 */  "c.application_name," +
   /* 3 */  "c.contributor_alias," +
   /* 4 */  "c.target_priority," +
   /* 5 */  "c.debug_ind," +
   /* 6 */  "c.verbosity_flag," +
   /* 7 */  "c.create_dt_tm," +
   /* 8 */  "c.updt_dt_tm," +
   /* 9 */  "c.updt_id," +
   /* 10 */ "c.updt_cnt," +
   /* 11 */ "c.updt_task," +
   /* 12 */ "c.updt_applctx ";

   private static final String SQL_FIND_BY_ALIAS = 
      SQL_FRAGMENT_SELECT_ALL_FIELDS +
      "from cqm_contributor_config c where c.contributor_alias = ?";

   private static final String SQL_FIND_BY_ID = 
      SQL_FRAGMENT_SELECT_ALL_FIELDS +
      "from cqm_contributor_config c where c.contributor_id = ?";

   private static final String SQL_DELETE_BY_ID = 
      "delete from cqm_contributor_config c where c.contributor_id = ?";

   private static final String SQL_UPDATE_BY_ID = 
      "update cqm_contributor_config c " +
         "c.application_name = ?," +
         "c.contributor_alias = ?," +
         "c.target_priority = ?," +
         "c.debug_ind = ?," +
         "c.verbosity_flag = ?," +
         "c.create_dt_tm = ?," +
         "c.updt_dt_tm = ?," +
         "c.updt_id = ?," +
         "c.updt_cnt = ?," +
         "c.updt_task = ?," +
         "c.updt_applctx = ? " +
      "where c.contributor_id = ?";

   private SimpleJdbcInsert insertContributor;
   
   private OenIncrementerFactory oenIncrementerFactory;
   
   private Incrementer contributorIncrementer;
   
   private TimeZoneRetriever timeZoneRetriever;
   
   private Calendar calendar;
   
   @Override
   protected void initDao() throws Exception
   {
      insertContributor = new SimpleJdbcInsert(getDataSource()).withTableName("cqm_contributor_config");
      
      contributorIncrementer = oenIncrementerFactory.createIncrementer(CqmContributorDo.SEQUENCE_NAME);
      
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
   
   public void add(CqmContributorDo contributorDo)
   {
       Number contributorId = contributorIncrementer.executeInsert(insertContributor, "contributor_id", new MapSqlParameterSource()
          .addValue("application_name", contributorDo.getApplicationName())
          .addValue("contributor_alias", contributorDo.getContributorAlias())
          .addValue("create_dt_tm", contributorDo.getCreateDtTm())
          .addValue("updt_dt_tm", contributorDo.getUpdtDtTm())
          .addValue("debug_ind", contributorDo.getDebugInd())
          .addValue("target_priority", contributorDo.getTargetPriority())
          .addValue("updt_applctx", contributorDo.getUpdtApplCtx())
          .addValue("updt_cnt", contributorDo.getUpdtCnt())
          .addValue("updt_id", contributorDo.getUpdtId())
          .addValue("updt_task", contributorDo.getUpdtTask())
          .addValue("verbosity_flag", contributorDo.getVerbosityFlag()));
       
       contributorDo.setContributorId(contributorId.longValue());
   }

   public void delete(CqmContributorDo contributorDo)
   {
      getJdbcTemplate().update(SQL_DELETE_BY_ID, new Object[]{contributorDo.getContributorId()});
   }

   @SuppressWarnings("unchecked")
   public CqmContributorDo findByAlias(String alias)
   {
      List<CqmContributorDo> list = (List<CqmContributorDo>)getJdbcTemplate().query(SQL_FIND_BY_ALIAS, new Object[]{alias}, new CqmContributorDoRowMapper(calendar));
      
      if (list.size() == 0)
      {
         return null;
      }
      else
      {
         // Note that it is possible to have more than one contributor 
         // with the same alias, but it should be unique within the application
         CqmContributorDo returnVal = null;
         for (CqmContributorDo contributorDo : list )
         {
            // Try to get the contributor for the Java Open Engine over the 
            // C++ version.  Note that there really should not be any overlap between
            // the two since it is a string for Java and a number for C++
            if (contributorDo.getApplicationName().equals(CqmConstants.APPLICATION_NAME))
            {
               returnVal = contributorDo;
               break;
            }
            else if (contributorDo.getApplicationName().equals("OENINTERFACE"))
            {
               returnVal = contributorDo;
            }
         }
         
         return returnVal;
      }
   }

   public CqmContributorDo findById(long id)
   {
      return (CqmContributorDo) getJdbcTemplate().queryForObject(SQL_FIND_BY_ID, new Object[]{id}, new CqmContributorDoRowMapper(calendar));
   }

   public void update(CqmContributorDo contributorDo)
   {
      getJdbcTemplate().update(SQL_UPDATE_BY_ID, new Object[]{
            contributorDo.getApplicationName(),
            contributorDo.getContributorAlias(),
            contributorDo.getTargetPriority(),
            contributorDo.getDebugInd(),
            contributorDo.getVerbosityFlag(),
            contributorDo.getCreateDtTm(),
            contributorDo.getUpdtDtTm(),
            contributorDo.getUpdtId(),
            contributorDo.getUpdtCnt(),
            contributorDo.getUpdtTask(),
            contributorDo.getUpdtApplCtx(),
            // where
            contributorDo.getContributorId()});
   }
   
   private static class CqmContributorDoRowMapper implements RowMapper
   {
      private Calendar calendar;
      
      CqmContributorDoRowMapper(Calendar calendar)
      {
         this.calendar = calendar;
      }
      
      public CqmContributorDo mapRow(ResultSet resultSet, int rowNum) throws SQLException
      {
         CqmContributorDo contributorDo = new CqmContributorDo();
         contributorDo.setContributorId(resultSet.getLong(1));
         contributorDo.setApplicationName(resultSet.getString(2));
         contributorDo.setContributorAlias(resultSet.getString(3));
         contributorDo.setTargetPriority(resultSet.getInt(4));
         contributorDo.setDebugInd(resultSet.getShort(5));
         contributorDo.setVerbosityFlag(resultSet.getShort(6));
         
         Timestamp timestamp; 
         Calendar cal;
         
         timestamp = resultSet.getTimestamp(7, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            contributorDo.setCreateDtTm(cal);
         }

         timestamp = resultSet.getTimestamp(8, calendar);
         if (timestamp != null)
         {
            cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            contributorDo.setUpdtDtTm(cal);
         }
   
         contributorDo.setUpdtId(resultSet.getLong(9));
         contributorDo.setUpdtCnt(resultSet.getInt(10));
         contributorDo.setUpdtTask(resultSet.getInt(11));
         contributorDo.setUpdtApplCtx(resultSet.getLong(12));
         
         return contributorDo;
      }
   }
}
