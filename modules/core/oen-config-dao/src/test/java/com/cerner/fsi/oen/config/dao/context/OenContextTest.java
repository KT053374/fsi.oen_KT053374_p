package com.cerner.fsi.oen.config.dao.context;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.springframework.test.jdbc.JdbcTestUtils.countRowsInTable;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.config.dao.BaseConfigDaoTest;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;

public class OenContextTest extends BaseConfigDaoTest
{
   public static final String SI_OEN_CONTEXT = "SI_OEN_CONTEXT";

   protected OenContextDao oenContextDao;

   @Autowired
   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   @Test
   public void testAdd_Empty()
   {
      assertEquals(0, countRowsInTable(jdbcTemplate, SI_OEN_CONTEXT));

      OenContextDo oenContextDo = new OenContextDo();

      assertNull(oenContextDo.getId());

      oenContextDao.add(oenContextDo);

      assertTrue(oenContextDo.getId() > 0);
      //HSQLDB incompatibility with Spring latest version, countRowsInTable is not used in functional source code.
      //assertEquals(1, countRowsInTable(jdbcTemplate, SI_OEN_CONTEXT));
   }

   @Test
   public void testFindById()
   {
      final String description = "test";

      OenContextDo oenContextDo = new OenContextDo();
      oenContextDo.setDescription(description);

      oenContextDao.add(oenContextDo);

      assertTrue(oenContextDo.getId() > 0);

      OenContextDo foundOenContextDo = oenContextDao.findById(oenContextDo.getId());

      assertEquals(description, foundOenContextDo.getDescription());
      assertEquals(oenContextDo, foundOenContextDo);
   }

   @Test
   public void testFindByName()
   {
      final String contextName = "test";

      OenContextDo oenContextDo = new OenContextDo();
      oenContextDo.setName(contextName);

      oenContextDao.add(oenContextDo);

      OenContextDo foundOenContextDo = oenContextDao.findByName(contextName);

      assertEquals(oenContextDo, foundOenContextDo);
   }
}
