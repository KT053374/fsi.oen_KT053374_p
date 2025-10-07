//package com.cerner.fsi.oen.plugin.connection.http.server;
//
//import static org.junit.Assert.assertNotNull;
//
//import java.io.DataOutputStream;
//import java.io.IOException;
//import java.io.OutputStream;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.LinkedList;
//import java.util.List;
//
//import org.junit.BeforeClass;
//
//import com.cerner.fsi.oen.common.util.OenTestUtils;
//import com.cerner.fsi.oen.model.endpoint.Endpoint;
//import com.cerner.fsi.oen.model.endpoint.EndpointTestHelper;
//import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
//import com.cerner.fsi.oen.model.protocol.EofProtocol;
//
//public class HttpServerConnectionAdapterTest extends SimplePushBasedConnectionAdapterTest {
//   protected static int HTTP_SERVER_PORT;
//
//   protected static final String HTTP_SERVER_PATH = "/test/";
//
//   protected static String HTTP_SERVER_URL;
//
//   protected static final String KEYSTORE_PATH = "./keystore";
//
//   protected static final String PASSWORD = "password";
//
//   protected List<DataOutputStream> externalOuts = new LinkedList<DataOutputStream>();
//
//   @BeforeClass
//   public static void findPorts() throws IOException
//   {
//      HTTP_SERVER_PORT = OenTestUtils.findFreePort();
//      HTTP_SERVER_URL = "http://localhost:" + HTTP_SERVER_PORT + HTTP_SERVER_PATH;
//   }
//
//   @Override
//   protected void doSetUp() throws Exception
//   {
//      super.doSetUp();
//   }
//
//   @Override
//   protected Endpoint createEndpoint()
//   {
//      HttpServerConnectionAdapter connectionAdapter = new HttpServerConnectionAdapter();
//      connectionAdapter.getConnectionProperties().setPort(HTTP_SERVER_PORT);
//      connectionAdapter.getConnectionProperties().setServletPath(HTTP_SERVER_PATH);
//      connectionAdapter.getConnectionProperties().setKeystore(KEYSTORE_PATH);
//      connectionAdapter.getConnectionProperties().setTruststore(KEYSTORE_PATH);
//      connectionAdapter.getConnectionProperties().setKeystorePassword(PASSWORD);
//      connectionAdapter.getConnectionProperties().setTrustPassword(PASSWORD);
//
//      SourceEndpoint endpoint = new EndpointTestHelper.SourceEndpointBuilder().protocol(new EofProtocol())
//            .connectionAdapter(connectionAdapter)
//            .build();
//
//      return endpoint;
//   }
//
//   @Override
//   protected void doTearDown()
//   {
//   }
//
//   @Override
//   protected void doOpenExternalConnection(int connectionCount, String[] testMessages) throws Exception
//   {
//      HttpURLConnection connection = openURLConnection(connectionCount);
//      DataOutputStream externalOut = new DataOutputStream(connection.getOutputStream());
//
//      externalOuts.set(connectionCount, externalOut);
//
//      for (String testMessage : testMessages)
//      {
//         byte[] postData = testMessage.getBytes("utf-8");
//         connection.setRequestProperty("Content-Length", Integer.toString(postData.length));
//
//         externalOut.write(postData);
//      }
//   }
//
//   private HttpURLConnection openURLConnection(int connectionCount) throws IOException
//   {
//      URL url = new URL(HTTP_SERVER_URL);
//
//      HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//      conn.setDoOutput(true);
//      conn.setInstanceFollowRedirects(false);
//      conn.setRequestMethod("POST");
//      conn.setRequestProperty("User-Agent", "OE TEST #" + connectionCount);
//      conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
//      conn.setRequestProperty("charset", "utf-8");
//      conn.setUseCaches(false);
//
//      return conn;
//   }
//
//   @Override
//   protected void doOpenExternalConnectionNoMessages(int connectionCount) throws Exception
//   {
//      doOpenExternalConnection(connectionCount, new String[] { "" });
//   }
//
//   @Override
//   protected void doCloseExternalConnection(int connectionCount) throws Exception
//   {
//      OutputStream out = externalOuts.get(connectionCount);
//      assertNotNull(out);
//      out.close();
//   }
//}