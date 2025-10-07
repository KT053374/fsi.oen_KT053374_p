package com.cerner.fsi.oen.dao.test.spring;

import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class BaseJdbcTest
{
   protected JdbcTemplate jdbcTemplate;

   private JdbcUtils jdbcUtils;

   @Autowired
   public void setDataSource(DataSource dataSource)
   {
      this.jdbcTemplate = new JdbcTemplate(dataSource);
      this.jdbcUtils = new JdbcUtils(jdbcTemplate);
   }

   protected int jdbcCount(String query, Object... args)
   {
      return jdbcUtils.jdbcCount(query, args);
   }

   protected List<Map<String, Object>> jdbcQuery(String query, Object... args)
   {
      return jdbcUtils.jdbcQuery(query, args);
   }
}
