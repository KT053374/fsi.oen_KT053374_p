package com.cerner.fsi.oen.test.core;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.comserver.OenComserver;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.test.StringListTestConnectionAdapter;
import com.cerner.fsi.oen.model.connection.test.StringListTestService;
import com.cerner.fsi.oen.model.connection.test.StringListTestService.StringListTestServiceCallback;
import com.cerner.fsi.oen.model.connection.test.StringListTestServiceImpl;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.protocol.Protocol;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-test-core.xml")
@Transactional
public abstract class BaseOenCoreTest
{
   protected static final String DEFAULT_IMPORT_FILE_NAME = "oen-test-core-import.xml";

   protected static int DEFAULT_NUMBER_OF_MESSAGES = 1;

   protected static final int TIMEOUT_MS = 30000;

   protected OenContext oenContext;

   protected OenConfig oenConfig;

   protected OenComserver oenComserver;

   protected ComChannel channel1;

   protected SourceEndpoint sourceEndpoint1;

   protected StringListTestConnectionAdapter sourceConnection1;

   protected DestinationEndpoint destinationEndpoint1;

   protected StringListTestConnectionAdapter destinationConnection1;

   protected StringListTestService sourceService1;

   protected StringListTestService destinationService1;

   protected CountDownLatch countDownLatch;

   protected String getImportFileName()
   {
      return DEFAULT_IMPORT_FILE_NAME;
   }

   protected int getNumberOfCountDownMessages()
   {
      return DEFAULT_NUMBER_OF_MESSAGES;
   }

   @Before
   public void setUp() throws Exception
   {
      oenComserver.load();

      oenConfig.importConfigXml(getClass().getClassLoader().getResource(getImportFileName()), oenContext.getName());

      channel1 = oenConfig.getComChannelConfig().get(oenContext).get("channel1");

      sourceEndpoint1 = (SourceEndpoint) oenConfig.getEndpointConfig().get(oenContext).get("sourceEndpoint1");
      sourceEndpoint1.register(channel1);
      sourceConnection1 = (StringListTestConnectionAdapter) sourceEndpoint1.getConnectionAdapter();

      destinationEndpoint1 = (DestinationEndpoint) oenConfig.getEndpointConfig().get(oenContext).get("destinationEndpoint1");
      destinationEndpoint1.register(channel1);
      destinationConnection1 = (StringListTestConnectionAdapter) destinationEndpoint1.getConnectionAdapter();

      sourceService1 = createTestService(sourceEndpoint1);
      sourceConnection1.setStringListTestService(sourceService1);

      destinationService1 = createTestService(destinationEndpoint1);
      destinationConnection1.setStringListTestService(destinationService1);

      countDownLatch = new CountDownLatch(getNumberOfCountDownMessages());

      sourceConnection1.getConnectionProperties().setIterations(getNumberOfCountDownMessages());

      sourceService1.addCallbacks(getSourceServiceCallbacks().toArray(new StringListTestServiceCallback[0]));

      destinationService1.addCallbacks(getDestinationServiceCallbacks().toArray(new StringListTestServiceCallback[0]));
   }

   protected List<StringListTestServiceCallback> getSourceServiceCallbacks()
   {
      return Arrays.asList(new StringListTestServiceCallback[] { new StringListTestServiceCallback()
      {
         @Override
         public void onAddReadMessage(String message)
         {
            System.err.println("**** MESSAGE read: " + message);

            if (sourceConnection1.isTransactionsEnabled())
               countDownLatch.countDown();
         }
      } });
   }

   protected List<StringListTestServiceCallback> getDestinationServiceCallbacks()
   {
      return Arrays.asList(new StringListTestServiceCallback[] { new StringListTestServiceCallback()
      {
         @Override
         public void onAddWrittenMessage(String message)
         {
            System.err.println("**** MESSAGE written: " + message);

            if (!sourceConnection1.isTransactionsEnabled())
               countDownLatch.countDown();
         }
      } });
   }

   @After
   public void tearDown() throws Exception
   {
      oenComserver.stop();
      oenComserver.clear();

      channel1 = null;
      sourceEndpoint1 = null;
      sourceConnection1 = null;
      destinationEndpoint1 = null;
      destinationConnection1 = null;
   }

   protected void countDownMessages() throws Exception
   {
      oenComserver.start();

      countDownLatch.await(TIMEOUT_MS, TimeUnit.MILLISECONDS);

      if (countDownLatch.getCount() > 0)
      {
         Assert.fail();
      }
   }

   protected void assertMessages()
   {
      Assert.assertEquals(sourceConnection1.getStringListTestService().getReadMessages(),
            destinationConnection1.getStringListTestService().getWrittenMessages());
   }

   protected void assertAcks(StringListTestConnectionAdapter connectionAdapter) throws Exception
   {
      final Endpoint endpoint = connectionAdapter.getEndpoint();
      final Protocol protocol = endpoint.getActiveProtocol();

      final String expectedAck;
      final List<String> actualAcks;
      if (endpoint instanceof SourceEndpoint)
      {
         expectedAck = (protocol.isWrapDelimiters() ? new String(protocol.getStartByteSequence(), protocol.getCharset()) : "")
               + ((SourceEndpoint) endpoint).getAcknowledgment()
               + (protocol.isWrapDelimiters() ? new String(protocol.getEndByteSequence(), protocol.getCharset()) : "");
         actualAcks = connectionAdapter.getStringListTestService().getWrittenMessages();
      }
      else
      {
         expectedAck = (protocol.isStripDelimiters() ? new String(protocol.getStartByteSequence(), protocol.getCharset()) : "")
               + ((DestinationEndpoint) endpoint).getAcknowledgment()
               + (protocol.isStripDelimiters() ? new String(protocol.getEndByteSequence(), protocol.getCharset()) : "");
         actualAcks = connectionAdapter.getStringListTestService().getReadMessages();
      }

      for (String actualAck : actualAcks)
      {
         Assert.assertEquals(expectedAck, actualAck);
      }
   }

   protected static StringListTestService createTestService(Endpoint endpoint)
   {
      StringListTestService testService = Mockito.spy(new StringListTestServiceImpl(endpoint));

      return testService;
   }

   @Autowired
   public void setOenContext(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   @Autowired
   public void setOenConfig(OenConfig oenConfig)
   {
      this.oenConfig = oenConfig;
   }

   @Autowired
   public void setOenComserver(OenComserver oenComserver)
   {
      this.oenComserver = oenComserver;
   }
}
