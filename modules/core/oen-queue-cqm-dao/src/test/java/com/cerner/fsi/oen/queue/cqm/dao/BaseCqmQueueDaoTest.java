package com.cerner.fsi.oen.queue.cqm.dao;

import org.junit.Assert;

import org.hibernate.SessionFactory;
import org.junit.After;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.transaction.BeforeTransaction;
import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.dao.test.spring.BaseJdbcTest;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-queue-cqm-dao-test.xml")
@Transactional
public abstract class BaseCqmQueueDaoTest extends BaseJdbcTest
{
   protected static final String[] TABLE_NAMES = new String[] { "cqm_contributor_config", "cqm_listener_config",
         "cqm_oeninterface_que", "cqm_oeninterface_tr_1" };

   protected SessionFactory oenSessionFactory;

   @After
   public void tearDown()
   {
      oenSessionFactory.getCache().evictQueryRegions();;
   }

   @BeforeTransaction
   public void verifyEmptyDatabase()
   {
      for (String tableName : TABLE_NAMES)
      {
         Assert.assertEquals(0, jdbcCount("select * from " + tableName));
      }
   }

   @Autowired
   public void setOenSessionFactory(SessionFactory oenSessionFactory)
   {
      this.oenSessionFactory = oenSessionFactory;
   }
}
