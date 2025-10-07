//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import java.io.IOException;
//import java.net.InetSocketAddress;
//import java.net.ServerSocket;
//import java.net.SocketAddress;
//import java.nio.channels.SelectionKey;
//import java.nio.channels.ServerSocketChannel;
//import java.nio.channels.SocketChannel;
//
//import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
//import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
//import com.cerner.fsi.oen.model.connection.BaseAsynchronousConnectionAdapter;
//import com.cerner.fsi.oen.model.connection.ConnectException;
//import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
//import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
//import com.cerner.fsi.oen.model.connection.DisconnectException;
//import com.cerner.fsi.oen.model.connection.MultiConversationConnectionAdapter;
//import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
//import com.cerner.fsi.oen.model.conversation.Conversation;
//import com.cerner.fsi.oen.model.endpoint.Endpoint;
//import com.cerner.fsi.oen.model.protocol.MllpProtocol;
//import com.cerner.fsi.oen.model.work.OenWork;
//import com.cerner.fsi.oen.plugin.connection.socket.SocketOptions;
//import com.cerner.fsi.oen.plugin.connection.socket.SocketUtils;
//import com.cerner.fsi.oen.plugin.connection.socket.async.SelectorWorker.SelectionKeyWrapper;
//import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
//
//@TypeDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynchserversocket.display")
//@TypeDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynchserversocket.description")
//@ConnectionAdapterProfile(defaultProtocol = MllpProtocol.class, protocolTypes={MllpProtocol.class})
//public class AsynchronousServerSocketConnectionAdapter extends BaseAsynchronousConnectionAdapter implements
//      SelectorAsynchronousConnectionAdapter, MultiConversationConnectionAdapter, SocketOptions
//{
//   private int localPort = INT_VALUE_UNDEFINED;
//
//   private String localHostName;
//
//   private int maxSessions = INT_VALUE_UNDEFINED;;
//
//   private int receiveBufferSize = INT_VALUE_UNDEFINED;;
//
//   private boolean reuseAddress;
//
//   private int soTimeout = INT_VALUE_UNDEFINED;;
//
//   private int sendBufferSize = INT_VALUE_UNDEFINED;;
//
//   private int soLinger = INT_VALUE_UNDEFINED;;
//
//   private boolean keepAlive;
//
//   private long waitTime = INT_VALUE_UNDEFINED;
//
//   private SocketAddress localSocketAddress;
//
//   private ServerSocketChannel serverSocketChannel;
//
//   private ServerSocket serverSocket;
//
//   private SelectionKeyWrapper key;
//
//   private SelectorWorker selectorWorker;
//
//   public AsynchronousServerSocketConnectionAdapter() throws SelectorException
//   {
//   }
//
//   public AsynchronousServerSocketConnectionAdapter(Endpoint endpoint) throws SelectorException
//   {
//      super(endpoint);
//   }
//
//   protected AsynchronousServerSocketConnectionProperties initConnectionProperties()
//   {
//      return new AsynchronousServerSocketConnectionProperties();
//   }
//
//   protected ConnectionURIAssembler<?, ?> initConnectionURIAssembler()
//   {
//      return new AsynchronousServerSocketConnectionURIAssembler(this);
//   }
//
//   protected void doInitConnection()
//   {
//      final AsynchronousServerSocketConnectionProperties props = getConnectionProperties();
//      localPort = props.getLocalPort();
//      localHostName = props.getLocalHostName();
//      waitTime = props.getWaitTime();
//      maxSessions = props.getMaxSessions();
//      receiveBufferSize = props.getReceiveBufferSize();
//      reuseAddress = props.isReuseAddress();
//      soTimeout = props.getSoTimeout();
//      sendBufferSize = props.getSendBufferSize();
//      soLinger = props.getSoLinger();
//      keepAlive = props.isKeepAlive();
//   }
//
//   protected void doPrepareConnection(boolean isReset) throws IOException, PrepareConnectionException
//   {
//      if (!isReset)
//      {
//         return;
//      }
//
//      SelectorWorkerFactory selectorWorkerFactory = endpoint.getOenContext().getObject(SelectorWorkerFactory.class,
//            SelectorWorkerFactory.SELECTOR_WORKER_FACTORY_NAME);
//
//      selectorWorker = selectorWorkerFactory.createSelectorWorker(endpoint);
//
//      serverSocketChannel = ServerSocketChannel.open();
//      serverSocketChannel.configureBlocking(false);
//
//      serverSocket = serverSocketChannel.socket();
//
//      if (localPort == INT_VALUE_UNDEFINED)
//      {
//         throw new IllegalArgumentException(OenSocketConnI18n.get(
//               "oen.connection.server_socket.err.do_connect_ready.local_port_not_set", endpoint.getName()));
//      }
//
//      if (localHostName == null)
//      {
//         throw new IllegalArgumentException(OenSocketConnI18n.get(
//               "oen.connection.server_socket.err.do_connect_ready.local_host_name_not_set", endpoint.getName()));
//      }
//
//      localSocketAddress = new InetSocketAddress(localHostName, localPort);
//
//      SocketUtils.setServerSocketOptions(serverSocket, this);
//
//      serverSocket.bind(localSocketAddress);
//
//      if (log.isDebugEnabled())
//      {
//         log.debug(OenSocketConnI18n.get("oen.connection.server_socket.do_connect_ready.is_bound", endpoint.getName(),
//               localSocketAddress));
//      }
//
//      selectorWorker.start();
//
//      key = selectorWorker.register(serverSocketChannel, this, SelectionKey.OP_ACCEPT, connectWork);
//   }
//
//   protected Conversation doConnect() throws IOException, ConnectException
//   {
//      SocketChannel socketChannel = serverSocketChannel.accept();
//      socketChannel.configureBlocking(false);
//
//      SocketUtils.setSocketOptions(socketChannel.socket(), this);
//
//      if (log.isTraceEnabled())
//      {
//         log.trace(OenSocketConnI18n.get("oen.connection.server_socket.accepted", endpoint.getName(), socketChannel.socket()
//               .getInetAddress(), localSocketAddress));
//      }
//
//      return new AsynchronousSocketConversationAdapter(socketChannel, this);
//   }
//
//   protected void doRemoveSession(Conversation conversation)
//   {
//   }
//
//   protected void doDisconnect() throws IOException, DisconnectException
//   {
//      if (key != null)
//      {
//         key.cancel(new OenWork.OenExceptionHandler(endpoint.getOenContext())
//         {
//            public void handleException(Exception e)
//            {
//               super.handleException(new DisconnectException(e, AsynchronousServerSocketConnectionAdapter.this));
//            }
//         });
//      }
//      else if (serverSocketChannel != null && serverSocketChannel.isOpen())
//      {
//         serverSocketChannel.close();
//      }
//   }
//
//   protected void doClearConnection()
//   {
//      localPort = INT_VALUE_UNDEFINED;
//      localHostName = null;
//      waitTime = INT_VALUE_UNDEFINED;
//      maxSessions = INT_VALUE_UNDEFINED;
//      receiveBufferSize = INT_VALUE_UNDEFINED;
//      reuseAddress = false;
//      soTimeout = INT_VALUE_UNDEFINED;
//      sendBufferSize = INT_VALUE_UNDEFINED;
//      soLinger = INT_VALUE_UNDEFINED;
//      keepAlive = false;
//      localSocketAddress = null;
//      serverSocketChannel = null;
//      serverSocket = null;
//      key = null;
//      selectorWorker = null;
//   }
//
//   public AsynchronousServerSocketConnectionProperties getConnectionProperties()
//   {
//      return (AsynchronousServerSocketConnectionProperties) connectionProperties;
//   }
//
//   public SelectorWorker getSelectorWorker()
//   {
//      return selectorWorker;
//   }
//
//   public int getLocalPort()
//   {
//      return localPort;
//   }
//
//   public String getLocalHostName()
//   {
//      return localHostName;
//   }
//
//   public SocketAddress getLocalSocketAddress()
//   {
//      return localSocketAddress;
//   }
//
//   public long getWaitTime()
//   {
//      return waitTime;
//   }
//
//   public int getMaxSessions()
//   {
//      return maxSessions;
//   }
//
//   public int getReceiveBufferSize()
//   {
//      return receiveBufferSize;
//   }
//
//   public boolean isReuseAddress()
//   {
//      return reuseAddress;
//   }
//
//   public int getSoTimeout()
//   {
//      return soTimeout;
//   }
//
//   public int getSendBufferSize()
//   {
//      return sendBufferSize;
//   }
//
//   public int getSoLinger()
//   {
//      return soLinger;
//   }
//
//   public boolean isKeepAlive()
//   {
//      return keepAlive;
//   }
//}
