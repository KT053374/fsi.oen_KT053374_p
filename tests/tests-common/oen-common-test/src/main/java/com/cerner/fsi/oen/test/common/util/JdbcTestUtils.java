package com.cerner.fsi.oen.test.common.util;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.sql.DataSource;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;


public class JdbcTestUtils
{
   private static final String TAB = "%-60s";

   protected final JdbcTemplate jdbcTemplate;

   protected final NamedParameterJdbcTemplate paramJdbcTemplate;

   private static final String DATE_FORMAT_PATTERN = "yyyy-MM-dd HH:mm:ss";

   private static final String SQL_DATE_FORMAT_PATTERN = "yyyy-mm-dd HH24:mi:ss";

   public JdbcTestUtils(DataSource dataSource)
   {
      this.jdbcTemplate = new JdbcTemplate(dataSource);
      this.paramJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
   }

   public int jdbcCount(String query, Object... args)
   {
      System.out.println("query: " + query);

      List<Map<String, Object>> result = jdbcTemplate.queryForList(query, args);
      return result.size();
   }

   public int jdbcCount(String query, Map<String, ?> paramMap)
   {
      System.out.println("query: " + query);

      int count = paramJdbcTemplate.queryForObject(query, paramMap, Integer.class);

      return count;
   }

   public List<Map<String, Object>> jdbcQuery(String query, Object... args)
   {
      System.out.println("query: " + query);

      List<Map<String, Object>> result = jdbcTemplate.queryForList(query, args);

      outputResult(query, result);

      return result;
   }

   public List<Map<String, Object>> jdbcQuery(String query, Map<String, ?> paramMap)
   {
      System.out.println("query: " + query);

      List<Map<String, Object>> result = paramJdbcTemplate.queryForList(query, paramMap);

      outputResult(query, result);

      return result;
   }

   public long getCurrentDatabaseTime()
   {
      String zone = (String) jdbcQuery("select sessiontimezone \"ZONE\" from DUAL").get(0).get("ZONE");
      TimeZone timeZone = TimeZone.getTimeZone(zone);
      return getCurrentDatabaseTime(timeZone);
   }

   public long getCurrentDatabaseTime(TimeZone dbTz)
   {
      Timestamp date = (Timestamp) jdbcQuery("select systimestamp \"NOW\" from DUAL").get(0).get("NOW");
      DateTime dbDateTime = new DateTime(date, DateTimeZone.forID(dbTz.getID()));

      return dbDateTime.getMillis();
   }

   public int jdbcUpdate(String statement, Map<String, ?> paramMap)
   {
      return paramJdbcTemplate.update(statement, paramMap);
   }

   public int jdbcUpdate(String statement, Object... args)
   {
      System.out.println("statement: " + statement);
      System.out.println("args: " + args);

      return jdbcTemplate.update(statement, args);
   }

   public int jdbcUpdate(String statement, Long[] ids)
   {
      statement = StatementUtil.expand(statement, 1, ids.length);

      System.out.println("statement: " + statement);
      System.out.println("args: " + Arrays.toString(ids));

      return jdbcTemplate.update(statement, (Object[]) ids);
   }

   public static String formatDate(long time)
   {
      return formatDate(time, TimeZone.getTimeZone("UTC"));
   }

   public static String formatDate(long time, TimeZone dbTz)
   {
      DateTime dbDateTime = new DateTime(time, DateTimeZone.forTimeZone(dbTz));

      return "to_date('" + dbDateTime.toString(DATE_FORMAT_PATTERN) + "','" + SQL_DATE_FORMAT_PATTERN + "')";
   }

   public static Long[] collectIds(String idCol, List<Map<String, Object>> results)
   {
      List<Long> ids = new ArrayList<Long>(results.size());
      for (int i = 0; i < results.size(); i++)
         ids.add(((BigDecimal) results.get(i).get(idCol)).longValueExact());
      return ids.toArray(new Long[ids.size()]);
   }

   private void outputResult(String query, List<Map<String, Object>> result)
   {
      System.err.println(query);

      if (result.size() == 0)
      {
         return;
      }

      for (String col : result.get(0).keySet())
      {
         System.err.printf(TAB, col);
         System.err.print("|");
      }

      System.err.println();

      for (int r = 0; r < result.size(); r++)
      {
         Map<String, Object> row = result.get(r);

         for (Object col : row.values())
         {
            System.err.printf(TAB, String.valueOf(col)
                  .replaceAll("\n", "\\\\n")
                  .replaceAll("\r", "\\\\r")
                  .replaceAll("\t", "\\\\t"));
            System.err.print("|");
         }

         System.err.println();
      }

      System.err.println();
   }
}
