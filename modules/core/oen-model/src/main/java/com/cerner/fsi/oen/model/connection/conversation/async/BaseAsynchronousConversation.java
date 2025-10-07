package com.cerner.fsi.oen.model.connection.conversation.async;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.util.QueueProcessor;
import com.cerner.fsi.oen.model.connection.AsynchronousConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.DisconnectException;
import com.cerner.fsi.oen.model.connection.conversation.BasePushBasedConversation;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.FlushException;
import com.cerner.fsi.oen.model.connection.conversation.OpenConversationException;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.work.OenWork;
import com.cerner.fsi.oen.work.ExceptionHandler;

public abstract class BaseAsynchronousConversation<C extends AsynchronousConnectionAdapter<?>> extends BasePushBasedConversation<C>
      implements AsynchronousConversation<C>
{
   private static final int DEFAULT_ASYNCHRONOUS_REQUEST_QUEUE_SIZE = 10;

   protected final ConversationReader conversationReader;

   protected final ConversationWriter conversationWriter;

   public BaseAsynchronousConversation(Connection<C> connection, OenLock connectionLock)
   {
      super(connection, connectionLock);
      this.conversationReader = createConversationReader();
      this.conversationWriter = createConversationWriter();
   }

   @Override
   protected void doOpen() throws IOException, OpenConversationException
   {
      if (endpoint.isSource())
      {
         assert receiveWork != null : "Conversation for a source endpoint must have a message receiver assigned.";

         conversationReader.start();
      }
   }

   @Override
   protected final MessageContext asynchronousRead(final boolean complete) throws ReadException, InterruptedException
   {
      final MessageContext messageContext;

      if (receiveWork == null)
      {
         messageContext = conversationReader.beginRead(complete);
      }
      else
      {
         messageContext = performRead();
         finishRead();
      }

      if (complete)
      {
         waitForMessageCompletion(messageContext);
      }

      return messageContext;
   }

   private void waitForMessageCompletion(MessageContext messageContext) throws InterruptedException
   {
      if (messageContext == null || messageContext.isSealed())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.conversation.async.wait_for_message_completion.no_wait", getName(), messageContext));
         }

         return;
      }

      if (!messageContext.isSealed())
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.conversation.async.wait_for_message_completion.wait", getName(), messageContext));
         }

         messageContext.pauseUntilSealed(-1);
      }
      else
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenModelI18n.get("oen.conversation.async.wait_for_message_completion.no_wait", getName(), messageContext));
         }
      }
   }

   @Override
   protected void scheduleWrite(WritableMessageContext messageContext)
   {
      final AsynchronousWriteRequest ar = new AsynchronousWriteRequest(AsynchronousWriteRequest.TYPE_WRITE);
      ar.messageContext = messageContext;
      conversationWriter.scheduleWriteRequest(ar);

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.async.schedule_write.scheduled", getName()));
      }
   }

   protected abstract void startConversationReader();

   protected abstract void stopConversationReader();

   protected abstract void startConversationWriter();

   protected abstract void stopConversationWriter();

   @Override
   protected void scheduleFlush()
   {
      conversationWriter.scheduleWriteRequest(new AsynchronousWriteRequest(AsynchronousWriteRequest.TYPE_FLUSH));

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.conversation.async.schedule_flush.scheduled", getName()));
      }
   }

   @Override
   public synchronized void setReceiveWork(OenWork receiveWork)
   {
      this.receiveWork = receiveWork;
   }

   protected ConversationReader createConversationReader()
   {
      return new ConversationReader(this);
   }

   protected ConversationWriter createConversationWriter()
   {
      return new ConversationWriter(this);
   }

   private static abstract class AsynchronousWorker extends OenWork
   {
      final BaseAsynchronousConversation<?> conversation;

      AsynchronousWorker(BaseAsynchronousConversation<?> conversation)
      {
         super(conversation.getEndpoint());
         this.conversation = conversation;
      }

      abstract void start();

      abstract void stop();

      abstract void pause();

      abstract void unpause();

      void unpauseComplimentaryAsynchronousWorker()
      {
         conversation.connectionLock.lock();
         try
         {
            final AsynchronousWorker complimentaryAsynchronousWorker = getComplimentaryAsynchronousWorker();

            if (complimentaryAsynchronousWorker.isPaused())
            {
               complimentaryAsynchronousWorker.unpause();
            }
         }
         finally
         {
            conversation.connectionLock.unlock();
         }
      }

      abstract boolean isRunning();

      abstract boolean isPaused();

      abstract AsynchronousWorker getComplimentaryAsynchronousWorker();
   }

   protected static class ConversationReader extends AsynchronousWorker
   {
      private volatile boolean isRunning;

      private volatile boolean isPaused;

      private volatile boolean isCompleting;

      private volatile MessageContext lastCompleteUnreadMessageContext;

      ConversationReader(BaseAsynchronousConversation<?> conversation)
      {
         super(conversation);
      }

      @Override
      void start()
      {
         assert Thread.holdsLock(conversation.connectionLock) : "Calling thread must hold the connection lock.";

         if (!isRunning() || isPaused())
         {
            if (conversation.log.isTraceEnabled())
            {
               OenModelI18n.get("oen.conversation.async.reader.start", conversation.getName());
            }

            isRunning = true;
            isPaused = true;
            conversation.startConversationReader();
         }
      }

      @Override
      void stop()
      {
         assert Thread.holdsLock(conversation.connectionLock) : "Calling thread must hold the connection lock.";

         if (isRunning())
         {
            if (conversation.log.isTraceEnabled())
            {
               OenModelI18n.get("oen.conversation.async.reader.stop", conversation.getName());
            }

            isRunning = false;
            isCompleting = false;
            conversation.stopConversationReader();
            unpauseComplimentaryAsynchronousWorker();
         }
      }

      @Override
      void pause()
      {
         assert Thread.holdsLock(conversation.connectionLock) : "Calling thread must hold the connection lock.";

         if (isRunning() && !isPaused())
         {
            if (conversation.log.isTraceEnabled())
            {
               OenModelI18n.get("oen.conversation.async.reader.pause", conversation.getName());
            }

            isPaused = true;
            isCompleting = false;
            unpauseComplimentaryAsynchronousWorker();
         }
      }

      @Override
      void unpause()
      {
         if (conversation.log.isTraceEnabled())
         {
            OenModelI18n.get("oen.conversation.async.reader.unpause", conversation.getName());
         }

         start();
      }

      @Override
      public void doRun()
      {
         conversation.connectionLock.lock();
         try
         {
            final boolean isPaused = isPaused();

            if (conversation.log.isTraceEnabled())
            {
               conversation.log.trace("[isPaused = " + isPaused + "]");
            }

            if (!isPaused)
            {
               return;
            }

            this.isPaused = false;
         }
         finally
         {
            conversation.connectionLock.unlock();
         }

         final MessageContext messageContext;
         final boolean stop;

         if (conversation.receiveWork != null)
         {
            conversation.receiveWork.run();

            // Message context is not saved for receiver-based reader, and it always pauses after reading.
            messageContext = null;
            stop = true;
         }
         else
         {
            try
            {
               messageContext = conversation.performRead();
            }
            catch (ReadException re)
            {
               handleException(re);
               return;
            }

            conversation.finishRead();

            stop = (messageContext != null && messageContext.isSealed());
         }

         if (stop)
         {
            conversation.connectionLock.lock();
            try
            {
               // Message receiver-based readers will never save their message context. Also, do not save if the conversation
               // reader is going to complete a message context.
               if (messageContext != null && !isCompleting)
               {
                  assert lastCompleteUnreadMessageContext == null : "Cannot set a new last complete unread message context until the previous one has been retrieved and cleared.";

                  if (conversation.log.isTraceEnabled())
                  {
                     conversation.log.trace(OenModelI18n.get(
                           "oen.conversation.async.reader.set_last_complete_unread_message_context", conversation.getName(),
                           messageContext));
                  }

                  lastCompleteUnreadMessageContext = messageContext;
               }

               // If this is a message receiver-based reader, then it only "pauses", it doesn't stop completely.
               if (conversation.receiveWork != null)
               {
                  pause();
               }
               else
               {
                  stop();
               }
            }
            finally
            {
               conversation.connectionLock.unlock();
            }
         }
      }

      @Override
      AsynchronousWorker getComplimentaryAsynchronousWorker()
      {
         return conversation.conversationWriter;
      }

      @Override
      boolean isRunning()
      {
         return isRunning;
      }

      @Override
      boolean isPaused()
      {
         return isPaused;
      }

      MessageContext beginRead(final boolean complete)
      {
         assert !conversation.connectionLock.isHeldByCurrentThread() : "Calling thread must not hold the connection lock.";

         final MessageContext messageContext;

         conversation.connectionLock.lock();
         try
         {
            start();

            if (lastCompleteUnreadMessageContext != null)
            {
               messageContext = lastCompleteUnreadMessageContext;
               lastCompleteUnreadMessageContext = null;

               if (conversation.log.isTraceEnabled())
               {
                  conversation.log.trace(OenModelI18n.get("oen.conversation.async.reader.get_last_complete_unread_message_context",
                        conversation.getName(), messageContext));
               }
            }
            else
            {
               Map<String, Object> headers = conversation.initHeaders();
               messageContext = conversation.getIncompleteReadMessageContext(headers);
            }

            isCompleting = complete;
         }
         finally
         {
            conversation.connectionLock.unlock();

            if (conversation.log.isTraceEnabled())
            {
               conversation.log.trace(OenModelI18n.get("oen.conversation.out_conversation_lock", conversation.getName()));
            }
         }

         return messageContext;
      }
   }

   protected static class ConversationWriter extends AsynchronousWorker
   {
      AsynchronousWriteRequestQueueProcessor queueProcessor;

      BlockingQueue<AsynchronousWriteRequest> asynchronousWriteRequestQueue = new ArrayBlockingQueue<AsynchronousWriteRequest>(
            DEFAULT_ASYNCHRONOUS_REQUEST_QUEUE_SIZE);

      ConversationWriter(BaseAsynchronousConversation<?> conversation)
      {
         super(conversation);

         queueProcessor = new AsynchronousWriteRequestQueueProcessor(asynchronousWriteRequestQueue, conversation)
         {
            @Override
            public void handleException(Exception e)
            {
               ConversationWriter.this.handleException(e);
            }
         };
      }

      @Override
      public void doRun()
      {
         try
         {
            queueProcessor.processQueue();
         }
         catch (InterruptedException ie)
         {
            Thread.currentThread().interrupt();
            return;
         }
      }

      void scheduleWriteRequest(AsynchronousWriteRequest ar)
      {
         assert !conversation.connectionLock.isHeldByCurrentThread() : "Calling thread must not hold the connection lock.";

         try
         {
            asynchronousWriteRequestQueue.put(ar);
         }
         catch (InterruptedException ie)
         {
            Thread.interrupted();
            return;
         }

         conversation.connectionLock.lock();
         try
         {
            start();
         }
         finally
         {
            conversation.connectionLock.unlock();
         }
      }

      @Override
      void start()
      {
         assert conversation.connectionLock.isHeldByCurrentThread() : "Calling thread must hold the connection lock.";

         if (!isRunning())
         {
            if (conversation.log.isTraceEnabled())
            {
               OenModelI18n.get("oen.conversation.async.writer.start", conversation.getName());
            }

            queueProcessor.setProcessing(true);
            conversation.startConversationWriter();
         }
      }

      @Override
      void stop()
      {
         assert conversation.connectionLock.isHeldByCurrentThread() : "Calling thread must hold the connection lock.";

         if (conversation.log.isTraceEnabled())
         {
            OenModelI18n.get("oen.conversation.async.writer.stop", conversation.getName());
         }

         conversation.stopConversationWriter();
         unpauseComplimentaryAsynchronousWorker();
      }

      @Override
      void pause()
      {
         // Writer's underlying queue processing determines pausing.
         throw new UnsupportedOperationException();
      }

      @Override
      void unpause()
      {
         if (isPaused())
         {
            if (conversation.log.isTraceEnabled())
            {
               OenModelI18n.get("oen.conversation.async.writer.unpause", conversation.getName());
            }

            conversation.startConversationWriter();
         }
      }

      @Override
      AsynchronousWorker getComplimentaryAsynchronousWorker()
      {
         return conversation.conversationReader;
      }

      @Override
      boolean isRunning()
      {
         return queueProcessor.isProcessing();
      }

      @Override
      boolean isPaused()
      {
         return queueProcessor.isPaused();
      }

      private static abstract class AsynchronousWriteRequestQueueProcessor extends QueueProcessor<AsynchronousWriteRequest>
            implements ExceptionHandler
      {
         final BaseAsynchronousConversation<?> conversation;

         final long waitTime;

         AsynchronousWriteRequestQueueProcessor(BlockingQueue<AsynchronousWriteRequest> AsynchronousWriteRequestQueue,
               BaseAsynchronousConversation<?> conversation)
         {
            super(AsynchronousWriteRequestQueue, conversation.connectionLock);
            this.conversation = conversation;
            this.waitTime = conversation.getConnectionAdapter().getWaitTime();
         }

         @Override
         protected void beforeProcessing()
         {
            if (conversation.isError())
            {
               if (conversation.log.isTraceEnabled())
               {
                  conversation.log.trace(OenModelI18n.get("oen.conversation.async.waiting", conversation));
               }

               try
               {
                  conversation.pauseUntilReady(waitTime);
               }
               catch (InterruptedException ie)
               {
                  Thread.currentThread().interrupt();
                  return;
               }
            }
         }

         @Override
         protected void pausedProcessing()
         {
            conversation.conversationWriter.unpauseComplimentaryAsynchronousWorker();
         }

         @Override
         protected String getLoggingContext()
         {
            return OenModelI18n.get("oen.conversation", conversation.getName());
         }

         @Override
         public abstract void handleException(Exception e);

         @Override
         protected boolean processQueueElement(AsynchronousWriteRequest ar)
         {
            switch (ar.type)
            {
               case AsynchronousWriteRequest.TYPE_WRITE:
                  return writeMessage(ar);

               case AsynchronousWriteRequest.TYPE_FLUSH:
                  return flushMessages();

               default:
                  throw new IllegalArgumentException(ar.toString());
            }
         }

         boolean writeMessage(AsynchronousWriteRequest ar)
         {
            final WritableMessageContext messageContext = ar.messageContext;
            assert messageContext != null : "Asynchronous request of type Write created without message context.";

            final ByteBuffer payload;
            try
            {
               payload = ByteBuffer.wrap(messageContext.getMessagePayload().getContent(byte[].class,
                     new StringToBytesTypeConverter(conversation.endpoint.getActiveProtocol().getCharset())));
            }
            catch (UnsupportedTypeConversionException e)
            {
               handleException(e);
               return false;
            }

            if (conversation.log.isTraceEnabled())
            {
               conversation.log.trace(OenModelI18n.get("oen.conversation.async.payload", conversation, payload));
            }

            try
            {
               // Perform write but do not finish write until after processing the rest of the queue or before processing a
               // subsequent flush request.
               conversation.performWrite(messageContext);
            }
            catch (WriteException we)
            {
               handleException(we);
            }

            // There is more remaining, so pause writing for now and continue when writing becomes available again.
            if (payload.remaining() > 0)
            {
               if (conversation.log.isTraceEnabled())
               {
                  conversation.log.trace(OenModelI18n.get("oen.conversation.async.writer_buffer_has_remaining", conversation,
                        payload.remaining()));
               }

               return false;
            }

            return true;
         }

         boolean flushMessages()
         {
            try
            {
               // Must finish any previous writes. There is no synchronization for this check but since there is only one writing
               // queue per conversation no competing thread will alter the writing state between checking if it is writing and
               // finishing writing. Closing may be initiated by another thread but it will have to wait for writing to finish in
               // order to proceed with the close.
               if (conversation.isWriting())
               {
                  conversation.finishWrite(true);
               }

               conversation.performFlush();
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               return false;
            }
            catch (FlushException fe)
            {
               handleException(fe);
            }

            return true;
         }

         @Override
         protected void afterProcessing()
         {
            // If the conversation was writing and not yet flushed, go ahead and finish the current writing since the queue is
            // completely exhausted for now.
            if (conversation.isWriting())
            {
               conversation.finishWrite(true);
            }

            try
            {
               // Conversation may have been marked ended in the first phase of an asynchronous close, but the conversation couldn't
               // be closed since writes were still happening. Close the conversation now.
               if (conversation.isEnd() && conversation.isClosing())
               {
                  conversation.asynchronousFinishClose();
               }
            }
            catch (InterruptedException e)
            {
               Thread.currentThread().interrupt();
               return;
            }
            catch (CloseConversationException e)
            {
               handleException(e);
            }
            catch (DisconnectException e)
            {
               handleException(e);
            }

            conversation.conversationWriter.stop();
         }
      }
   }

   private static class AsynchronousWriteRequest
   {
      static final int TYPE_WRITE = 1;

      static final int TYPE_FLUSH = 2;

      int type;

      WritableMessageContext messageContext;

      AsynchronousWriteRequest(int type)
      {
         this.type = type;
      }

      @Override
      public String toString()
      {
         return "{AsynchronousWriteRequest:type=" + (type == TYPE_WRITE ? "WRITE" : "FLUSH") + "}";
      }
   }
}
