package com.cerner.fsi.oen.model.connection;

import java.util.UUID;

import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.ConversationReference;
import com.cerner.fsi.oen.model.connection.transaction.Transaction;
import com.cerner.fsi.oen.model.connection.transaction.TransactionContext;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;

public interface Connection<C extends ConnectionAdapter<?>> extends ConnectionReference, Initializable
{
   enum ConnectionState
   {
      CONNECT_READY(true),
      CONNECTING(true),
      CONNECTED(true),
      DISCONNECTING(false),
      DISCONNECTED(false);

      boolean active;

      ConnectionState(boolean active)
      {
         this.active = active;
      }
   }

   @Override
   void init();

   /**
    * <p>
    * Get the next conversation, blocking until one is available if the connection adapter is synchronous, or returning null if not
    * immediately available if it's asynchronous. Multi-session connection adapters can retrieve and handle multiple open
    * conversation sessions simultaneously, while others must close one conversation before this method will return the next
    * available one. This method moves connection adapter state from connecting state while it executes to connected state when
    * finished. For multi-session adapters, it also moves to preparation and then connect ready state (via
    * {@link ConnectionAdapter#prepareConnection()}).
    * </p>
    * <p>
    * It's recommended that asynchronous connection adapters are implemented such that {@link ConnectionAdapter#connect()} will only
    * be called when the next conversation is actually available by setting up a callback or push-based notification system (like a
    * Java NIO Selector) initialized via ConnectionAdapter#prepareConnection()}.
    * </p>
    * 
    * @return The next available conversation session, or (in the case of asynchronous behavior) null if one isn't available.
    * @throws ConnectException
    */
   Conversation<C> connect() throws ConnectException, InterruptedException;

   TransactionContext<?> participate(Transaction transaction) throws TransactionException, InterruptedException;

   boolean isTransacted();

   /**
    * <p>
    * Releases the connection.
    * </p>
    * 
    * @throws DisconnectException
    */
   void release() throws ReleaseConnectionException, CloseConversationException, DisconnectException, InterruptedException;

   /**
    * <p>
    * Closes the connection. The method will block until all associated conversation sessions are closed, unless the
    * {@link ConnectionProperties#isForceDisconnect()} or {@link ConnectionProperties#getDisconnectTimeout()} connection properties
    * are set, in which case the connection adapter will drop unopened conversations and forcibly close opened ones before closing
    * itself, either immediately or following a timeout period, respectively. In any case, the connection adapter does not accept
    * new connections while it is disconnecting, unless one more additional connection was already in progress at the time of
    * calling {@link ConnectionAdapter#disconnect()}, which puts the connection adapter in an interrupted state (see
    * {@link ConnectionAdapter#isInterrupt()}).
    * </p>
    * 
    * @throws DisconnectException
    */
   void disconnect(boolean force) throws DisconnectException, InterruptedException;

   /**
    * <p>
    * Determine if the connection adapter is ready to make a new connection attempt. For a multi-session connection adapter this may
    * become intermittently true following each connect (see {@link ConnectionAdapter#prepareConnection()}), signalling that the
    * connection adapter may make additional connections. This state follows the preparation state and precedes connecting state.
    * This is considered a stable, quiescent state.
    * </p>
    * 
    * @return Whether the connection adapter is ready to make a new connection attempt
    */
   boolean isConnectReady();

   /**
    * <p>
    * Determine if the connection adapter is in an intermediate state while it attempting to make a new connection. This state
    * follows connect ready state and precedes connected state.
    * </p>
    * 
    * @return Whether the connection adapter is attempting to make a new connection
    */
   boolean isConnecting();

   /**
    * <p>
    * Determine if the connection adapter is connected. This state follows connecting state and for multi-session adapters may occur
    * in tandem with preparation, connect ready, or connecting states. This is considered a stable, quiescent state.
    * </p>
    * 
    * @return Whether the connection adapter is connected
    */
   boolean isConnected();

   /**
    * <p>
    * Determine if the connection adapter is disconnecting. This state follows connected or connect ready states and precedes
    * disconnected state.
    * </p>
    * 
    * @return Whether the connection adapter is disconnecting
    */
   boolean isDisconnecting();

   /**
    * <p>
    * Determine if the connection adapter is fully disconnected and the connection to its underlying resource is closed. This state
    * is the initial state and precedes preparation and connect ready states.
    * </p>
    * 
    * @return Whether the connection adapter is disconnected
    */
   boolean isDisconnected();

   /**
    * <p>
    * Determine if the connection adapter is in an error state. The adapter should also reflect whatever legitimate connection state
    * it was in prior to also being in error.
    * </p>
    * 
    * @return Whether the connection adapter is in an error state
    */
   boolean isError();

   boolean isAcquired();

   /**
    * <p>
    * Uniquely identify this connection adapter's most recent connection. If it's a multi-session connection adapter, it applies to
    * all connections made after the last connection reset or initial connection from a disconnected state. The ids are not
    * guaranteed to be unique across multiple JVMs or JVM restarts.
    * </p>
    * 
    * @return Connection identifier
    */
   UUID getId();

   int getInstance();

   ConversationReference getConversation();

   C getConnectionAdapter();

   boolean pauseUntilReady(long timeout) throws InterruptedException;

   boolean pauseUntilDisconnected(long timeout) throws InterruptedException;
}
