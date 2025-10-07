//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import java.io.IOException;
//import java.net.InetSocketAddress;
//import java.net.Socket;
//import java.net.SocketAddress;
//import java.nio.channels.SelectionKey;
//import java.nio.channels.SocketChannel;
//
//import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
//import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
//import com.cerner.fsi.oen.model.connection.BaseAsynchronousConnectionAdapter;
//import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
//import com.cerner.fsi.oen.model.connection.DisconnectException;
//import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
//import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
//import com.cerner.fsi.oen.model.conversation.Conversation;
//import com.cerner.fsi.oen.model.endpoint.Endpoint;
//import com.cerner.fsi.oen.model.protocol.MllpProtocol;
//import com.cerner.fsi.oen.model.work.OenWork;
//import com.cerner.fsi.oen.plugin.connection.socket.SocketOptions;
//import com.cerner.fsi.oen.plugin.connection.socket.SocketUtils;
//import com.cerner.fsi.oen.plugin.connection.socket.async.SelectorWorker.SelectionKeyWrapper;
//import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
//
//@TypeDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynchsocket.display")
//@TypeDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynchsocket.description")
//@ConnectionAdapterProfile(defaultProtocol = MllpProtocol.class, protocolTypes={MllpProtocol.class})
//public class AsynchronousSocketConnectionAdapter extends BaseAsynchronousConnectionAdapter implements
//      SelectorAsynchronousConnectionAdapter, SocketOptions
//{
//   private int localPort = INT_VALUE_UNDEFINED;
//
//   private String localHostName;
//
//   private int remotePort = INT_VALUE_UNDEFINED;
//
//   private String remoteHostName;
//
//   private long waitTime = INT_VALUE_UNDEFINED;
//
//   private int receiveBufferSize = INT_VALUE_UNDEFINED;
//
//   private boolean reuseAddress;
//
//   private int soTimeout = INT_VALUE_UNDEFINED;
//
//   private int sendBufferSize = INT_VALUE_UNDEFINED;
//
//   private int soLinger = INT_VALUE_UNDEFINED;
//
//   private boolean keepAlive;
//
//   private SocketAddress localSocketAddress;
//
//   private SocketAddress remoteSocketAddress;
//
//   private SocketChannel socketChannel;
//
//   private Socket socket;
//
//   private SelectionKeyWrapper key;
//
//   private SelectorWorker selectorWorker;
//
//   public AsynchronousSocketConnectionAdapter() throws SelectorException
//   {
//   }
//
//   public AsynchronousSocketConnectionAdapter(Endpoint endpoint) throws SelectorException
//   {
//      super(endpoint);
//   }
//
//   protected AsynchronousSocketConnectionProperties initConnectionProperties()
//   {
//      return new AsynchronousSocketConnectionProperties();
//   }
//
//   protected ConnectionURIAssembler<?, ?> initConnectionURIAssembler()
//   {
//      return new AsynchronousSocketConnectionURIAssembler(this);
//   }
//
//   protected void doInitConnection()
//   {
//      final AsynchronousSocketConnectionProperties props = getConnectionProperties();
//      localPort = props.getLocalPort();
//      localHostName = props.getLocalHostName();
//      remotePort = props.getRemotePort();
//      remoteHostName = props.getRemoteHostName();
//      waitTime = props.getWaitTime();
//      reuseAddress = props.isReuseAddress();
//      soTimeout = props.getSoTimeout();
//      sendBufferSize = props.getSendBufferSize();
//      soLinger = props.getSoLinger();
//      keepAlive = props.isKeepAlive();
//   }
//
//   protected void doPrepareConnection(boolean isReset) throws IOException, PrepareConnectionException
//   {
//      assert socketChannel == null || !socketChannel.isOpen() : "Previous socket resource not closed.";
//
//      if (isReset)
//      {
//         SelectorWorkerFactory selectorWorkerFactory = endpoint.getOenContext().getObject(SelectorWorkerFactory.class,
//               SelectorWorkerFactory.SELECTOR_WORKER_FACTORY_NAME);
//
//         selectorWorker = selectorWorkerFactory.createSelectorWorker(endpoint);
//         selectorWorker.start();
//      }
//
//      socketChannel = SocketChannel.open();
//      socketChannel.configureBlocking(false);
//
//      socket = socketChannel.socket();
//
//      if (localPort != INT_VALUE_UNDEFINED && localHostName != null)
//      {
//         localSocketAddress = new InetSocketAddress(localHostName, localPort);
//         SocketUtils.setSocketOptions(socket, this);
//         socket.bind(localSocketAddress);
//      }
//      else
//      {
//         SocketUtils.setSocketOptions(socket, this);
//         socket.bind(null);
//         localSocketAddress = socket.getLocalSocketAddress();
//      }
//
//      if (log.isDebugEnabled())
//      {
//         log.debug(OenSocketConnI18n.get("oen.connection.socket.do_connect_ready.is_bound", endpoint.getName(), localSocketAddress));
//      }
//
//      if (remotePort == INT_VALUE_UNDEFINED)
//      {
//         throw new IllegalArgumentException(OenSocketConnI18n.get("oen.connection.socket.err.do_connect.remote_port_not_set", endpoint
//               .getName()));
//      }
//
//      if (remoteHostName == null)
//      {
//         throw new IllegalArgumentException(OenSocketConnI18n.get("oen.connection.socket.err.do_connect.remote_host_name_not_set",
//               endpoint.getName()));
//      }
//
//      remoteSocketAddress = new InetSocketAddress(remoteHostName, remotePort);
//
//      if (log.isDebugEnabled())
//      {
//         log.debug(OenSocketConnI18n.get("oen.connection.socket.do_connect.new_connection", endpoint.getName(), localSocketAddress,
//               remoteSocketAddress));
//      }
//
//      socketChannel.connect(remoteSocketAddress);
//
//      key = selectorWorker.register(socketChannel, this, SelectionKey.OP_CONNECT, connectWork);
//   }
//
//   protected Conversation doConnect() throws IOException
//   {
//      // Socket may have already been connected when establishing a previous conversation session, but if not, connect it now.
//      if (!socketChannel.isConnected())
//      {
//         socketChannel.finishConnect();
//      }
//
//      if (log.isDebugEnabled())
//      {
//         log.debug(OenSocketConnI18n.get("oen.connection.socket.do_connect.is_connected", endpoint.getName(), localSocketAddress,
//               remoteSocketAddress));
//      }
//
//      return new AsynchronousSocketConversationAdapter(socketChannel, this);
//   }
//
//   protected void doRemoveSession(Conversation conversation)
//   {
//      // Key and socket have been closed by the conversation.
//      key = null;
//      socketChannel = null;
//   }
//
//   protected void doDisconnect() throws IOException
//   {
//      // Key and socket may have already been closed as part of the conversation closing.
//      if (key != null && !key.isCanceled())
//      {
//         key.cancel(new OenWork.OenExceptionHandler(endpoint.getOenContext())
//         {
//            public void handleException(Exception e)
//            {
//               super.handleException(new DisconnectException(e, AsynchronousSocketConnectionAdapter.this));
//            }
//         });
//      }
//      else if (socketChannel != null && socketChannel.isOpen())
//      {
//         socketChannel.close();
//      }
//   }
//
//   protected void doClearConnection()
//   {
//      localPort = INT_VALUE_UNDEFINED;
//      localHostName = null;
//      remotePort = INT_VALUE_UNDEFINED;
//      remoteHostName = null;
//      waitTime = INT_VALUE_UNDEFINED;
//      reuseAddress = false;
//      soTimeout = INT_VALUE_UNDEFINED;
//      sendBufferSize = INT_VALUE_UNDEFINED;
//      soLinger = INT_VALUE_UNDEFINED;
//      keepAlive = false;
//      localSocketAddress = null;
//      remoteSocketAddress = null;
//      socketChannel = null;
//      socket = null;
//      key = null;
//      selectorWorker = null;
//   }
//
//   public AsynchronousSocketConnectionProperties getConnectionProperties()
//   {
//      return (AsynchronousSocketConnectionProperties) connectionProperties;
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
//   public int getRemotePort()
//   {
//      return remotePort;
//   }
//
//   public String getRemoteHostName()
//   {
//      return remoteHostName;
//   }
//
//   public long getWaitTime()
//   {
//      return waitTime;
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
//
//   public SocketAddress getLocalSocketAddress()
//   {
//      return localSocketAddress;
//   }
//
//   public SocketAddress getRemoteSocketAddress()
//   {
//      return remoteSocketAddress;
//   }
//}
