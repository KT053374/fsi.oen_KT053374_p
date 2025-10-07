package com.cerner.fsi.oen.model.connection.conversation;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.performance.OenProfiler;
import com.cerner.fsi.oen.common.performance.OenTimer;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.OenModuleBoundary;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.DisconnectException;
import com.cerner.fsi.oen.model.connection.conversation.async.AsynchronousConversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageExchange;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;

public abstract class BaseConversation<C extends ConnectionAdapter<?>> implements Conversation<C>
{
   private static final int CONVERSATION_STATE_FLAG_OPEN = 0x0001; // 0000 0000 0001

   private static final int CONVERSATION_STATE_FLAG_WRITING = 0x0002; // 0000 0000 0010

   private static final int CONVERSATION_STATE_FLAG_WRITTEN = 0x0004; // 0000 0000 0100

   private static final int CONVERSATION_STATE_FLAG_FLUSHED = 0x0008; // 0000 0000 1000

   private static final int CONVERSATION_STATE_FLAG_READING = 0x0010; // 0000 0001 0000

   private static final int CONVERSATION_STATE_FLAG_END = 0x0020; // 0000 0010 0000

   private static final int CONVERSATION_STATE_FLAG_CLOSING = 0x0040; // 0000 0100 0000

   private static final int CONVERSATION_STATE_FLAG_AWAITING_ACK_READ = 0x0080; // 0000 1000 0000

   private static final int CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE = 0x0100; // 0001 0000 0000

   private static final int CONVERSATION_STATE_FLAG_ACKED_READ = 0x0200; // 0010 0000 0000

   private static final int CONVERSATION_STATE_FLAG_ACKED_WRITE = 0x0400; // 0100 0000 0000

   private static final long READ_COMPLETE_THROTTLE_TIME = 2000;

   protected final Logger log = LoggerFactory.getLogger(getClass());

   protected final String name;

   private final OenProfiler profiler;

   protected final Connection<C> connection;

   protected final C connectionAdapter;

   protected final Protocol protocol;

   protected final Endpoint endpoint;

   protected volatile MessageExchange currentMessageExchange;

   protected volatile MessageContext currentIncompleteReadMessageContext;

   protected volatile Map<String, Object> currentIncompleteReadMessageHeaders;

   protected volatile MessagePayload<?> currentUnverifiedReadMessagePayload;

   protected volatile DestinationMessageContext currentUnackedWrittenMessageContext;
   
   protected volatile WritableMessageContext currentWrittenMessageContext;

   private volatile int conversationState;

   private volatile boolean error;

   protected final OenLock connectionLock;

   private final Condition acknowledgedCondition;

   private final Condition flushedCondition;

   private final Condition readyCondition;

   private final boolean isAsynchronous = this instanceof AsynchronousConversation;

   private final boolean isReadable;

   private final boolean isWritable;

   private final ClassLoader classLoader;

   private volatile int writtenCount;

   public BaseConversation(Connection<C> connection, OenLock connectionLock)
   {
      this.connection = connection;
      this.connectionAdapter = connection.getConnectionAdapter();
      this.endpoint = connectionAdapter.getEndpoint();
      this.protocol = endpoint.getActiveProtocol();
      this.profiler = endpoint.getOenContext().getProfiler();

      ConnectionAdapterProfile profile = connectionAdapter.getConnectionAdapterProfile();
      isReadable = profile.readable();
      isWritable = profile.writable();

      classLoader = getClass().getClassLoader();

      if (protocol == null)
      {
         throw new NullPointerException("protocol");
      }

      this.connectionLock = connectionLock;
      acknowledgedCondition = connectionLock.newCondition();
      flushedCondition = connectionLock.newCondition();
      readyCondition = connectionLock.newCondition();

      name = "{Convo-" + protocol.getType().getSimpleName() + ":" + connection.getName() + "}";
   }

   @Override
   public boolean open() throws OpenConversationException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.open.opening", name));
      }

      connectionLock.lock();
      try
      {
         if (isOpen())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.open.is_open", name));
            }

            return false;
         }

         if (!connection.isConnected())
         {
            return false;
         }

         if (!connection.isAcquired())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.conversation.err.not_acquired", name));
         }

         final ProtocolDecoder<?> protocolDecoder = getProtocolDecoder();
         if (protocolDecoder != null)
         {
            try
            {
               protocolDecoder.init(protocol);
            }
            catch (UnsupportedEncodingException uee)
            {
               throw new OpenConversationException(uee, this);
            }
         }

         final ProtocolEncoder<?, ?> protocolEncoder = getProtocolEncoder();
         if (protocolEncoder != null)
         {
            try
            {
               protocolEncoder.init(protocol);
            }
            catch (UnsupportedEncodingException uee)
            {
               throw new OpenConversationException(uee, this);
            }
         }

         OpenConversationException exception = null;

         try
         {
            OenModuleBoundary.execute(new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  doOpen();
                  return null;
               }
            }, classLoader);
         }
         catch (InterruptedException e)
         {
            throw e;
         }
         catch (OpenConversationException e)
         {
            exception = e;
         }
         catch (Exception e)
         {
            exception = new OpenConversationException(e, this);
         }

         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.conversation.err.open_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         conversationState = CONVERSATION_STATE_FLAG_OPEN;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.state_open", name));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
         }

         potentiallyReady();
      }
      finally
      {
         connectionLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.open.opened", name));
      }

      return true;
   }

   protected abstract void doOpen() throws Exception;

   @Override
   public MessageContext read() throws ReadException, InterruptedException
   {
      OenTimer timer = profiler.createTimer("com.cerner.fsi.oen.model:Conversation.read:" + endpoint.getName());
      timer.start();
      try
      {
         return read0(false);
      }
      finally
      {
         timer.stop();
      }
   }

   @Override
   public MessageContext readComplete(long timeout) throws ReadException, InterruptedException
   {
      OenTimer timer = profiler.createTimer("com.cerner.fsi.oen.model:Conversation.readComplete:" + endpoint.getName());
      timer.start();
      try
      {
         final MessageContext messageContext = read0(true);

         assert messageContext == null || messageContext.isSealed() : "Read message context must be null or complete.";

         return messageContext;
      }
      finally
      {
         timer.stop();
      }
   }

   private final MessageContext read0(final boolean complete) throws ReadException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.read.reading", name));
      }

      connectionLock.lock();
      try
      {
         if (!connection.isAcquired())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.conversation.err.not_acquired", name, connection.getName()));
         }

         final boolean isError = isError();
         final boolean isOpen = isOpen();
         final boolean isReading = isReading();
         final boolean isEnd = isEnd();
         final boolean isAwaitingReadAcknowledgment = isAwaitingReadAcknowledgment();

         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            log.trace("[isError() = " + isError + "], [isOpen() = " + isOpen + "], [isReading() = " + isReading + "], [isEnd() = "
                  + isEnd + "], [isAwaitingReadAcknowledgment() = " + isAwaitingReadAcknowledgment + "]");
         }

         if (!isOpen || isEnd || (!isAsynchronous && isReading))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.read.not_open", name));
            }

            return null;
         }

         conversationState |= CONVERSATION_STATE_FLAG_READING;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.state_reading", name));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      MessageContext messageContext;

      if (isAsynchronous)
      {
         messageContext = asynchronousRead(complete);
      }
      else
      {
         try
         {
            if (complete)
            {
               messageContext = performReadComplete();
            }
            else
            {
               messageContext = performRead();
            }
         }
         finally
         {
            finishRead();
         }
      }

      // A complete message context being read moves the conversation state to awaiting write
      // acknowledgment.
      if (messageContext != null && messageContext.isSealed())
      {
         connectionLock.lock();
         try
         {
            if (endpoint.isAcknowledgmentDriven())
            {
               if (!isAwaitingReadAcknowledgment())
               {
                  conversationState |= CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE;

                  if (log.isDebugEnabled())
                  {
                     log.debug(OenModelI18n.get("oen.conversation.state_await_write_ack", name));
                  }
                  if (log.isTraceEnabled())
                  {
                     log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
                  }
               }
            }
         }
         finally
         {
            connectionLock.unlock();
         }
      }

      return messageContext;
   }

   // Read Exception should only be thrown by performRead() called internal to this method so that
   // no additional exception handling around this method is necessary.
   protected MessageContext asynchronousRead(final boolean complete) throws ReadException, InterruptedException
   {
      // Implemented by asynchronous conversation adapter.
      throw new UnsupportedOperationException();
   }

   protected final MessageContext performReadComplete() throws ReadException, InterruptedException
   {
      MessageContext messageContext;

      boolean repeat;
      do
      {
         messageContext = performRead();

         repeat = messageContext != null && !messageContext.isSealed();

         if (repeat)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenModelI18n.get("oen.conversation.read.read_until_complete", name, messageContext.getName()));
            }

            if (getProtocolDecoder().getLastReadLength() == 0)
            {
               Thread.sleep(READ_COMPLETE_THROTTLE_TIME);
            }
         }
      } while (repeat);

      return messageContext;
   }

   protected MessageContext performRead() throws ReadException
   {
      MessageContext messageContext = null;
      Map<String, Object> headers = null;
      MessagePayload<?> messagePayload = null;
      ReadException readException = null;

      connectionLock.lock();
      try
      {
         if (currentUnverifiedReadMessagePayload != null)
         {
            messagePayload = currentUnverifiedReadMessagePayload;
         }

         if (messagePayload == null)
         {
            headers = initHeaders();
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      if (log.isTraceEnabled())
      {
         log.trace("[messagePayload = " + messagePayload + "]");
         log.trace("[headers = " + headers + "]");
      }

      if (messagePayload == null)
      {
         try
         {
            final Map<String, Object> doReadHeaders = headers;

            messagePayload = OenModuleBoundary.execute(new Callable<MessagePayload<?>>()
            {
               @Override
               public MessagePayload<?> call() throws Exception
               {
                  return doRead(doReadHeaders);
               }
            }, classLoader);
         }
         catch (ReadException re)
         {
            readException = re;
         }
         catch (Exception e)
         {
            readException = new ReadException(e, this);
         }

         // Reading null content is considered the same as reading a null payload.
         if (messagePayload != null && messagePayload.getContent() == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.substituting_null_payload_for_null_content", name));
            }

            messagePayload = null;
         }
      }

      final ProtocolDecoder<?> protocolDecoder = getProtocolDecoder();

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.read.read_bytes", name, protocolDecoder.getLastReadLength()));
      }

      boolean isAck = false;
      boolean isNack = false;

      final MessageExchange messageExchange;

      connectionLock.lock();
      try
      {
         // The read initiated a new message exchange. Set the application protocol name as the message exchange's default message
         // class and copy the headers into the exchange's headers.
         if (currentMessageExchange == null)
         {
            currentMessageExchange = new MessageExchange(this, protocol.getApplicationProtocolName(),
                  headers != null ? new HashMap<String, Object>(headers) : null);

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.new_message_exchange", name, currentMessageExchange.getName()));
            }
         }

         messageExchange = currentMessageExchange;

         if (log.isTraceEnabled())
         {
            log.trace("[messageExchange = " + messageExchange + "]");
         }

         // If the conversation adapter implementation failed to interrupt the read even after the conversation was closed, null the
         // message payload.
         if (!isOpen())
         {
            // Log a warning because this is not an optimal implementation of the connection adapter. Either null should be returned
            // or a ReadException thrown when doRead() is interrupted by doClose().
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.conversation.err.failed_to_interrupt_read_on_close", name));
            }

            messagePayload = null;
         }

         if (messagePayload != null)
         {
            if (isAwaitingReadAcknowledgment())
            {
               isAck = true;

               try
               {
                  isNack = nacked();
               }
               catch (ReadException re)
               {
                  readException = re;
               }
               catch (Exception e)
               {
                  readException = new ReadException(e, this);
               }

               conversationState |= CONVERSATION_STATE_FLAG_ACKED_READ;

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.conversation.state_acked_read", name));
               }
               if (log.isTraceEnabled())
               {
                  log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
               }
            }
         }

         // Nack is a subtype of ack, so isNack can only be true if isAck is also true.
         assert (isNack && isAck) || !isNack : "A Nack is also an Ack.";

         // Respond to a read exception. Ignore it if it's due to a conversation interrupt (closed during a read).
         if (readException != null)
         {
            if (isOpen())
            {
               // A message payload was already read, but not verified. Do not lose it.
               if (messagePayload != null)
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug("oen.conversation.saving_read_but_unverified_message_payload", name);
                  }

                  currentUnverifiedReadMessagePayload = messagePayload;
               }

               if (log.isWarnEnabled())
               {
                  log.warn(OenModelI18n.get("oen.conversation.err.read_exception", name), readException);
               }

               setError(true);
               throw readException;
            }
            else
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.conversation.read.interrupted_exception", name), readException);
               }
            }
         }

         // Successful read means the conversation adapter must be working again.
         if (isError())
         {
            setError(false);
         }

         // Will return early.
         if (messagePayload == null)
         {
            final boolean isEnd = isEnd();

            // Return early with null if the payload is null due to EOF or a read exception.
            if (isEnd || protocolDecoder.isEof())
            {
               if (!isEnd)
               {
                  conversationState |= CONVERSATION_STATE_FLAG_END;

                  if (log.isDebugEnabled())
                  {
                     log.debug(OenModelI18n.get("oen.conversation.state_end", name));
                  }
                  if (log.isTraceEnabled())
                  {
                     log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
                  }
               }

               messageContext = null;

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.conversation.read.eof", name));
               }
            }
            // There might be an exception that was ignored due to interrupting.
            else if (readException != null)
            {
               messageContext = null;
            }
            // Return early with an incomplete message context if no payload was decoded during the read.
            else
            {
               // Message exchange should exist from before since it can only be nulled by a non-null payload (checked above)
               // completing a read-ack.
               assert currentMessageExchange != null;

               messageContext = getIncompleteReadMessageContext(headers);

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.conversation.read.incomplete", name, messageContext.getName()));
               }
            }

            return messageContext;
         }

         // There should be a message payload and no read exception beyond this point.
         assert messagePayload != null;
         assert readException == null;

         // There is currently an incomplete message context saved from a previous read. The read payload completes the context.
         if (currentIncompleteReadMessageContext != null)
         {
            messageContext = currentIncompleteReadMessageContext;
            currentIncompleteReadMessageContext = null;
            currentIncompleteReadMessageHeaders = null;
         }

         // An exception that occurred after a payload was read but not completely verified was resolved on a subsequent read call
         // and the payload has now been verified.
         currentUnverifiedReadMessagePayload = null;

         if (messageContext == null)
         {
            messageContext = isAck ? messageExchange.createAckMessage(currentUnackedWrittenMessageContext, headers)
                  : messageExchange.createSourceMessage(headers);
         }

         if (!endpoint.isAcknowledgmentDriven())
         {
            clearMessageExchange();
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.read.headers", name, messageContext.getMessageHeaders()));
      }

      if (isNack)
      {
         ((AckMessageContext) messageContext).nack();
      }

      messageContext.transformMessagePayload(messagePayload);
      messageContext.seal();

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.incremented_message_exchange_count", name, messageExchange.getName(),
               messageExchange.getNextSequence()));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[messageContext = " + messageContext + "]");
      }

      return messageContext;
   }

   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      throw new UnsupportedOperationException();
   }

   protected MessageContext getIncompleteReadMessageContext(Map<String, Object> headers)
   {
      assert connectionLock.isHeldByCurrentThread() : "Calling thread must hold the conversation lock.";

      final MessageContext messageContext;

      // Save this message context to be completed on a subsequent read, after a payload is read.
      if (currentIncompleteReadMessageContext == null)
      {
         if (isAwaitingReadAcknowledgment())
         {
            assert currentUnackedWrittenMessageContext != null;

            messageContext = currentMessageExchange.createAckMessage(currentUnackedWrittenMessageContext, headers);
         }
         else
         {
            messageContext = currentMessageExchange.createSourceMessage(headers);
         }
         currentIncompleteReadMessageContext = messageContext;
         currentIncompleteReadMessageHeaders = headers;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.get_incomplete_read_message_context.new", name, messageContext.getName()));
         }
      }
      // There is already an incomplete read message context, so return the same reference.
      else
      {
         messageContext = currentIncompleteReadMessageContext;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.get_incomplete_read_message_context.existing", name,
                  messageContext.getName()));
         }
      }

      return messageContext;
   }

   protected final Map<String, Object> initHeaders()
   {
      assert connectionLock.isHeldByCurrentThread() : "Calling thread must hold the conversation lock.";

      Map<String, Object> headers = null;

      if (currentIncompleteReadMessageHeaders != null)
      {
         headers = currentIncompleteReadMessageHeaders;
      }
      else
      {
         try
         {
            headers = OenModuleBoundary.execute(new Callable<Map<String, Object>>()
            {
               @Override
               public Map<String, Object> call()
               {
                  return doInitHeaders();
               }
            }, classLoader);
         }
         catch (Exception e)
         {
            assert false;
         }
      }

      // Headers should be valued since above exception cannot be thrown.
      assert headers != null;

      return headers;
   }

   protected Map<String, Object> doInitHeaders()
   {
      return new HashMap<String, Object>(0);
   }

   private final boolean nacked() throws Exception
   {
      return OenModuleBoundary.execute(new Callable<Boolean>()
      {
         @Override
         public Boolean call() throws Exception
         {
            return doNacked();
         }
      }, classLoader);
   }

   protected boolean doNacked() throws ReadException
   {
      return false;
   }

   protected final void finishRead()
   {
      assert isReading() : "Conversation adapter must be in a reading state in order to finish reading.";

      connectionLock.lock();
      try
      {
         conversationState ^= CONVERSATION_STATE_FLAG_READING;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.state_open_for_read", name));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
         }

         potentiallyReady();
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   public boolean write(WritableMessageContext messageContext) throws WriteException
   {
      OenTimer timer = profiler.createTimer("com.cerner.fsi.oen.model:Conversation.write:" + endpoint.getName());
      timer.start();
      try
      {
         return write0(messageContext);
      }
      finally
      {
         timer.stop();
      }
   }

   private boolean write0(WritableMessageContext messageContext) throws WriteException
   {
      final MessagePayload<?> payload = messageContext.getMessagePayload();

      if (payload == null)
      {
         throw new NullPointerException();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.write.writing_bytes", name));
      }

      connectionLock.lock();
      try
      {
         final boolean isError = isError();
         final boolean isOpen = isOpen();
         final boolean isWriting = isWriting();
         final boolean isEnd = isEnd();
         final boolean isAwaitingWriteAcknowledgment = isAwaitingWriteAcknowledgment();

         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            log.trace("[isError() = " + isError + "], [isOpen() = " + isOpen + "], [isWriting() = " + isWriting + "], [isEnd() = "
                  + isEnd + "], [isAwaitingWriteAcknowledgment() = " + isAwaitingWriteAcknowledgment + "]");
         }

         if (!isOpen || (!isAsynchronous && isWriting) || (isEnd && !isAwaitingWriteAcknowledgment))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.write.not_open", name));
            }

            return false;
         }

         if (!connection.isAcquired())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.not_acquired", name, connection.getName()));
            }

            return false;
         }

         if (isFlushed())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.state_unflushed", name));
            }

            conversationState ^= CONVERSATION_STATE_FLAG_FLUSHED;
         }

         conversationState |= CONVERSATION_STATE_FLAG_WRITING;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.state_writing", name));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      if (isAsynchronous)
      {
         scheduleWrite(messageContext);
      }
      else
      {
         boolean success = false;
         try
         {
            // Non-asynchronous writing occurs now.
            performWrite(messageContext);
            success = true;
         }
         finally
         {
            finishWrite(success);
         }
      }

      messageContext.seal();

      return true;
   }

   protected void scheduleWrite(WritableMessageContext messageContext)
   {
      // Implemented by asynchronous conversation adapter.
      throw new UnsupportedOperationException();
   }

   protected final void performWrite(final WritableMessageContext messageContext) throws WriteException
   {
      final MessageExchange messageExchange;

      connectionLock.lock();
      try
      {
         messageExchange = messageContext.getMessageExchange();

         if (log.isTraceEnabled())
         {
            log.trace("[messageExchange = " + messageExchange + "]");
         }

         // The write bridges a message exchange from another conversation to this one.
         if (currentMessageExchange == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.set_message_exchange", name, messageExchange.getName(),
                     messageContext.getName()));
            }

            currentMessageExchange = messageExchange;
         }
         // The message context has an inconsistent message exchange associated with it (the
         // exchange must remain the same until the written contexts are flushed).
         else if (!currentMessageExchange.equals(messageExchange))
         {
            throw new IllegalStateException(OenModelI18n.get("oen.conversation.err.invalid_message_exchange", name,
                  currentMessageExchange.getName(), messageExchange.getName(), messageContext.getName()));
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      WriteException writeException = null;

      try
      {
         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Object call() throws Exception
            {
               doWrite(messageContext);
               return null;
            }
         }, classLoader);
      }
      catch (WriteException we)
      {
         writeException = we;
      }
      catch (Exception e)
      {
         writeException = new WriteException(e, this);
      }

      connectionLock.lock();
      try
      {
         if (writeException != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.conversation.err.write_exception", name), writeException);
            }

            setError(true);
            throw writeException;
         }

         // Successful write means the conversation adapter must be working again.
         if (isError())
         {
            setError(false);
         }

         writtenCount++;

         if (log.isTraceEnabled())
         {
            log.trace("[writtenCount = " + writtenCount + "]");
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.incremented_message_exchange_count", name, messageExchange.getName(),
                  messageExchange.getNextSequence()));
         }

         if (endpoint.isAcknowledgmentDriven() && !isAwaitingWriteAcknowledgment())
         {
            assert messageContext instanceof DestinationMessageContext;

            currentUnackedWrittenMessageContext = (DestinationMessageContext) messageContext;
         }

         currentWrittenMessageContext = messageContext;
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      throw new UnsupportedOperationException();
   }

   protected void finishWrite(boolean success)
   {
      assert isWriting() : "Conversation adapter must be in a writing state in order to finish writing.";

      connectionLock.lock();
      try
      {
         conversationState ^= CONVERSATION_STATE_FLAG_WRITING;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.state_open_for_write", name));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
         }

         if (success)
         {
            conversationState |= CONVERSATION_STATE_FLAG_WRITTEN;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.state_written", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            // TODO log written byte length

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.write.written", name));
            }
         }

         potentiallyReady();
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   public boolean flush() throws FlushException, InterruptedException
   {
      OenTimer timer = profiler.createTimer("com.cerner.fsi.oen.model:Conversation.flush:" + endpoint.getName());
      timer.start();
      try
      {
         return flush0();
      }
      finally
      {
         timer.stop();
      }
   }

   private boolean flush0() throws FlushException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.flush.flushing", name));
      }

      connectionLock.lock();
      try
      {
         final boolean isWriting = isWriting();

         if (!(isWritten() || isFlushed()) && !(isAsynchronous && isWriting))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.flush.invalid_state", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            return false;
         }

         if (!connection.isAcquired())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.not_acquired", name, connection.getName()));
            }

            return false;
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      if (isAsynchronous)
      {
         scheduleFlush();
      }
      else
      {
         performFlush();
      }

      connectionLock.lock();
      try
      {
         if (endpoint.isAcknowledgmentDriven())
         {
            if (!isAwaitingWriteAcknowledgment())
            {
               conversationState |= CONVERSATION_STATE_FLAG_AWAITING_ACK_READ;

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.conversation.state_await_read_ack", name));
               }
               if (log.isTraceEnabled())
               {
                  log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
               }
            }
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      return true;
   }

   protected void scheduleFlush()
   {
      // Implemented by asynchronous conversation adapter.
      throw new UnsupportedOperationException();
   }

   protected final void performFlush() throws FlushException, InterruptedException
   {
      FlushException flushException = null;

      try
      {
         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Map<String, Object> call() throws Exception
            {
               doFlush();
               return null;
            }
         }, classLoader);
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (FlushException fe)
      {
         flushException = fe;
      }
      catch (Exception e)
      {
         flushException = new FlushException(e, this);
      }

      connectionLock.lock();
      try
      {
         if (flushException != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.conversation.err.flush.exception", name), flushException);
            }

            setError(true);
            throw flushException;
         }

         // Successful write means the conversation adapter must be working again.
         if (isError())
         {
            setError(false);
         }

         // Reset the written count since messages were flushed.
         writtenCount = 0;

         if (log.isTraceEnabled())
         {
            log.trace("[writtenCount = 0]");
         }

         if (isAwaitingWriteAcknowledgment())
         {
            conversationState |= CONVERSATION_STATE_FLAG_ACKED_WRITE;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.state_acked_write", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }
         }

         // May or may not be in a written state; may have had an immediately preceding flush.
         if (isWritten())
         {
            conversationState ^= CONVERSATION_STATE_FLAG_WRITTEN;

            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            conversationState |= CONVERSATION_STATE_FLAG_FLUSHED;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.state_flushed", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            flushedCondition.signalAll();
            potentiallyReady();

            // Clear the message exchange if either the endpoint is not ack-driven.
            if (!endpoint.isAcknowledgmentDriven())
            {
               clearMessageExchange();
            }
         }
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   protected void doFlush() throws Exception
   {
   }

   private void clearMessageExchange()
   {
      assert connectionLock.isHeldByCurrentThread() : "Calling thread must hold the connection lock.";

      if (currentMessageExchange == null)
      {
         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.clear_message_exchange", name, currentMessageExchange.getName()));
      }

      currentMessageExchange = null;

      if (!connectionAdapter.isPersistentEnabled() && !isEnd())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.ending_nonpersistent", name));
         }

         conversationState |= CONVERSATION_STATE_FLAG_END;

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.state_end", name));
         }
         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
         }
      }
   }

   @Override
   public boolean close(final boolean force) throws CloseConversationException, DisconnectException, InterruptedException
   {
      return close0(true, false, false);
   }

   // Could potentially be called multiple times if retrying after error.
   protected abstract void doClose() throws Exception;

   // Finishes an asynchronous close.
   protected final void asynchronousFinishClose() throws CloseConversationException, DisconnectException, InterruptedException
   {
      assert isClosing() : "Asynchronous conversation adapter should be in a closing state in order to finish close.";

      close0(false, true, false);
   }

   private final boolean close0(final boolean force, final boolean asyncFinishClose, final boolean abortAck)
         throws CloseConversationException, DisconnectException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.close.closing", name));
      }

      boolean didClose = false;

      connectionLock.lock();
      try
      {
         if (log.isDebugEnabled())
         {
            log.debug(connection.isAcquired() ? OenModelI18n.get("oen.conversation.close.closing_acquired", name,
                  connection.getName()) : OenModelI18n.get("oen.conversation.close.closing_unacquired", name, connection.getName()));
         }

         final boolean isOpen = isOpen();
         final boolean isEnd = isEnd();
         final boolean isError = isError();

         if (log.isTraceEnabled())
         {
            log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            log.trace("[isOpen() = " + isOpen + "], [isEnd() = " + isEnd + ", [force = " + force + ", [asyncFinishClose = "
                  + asyncFinishClose + "], [abortAck = " + abortAck + "], [isClosing() = " + isClosing() + "], [isError() = "
                  + isError + "]");
         }

         if (isEnd && !isOpen)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.err.close.invalid_state", name));
            }

            return false;
         }

         if (!isClosing())
         {
            conversationState |= CONVERSATION_STATE_FLAG_CLOSING;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.state_closing", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }
         }

         final long timeout = connectionAdapter.getCloseConversationTimeout();
         long remainingTimeout = timeout;

         CloseConversationTimeoutException timeoutException = null;

         if (!force)
         {
            final long elapsedTimeStart = timeout > -1 ? System.currentTimeMillis() : 0;

            try
            {
               waitForFlush(remainingTimeout);
            }
            catch (CloseConversationTimeoutException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenModelI18n.get("oen.conversation.err.close.wait_for_flush_timed_out", name, remainingTimeout), e);
               }

               timeoutException = e;
            }

            if (timeout > -1)
            {
               final long elapsedTimeEnd = System.currentTimeMillis();
               remainingTimeout -= (elapsedTimeEnd - elapsedTimeStart);
            }
         }

         if (timeoutException == null)
         {
            if (!force && !abortAck && isAwaitingAcknowledgment())
            {
               try
               {
                  waitForAcknowledgment(remainingTimeout);
               }
               catch (CloseConversationAcknowledgmentTimeoutException e)
               {
                  if (log.isWarnEnabled())
                  {
                     log.warn(OenModelI18n.get("oen.conversation.err.close.wait_for_ack_timed_out", name, remainingTimeout), e);
                  }

                  timeoutException = e;
               }
            }
         }

         // Throw the timeout exception now if one exists.
         if (timeoutException != null)
         {
            setError(true);
            throw timeoutException;
         }

         if (!isEnd())
         {
            // The conversation must now be marked as ended if it hasn't already been done so by
            // an EOF.
            conversationState |= CONVERSATION_STATE_FLAG_END;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.close.is_end", name));
               log.debug(OenModelI18n.get("oen.conversation.state_end", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }
         }

         if (!isAsynchronous || asyncFinishClose)
         {
            CloseConversationException closeConversationException = null;

            try
            {
               if (isOpen)
               {
                  OenModuleBoundary.execute(new Callable<Object>()
                  {
                     @Override
                     public Map<String, Object> call() throws Exception
                     {
                        doClose();
                        return null;
                     }
                  }, classLoader);
               }
            }
            catch (CloseConversationException cce)
            {
               closeConversationException = cce;
            }
            catch (Exception e)
            {
               closeConversationException = new CloseConversationException(e, this);
            }

            // An error calling do close implementation means closing cannot complete.
            if (closeConversationException != null)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenModelI18n.get("oen.conversation.err.close_exception", name), closeConversationException);
               }

               setError(true);
               throw closeConversationException;
            }

            if (isError())
            {
               setError(false);
            }

            // Finish conversation state by clearing the message exchange and clearing all states except end state.

            clearMessageExchange();

            conversationState = CONVERSATION_STATE_FLAG_END;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.state_closed", name));
            }
            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            readyCondition.signalAll();
            acknowledgedCondition.signalAll();
            flushedCondition.signalAll();

            didClose = true;
         }
      }
      finally
      {
         connectionLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.close.closed", name));
      }

      // Disconnect the connection only if conversation was closed on this particular invocation.
      if (didClose)
      {
         if (!(connection.isDisconnecting() || connection.isDisconnected()))
         {
            connection.disconnect(force);
         }
      }

      return true;
   }

   private void waitForFlush(final long timeout) throws CloseConversationTimeoutException, InterruptedException
   {
      if (timeout > -1)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.close.wait_for_flush_timed", name, timeout));
         }

         if (!pauseUntilFlushed(timeout))
         {
            throw new CloseConversationTimeoutException(this);
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.close.wait_for_flush_untimed", name));
         }

         pauseUntilFlushed(-1);

         assert isFlushed();
      }
   }

   private void waitForAcknowledgment(final long timeout) throws CloseConversationAcknowledgmentTimeoutException,
         InterruptedException
   {
      if (timeout > -1)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.close.wait_for_ack_timed", name, timeout));
         }

         if (!pauseUntilAcknowledged(timeout))
         {
            throw new CloseConversationAcknowledgmentTimeoutException(this);
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.close.wait_for_ack_untimed", name));
         }

         pauseUntilAcknowledged(-1);

         assert isAcknowledged();
      }
   }

   @Override
   public boolean pauseUntilFlushed(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(connectionLock, flushedCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isFlushed() || !isOpen();
         }
      }.pause(timeout);
   }

   @Override
   public boolean pauseUntilReady(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(connectionLock, readyCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isReady();
         }
      }.pause(timeout);
   }

   @Override
   public boolean pauseUntilAcknowledged(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(connectionLock, acknowledgedCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isAcknowledged() || !isOpen();
         }
      }.pause(timeout);
   }

   // Test for quiescence.
   @Override
   public boolean isReady()
   {
      final boolean isOpen = isOpen();
      final boolean isEnd = isEnd();
      final boolean isError = isError();
      final boolean isClosing = isClosing();
      final boolean isReading = isReading();
      final boolean isWriting = isWriting();
      final boolean isWritten = isWritten();

      final boolean isReady = (!isOpen && isEnd) // Closed and ended, conversation is done;
            || (isOpen // or open and ...
                  && (!isError ^ isClosing) // not in an error state or closing with an error
                                            // (closing without an error is
            // intermittent, not a stable state).
            && !(isReading || isWriting || isWritten)); // no reading or writing in progress or data
                                                        // waiting to be flushed.

      if (log.isTraceEnabled())
      {
         log.trace("[isReady = " + isReady + "], [isOpen = " + isOpen + "], [isEnd = " + isEnd + "], [isError = " + isError
               + "], [isClosing = " + isClosing + "], [isReading = " + isReading + "], [isWriting = " + isWriting
               + "], [isWritten = " + isWritten + "]");
      }

      return isReady;
   }

   protected void potentiallyReady()
   {
      assert connectionLock.isHeldByCurrentThread() : "Calling thread must hold the conversation lock.";

      if (isReady())
      {
         readyCondition.signalAll();
      }
   }

   @Override
   public boolean isOpen()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_OPEN) > 0;
   }

   @Override
   public boolean isReading()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_READING) > 0;
   }

   @Override
   public boolean isWriting()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_WRITING) > 0;
   }

   @Override
   public boolean isWritten()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_WRITTEN) > 0;
   }

   @Override
   public boolean isFlushed()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_FLUSHED) > 0;
   }

   @Override
   public boolean isEnd()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_END) > 0;
   }

   @Override
   public boolean isClosing()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_CLOSING) > 0;
   }

   @Override
   public boolean isError()
   {
      return error;
   }

   private void setError(boolean error)
   {
      assert connectionLock.isHeldByCurrentThread() : "Calling thread must hold the conversation lock.";

      // Not changing the error state.
      if (this.error == error)
      {
         return;
      }

      this.error = error;

      if (isError())
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.is_error", name));
         }

         endpoint.getErrorNotifier().notifyError(this);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.conversation.not_error", name));
         }

         endpoint.getErrorNotifier().notifyErrorRecovery(this);

         potentiallyReady();
      }
   }

   @Override
   public boolean isAcknowledged()
   {
      return ((conversationState & CONVERSATION_STATE_FLAG_ACKED_READ) > 0 && (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_READ) == 0)
            || ((conversationState & CONVERSATION_STATE_FLAG_ACKED_WRITE) > 0 && (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE) == 0)
            || !endpoint.isAcknowledgmentDriven();
   }

   @Override
   public boolean isReadAcknowledged()
   {
      return ((conversationState & CONVERSATION_STATE_FLAG_ACKED_READ) > 0 && (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_READ) == 0)
            || !endpoint.isAcknowledgmentDriven();
   }

   @Override
   public boolean isWriteAcknowledged()
   {
      return ((conversationState & CONVERSATION_STATE_FLAG_ACKED_WRITE) > 0 && (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE) == 0)
            || !endpoint.isAcknowledgmentDriven();
   }

   @Override
   public boolean isAwaitingAcknowledgment()
   {
      return ((conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_READ) > 0 || (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE) > 0)
            && endpoint.isAcknowledgmentDriven();
   }

   @Override
   public boolean isAwaitingReadAcknowledgment()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_READ) > 0 && endpoint.isAcknowledgmentDriven();
   }

   @Override
   public boolean isAwaitingWriteAcknowledgment()
   {
      return (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE) > 0 && endpoint.isAcknowledgmentDriven();
   }

   private boolean isOutstandingReadAcknowledgment()
   {
      return ((conversationState & CONVERSATION_STATE_FLAG_ACKED_READ) > 0 && (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_READ) > 0);
   }

   private boolean isOutstandingWriteAcknowledgment()
   {
      return ((conversationState & CONVERSATION_STATE_FLAG_ACKED_WRITE) > 0 && (conversationState & CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE) > 0);
   }

   @Override
   public void confirmAcknowledgment()
   {
      if (!endpoint.isAcknowledgmentDriven())
      {
         return;
      }

      connectionLock.lock();
      try
      {
         boolean acked = false;

         if (isOutstandingReadAcknowledgment())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.confirm_read_ack", name));
            }

            acked = true;
         }
         else if (isOutstandingWriteAcknowledgment())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.conversation.confirm_write_ack", name));
            }

            acked = true;
         }

         if (acked)
         {
            conversationState &= ~(CONVERSATION_STATE_FLAG_AWAITING_ACK_READ | CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE);

            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            assert isReadAcknowledged() || isWriteAcknowledged();

            acknowledgedCondition.signalAll();

            clearMessageExchange();
         }
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   public void cancelAcknowledgment()
   {
      if (!endpoint.isAcknowledgmentDriven())
      {
         return;
      }

      connectionLock.lock();
      try
      {
         boolean acked = false;

         if (isOutstandingReadAcknowledgment())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenModelI18n.get("oen.conversation.cancel_read_ack", name));
            }

            acked = true;
         }
         else if (isOutstandingWriteAcknowledgment())
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenModelI18n.get("oen.conversation.cancel_write_ack", name));
            }

            acked = true;
         }

         // Canceling an ack that was read/written moves the conversation back into a waiting for ack state.
         if (acked)
         {
            conversationState &= ~(CONVERSATION_STATE_FLAG_ACKED_READ | CONVERSATION_STATE_FLAG_ACKED_WRITE);

            if (log.isTraceEnabled())
            {
               log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
            }

            assert isAwaitingReadAcknowledgment() || isAwaitingWriteAcknowledgment();

            clearMessageExchange();
         }
         // Canceling an ack before one was read/written, but still waiting, will cancel the waiting.
         else
         {
            boolean waitAck = false;

            if (isAwaitingReadAcknowledgment())
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenModelI18n.get("oen.conversation.cancel_wait_read_ack", name));
               }

               waitAck = true;
            }
            else if (isAwaitingWriteAcknowledgment())
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenModelI18n.get("oen.conversation.cancel_wait_write_ack", name));
               }

               waitAck = true;
            }

            if (waitAck)
            {
               conversationState &= ~(CONVERSATION_STATE_FLAG_AWAITING_ACK_READ | CONVERSATION_STATE_FLAG_AWAITING_ACK_WRITE);

               if (log.isTraceEnabled())
               {
                  log.trace("[conversationState = " + Integer.toBinaryString(conversationState) + "]");
               }

               assert !(isReadAcknowledged() || isWriteAcknowledged() || isAwaitingReadAcknowledgment() || isAwaitingWriteAcknowledgment());

               clearMessageExchange();
            }
         }
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   public void clearAcknowledgmentFlags()
   {
      connectionLock.lock();
      try
      {
         conversationState &= ~(CONVERSATION_STATE_FLAG_ACKED_READ | CONVERSATION_STATE_FLAG_ACKED_WRITE);
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   public Connection<C> getConnection()
   {
      return connection;
   }

   public C getConnectionAdapter()
   {
      return connectionAdapter;
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   public abstract ProtocolDecoder<?> getProtocolDecoder();

   public abstract ProtocolEncoder<?, ?> getProtocolEncoder();

   public int getWrittenCount()
   {
      return writtenCount;
   }

   @Override
   public boolean isReadable()
   {
      return isReadable;
   }

   @Override
   public boolean isWritable()
   {
      return isWritable;
   }

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public OenContext getOenContext()
   {
      return endpoint.getOenContext();
   }

   @Override
   public boolean equals(Object obj)
   {
      if (obj == this)
      {
         return true;
      }

      if (obj instanceof Conversation)
      {
         Conversation<?> that = (Conversation<?>) obj;
         return name.equals(that.getName());
      }

      return false;
   }

   @Override
   public int hashCode()
   {
      return name.hashCode();
   }

   @Override
   public String toString()
   {
      return "Conversation [name=" + name + ", connection=" + connection.getName() + ", connectionAdapter="
            + connectionAdapter.getName() + ", protocol=" + protocol + ", endpoint=" + endpoint.getName()
            + ", currentMessageExchange=" + currentMessageExchange + ", currentIncompleteReadMessageContext="
            + currentIncompleteReadMessageContext + ", currentIncompleteReadMessageHeaders=" + currentIncompleteReadMessageHeaders
            + ", currentUnverifiedReadMessagePayload=" + currentUnverifiedReadMessagePayload
            + ", currentUnackedWrittenMessageContext=" + currentUnackedWrittenMessageContext + ", conversationState="
            + conversationState + ", error=" + error + ", connectionLock=" + connectionLock + ", isAsynchronous=" + isAsynchronous
            + ", isReadable=" + isReadable + ", isWritable=" + isWritable + ", classLoader=" + classLoader + ", writtenCount="
            + writtenCount + "]";
   }

}
