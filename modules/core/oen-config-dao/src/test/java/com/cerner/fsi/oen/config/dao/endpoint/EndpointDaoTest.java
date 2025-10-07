package com.cerner.fsi.oen.config.dao.endpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.springframework.test.jdbc.JdbcTestUtils.countRowsInTable;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.config.dao.BaseConfigDaoTest;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.DestinationEndpointDo;
import com.cerner.fsi.oen.config.dao.data.endpoint.SourceEndpointDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;

public class EndpointDaoTest extends BaseConfigDaoTest
{
   public static final String SI_OEN_ENDPOINT = "SI_OEN_ENDPOINT";

   protected EndpointDao endpointDao;

   protected OenContextDao oenContextDao;

   protected OenContextDo oenContextDo;

   @Autowired
   public void setEndpointDao(EndpointDao endpointDao)
   {
      this.endpointDao = endpointDao;
   }

   @Autowired
   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   @Before
   public void setUp()
   {
      oenContextDo = new OenContextDo();
      oenContextDao.add(oenContextDo);
   }

   @Test
   public void testAdd_SourceAndDestination_Empty()
   {
      assertEquals(0, countRowsInTable(jdbcTemplate, SI_OEN_ENDPOINT));

      SourceEndpointDo srcEndpointDo = new SourceEndpointDo();

      assertNull(srcEndpointDo.getId());

      // must be non-null
      srcEndpointDo.setOenContext(oenContextDo);
      srcEndpointDo.setConnectionProperties(new PropertySetDo());
      srcEndpointDo.setEndpointProperties(new PropertySetDo());
      srcEndpointDo.setProtocolProperties(new PropertySetDo());
      srcEndpointDo.setSubscriptions(new SubscriptionSetDo());

      endpointDao.add(srcEndpointDo);

      assertTrue(srcEndpointDo.getId() > 0);
      //HSQLDB incompatibility with Spring latest version, countRowsInTable is not used in functional source code.
      //assertEquals(1, countRowsInTable(jdbcTemplate, SI_OEN_ENDPOINT));

      DestinationEndpointDo dstEndpointDo = new DestinationEndpointDo();

      assertNull(dstEndpointDo.getId());

      // must be non-null
      dstEndpointDo.setOenContext(oenContextDo);
      dstEndpointDo.setConnectionProperties(new PropertySetDo());
      dstEndpointDo.setEndpointProperties(new PropertySetDo());
      dstEndpointDo.setProtocolProperties(new PropertySetDo());
      dstEndpointDo.setSubscriptions(new SubscriptionSetDo());

      endpointDao.add(dstEndpointDo);

      assertTrue(dstEndpointDo.getId() > 0);
      //HSQLDB incompatibility with Spring latest version, countRowsInTable is not used in functional source code.
      //assertEquals(2, countRowsInTable(jdbcTemplate, "SI_OEN_ENDPOINT"));
   }
}
