//package com.cerner.fsi.oen.plugin.connection.file.writer;
//
//import java.io.File;
//
//import org.junit.Assert;
//
//import org.junit.Test;
//
//import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
//import com.cerner.fsi.oen.model.connection.ConnectException;
//import com.cerner.fsi.oen.model.connection.DisconnectException;
//import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
//import com.cerner.fsi.oen.model.conversation.CloseConversationException;
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.conversation.FlushException;
//import com.cerner.fsi.oen.model.conversation.OpenConversationException;
//import com.cerner.fsi.oen.model.conversation.WriteException;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.model.message.MessageExchange;
//import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
//import com.cerner.fsi.oen.model.protocol.EolProtocol;
//import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionPluginTest;
//
//public class FileSystemWriterConnectionAdapterTest extends BaseFileSystemConnectionPluginTest
//{
//   private static final String TEST_DIR = "target/test_write/";
//
//   private static final String TEST_FILE_BEGIN = "test_file_write";
//
//   private static final String TEST_FILE_END = ".txt";
//
//   private static final String TEST_FILE_NAME = TEST_DIR + TEST_FILE_BEGIN + "##" + TEST_FILE_END;
//
//   private FileSystemWriterConnectionAdapter connectionAdapter;
//
//   public void doSetUp()
//   {
//      connectionAdapter = (FileSystemWriterConnectionAdapter) super.connectionAdapter;
//
//      connectionAdapter.getConnectionProperties().setFilename(TEST_FILE_NAME);
//      connectionAdapter.getConnectionProperties().setSaveFilePointer(true);
//      connectionAdapter.getConnectionProperties().setTransactionsEnabled(false);
//
//      if (!new File(TEST_DIR).mkdir())
//      {
//         Assert.fail();
//      }
//   }
//
//   protected BaseConnectionAdapter createConnectionAdapter()
//   {
//      return new FileSystemWriterConnectionAdapter(false);
//   }
//
//   protected BaseEndpoint createEndpoint()
//   {
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, new EolProtocol());
//   }
//
//   public void doTearDown()
//   {
//      FileSystemWriter.clearUseEntries();
//
//      deleteFiles();
//   }
//
//   @Test
//   public void testWriteMultipleAndOverflowPadding() throws PrepareConnectionException, ConnectException,
//         OpenConversationException, WriteException, FlushException, CloseConversationException, DisconnectException,
//         InterruptedException
//   {
//      testWriteMultiple();
//
//      for (int i = TOTAL_TEST_CONVERSATIONS; i < 10; i++)
//      {
//         ConversationAdapter conversationAdapter = connectionAdapter.connect();
//         Assert.assertNotNull(conversationAdapter);
//
//         conversationAdapter.open();
//         Assert.assertTrue(conversationAdapter.isOpen());
//
//         MessageExchange messageExchange = new MessageExchange(conversationAdapter);
//         MessageContext messageContext = messageExchange.createFlowMessage(null, null, comChannel);
//         messageContext.complete(MessagePayloadBuilder.createStringPayload(BASE_TEST_MESSAGE + 1));
//
//         conversationAdapter.write(messageContext);
//         conversationAdapter.flush();
//
//         conversationAdapter.pauseUntilFlushed(-1);
//
//         conversationAdapter.close();
//      }
//
//      for (int i = 0; i < 10; i++)
//      {
//         final String filename = TEST_DIR + TEST_FILE_BEGIN + (i < 9 ? "0" : "") + (i + 1) + TEST_FILE_END;
//         Assert.assertTrue(filename, new File(filename).exists());
//      }
//
//      Assert.assertTrue(new File(TEST_DIR + TEST_FILE_BEGIN + 10 + TEST_FILE_END).exists());
//   }
//
//   @Test
//   public void testWriteMultipleAndSaveFilePointer() throws PrepareConnectionException, ConnectException,
//         OpenConversationException, WriteException, FlushException, CloseConversationException, DisconnectException,
//         InterruptedException
//   {
//      for (int i = 0; i < TOTAL_TEST_CONVERSATIONS; i++)
//      {
//         connectionAdapter.prepareConnection();
//
//         ConversationAdapter conversationAdapter = connectionAdapter.connect();
//         Assert.assertNotNull(conversationAdapter);
//
//         conversationAdapter.open();
//         Assert.assertTrue(conversationAdapter.isOpen());
//
//         MessageExchange messageExchange = new MessageExchange(conversationAdapter);
//         MessageContext messageContext = messageExchange.createFlowMessage(null, null, comChannel);
//         messageContext.complete(MessagePayloadBuilder.createStringPayload(BASE_TEST_MESSAGE + 1));
//
//         conversationAdapter.write(messageContext);
//         conversationAdapter.flush();
//
//         conversationAdapter.pauseUntilFlushed(-1);
//
//         conversationAdapter.close();
//
//         connectionAdapter.disconnect();
//      }
//
//      for (int i = 0; i < TOTAL_TEST_CONVERSATIONS; i++)
//      {
//         final String filename = TEST_DIR + TEST_FILE_BEGIN + "0" + (i + 1) + TEST_FILE_END;
//         Assert.assertTrue(filename, new File(filename).exists());
//      }
//   }
//
//   private void deleteFiles()
//   {
//      System.gc();
//
//      File dir = new File(TEST_DIR);
//      File[] files = dir.listFiles();
//      if (files != null)
//      {
//         for (File file : files)
//         {
//            if (!file.delete())
//            {
//               System.err.println(file);
//               System.err.println(dir.listFiles());
//            }
//         }
//      }
//
//      if (dir.exists())
//      {
//         if (!dir.delete())
//         {
//            Assert.fail();
//         }
//      }
//   }
//}
