package com.cerner.fsi.oen.config;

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
@ContextConfiguration(locations = "/spring/internal/oen-config-test.xml")
@Transactional
public abstract class BaseConfigTest extends BaseJdbcTest
{
   public static final String CONTEXT_NAME = "testContext";

   public static final String STEP_NAME = "testStep";

   protected static final String[] TABLE_NAMES = new String[] { "si_oen_context", "si_oen_endpoint", "si_oen_comchannel",
         "si_oen_chann_endpoint_r", "si_oen_step", "si_oen_subscription", "si_oen_subscription_step_r", "si_oen_work_pool",
         "si_oen_property" };

   protected SessionFactory oenSessionFactory;

   protected OenConfig oenConfig;

   @After
   public void tearDown()
   {
      oenConfig.clear();
      oenSessionFactory.getCache().evictQueryRegions();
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

   @Autowired
   public void setOenConfig(OenConfig oenConfig)
   {
      this.oenConfig = oenConfig;
   }
}
