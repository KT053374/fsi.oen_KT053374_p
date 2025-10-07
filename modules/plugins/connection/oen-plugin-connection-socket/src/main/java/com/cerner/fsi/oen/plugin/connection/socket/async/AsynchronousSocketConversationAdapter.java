//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import java.io.IOException;
//import java.nio.ByteBuffer;
//import java.nio.channels.SelectionKey;
//import java.nio.channels.SocketChannel;
//import java.util.Map;
//
//import com.cerner.fsi.oen.model.connection.AsynchronousConnectionAdapter;
//import com.cerner.fsi.oen.model.conversation.CloseConversationException;
//import com.cerner.fsi.oen.model.conversation.OpenConversationException;
//import com.cerner.fsi.oen.model.conversation.async.BaseAsynchronousConversation;
//import com.cerner.fsi.oen.model.message.WritableMessageContext;
//import com.cerner.fsi.oen.model.message.payload.MessagePayload;
//import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
//import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
//import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
//import com.cerner.fsi.oen.model.protocol.decoder.SocketChannelProtocolDecoder;
//import com.cerner.fsi.oen.model.protocol.encoder.SocketChannelProtocolEncoder;
//import com.cerner.fsi.oen.model.work.OenWork;
//import com.cerner.fsi.oen.plugin.connection.socket.async.SelectorWorker.SelectionKeyWrapper;
//import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
//
//public class AsynchronousSocketConversationAdapter extends BaseAsynchronousConversation
//{
//   private SocketChannel socketChannel;
//
//   private SelectorWorker selectorWorker;
//
//   private SelectionKeyWrapper key;
//
//   private SocketChannelProtocolDecoder protocolDecoder;
//
//   private SocketChannelProtocolEncoder protocolEncoder;
//
//   private SelectorAsynchronousConnectionAdapter connectionAdapter;
//
//   public AsynchronousSocketConversationAdapter(SocketChannel socketChannel, AsynchronousConnectionAdapter connectionAdapter)
//   {
//      super(connectionAdapter);
//      this.socketChannel = socketChannel;
//      protocolDecoder = new SocketChannelProtocolDecoder();
//      protocolEncoder = new SocketChannelProtocolEncoder();
//      this.connectionAdapter = (SelectorAsynchronousConnectionAdapter) connectionAdapter;
//      selectorWorker = this.connectionAdapter.getSelectorWorker();
//   }
//
//   protected void doOpen() throws IOException, OpenConversationException
//   {
//      key = selectorWorker.register(socketChannel, connectionAdapter, 0, null);
//
//      super.doOpen();
//   }
//
//   protected MessagePayload<byte[]> doRead(Map<String, Object> headers) throws IOException
//   {
//      return MessagePayloadBuilder.createBytesPayload(protocolDecoder.decode(socketChannel), protocol.getCharset());
//   }
//
//   protected void startConversationReader()
//   {
//      if (log.isTraceEnabled())
//      {
//         log.trace(OenSocketConnI18n.get("oen.conversation.async_socket.changing_ops_read", getName()));
//      }
//
//      key.changeOps(SelectionKey.OP_READ, conversationReader);
//   }
//
//   protected void stopConversationReader()
//   {
//      noOps();
//   }
//
//   protected void startConversationWriter()
//   {
//      if (log.isTraceEnabled())
//      {
//         log.trace(OenSocketConnI18n.get("oen.conversation.async_socket.changing_ops_write", getName()));
//      }
//
//      key.changeOps(SelectionKey.OP_WRITE, conversationWriter);
//   }
//
//   protected void stopConversationWriter()
//   {
//      noOps();
//   }
//
//   private void noOps()
//   {
//      key.changeOps(0, null);
//   }
//
//   protected void doWrite(WritableMessageContext messageContext) throws IOException, UnsupportedTypeConversionException
//   {
//      int len = protocolEncoder.encode(socketChannel,
//            messageContext.getMessagePayload().getContent(ByteBuffer.class, new StringToBytesTypeConverter(protocol.getCharset())));
//
//      if (log.isTraceEnabled())
//      {
//         log.trace(OenSocketConnI18n.get("oen.conversation.async_socket.bytes_written", getName(), len));
//      }
//   }
//
//   protected void doClose() throws IOException
//   {
//      if (key != null)
//      {
//         key.cancel(new OenWork.OenExceptionHandler(endpoint.getOenContext())
//         {
//            public void handleException(Exception e)
//            {
//               if (log.isErrorEnabled())
//               {
//                  log.error(OenSocketConnI18n.get("oen.connection.socket.err.do_disconnect.close_socket", endpoint.getName(),
//                        socketChannel.socket().getLocalSocketAddress(), socketChannel.socket().getRemoteSocketAddress()), e);
//               }
//
//               super.handleException(new CloseConversationException(e, AsynchronousSocketConversationAdapter.this));
//            }
//         });
//      }
//      else if (socketChannel.isOpen())
//      {
//         try
//         {
//            socketChannel.close();
//         }
//         catch (IOException ioe)
//         {
//            if (log.isErrorEnabled())
//            {
//               log.error(OenSocketConnI18n.get("oen.connection.socket.err.do_disconnect.close_socket", endpoint.getName(),
//                     socketChannel.socket().getLocalSocketAddress(), socketChannel.socket().getRemoteSocketAddress()), ioe);
//            }
//
//            throw ioe;
//         }
//      }
//   }
//
//   protected void doEndOnly() throws IOException
//   {
//      doClose();
//   }
//
//   public SocketChannelProtocolDecoder getProtocolDecoder()
//   {
//      return protocolDecoder;
//   }
//
//   public SocketChannelProtocolEncoder getProtocolEncoder()
//   {
//      return protocolEncoder;
//   }
//
//   public SocketChannel getSocketChannel()
//   {
//      return socketChannel;
//   }
//}
