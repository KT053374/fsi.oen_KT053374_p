package com.cerner.fsi.oen.model.connection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;

import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.async.AsynchronousConversation;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.plugin.OenPluginType;

/**
 * <p>
 * Interface for controlling and monitoring an endpoint's (see {@link Endpoint}) physical connection
 * to its underlying resource. A connection adapter can have either one or many connections to this
 * resource; when multiple connections are supported, the connection adapter is said to be
 * multi-session and must implement the {@link MultiConnectionConnectionAdapter} interface. These
 * connections, whether they are one or many, are spawned off as conversations (see
 * {@link Conversation}) and are considered sessions of the physical connection. Therefore the
 * physical connection is represented by a combination of this interface and the conversation
 * interface(s).
 * </p>
 * <p>
 * The underlying implementation of a connection adapter may either be synchronous or asynchronous.
 * In the latter case, the connection adapter must extend the {@link AsynchronousConnectionAdapter}
 * interface and its associated conversation adapters must extend the
 * {@link AsynchronousConversation} interface. An asynchronous implementation behaves differently
 * than a synchronous one, but this difference is mostly reflected in the conversation adapter
 * rather than this interface. Any differences are noted below.
 * </p>
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface ConnectionAdapter<P extends ConnectionProperties> extends ConnectionAdapterDescriptor, OenPluginType,
      EndpointLevelObject, Nameable, Initializable
{
   public enum ConnectionAdapterState
   {
      INACTIVE(false),
      CONNECTION_READY(true),
      PREPARING_CONNECTION(true),
      CONNECTION_BUSY(true),
      INACTIVATING(false);

      boolean active;

      ConnectionAdapterState(boolean active)
      {
         this.active = active;
      }
   }

   /**
    * Characteristics of a connection adapter class that help to constrain its use and behavior.
    */
   @Target(ElementType.TYPE)
   @Retention(RetentionPolicy.RUNTIME)
   @Inherited
   public @interface ConnectionAdapterProfile
   {
      /**
       * @return If it can only belong to dedicated endpoints.
       */
      boolean dedicated() default false;

      /**
       * @return If it can only belong to exclusionary endpoints.
       */
      boolean exclusionary() default false;

      /**
       * @return If it can support acknowledgments on acknowledgment-driven endpoints.
       */
      boolean acknowledgable() default true;

      /**
       * @return If it supports reading from its connected, open conversations.
       */
      boolean readable() default true;

      /**
       * @return If it supports writing to its connected, open conversations.
       */
      boolean writable() default true;

      /**
       * @return Types of endpoints that can utilize it.
       */
      Class<? extends Endpoint>[] endpointTypes() default { SourceEndpoint.class, DestinationEndpoint.class };

      /**
       * @return Whether the connection adapter is an acceptor or an initiator of a connection
       *         handshake. Default setting is to assume that multi-conversation connection adapters
       *         are always acceptors in a connection handshake.
       */
      ConnectType connectType();

      enum ConnectType
      {
         ACCEPTING,
         INITIATING;
      }

      /**
       * @return Types of protocols it is restricted to. No restriction if empty.
       */
      Class<? extends Protocol>[] protocolTypes() default {};

      /**
       * @return Default protocol to use if none is specified on the connection adapter's endpoint
       *         when activating.
       */
      Class<? extends Protocol> defaultProtocol() default NullProtocol.class;

      /**
       * @return Policy for driving the threads for the connection adapter.
       */
      ThreadPolicy threadPolicy() default ThreadPolicy.MANAGED_THREADS;

      enum ThreadPolicy
      {
         /**
          * The connection adapter's thread(s) are managed internally with a threaded
          * Connector-Receiver model.
          */
         MANAGED_THREADS,

         /**
          * The connection adapter's thread(s) are externally managed by other components (plugins)
          * outside the threaded Connector-Receiver model.
          */
         EXTERNALLY_MANAGED_THREADS,

         /**
          * The connection adapter's thread(s) are shared among many other connection adapters; that
          * is, the thread(s) multiplex between many connections. An externally managed policy is
          * also implied, as the multiplexing model will be external to the Connector-Receiver model
          * used by managed connection adapters.
          */
         MULTIPLEXED
      }
   }

   void activate() throws ActivateConnectionAdapterException, InterruptedException;

   /**
    * <p>
    * Prepare the connection to be able to call {@link Connection#connect()} for a new connection
    * attempt. If the connection adapter is multi-session, this method will be called automatically
    * by the connection adapter following each call to {@link Connection#connect()} so that
    * preparing for the subsequent connection(s) is transparent and the prepare need only be
    * explicitly invoked once, just as with a single-session adapter. This method moves the
    * connection state from preparation state while it executes to connect ready state when
    * finished.
    * </p>
    *
    * @return
    *       the connection reference
    * @throws PrepareConnectionException
    *       if there is a timeout
    * @throws InterruptedException
    *       if the thread was interrupted
    */
   ConnectionReference prepareConnection() throws PrepareConnectionException, InterruptedException;

   /**
    * <p>
    * Acquire a new {@link Connection}. If the connection adapter is a
    * {@link MultiConnectionConnectionAdapter}, this method may be called multiple times to acquire
    * up to {@link MultiConnectionConnectionProperties#getMaxConnections()}.
    * </p>
    * 
    * @return A {@link Connection}, or null if no connection could be acquired.
    */
   Connection<?> acquireConnection() throws AcquireConnectionException, PrepareConnectionException, InterruptedException;

   void releaseConnection(Connection<?> connection) throws ReleaseConnectionException, CloseConversationException,
         DisconnectException, InterruptedException;

   void inactivate(boolean force) throws InactivateConnectionAdapterException, InterruptedException;

   /**
    * <p>
    * Determine if this is an asynchronous connection adapter.
    * </p>
    * 
    * @return true if the connection adapter is asynchronous.
    */
   boolean isAsynchronous();

   /**
    * <p>
    * Determine if this connection adapter supports pooling. Note: does not mean that pooling is
    * enabled (see {@link MultiConnectionConnectionAdapter}).
    * </p>
    * 
    * @return true if the connection adapter is pooling.
    */
   boolean isMultiConnection();

   boolean isTransactionsEnabled();

   boolean isPersistentEnabled();

   P getConnectionProperties();

   void setConnectionProperties(ConnectionProperties connectionProperties);

   boolean isActive();

   boolean isInactive();

   boolean isConnectionReady();

   boolean isPreparingConnection();

   boolean isConnectionBusy();

   boolean isInactivating();

   int getPendingMessagesCount();

   int getAcquirerCount();

   int getConnectionTotalCount();

   boolean isError();

   /**
    * <p>
    * Get the connection {@link URI} of this connection adapter.
    * </p>
    * 
    * @return The connection URI
    * @throws URISyntaxException
    *       If the given string violates RFC&nbsp;2396, as augmented by the standard Java URI deviations
    */
   URI getConnectionURI() throws URISyntaxException;

   /**
    * <p>
    * Get a set of prepared connections currently associated with the connection adapter. These are
    * all of the connections that have been returned by
    * {@link ConnectionAdapter#acquireConnection()} at some point and have not been disconnected.
    * The returned set is a copy and may be modified without affecting the connection adapter's
    * internal set.
    * </p>
    * 
    * @return {@link Set} Set of prepared connections.
    */
   Set<ConnectionReference> getConnections();

   /**
    * <p>
    * Get the {@link ConnectionAdapterProfile} for this connection adapter.
    * </p>
    * 
    * @return the connection adapter profile.
    */
   ConnectionAdapterProfile getConnectionAdapterProfile();

   ConnectType getConnectType();

   /**
    * <p>
    * Get the {@link ThreadPolicy} for this connection adapter.
    * </p>
    * 
    * @return the thread policy.
    */
   ThreadPolicy getThreadPolicy();

   /**
    * <p>
    * Returns the Class of the connection adapter. (This method is provided as an alternative to
    * {@link Object#getClass()} in order to override the Class object that would be returned if the
    * connection adapter was stubbed by a dynamic proxy.)
    * </p>
    * 
    * @return the Class of the connection adapter.
    */
   Class<? extends ConnectionAdapter<?>> getType();

   /**
    * <p>
    * Get the {@link TransactionAdapter} that controls this connection adapter's specific
    * transactional resource(s).
    * </p>
    * 
    * @return the connection adapter's transaction adapter
    */
   TransactionAdapter<?> getTransactionAdapter();

   boolean pauseUntilInactive(long timeout) throws InterruptedException;

   void setEndpoint(Endpoint endpoint);
}