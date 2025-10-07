package com.cerner.fsi.oen.model.connection;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;

import com.cerner.fsi.oen.common.util.ClassMapper;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.context.TestOenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.export.test.OenModelTestPluginExporter;
import com.cerner.fsi.oen.model.message.MessageProcessor;
import com.cerner.fsi.oen.model.message.MessageProcessorFactory;
import com.cerner.fsi.oen.model.message.test.NullMessageProcessor;
import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;
import com.cerner.fsi.oen.model.plugin.export.OenModelPluginExporter;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.plugin.OenPluginRegistry;
import com.cerner.fsi.oen.plugin.OenPluginRegistryImpl;
import com.cerner.fsi.oen.work.WorkPoolDescriptorImpl;

public abstract class BaseConnectionAdapterTest<C extends ConnectionAdapter<?>, P extends Protocol>
{
   protected static final long WAIT_TIME = 10000;

   protected static final String TEST_CHANNEL_NAME = "testChannel";

   private static final int DEFAULT_TOTAL_CONVERSATIONS = 3;

   private static final int DEFAULT_TOTAL_MESSAGES = 5;

   protected static final AtomicInteger connectionCount = new AtomicInteger(0);

   protected TestOenContext oenContext;

   protected ComChannel comChannel;

   protected Endpoint endpoint;

   protected C connectionAdapter;

   protected P protocol;

   protected boolean isReadable;

   protected boolean isWritable;

   protected boolean isMultiSession;

   protected ClassMapper classMappings = new ClassMapper();

   protected OenPluginRegistry pluginRegistry = new OenPluginRegistryImpl(classMappings);

   protected OenWorkManager workManager;

   public int getTotalConversations()
   {
      return DEFAULT_TOTAL_CONVERSATIONS;
   }

   public int getTotalMessages()
   {
      return DEFAULT_TOTAL_MESSAGES;
   }

   @Before
   public void setUp() throws Exception
   {
      oenContext = new TestOenContext();
      oenContext.setClassMappings(classMappings);

      exportPlugins();

      workManager = new OenWorkManager(oenContext);
      workManager.createWorkPool(new WorkPoolDescriptorImpl(OenWorkManager.CONNECTOR_POOL));
      workManager.createWorkPool(new WorkPoolDescriptorImpl(OenWorkManager.RECEIVER_POOL));
      workManager.createWorkPool(new WorkPoolDescriptorImpl(OenWorkManager.PROCESSOR_POOL));
      workManager.createWorkPool(new WorkPoolDescriptorImpl(OenWorkManager.RECOVER_POOL));
      workManager.startup();

      oenContext.setWorkManager(workManager);
      oenContext.setDefaultMessageProcessorFactory(createTestMessageProcessorFactory());

      protocol = createProtocol();
      connectionAdapter = createConnectionAdapter();
      endpoint = createEndpoint(connectionAdapter, protocol, oenContext);

      isReadable = connectionAdapter.getClass().getAnnotation(ConnectionAdapterProfile.class).readable();
      isWritable = connectionAdapter.getClass().getAnnotation(ConnectionAdapterProfile.class).writable();
      isMultiSession = connectionAdapter instanceof MultiConnectionConnectionAdapter;

      comChannel = new ComChannelTestHelper.ComChannelBuilder()//
      .oenContext(oenContext)
            .channelName(TEST_CHANNEL_NAME)
            .build();
      endpoint.register(comChannel);

      if (endpoint instanceof SourceEndpoint)
      {
         comChannel.addEndpoint((SourceEndpoint) endpoint);
      }
      if (endpoint instanceof DestinationEndpoint)
      {
         comChannel.addEndpoint((DestinationEndpoint) endpoint);
      }

      comChannel.open();
   }

   private void exportPlugins() throws IOException, URISyntaxException
   {
      for (BaseOenModelPluginExporter pluginExporter : getPluginExporters())
      {
         pluginExporter.setPluginRegistry(pluginRegistry);
         pluginExporter.export();
      }
   }

   protected BaseOenModelPluginExporter[] getPluginExporters()
   {
      return new BaseOenModelPluginExporter[] { new OenModelPluginExporter(), new OenModelTestPluginExporter() };
   }

   protected abstract Endpoint createEndpoint(C connectionAdapter, P protocol, TestOenContext oenContext);

   protected abstract C createConnectionAdapter();

   protected abstract P createProtocol();

   private MessageProcessorFactory createTestMessageProcessorFactory()
   {
      return new MessageProcessorFactory()
      {
         @Override
         public MessageProcessor create(ComChannel channel)
         {
            return createMessageProcessor(channel);
         }
      };
   }

   protected MessageProcessor createMessageProcessor(ComChannel comChannel)
   {
      return new NullMessageProcessor(comChannel);
   }

   @After
   public void tearDown() throws Exception
   {
      comChannel.close();
      workManager.shutdown();

      protocol = null;
      connectionAdapter = null;
      endpoint = null;
      comChannel = null;
      oenContext = null;
   }

   protected abstract ExternalTestConnection createExternalTestConnection();

   protected abstract class ExternalTestConnection
   {
      protected final int connectionId = connectionCount.getAndIncrement();

      protected volatile int messageCount;

      protected abstract void openConnection() throws Exception;

      protected abstract void closeConnection() throws Exception;

      protected abstract InputStream getInputStream();

      protected abstract OutputStream getOutputStream();

      final byte[] createTestMessage() throws UnsupportedEncodingException
      {
         int messageCount = this.messageCount++;

         String content = createTestMessageContent(messageCount);

         String testMessage = wrapTestMessageContent(content);
         return testMessage.getBytes(protocol.getCharset());
      }

      protected String createTestMessageContent(int messageCount)
      {
         String content = "Test Connection #" + connectionCount + " Message #" + messageCount + ".";
         return content;
      }

      protected String wrapTestMessageContent(String content) throws UnsupportedEncodingException
      {
         return content;
      }
   }

   protected static class TestMessageProcessor extends NullMessageProcessor
   {
      public TestMessageProcessor(ComChannel channel)
      {
         super(channel);
      }
   }
}
