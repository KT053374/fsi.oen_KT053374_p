package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.connection.AsynchronousConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.DisconnectException;
import com.cerner.fsi.oen.model.connection.conversation.async.AsynchronousConversation;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageExchange;
import com.cerner.fsi.oen.model.message.WritableMessageContext;

/**
 * <p>
 * Interface for controlling and monitoring an instance of a connection to an underlying resource. This instance is spawned by the
 * {@link ConnectionAdapter} interface when {@link ConnectionAdapter#connect()} is called, which establishes an instance, or a
 * conversation session, with that resource. This conversation with the connected resource is considered two-way, with reads and
 * writes both being supported. These operations use the {@link MessageContext} interface for passing data to and from the resource.
 * </p>
 * <p>
 * A conversation implementation should not be influenced by whether its associated connection adapter is single-session or
 * multi-session. However, if the conversation's connection adapter implementation is asynchronous (see
 * {@link AsynchronousConnectionAdapter}), then the conversation's implementation must be asynchronous as well by implementing
 * {@link AsynchronousConversation}.
 * </p>
 * <p>
 * The conversation adapter also provides an interface for tracking acknowledgments sent to and received from the connected
 * resource.
 * </p>
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface Conversation<C extends ConnectionAdapter<?>> extends ConversationReference, EndpointLevelObject
{
   /**
    * <p>
    * Open the conversation for reading and writing operations. The method returns true if the conversation was successfully opened.
    * Calls to {@link Conversation#read()}, {@link Conversation#readComplete(long)}, {@link Conversation#write(WritableMessageContext)},
    * {@link Conversation#flush()}, and {@link Conversation#close(boolean)} will have no effect until this method is called.
    * </p>
    * 
    * @return true if success
    * @throws OpenConversationException
    */
   boolean open() throws OpenConversationException, InterruptedException;

   /**
    * <p>
    * Read`the next message as input from the underlying resource, blocking until data is available to be read if the conversation
    * adapter is synchronous, or returning immediately whether or not any data is available if it's asynchronous. The message is
    * returned as a message context object, which may or may not represent a complete message. If the message is incomplete,
    * subsequent calls to read will continue returning the exact same reference to the message context until it is completed, after
    * which a new message context could be returned and the process potentially repeats. The amount of data read per call to
    * {@link Conversation#read()} is dependent on the amount of data available in the underlying resource's buffer, as well as the
    * implementation's protocol decoder's payload buffer.
    * </p>
    * <p>
    * Null is returned if the read is interrupted by closing the connection or if the conversation is not in a valid state to be
    * able to read.
    * </p>
    * <p>
    * Only one thread can (synchronous) or should (asynchronous) read at a time.
    * </p>
    * <p>
    * This method moves the conversation adapter state from open for read to reading. In the case of a synchronous conversation, the
    * state will subsequently move back to open for read, but if it's asynchronous, the method call may return before reading is
    * complete and the conversation adapter will remain in a reading state until the current message context has been completed, at
    * which point it will move to open for read state. For the asynchronous case, multiple calls to read while still in the reading
    * state are allowed, but not in the synchronous case.
    * </p>
    * <p>
    * If the read is an acknowledgment, the message context once completed becomes part of the current message exchange (see
    * {@link MessageExchange}). If the read is not an acknowledgment, a new message exchange is begun.
    * </p>
    * 
    * @return {@link MessageContext} or null
    * @throws ReadException
    *            Implementation exception
    */
   MessageContext read() throws ReadException, InterruptedException;

   /**
    * <p>
    * Similar to {@link Conversation#read()} but reads and continues to read until a complete message context can be returned. The
    * method appears to block, even if the conversation adapter is asynchronous, until the message context is fully read. Will
    * return null if the end of the conversation is reached or if the timeout is exceeded.
    * </p>
    * 
    * @param timeout
    *           Maximum length of time in milliseconds to attempt a complete read.
    * @return {@link MessageContext} or null
    * @throws ReadException
    *            Implementation exception
    */
   MessageContext readComplete(long timeout) throws ReadException, InterruptedException;

   /**
    * <p>
    * Write the given message as output to the underlying resource, blocking until the data has been written if the conversation
    * adapter is synchronous, or returning immediately whether or not any data was written yet if it's asynchronous. The method
    * returns true if the call to write was not ignored due to an invalid state, but it doesn't guarantee success. No partial writes
    * may occur, unless of course an exception is thrown, in which case it's the responsibility of the underlying resource to
    * invalidate the corrupted write. The method returns false if the write was not successful, but because of being in an invalid
    * state, not because of an exception.
    * </p>
    * <p>
    * Only one thread can (synchronous) or should (asynchronous) write at a time.
    * </p>
    * <p>
    * This method moves the conversation adapter state from open for write to writing. In the case of a synchronous conversation,
    * the state will subsequently move to written, but if it's asynchronous, the method call may return before writing is complete
    * and the conversation adapter will remain in a writing state until finishing, at which point it will move to written state. For
    * the asynchronous case, multiple calls to write while still in the writing state are allowed, but not in the synchronous case.
    * Multiple asynchronous calls will queue the message contexts up to be written in the order they were submitted (see
    * {@link AsynchronousConversation}).
    * </p>
    * <p>
    * If the write is an acknowledgment, the passed message context(s) must be part of the message exchange that was created as part
    * of the last complete read until {@link Conversation#flush()}. If the write is not an acknowledgment, the passed message
    * contexts(s) may or may not be part of an exchange. If they are not part of an exchange, they will all be assigned to the same
    * newly created exchange until flushed. If they are part of an exchange, they must all belong to the same exchange until
    * flushed, though some may also belong to no exchange in which case they will be assigned to the same one as the others.
    * </p>
    * 
    * @param messageContext
    *           The message context to be written
    * @return true if the call to write was not ignored due to an invalid state
    * @throws WriteException
    *            Implementation exception
    * @throws IllegalArgumentException
    *            If the passed message context's message exchange is inconsistent
    */
   boolean write(WritableMessageContext messageContext) throws WriteException, InterruptedException;

   /**
    * <p>
    * Flush the written message contexts previously passed to {@link Conversation#write(WritableMessageContext)}, blocking until the data
    * has been flushed if the conversation adapter is synchronous, or returning immediately whether or not the data was flushed yet
    * if it's asynchronous. The method returns true if the call to flush was not ignored due to an invalid state, but it doesn't
    * guarantee success. Dependening on the underlying conversation adapter implementation, written data may or may not already be
    * physically written before flush is called, or the physical resource may or may not require actual flushing, such as in the
    * case of a buffered stream. Regardless, flushing is always considered necessary for this interface, and no data should be
    * considered fully written until flushed.
    * </p>
    * <p>
    * Only one thread can (synchronous) or should (asynchronous) flush at a time.
    * </p>
    * <p>
    * When flushed, the message contexts previously passed to write are all processed as a single acknowledgment, if a write
    * acknowledgment was expected.
    * </p>
    * 
    * @return true if the call to flush was not ignored due to an invalid state
    * @throws FlushException
    *            Implementation exception
    */
   boolean flush() throws FlushException, InterruptedException;

   /**
    * <p>
    * Close the conversation. The method returns true if the call to close was not ignored due to an invalid state. Only opened
    * conversation may be closed. If the conversation is not ended, will end the conversation before closing. Waits for reading and
    * writing, as well as any outstanding acknowledgments, to finish, with the possibility of throwing a configurable timeout
    * exception (see {@link ConnectionProperties#getCloseConversationTimeout()}. The conversation will not close if a timeout exception
    * occurs.
    * </p>
    * 
    * @return true if the call to close was not ignored due to an invalid state
    * @throws CloseConversationException
    *            Implementation exception
    * @throws CloseConversationTimeoutException
    *            Timeout exception when reading/writing does not finish in time.
    * @throws CloseConversationAcknowledgmentTimeoutException
    *            Timeout exception when an outstanding ack is not resolved in time.
    * @throws InterruptedException
    */
   boolean close(boolean force) throws CloseConversationException, DisconnectException, InterruptedException;

   /**
    * <p>
    * Suspends the calling thread until the conversation adapter has flushed.
    * </p>
    * 
    * @param timeout
    *           Maximum length of time in milliseconds to suspend the calling thread.
    */
   boolean pauseUntilFlushed(long timeout) throws InterruptedException;

   /**
    * <p>
    * Suspends the calling thread until the conversation adapter is in a quiescent state; that is, ready to open, read, write,
    * close, end, or drop.
    * </p>
    * 
    * @param timeout
    *           Maximum length of time in milliseconds to suspend the calling thread.
    */
   boolean pauseUntilReady(long timeout) throws InterruptedException;

   /**
    * <p>
    * Suspends the calling thread until the conversation adapter has been acknowledged.
    * </p>
    * 
    * @param timeout
    *           Maximum length of time in milliseconds to suspend the calling thread.
    */
   boolean pauseUntilAcknowledged(long timeout) throws InterruptedException;

   /**
    * <p>
    * Determine if the conversation adapter is open. This state follows closed state and precedes all others.
    * </p>
    * 
    * @return Whether the conversation adapter is open
    */
   boolean isOpen();

   /**
    * <p>
    * Determine if the conversation adapter is writing. This state follows open for write state and precedes written state. It may
    * occur in tandem with open, reading, or closing.
    * </p>
    * 
    * @return Whether the conversation adapter is writing
    */
   boolean isWriting();

   /**
    * <p>
    * Determine if the conversation adapter has written. This state follows writing state and precedes flushed state. It may occur
    * in tandem with flushing, open, reading, or closing.
    * </p>
    * 
    * @return Whether the conversation adapter has written
    */
   boolean isWritten();

   /**
    * <p>
    * Determine if the conversation adapter is flushed. This state follows written and precedes no particular state but is cleared
    * once a new call to {@link Conversation#write(WritableMessageContext)} is made. It may occur in tandem with open, reading, or closing.
    * </p>
    * 
    * @return Whether the conversation adapter is flushed
    */
   boolean isFlushed();

   /**
    * <p>
    * Determine if the conversation adapter is reading. This state follows open for read state and precedes returning to open for
    * read. It may occur in tandem with open, writing, or closing.
    * </p>
    * 
    * @return Whether the conversation adapter is reading
    */
   boolean isReading();

   /**
    * <p>
    * Determine if the conversation adapter has ended. This state follows nor precedes any other particular states. It may occur in
    * tandem with closing or closed states, but no others.
    * </p>
    * 
    * @return Whether the conversation adapter has ended
    */
   boolean isEnd();

   /**
    * <p>
    * Determine if the conversation adapter is closing. This state follows the open state (including reading and writing and
    * awaiting acks). It may occur in tandem with reading and writing and awaiting acks.
    * </p>
    * 
    * @return Whether the conversation adapter is closing
    */
   boolean isClosing();

   /**
    * <p>
    * Determine if the conversation adapter is in an error state. The adapter should also reflect whatever legitimate conversation
    * state it was in prior to also being in error.
    * </p>
    * 
    * @return whether the conversation adapter is in an error state
    */
   boolean isError();

   /**
    * <p>
    * Determine if the conversation adapter is in a quiescent state; that is, ready to open, read, write, close, end, or drop.
    * </p>
    * 
    * @return whether the conversation adapter is in a quiescent state
    */
   boolean isReady();

   /**
    * <p>
    * Determine if the conversation adapter is acknowledged.
    * </p>
    * 
    * @return whether the conversation adapter is acknowledged
    */
   boolean isAcknowledged();

   /**
    * <p>
    * Determine if the conversation adapter was acknowledged by a read.
    * </p>
    * 
    * @return whether the conversation adapter was acknowledged by a read
    */
   boolean isReadAcknowledged();

   /**
    * <p>
    * Determine if the conversation adapter was acknowledged by a write.
    * </p>
    * 
    * @return whether the conversation adapter was acknowledged by a write
    */
   boolean isWriteAcknowledged();

   /**
    * <p>
    * Determine if the conversation adapter is waiting for an acknowledgment, by either a read or a write.
    * </p>
    * 
    * @return whether the conversation adapter is waiting for an acknowledgment.
    */

   public boolean isAwaitingAcknowledgment();

   /**
    * <p>
    * Determine if the conversation adapter is waiting for an acknowledgment by a read.
    * </p>
    * 
    * @return whether the conversation adapter is waiting for an acknowledgment by a read
    */
   boolean isAwaitingReadAcknowledgment();

   /**
    * <p>
    * Determine if the conversation adapter is waiting for an acknowledgment by a write.
    * </p>
    * 
    * @return whether the conversation adapter is waiting for an acknowledgment by a write
    */
   boolean isAwaitingWriteAcknowledgment();

   /**
    * <p>
    * Confirm that the conversation was acknowledged after a read or a write. The confirming thread is typically the thread that
    * made the acknowledgment.
    * </p>
    */
   void confirmAcknowledgment();

   /**
    * <p>
    * Cancel the acknowledgment that was made after a read or a write. The canceling thread is typically the thread that made the
    * acknowledgment.
    * </p>
    */
   void cancelAcknowledgment();

   /**
    * <p>
    * Clear the conversation's acknowledgment state. This is typically done after a thread has detected an acknowledgment and wishes
    * to reset the state in anticipation of detecting another.
    * </p>
    */
   void clearAcknowledgmentFlags();

   /**
    * <p>
    * Determine if the conversation supports calls to {@link Conversation#read()} or {@link Conversation#readComplete(long)}.
    * </p>
    * 
    * @return true if the conversation supports reading.
    */
   boolean isReadable();

   /**
    * <p>
    * Determine if the conversation supports calls to {@link Conversation#write(MessageContext)} and {@link Conversation#flush()}.
    * </p>
    * 
    * @return true if the conversation supports writing and flushing.
    */
   boolean isWritable();

   /**
    * Get the connection that created this conversation.
    * 
    * @return {@link Connection}
    */
   Connection<C> getConnection();
}
