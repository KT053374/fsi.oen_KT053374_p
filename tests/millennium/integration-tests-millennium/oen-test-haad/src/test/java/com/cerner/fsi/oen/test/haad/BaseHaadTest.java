package com.cerner.fsi.oen.test.haad;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.sql.DataSource;

import org.hibernate.SessionFactory;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.SimpleJdbcTemplate;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.common.constants.datamap.ErrorReltnParentEntityName;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.dao.test.spring.JdbcUtils;
import com.cerner.fsi.oen.millennium.common.OenMillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.plugin.step.haad.HaadMessageHeaderConstants;
import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.test.core.BaseOenMessageFlowTest;
import com.cerner.fsi.oen.test.core.util.MessageCountDown;

//TODO this class may serve as a base for Millennium integration unit tests if refactored
//to a common millennium oen test project.
@RunWith(SpringJUnit4ClassRunner.class)
public abstract class BaseHaadTest extends BaseOenMessageFlowTest implements HaadMessageHeaderConstants
{
   protected static final String TEST_DOMAIN = "provide";

   protected static final String TEST_CONTRIBUTOR_NAME = "testOenRouteService";

   protected static final long TEST_CONTRIBUTOR_SYSTEM_CD = 132584120; // Affinity Domain B

   protected static final long TEST_PERSON_ID = 70996221; // Wyatt,Jesse1

   protected static final long TEST_ORGANIZATION_ID = 13735273; // TestLocalOrg

   protected ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory;

   protected ManagedQueueContributor managedQueueContributor;

   protected SessionFactory oenSessionFactory;

   protected OenIncrementerFactory oenIncrementerFactory;

   protected JdbcUtils jdbcUtils;

   protected abstract String getPrimaryTestChannelName();

   protected abstract String[] getInvolvedChannelNames();

   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();

      deleteQueues();
      assertEmptyListenerQueues();

      ComChannel channel = new ComChannelTestHelper.ComChannelBuilder().channelName(TEST_CONTRIBUTOR_NAME).build();
      DestinationEndpoint endpoint = new EndpointTestHelper.DestinationEndpointBuilder().build();
      endpoint.register(channel);
      channel.addEndpoint(endpoint);

      managedQueueContributor = managedQueueFactory.createContributor(endpoint);
      managedQueueContributor.setListenerAlias(getPrimaryTestChannelName());
      managedQueueContributor.setForceRegistration(true);
      managedQueueContributor.setQuota(-1);
   }

   @After
   @Override
   public void tearDown() throws Exception
   {
      super.tearDown();

      deleteQueues();
   }

   protected void countDownMessages()
   {
      countDownMessages(getInvolvedChannelNames());
   }

   protected void countDownMessages(String... comChannelNames)
   {
      MessageCountDown messageCountDown = new MessageCountDown(oenContext);

      for (String comChannelName : comChannelNames)
      {
         messageCountDown.countDownMessagesForChannel(comChannelName, 1);
      }

      try
      {
         messageCountDown.await(TIMEOUT_MS, new Callable<Object>()
         {
            @Override
            public Object call() throws Exception
            {
               oenComserver.start();
               return null;
            }
         });
      }
      catch (Exception e)
      {
         e.printStackTrace();
         Assert.fail(e.getMessage());
      }

      messageCountDown.assertCountDownSuccess();
   }

   private void assertEmptyListenerQueues()
   {
      for (String channelName : getInvolvedChannelNames())
      {
         Assert.assertEquals(
               0,
               jdbcUtils.jdbcCount(
                     "select * from cqm_oeninterface_tr_1 t, cqm_listener_config l where t.listener_id = l.listener_id and l.listener_alias = ?",
                     channelName));
      }
   }

   private void deleteQueues()
   {
      for (String channelName : getInvolvedChannelNames())
      {
         jdbcUtils.jdbcUpdate(
               "delete from cqm_oeninterface_tr_1 t where t.listener_id in (select l.listener_id from cqm_listener_config l where l.listener_alias = ?)",
               channelName);
      }
   }

   protected void assertNoSiErrorReltns(ErrorReltnParentEntityName relation, long id)
   {
      assertSiErrorReltns(new String[0], relation, id);
   }

   protected void assertSiErrorReltns(String[] errorCodes, ErrorReltnParentEntityName relation, long id)
   {
      List<Map<String, Object>> expectedResults = new LinkedList<Map<String, Object>>();

      for (String errorCode : errorCodes)
      {
         Map<String, Object> cols = new HashMap<String, Object>(1);
         cols.put("ERROR_CODE", errorCode);
         expectedResults.add(cols);
      }

      Assert.assertEquals(expectedResults, jdbcUtils.jdbcQuery(
            "select error_code from si_error_reltn where parent_entity_name = ? and parent_entity_id = ?",
            relation.getParentEntityName(), id));
   }

   protected void enqueueMessage(Map<String, Serializable> headers, byte[] file) throws QueueException, IOException
   {
      headers.put(OenMillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE, TEST_CONTRIBUTOR_SYSTEM_CD);

      managedQueueContributor.openChannelContexts();
      managedQueueContributor.open();

      QueueEntry queueEntry = managedQueueContributor.createQueueEntry(TEST_CONTRIBUTOR_NAME);
      queueEntry.setHeaders(headers);

      queueEntry.setPayload(file);

      managedQueueContributor.enqueue(queueEntry);
      managedQueueContributor.commitEnqueued();
   }

   @Autowired
   public void setManagedQueueFactory(ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory)
   {
      this.managedQueueFactory = managedQueueFactory;
   }

   @Autowired
   public void setOenSessionFactory(SessionFactory oenSessionFactory)
   {
      this.oenSessionFactory = oenSessionFactory;
   }

   @Autowired
   public void setOenIncrementerFactory(OenIncrementerFactory oenIncrementerFactory)
   {
      this.oenIncrementerFactory = oenIncrementerFactory;
   }

   @Autowired
   public void setOenDataSource(DataSource oenDataSource)
   {
      this.jdbcUtils = new JdbcUtils(new SimpleJdbcTemplate(oenDataSource));
   }
}
