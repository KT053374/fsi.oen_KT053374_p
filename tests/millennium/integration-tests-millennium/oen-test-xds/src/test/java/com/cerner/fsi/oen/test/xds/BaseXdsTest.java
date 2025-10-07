package com.cerner.fsi.oen.test.xds;

import ihe.iti.pixv3._2007.PIXManagerPortType;
import ihe.iti.xds_b._2007.DocumentRegistryPortType;
import ihe.iti.xds_b._2007.DocumentRepositoryPortType;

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
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.SimpleJdbcTemplate;

import com.cerner.fsi.common.constants.datamap.ErrorReltnParentEntityName;
import com.cerner.fsi.common.dataaccess.object.SiOID;
import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.dao.test.spring.JdbcUtils;
import com.cerner.fsi.oen.millennium.common.OenMillenniumRoutingMessageHeaderConstants;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.test.core.BaseOenMessageFlowTest;
import com.cerner.fsi.oen.test.core.util.MessageCountDown;
import com.cerner.fsi.oen.test.xds.service.DocumentRegistryServiceImpl;
import com.cerner.fsi.oen.test.xds.service.DocumentRepositoryServiceImpl;
import com.cerner.fsi.oen.test.xds.service.PIXManagerServiceImpl;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryUtils;
import com.cerner.mid.person.PersonMID;

public abstract class BaseXdsTest extends BaseOenMessageFlowTest implements XdsTestConstants
{
   protected static final String TEST_DOMAIN = "provide";

   protected static final String DATABASE_TZ = "UTC";

   protected static final String TEST_CHANNEL_NAME_PIX = "TestXdsPixManagerQueryOutbound";

   protected static final String TEST_CONTRIBUTOR_NAME = "testXdsContributor";

   protected static final String TEMPLATE_INPUT_FILE_NAME_PIX = "oen-test-xds-pix-query-template-input.xml";

   protected static final long TEST_CONTRIBUTOR_SYSTEM_CD = 132584120; // Affinity Domain B

   protected static final long TEST_PERSON_ID = 70996221; // Wyatt,Jesse1

   protected static final long TEST_ORGANIZATION_ID = 13735273; // TestLocalOrg

   protected static final long TEST_SI_XDOC_METADATA_ID = 2300;

   protected static final String TEST_LOCAL_ASSIGNING_AUTHORITY_OID = "1.2.3.4.73553";

   protected static final String TEST_LOCAL_SENDER_OID = "1.2.3.4.73553.999.44";

   protected static final String TEST_AFFINITY_DOMAIN_ASSIGNING_AUTHORITY_OID = "1.2.840.114350.1.13.99998.8734";

   protected static final String TEST_PATIENT_IDENTIFIER = "603b055dd0eb460^^^&1.3.6.1.4.1.21367.2005.3.7&ISO";

   protected static final String TEST_MESSAGE_HEADER1 = "oen.xds.test.header1";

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

      PIXManagerServiceImpl.setMockService(Mockito.mock(PIXManagerPortType.class));
      DocumentRegistryServiceImpl.setMockService(Mockito.mock(DocumentRegistryPortType.class));
      DocumentRepositoryServiceImpl.setMockService(Mockito.mock(DocumentRepositoryPortType.class));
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

   protected void countDownMessages(int messageCount)
   {
      countDownMessages(messageCount, getInvolvedChannelNames());
   }

   protected void countDownMessages(String... comChannelNames)
   {
      countDownMessages(1, comChannelNames);
   }

   protected void countDownMessages(int messageCount, String... comChannelNames)
   {
      MessageCountDown messageCountDown = new MessageCountDown(oenContext);

      for (String comChannelName : comChannelNames)
      {
         messageCountDown.countDownMessagesForChannel(comChannelName, messageCount);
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

      jdbcUtils.jdbcQuery(
            "select error_code, error_text, parent_entity_name, parent_entity_id from si_error_reltn where parent_entity_name = ? and parent_entity_id = ? order by updt_dt_tm",
            relation.getParentEntityName(), id);

      Assert.assertEquals(expectedResults, jdbcUtils.jdbcQuery(
            "select error_code from si_error_reltn where parent_entity_name = ? and parent_entity_id = ? order by updt_dt_tm",
            relation.getParentEntityName(), id));
   }

   protected XDSPIXV3QueryRequest createXDSPIXV3QueryRequest()
   {
      SiOID senderOid = Mockito.mock(SiOID.class);
      Mockito.when(senderOid.getOidTxt()).thenReturn(TEST_LOCAL_SENDER_OID);

      XDSPIXV3QueryRequest pixV3QueryRequest = XDSPIXV3QueryUtils.createXDSPIXV3QueryRequest(
            PersonMID.create(TEST_DOMAIN, TEST_PERSON_ID), "JoeAlias", TEST_LOCAL_ASSIGNING_AUTHORITY_OID,
            TEST_AFFINITY_DOMAIN_ASSIGNING_AUTHORITY_OID, senderOid);

      return pixV3QueryRequest;
   }

   protected void enqueueMessage(XDSValueObject valueObject) throws QueueException, IOException
   {
      enqueueMessage(new HashMap<String, Serializable>(0), valueObject);
   }

   protected void enqueueMessage(Map<String, Serializable> headers, Serializable valueObject) throws QueueException, IOException
   {
      headers.put(OenMillenniumRoutingMessageHeaderConstants.MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE, TEST_CONTRIBUTOR_SYSTEM_CD);

      managedQueueContributor.openChannelContexts();
      managedQueueContributor.open();

      QueueEntry queueEntry = managedQueueContributor.createQueueEntry(TEST_CONTRIBUTOR_NAME);
      queueEntry.setHeaders(headers);

      queueEntry.setPayload(SerializationUtils.serialize(valueObject));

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
