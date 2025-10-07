package com.cerner.fsi.oen.dao.test;

import javax.sql.DataSource;

import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

@RunWith(SpringJUnit4ClassRunner.class)
@Transactional
public abstract class BaseDaoTest
{
   protected JdbcTemplate jdbcTemplate;

   @Autowired
   public void setOenDataSource(DataSource oenDataSource)
   {
      this.jdbcTemplate = new JdbcTemplate(oenDataSource);
   }
}