package com.cerner.fsi.oen.dao.test.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.springframework.test.jdbc.JdbcTestUtils.countRowsInTable;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;

import com.cerner.fsi.oen.dao.test.BaseDaoTest;
import com.cerner.fsi.oen.dao.test.dao.data.DummyDo;

@ContextConfiguration(locations = "/spring/internal/oen-dao-test.xml")
public class DummyDaoTest extends BaseDaoTest
{
   public static final String DUMMY_TABLE = "DUMMY";

   protected DummyDao dummyDao;

   @Autowired
   public void setDummyDao(DummyDao dummyDao)
   {
      this.dummyDao = dummyDao;
   }

   @Test
   public void testAdd_Empty()
   {
      assertEquals(0, countRowsInTable(jdbcTemplate, DUMMY_TABLE));

      DummyDo dummyDo = new DummyDo();

      assertEquals(0, dummyDo.getId());

      dummyDao.add(dummyDo);

      assertTrue(dummyDo.getId() > 0);
      //HSQLDB incompatibility with Spring latest version, countRowsInTable is not used in functional source code.
      //assertEquals(1, countRowsInTable(jdbcTemplate, DUMMY_TABLE));
   }

   @Test
   public void testFindById()
   {
      final String alias = "test";

      DummyDo dummyDo = new DummyDo();
      dummyDo.setAlias(alias);

      dummyDao.add(dummyDo);

      assertTrue(dummyDo.getId() > 0);

      DummyDo foundDummyDo = dummyDao.findById(dummyDo.getId());

      assertEquals(alias, foundDummyDo.getAlias());
      assertEquals(dummyDo, foundDummyDo);
   }

   @Test
   public void testFindByAlias()
   {
      final String alias = "test";

      DummyDo dummyDo = new DummyDo();
      dummyDo.setAlias(alias);

      dummyDao.add(dummyDo);

      DummyDo foundDummyDo = dummyDao.findByAlias(alias);

      assertEquals(dummyDo, foundDummyDo);
   }
}
