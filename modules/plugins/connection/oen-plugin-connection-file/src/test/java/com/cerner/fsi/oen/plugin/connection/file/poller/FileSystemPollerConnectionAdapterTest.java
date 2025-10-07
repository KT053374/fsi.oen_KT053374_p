//package com.cerner.fsi.oen.plugin.connection.file.poller;
//
//import org.junit.Assert;
//
//import org.junit.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import com.cerner.fsi.oen.config.OenConfig;
//import com.cerner.fsi.oen.model.connection.ConnectException;
//import com.cerner.fsi.oen.model.connection.DisconnectException;
//import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
//import com.cerner.fsi.oen.model.conversation.CloseConversationException;
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.conversation.OpenConversationException;
//import com.cerner.fsi.oen.model.conversation.ReadException;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.endpoint.SourceEndpointImpl;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
//import com.cerner.fsi.oen.model.protocol.EolProtocol;
//import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionPluginTest;
//
//public class FileSystemPollerConnectionAdapterTest extends BaseFileSystemConnectionPluginTest
//{
//   private static final String TEST_FILE = "/test_file*.txt";
//
//   private FileSystemPollerConnectionAdapter connectionAdapter;
//
//   private OenConfig oenConfig;
//
//   public void doSetUp()
//   {
//      oenConfig.load(endpoint.getOenContext().getName());
//      oenConfig.getEndpointConfig().get(endpoint.getOenContext()).registerNew(endpoint);
//      oenConfig.save(endpoint.getOenContext().getName());
//   }
//
//   protected BaseEndpoint createEndpoint()
//   {
//      FileSystemPollerConnectionAdapter connectionAdapter = new FileSystemPollerConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setFilename(TEST_FILE);
//      connectionAdapter.getConnectionProperties().setSaveFilePointer(true);
//      connectionAdapter.getConnectionProperties().setDeleteOnClose(false);
//      connectionAdapter.getConnectionProperties().setTransactionsEnabled(false);
//
//      return EndpointTestHelper.createEndpoint(SourceEndpointImpl.class, new EolProtocol(), connectionAdapter);
//   }
//
//   public void doTearDown()
//   {
//      if (oenConfig.getEndpointConfig().isLoaded(endpoint.getOenContext().getName()))
//      {
//         if (oenConfig.getEndpointConfig().get(endpoint.getOenContext()).isRegistered(endpoint.getName()))
//         {
//            oenConfig.getEndpointConfig().get(endpoint.getOenContext()).delete(endpoint.getName());
//         }
//      }
//   }
//
//   @Test
//   public void testReadMultipleAndLoop() throws PrepareConnectionException, ConnectException, OpenConversationException,
//         ReadException, UnsupportedTypeConversionException, CloseConversationException, DisconnectException, InterruptedException
//   {
//      testReadMultiple();
//
//      // Loop back around to the first file.
//      ConversationAdapter conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//      Assert.assertTrue(conversationAdapter.isOpen());
//
//      MessageContext messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//
//      // It is the first message again.
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(BASE_TEST_MESSAGE + 1, messageContext.getMessagePayload().getContent(String.class));
//   }
//
//   @Test
//   public void testReadMultipleAndSaveFilePointer() throws PrepareConnectionException, ConnectException, OpenConversationException,
//         ReadException, UnsupportedTypeConversionException, CloseConversationException, DisconnectException, InterruptedException
//   {
//      connectionAdapter.prepareConnection();
//      ConversationAdapter conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//
//      MessageContext messageContext;
//
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(BASE_TEST_MESSAGE + 1, messageContext.getMessagePayload().getContent(String.class));
//
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(BASE_TEST_MESSAGE + 2, messageContext.getMessagePayload().getContent(String.class));
//
//      // Reconnect.
//      connectionAdapter.disconnect();
//      connectionAdapter.prepareConnection();
//      conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//
//      // The third and fourth test messages should be read if the file pointer was saved.
//
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(BASE_TEST_MESSAGE + 3, messageContext.getMessagePayload().getContent(String.class));
//
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(BASE_TEST_MESSAGE + 4, messageContext.getMessagePayload().getContent(String.class));
//
//      // Reconnect.
//      connectionAdapter.disconnect();
//      connectionAdapter.prepareConnection();
//      conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//
//      // The final test message should be read if the file pointer was saved.
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//
//      // The final message is ended by EOF, requiring an additional read to determine.
//      Assert.assertTrue(!messageContext.isComplete());
//
//      // Reconnect.
//      connectionAdapter.disconnect();
//      connectionAdapter.prepareConnection();
//      conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//
//      // Revisiting the final message requires making the additional read to determine EOF again.
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//      Assert.assertTrue(messageContext.isComplete());
//
//      messageContext = conversationAdapter.read();
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(FINAL_TEST_MESSAGE, messageContext.getMessagePayload().getContent(String.class));
//
//      // End of conversation.
//      messageContext = conversationAdapter.read();
//      Assert.assertNull(messageContext);
//      Assert.assertTrue(conversationAdapter.isEnd());
//
//      // Reconnect.
//      connectionAdapter.disconnect();
//      connectionAdapter.prepareConnection();
//      conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//
//      // The saved file pointer should be at the EOF of the first file.
//      messageContext = conversationAdapter.read();
//      Assert.assertNull(messageContext);
//      Assert.assertTrue(conversationAdapter.isEnd());
//
//      conversationAdapter.close();
//
//      // Begin next conversation.
//      conversationAdapter = connectionAdapter.connect();
//      Assert.assertNotNull(conversationAdapter);
//
//      conversationAdapter.open();
//      Assert.assertTrue(conversationAdapter.isOpen());
//
//      // Reading first message of next file.
//      messageContext = conversationAdapter.read();
//      Assert.assertNotNull(messageContext);
//      Assert.assertTrue(messageContext.isComplete());
//      Assert.assertEquals(BASE_TEST_MESSAGE + 5, messageContext.getMessagePayload().getContent(String.class));
//   }
//
//   @Autowired
//   public void setOenConfig(OenConfig oenConfig)
//   {
//      this.oenConfig = oenConfig;
//   }
//}
