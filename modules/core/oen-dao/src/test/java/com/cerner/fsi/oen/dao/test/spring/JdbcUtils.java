package com.cerner.fsi.oen.dao.test.spring;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;

public class JdbcUtils
{
   protected final JdbcTemplate jdbcTemplate;

   public JdbcUtils(JdbcTemplate jdbcTemplate)
   {
      this.jdbcTemplate = jdbcTemplate;
   }

   public int jdbcCount(String query, Object... args)
   {
      List<Map<String, Object>> result = jdbcTemplate.queryForList(query, args);

      outputResult(query, result);

      return result.size();
   }

   public List<Map<String, Object>> jdbcQuery(String query, Object... args)
   {
      List<Map<String, Object>> result = jdbcTemplate.queryForList(query, args);

      outputResult(query, result);

      return result;
   }

   public int jdbcUpdate(String statement, Object... args)
   {
      return jdbcTemplate.update(statement, args);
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
         System.err.printf("%-30s", col);
         System.err.print("|");
      }

      System.err.println();

      for (int r = 0; r < result.size(); r++)
      {
         Map<String, Object> row = result.get(r);

         for (Object col : row.values())
         {
            System.err.printf("%-30s",
                  String.valueOf(col).replaceAll("\n", "\\\\n").replaceAll("\r", "\\\\r").replaceAll("\t", "\\\\t"));
            System.err.print("|");
         }

         System.err.println();
      }

      System.err.println();
   }
}
