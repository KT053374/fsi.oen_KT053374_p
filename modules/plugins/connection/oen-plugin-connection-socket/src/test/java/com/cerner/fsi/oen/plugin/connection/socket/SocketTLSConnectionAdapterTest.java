//package com.cerner.fsi.oen.plugin.connection.socket;
//
//import java.io.IOException;
//import java.net.InetAddress;
//import java.net.ServerSocket;
//import java.net.Socket;
//import java.net.UnknownHostException;
//
//import javax.net.ssl.SSLContext;
//
//import org.junit.Assert;
//import org.junit.Test;
//
//import com.cerner.fsi.oen.model.connection.BaseConnectionAdapterTest;
//import com.cerner.fsi.oen.model.conversation.ConversationAdapter;
//import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
//import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageExchange;
//import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
//import com.cerner.fsi.oen.model.protocol.NullProtocol;
//
//public class SocketTLSConnectionAdapterTest extends BaseConnectionAdapterTest
//{
//   protected static final String KEYSTORE_DIR_PATH = "./src/test/resources/keystores/";
//
//   protected static final String KEYSTORE_PASSWORD = "password";
//
//   protected static final int TEST_PORT = 9443;
//
//   protected static final byte[] TEST_BYTES = new byte[] { 1, 2, 3, 4 };
//
//   protected Thread serverSocketThread;
//
//   protected ServerSocket serverSocket;
//
//   private byte[] readTestBytes = new byte[TEST_BYTES.length];
//
//   @Override
//   protected void doSetUp() throws Exception
//   {
//      SSLContext sslContext = SecurityUtils.createSslContext("file:" + KEYSTORE_DIR_PATH + "servertrust.jks", KEYSTORE_PASSWORD,
//            "file:" + KEYSTORE_DIR_PATH + "serverkey.jks", KEYSTORE_PASSWORD);
//
//      serverSocket = sslContext.getServerSocketFactory().createServerSocket(TEST_PORT);
//
//      serverSocketThread = new Thread(new Runnable()
//      {
//         public void run()
//         {
//            try
//            {
//               // Test secure handshake
//               Socket socket = serverSocket.accept();
//               socket.getInputStream().read(readTestBytes);
//               socket.close();
//            }
//            catch (IOException e)
//            {
//               System.err.println(e);
//            }
//         }
//      });
//
//      serverSocketThread.start();
//   }
//
//   @Override
//   protected void doTearDown() throws Exception
//   {
//      serverSocket.close();
//      serverSocket = null;
//      serverSocketThread = null;
//   }
//
//   @Override
//   protected BaseEndpoint createEndpoint()
//   {
//      return EndpointTestHelper.createEndpoint(DestinationEndpointImpl.class, new NullProtocol(), createConnectionAdapter());
//   }
//
//   protected SocketConnectionAdapter createConnectionAdapter()
//   {
//      SocketConnectionAdapter connectionAdapter = new SocketConnectionAdapter();
//
//      connectionAdapter.getConnectionProperties().setRemoteHostName(getHostname());
//      connectionAdapter.getConnectionProperties().setRemotePort(TEST_PORT);
//      connectionAdapter.getConnectionProperties().setKeyPassword(KEYSTORE_PASSWORD);
//      connectionAdapter.getConnectionProperties().setKeystore("file:" + KEYSTORE_DIR_PATH + "clientkey.jks");
//      connectionAdapter.getConnectionProperties().setSslEnabled(true);
//      connectionAdapter.getConnectionProperties().setTruststore("file:" + KEYSTORE_DIR_PATH + "clienttrust.jks");
//      connectionAdapter.getConnectionProperties().setTrustPassword(KEYSTORE_PASSWORD);
//
//      return connectionAdapter;
//   }
//
//   @Test
//   public void testConnect() throws Exception
//   {
//      connectionAdapter.getEndpoint().activate();
//      connectionAdapter.prepareConnection();
//      ConversationAdapter conv = connectionAdapter.connect();
//
//      conv.open();
//
//      MessageExchange me = new MessageExchange(conv);
//      FlowMessageContext mc = me.createFlowMessage(null, null, comChannel);
//      mc.complete(MessagePayloadBuilder.createBytesPayload(TEST_BYTES));
//
//      conv.write(mc);
//      conv.flush();
//
//      connectionAdapter.disconnect();
//      connectionAdapter.getEndpoint().inactivate();
//      serverSocketThread.join();
//
//      Assert.assertArrayEquals(TEST_BYTES, readTestBytes);
//   }
//
//   public static String getHostname()
//   {
//      try
//      {
//         InetAddress addr = InetAddress.getLocalHost();
//
//         // Get IP Address
//         @SuppressWarnings("unused")
//         byte[] ipAddr = addr.getAddress();
//
//         // Get hostname
//         return addr.getHostName();
//      }
//      catch (UnknownHostException e)
//      {
//         return "localhost";
//      }
//   }
//
//}
