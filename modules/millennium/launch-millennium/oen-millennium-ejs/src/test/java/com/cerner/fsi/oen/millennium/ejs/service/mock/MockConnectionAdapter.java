///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.net.URI;
//import java.net.URISyntaxException;
//import java.util.Set;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.model.connection.AcquireConnectionException;
//import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
//import com.cerner.fsi.oen.model.connection.Connection;
//import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
//import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
//import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
//import com.cerner.fsi.oen.model.connection.ConnectionProperties;
//import com.cerner.fsi.oen.model.connection.ConnectionReference;
//import com.cerner.fsi.oen.model.connection.DisconnectException;
//import com.cerner.fsi.oen.model.connection.InactivateConnectionAdapterException;
//import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
//import com.cerner.fsi.oen.model.connection.ReleaseConnectionException;
//import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
//import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
//import com.cerner.fsi.oen.model.endpoint.Endpoint;
//
///**
// * @author SS6485
// */
//public class MockConnectionAdapter implements ConnectionAdapter<ConnectionProperties>
//{
//   private final URI uri;
//
//   @Override
//   public long getPrepareConnectionTimeout()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   @Override
//   public long getCloseConversationTimeout()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   @Override
//   public int getMaxConnections()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   @Override
//   public Endpoint getEndpoint()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public String getName()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public void init() throws Exception
//   {
//      Assert.fail();
//   }
//
//   @Override
//   public boolean isInit()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public void activate() throws ActivateConnectionAdapterException, InterruptedException
//   {
//      Assert.fail();
//   }
//
//   @Override
//   public ConnectionReference prepareConnection() throws PrepareConnectionException, InterruptedException
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public Connection<?> acquireConnection() throws AcquireConnectionException, PrepareConnectionException, InterruptedException
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public void releaseConnection(Connection<?> connection) throws ReleaseConnectionException, CloseConversationException,
//         DisconnectException, InterruptedException
//   {
//      Assert.fail();
//   }
//
//   @Override
//   public void inactivate(boolean force) throws InactivateConnectionAdapterException, InterruptedException
//   {
//      Assert.fail();
//   }
//
//   @Override
//   public boolean isAsynchronous()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isMultiConnection()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isTransactionsEnabled()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isPersistentEnabled()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public ConnectionProperties getConnectionProperties()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public void setConnectionProperties(ConnectionProperties connectionProperties)
//   {
//      Assert.fail();
//   }
//
//   @Override
//   public boolean isActive()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isInactive()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isConnectionReady()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isPreparingConnection()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isConnectionBusy()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public boolean isInactivating()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public int getPendingMessagesCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   @Override
//   public int getAcquirerCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   @Override
//   public int getConnectionTotalCount()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   @Override
//   public boolean isError()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   @Override
//   public URI getConnectionURI() throws URISyntaxException
//   {
//      return this.uri;
//   }
//
//   @Override
//   public Set<ConnectionReference> getConnections()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile getConnectionAdapterProfile()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public ConnectType getConnectType()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public ThreadPolicy getThreadPolicy()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public Class<? extends ConnectionAdapter<?>> getType()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public TransactionAdapter<?> getTransactionAdapter()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   @Override
//   public boolean pauseUntilInactive(long timeout) throws InterruptedException
//   {
//      Assert.fail();
//      return false;
//   }
//
//   public MockConnectionAdapter(URI uri)
//   {
//      super();
//      this.uri = uri;
//   }
//
//}
