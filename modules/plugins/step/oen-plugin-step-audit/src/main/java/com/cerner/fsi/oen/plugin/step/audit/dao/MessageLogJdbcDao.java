package com.cerner.fsi.oen.plugin.step.audit.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Calendar;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.core.support.JdbcDaoSupport;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.dao.Incrementer;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.plugin.step.audit.dao.data.MessageLogDo;

public class MessageLogJdbcDao extends JdbcDaoSupport implements MessageLogDao
{
   private static final String SQL_FRAGMENT_SELECT_ALL_FIELDS = "select " +
   /* 1 */"m.si_message_log_id," +
   /* 2 */"m.compressing_ind," +
   /* 3 */"m.interfaceid," +
   /* 4 */"m.internal_message_ident," +
   /* 5 */"m.message_direction_flag," +
   /* 6 */"m.message_ident," +
   /* 7 */"m.message_sequence," +
   /* 8 */"m.message_size," +
   /* 9 */"m.message_text," +
   /* 10 */"m.updt_dt_tm," +
   /* 11 */"m.ack_sequence " + "from si_message_log m ";

   private static final String SQL_FIND_BY_ID = SQL_FRAGMENT_SELECT_ALL_FIELDS + "where m.si_message_log_id = ?";

   private SimpleJdbcInsert insertMessageLog;

   private OenIncrementerFactory oenIncrementerFactory;

   private Incrementer incrementer;

   private TimeZoneRetriever timeZoneRetriever;

   private Calendar calendar;

   protected void initDao() throws Exception
   {
      insertMessageLog = new SimpleJdbcInsert(getDataSource()).withTableName("si_message_log");

      incrementer = oenIncrementerFactory.createIncrementer(MessageLogDo.SEQUENCE_NAME);

      calendar = Calendar.getInstance(timeZoneRetriever.getTimeZone());
   }

   public MessageLogDo findById(long id)
   {
      return (MessageLogDo) getJdbcTemplate().queryForObject(SQL_FIND_BY_ID, new Object[] { id },
            new MessageLogDoRowMapper(calendar));
   }

   public Number add(MessageLogDo messageLogDo)
   {
      Number messageLogId = incrementer.executeInsert(
              insertMessageLog,
              "si_message_log_id",
              new MapSqlParameterSource().addValue("compressing_ind", messageLogDo.getCompressingInd())
                      .addValue("interfaceid", messageLogDo.getInterfaceid())
                      .addValue("internal_message_ident", messageLogDo.getInternalMessageIdent())
                      .addValue("message_direction_flag", messageLogDo.getMessageDirectionFlag())
                      .addValue("message_ident", messageLogDo.getMessageIdent())
                      .addValue("message_sequence", messageLogDo.getMessageSequence())
                      .addValue("message_size", messageLogDo.getMessageSize())
                      .addValue("message_text", messageLogDo.getMessageText(), Types.BINARY)
                      .addValue("updt_id", messageLogDo.getUpdtID())
                      .addValue("updt_dt_tm", messageLogDo.getUpdtDtTm())
                      .addValue("updt_task", messageLogDo.getUpdtTask())
                      .addValue("updt_applctx", messageLogDo.getUpdtApplctx())
                      .addValue("updt_cnt", messageLogDo.getUpdtCnt())
                      .addValue("application_name", messageLogDo.getApplicationName())
                      .addValue("ack_sequence", messageLogDo.getAckSequence())
                      .addValue("endpoint_uri", messageLogDo.getEndpointUri()));

      return messageLogId;
   }

   public void update(MessageLogDo messageLogDo)
   {
      // TODO Auto-generated method stub

   }

   public void delete(MessageLogDo messageLogDo)
   {
      // TODO Auto-generated method stub
   }

   public void setOenIncrementerFactory(OenIncrementerFactory oenIncrementerFactory)
   {
      this.oenIncrementerFactory = oenIncrementerFactory;
   }

   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }

   private static class MessageLogDoRowMapper implements RowMapper
   {
      private Calendar calendar;

      MessageLogDoRowMapper(Calendar calendar)
      {
         this.calendar = calendar;
      }

      public MessageLogDo mapRow(ResultSet rs, int rowNum) throws SQLException
      {
         MessageLogDo messageLogDo = new MessageLogDo();

         messageLogDo.setMessageLogId(rs.getLong(1));
         messageLogDo.setCompressingInd(rs.getShort(2));
         messageLogDo.setInterfaceid(rs.getLong(3));
         messageLogDo.setInternalMessageIdent(rs.getString(4));
         messageLogDo.setMessageDirectionFlag(rs.getShort(5));
         messageLogDo.setMessageIdent(rs.getString(6));
         messageLogDo.setMessageSequence(rs.getLong(7));
         messageLogDo.setMessageSize(rs.getLong(8));
         messageLogDo.setMessageText(rs.getBytes(9));

         Timestamp timestamp = rs.getTimestamp(10, calendar);
         if (timestamp != null)
         {
            Calendar cal = Calendar.getInstance(calendar.getTimeZone());
            cal.setTimeInMillis(timestamp.getTime());
            messageLogDo.setUpdtDtTm(cal);
         }

         messageLogDo.setAckSequence(rs.getInt(11));

         return messageLogDo;
      }
   }
}
