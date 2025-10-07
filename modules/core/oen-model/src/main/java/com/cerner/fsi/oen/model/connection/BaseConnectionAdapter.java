package com.cerner.fsi.oen.model.connection;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.locks.Condition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.HasDescribedProperties;
import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.NameableUtils;
import com.cerner.fsi.oen.common.util.ThreadPauser.LockThreadPauser;
import com.cerner.fsi.oen.model.OenModuleBoundary;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.transaction.NoOpTransactionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

public abstract class BaseConnectionAdapter<P extends ConnectionProperties> implements ConnectionAdapter<P>, IsModified,
      HasDescribedProperties
{
   private static final int MAX_ACQUIRE_ATTEMPTS = 9;

   protected final Logger log = LoggerFactory.getLogger(getClass());

   protected volatile String name;

   private volatile boolean init;

   private volatile boolean modified;

   private volatile ConnectionAdapterState connectionAdapterState = ConnectionAdapterState.INACTIVE;

   private volatile boolean error;

   private volatile boolean interrupt;

   private volatile P connectionProperties;

   private volatile P activeConnectionProperties;

   private final ConnectionURIAssembler<?> connectionURIAssembler;

   private volatile URI connectionUri;

   private final Set<Connection<?>> allConnections = new HashSet<Connection<?>>();

   private final Set<Connection<?>> availableConnections = new HashSet<Connection<?>>();

   private final Set<Connection<?>> acquiredConnections = new HashSet<Connection<?>>();

   private volatile Connection<?> interruptConnection;

   private volatile int acquirers;

   private volatile int connectionTotalCount;

   protected final OenLock connectionAdapterLock = new OenLock(this);

   private final Condition connectionReadyCondition = connectionAdapterLock.newCondition();

   private final Condition noAcquirersCondition = connectionAdapterLock.newCondition();

   private final Condition interruptClearCondition = connectionAdapterLock.newCondition();

   private final Condition inactivatedCondition = connectionAdapterLock.newCondition();

   private final TransactionAdapter<?> transactionAdapter;

   protected volatile Endpoint endpoint;

   private final ConnectionAdapterProfile connectionAdapterProfile;

   private final boolean isAsynchronous = this instanceof AsynchronousConnectionAdapter;

   private final boolean isMultiConnection = this instanceof MultiConnectionConnectionAdapter;

   private final boolean isTransactional = this instanceof TransactionalConnectionAdapter;

   private final boolean isPersistent = this instanceof PersistentConnectionAdapter;

   private final ClassLoader classLoader;

   public BaseConnectionAdapter()
   {
      this(null);
   }

   public BaseConnectionAdapter(Endpoint endpoint)
   {
      if (endpoint != null)
      {
         if (endpoint.getName() == null)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.no_endpoint_name"));
         }
      }

      this.endpoint = endpoint;

      initName();

      connectionAdapterProfile = getClass().getAnnotation(ConnectionAdapterProfile.class);
      if (connectionAdapterProfile == null)
      {
         throw new NullPointerException("connectionAdapterProfile");
      }

      classLoader = getClass().getClassLoader();

      connectionProperties = initConnectionProperties();
      if (connectionProperties == null)
      {
         throw new NullPointerException("connectionProperties");
      }

      connectionURIAssembler = initConnectionURIAssembler();
      if (connectionURIAssembler == null)
      {
         throw new NullPointerException("connectionURIAssembler");
      }

      transactionAdapter = initTransactionAdapter(connectionAdapterLock);
      if (transactionAdapter == null)
      {
         throw new NullPointerException("transactionAdapter");
      }
      if (!isTransactional && !(transactionAdapter instanceof NoOpTransactionAdapter))
      {
         throw new IllegalStateException(transactionAdapter.getName());
      }
   }

   private void initName()
   {
      this.name = "{ConnAdapter" + ":" + (endpoint != null ? endpoint.getName() : UUID.randomUUID()) + "}";
   }

   protected abstract P initConnectionProperties();

   protected abstract ConnectionURIAssembler<?> initConnectionURIAssembler();

   protected TransactionAdapter<?> initTransactionAdapter(OenLock connectionAdapterLock)
   {
      return new NoOpTransactionAdapter(this, connectionAdapterLock);
   }

   @Override
   public void init() throws Exception
   {
      connectionAdapterLock.lock();
      try
      {
         if (isInit())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.is_init", name));
            }

            return;
         }

         if (endpoint == null)
         {
            throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.init_no_name"));
         }

         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Object call() throws Exception
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.do_init", name));
               }
               try
               {
                  doInit();
               }
               finally
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenModelI18n.get("oen.connection_adapter.do_init.complete", name));
                  }
               }
               return null;
            }
         }, classLoader);

         connectionUri = connectionURIAssembler.assembleConnectionURI();

         init = true;

         transactionAdapter.init();

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.connection_adapter.init.success", name));
         }

         if (log.isTraceEnabled())
         {
            log.trace("[connectionAdapter = " + this + "]");
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   protected abstract void doInit() throws Exception;

   @Override
   public boolean isInit()
   {
      return init;
   }

   @Override
   public void activate() throws ActivateConnectionAdapterException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.activate", name));
      }

      connectionAdapterLock.lock();
      try
      {
         if (!isInit())
         {
            throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.not_init", name));
         }

         if (!isActive())
         {
            final P activeConnectionProperties = initActiveConnectionProperties();

            if (log.isTraceEnabled())
            {
               log.trace("[activeConnectionProperties = " + activeConnectionProperties + "]");
            }

            ActivateConnectionAdapterException exception = null;
            try
            {
               OenModuleBoundary.execute(new Callable<Object>()
               {
                  @Override
                  public Object call() throws Exception
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug(OenModelI18n.get("oen.connection_adapter.do_activate", name));
                     }
                     try
                     {
                        doActivate(activeConnectionProperties);
                        connectionUri = connectionURIAssembler.assembleConnectionURI();
                     }
                     finally
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenModelI18n.get("oen.connection_adapter.do_activate.complete", name));
                        }
                     }
                     return null;
                  }
               }, classLoader);
            }
            catch (InterruptedException e)
            {
               throw e;
            }
            catch (ActivateConnectionAdapterException e)
            {
               exception = e;
            }
            catch (URISyntaxException e)
            {
               exception = new ActivateConnectionAdapterException(e, endpoint);
               exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
            }
            catch (Exception e)
            {
               exception = new ActivateConnectionAdapterException(e, endpoint);
            }

            if (exception != null)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenModelI18n.get("oen.connection_adapter.err.activate_exception", name), exception);
               }

               setError(true);
               throw exception;
            }

            this.activeConnectionProperties = activeConnectionProperties;

            if (log.isTraceEnabled())
            {
               log.trace("[activeConnectionProperties = " + activeConnectionProperties + "]");
            }

            changeState(ConnectionAdapterState.CONNECTION_READY);
            connectionReadyCondition.signalAll();
         }

         transactionAdapter.activate();
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.connection_adapter.activate.success", name));
      }
   }

   @SuppressWarnings("unchecked")
   private P initActiveConnectionProperties()
   {
      assert connectionAdapterLock.isHeldByCurrentThread() : "Calling thread must hold the connection adapter lock.";

      return (P) getConnectionProperties().clone();
   }

   protected abstract void doActivate(P activeConnectionProperties) throws Exception;

   @Override
   public ConnectionReference prepareConnection() throws PrepareConnectionException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.prepare_connection", name));
      }

      if (!endpoint.isActive())
      {
         return null;
      }

      connectionAdapterLock.lock();
      try
      {
         if (isError() || !isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.invalid_state", name,
                     OenModelI18n.get("oen.connection_adapter.state." + connectionAdapterState.name())));
            }

            return null;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[availableConnections = " + availableConnections + "], [maxConnections = " + getMaxConnections() + "]");
         }

         if (!new LockThreadPauser(connectionAdapterLock, connectionReadyCondition)
         {
            @Override
            protected boolean wakeupCondition()
            {
               return (isConnectionReady() && !isError()) || !isActive();
            }
         }.pause(getPrepareConnectionTimeout()))
         {
            throw new PrepareConnectionTimeoutException(endpoint);
         }

         if (!isActive())
         {
            return null;
         }

         changeState(ConnectionAdapterState.PREPARING_CONNECTION);
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      Connection<?> connection = null;
      PrepareConnectionException exception = null;
      try
      {
         connection = OenModuleBoundary.execute(new Callable<Connection<?>>()
         {
            @Override
            public Connection<?> call() throws Exception
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.do_prepare_connection", name));
               }
               try
               {
                  return doPrepareConnection();
               }
               finally
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenModelI18n.get("oen.connection_adapter.do_prepare_connection.complete", name));
                  }
               }
            }
         }, classLoader);
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (PrepareConnectionException e)
      {
         exception = e;
      }
      catch (Exception e)
      {
         exception = new PrepareConnectionException(e, endpoint);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[connection = " + connection + "]");
      }

      if (connection != null)
      {
         connection.init();
      }

      connectionAdapterLock.lock();
      try
      {
         if (isInterrupt())
         {
            if (exception != null)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.interrupt_exception", name), exception);
               }
            }

            if (connection != null)
            {
               interruptConnection = connection;

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.interrupt_connection", name, connection.getName()));
               }
            }

            interrupt = false;
            interruptClearCondition.signalAll();

            return null;
         }

         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.connection_adapter.err.prepare_connection_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         if (connection == null)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.unable_to_prepare_connection", name));
            }

            return null;
         }

         connectionTotalCount++;

         if (log.isTraceEnabled())
         {
            log.trace("[connectionTotalCount = " + connectionTotalCount + "]");
         }

         allConnections.add(connection);
         availableConnections.add(connection);

         if (log.isTraceEnabled())
         {
            log.trace("[allConnections = " + allConnections + "], [availableConnections = " + availableConnections + "]");
         }

         final int maxConnections = getMaxConnections();

         if (maxConnections > 0 && allConnections.size() == maxConnections)
         {
            changeState(ConnectionAdapterState.CONNECTION_BUSY);
         }
         else
         {
            changeState(ConnectionAdapterState.CONNECTION_READY);
            connectionReadyCondition.signalAll();
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.prepare_connection.success", name, connection.getName()));
      }

      return connection;
   }

   protected abstract Connection<?> doPrepareConnection() throws Exception;

   @Override
   public Connection<?> acquireConnection() throws AcquireConnectionException, PrepareConnectionException, InterruptedException
   {
      if (!endpoint.isActive())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.endpoint_not_active", name));
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.acquire_connection", name));
      }

      final boolean prepare;

      connectionAdapterLock.lock();
      try
      {
         if (isError() || !isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.invalid_state", name,
                     OenModelI18n.get("oen.connection_adapter.state." + connectionAdapterState.name())));
            }

            return null;
         }

         acquirers++;
         prepare = acquirers > availableConnections.size();

         if (prepare)
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.acquire_connection.will_prepare", name, acquirers,
                     availableConnections.size()));
            }
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      ConnectionReference preparedConnectionRef = null;
      PrepareConnectionException prepareConnectionException = null;
      if (prepare)
      {
         try
         {
            preparedConnectionRef = prepareConnection();
         }
         catch (PrepareConnectionException e)
         {
            prepareConnectionException = e;
         }
      }

      Connection<?> connection = null;
      AcquireConnectionException acquireConnectionException = null;

      // Acquire a connection if either a prepare was not needed or a needed prepare completed
      // successfully.
      if (!prepare || preparedConnectionRef != null)
      {
         boolean connectionAcquired = false;

         // Keep track of attempts; shouldn't exceed max or the implementation has some serious
         // issues.
         int attempt = 0;

         while (!connectionAcquired && isActive())
         {
            ConnectionReference acquiredConnectionRef = null;
            try
            {
               acquiredConnectionRef = OenModuleBoundary.execute(new Callable<Connection<?>>()
               {
                  @Override
                  public Connection<?> call() throws Exception
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug(OenModelI18n.get("oen.connection_adapter.do_acquire_connection", name));
                     }
                     try
                     {
                        return doAcquireConnection();
                     }
                     finally
                     {
                        if (log.isDebugEnabled())
                        {
                           log.debug(OenModelI18n.get("oen.connection_adapter.do_acquire_connection.complete", name));
                        }
                     }
                  }
               }, classLoader);
            }
            catch (InterruptedException e)
            {
               throw e;
            }
            catch (AcquireConnectionException e)
            {
               acquireConnectionException = e;
            }
            catch (Exception e)
            {
               acquireConnectionException = new AcquireConnectionException(e, endpoint);
            }

            if (acquireConnectionException != null)
            {
               break;
            }

            // Favor the acquired reference over the prepared reference, but if the implementation
            // doesn't support explicit
            // acquiring (returns null), favor the prepared reference first.
            ConnectionReference connectionRef = acquiredConnectionRef != null ? acquiredConnectionRef : preparedConnectionRef;

            connectionAdapterLock.lock();
            try
            {
               if (isActive())
               {
                  // Null connection indicates the implementation does not select the connection to
                  // acquire. Select the next
                  // available.
                  if (connectionRef == null)
                  {
                     connectionRef = availableConnections.iterator().next();
                  }

                  for (Connection<?> availableConnection : availableConnections)
                  {
                     if (availableConnection.equals(connectionRef))
                     {
                        connection = availableConnection;
                        break;
                     }
                  }
               }
            }
            finally
            {
               connectionAdapterLock.unlock();
            }

            if (connection != null)
            {
               connectionAcquired = ((Acquirable) connection).markAcquired();
            }

            if (!connectionAcquired)
            {
               if (++attempt == MAX_ACQUIRE_ATTEMPTS)
               {
                  throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.acquire_attempts_exceeded", name));
               }

               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.err.not_acquired", name, attempt));
               }

               // Don't keep favoring the same prepared reference if it couldn't be acquired.
               preparedConnectionRef = null;
            }

            if (log.isTraceEnabled())
            {
               log.trace("[connectionAcquired = " + connectionAcquired + "], [connectionRef = " + connectionRef
                     + ", [connection = " + connection + "]");
            }
         }
      }

      connectionAdapterLock.lock();
      try
      {
         acquirers--;

         if (log.isTraceEnabled())
         {
            log.trace("[acquirers = " + acquirers + "]");
         }

         if (acquirers == 0)
         {
            noAcquirersCondition.signalAll();
         }

         if (prepareConnectionException != null)
         {
            throw prepareConnectionException;
         }

         if (isInterrupt())
         {
            if (acquireConnectionException != null)
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.interrupt_exception", name), acquireConnectionException);
               }
            }

            interrupt = false;
            interruptClearCondition.signalAll();

            return null;
         }

         if (acquireConnectionException != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.connection_adapter.err.acquire_connection_exception", name),
                     acquireConnectionException);
            }

            setError(true);
            throw acquireConnectionException;
         }

         // Connection might be null because of disconnect interruption.
         if (connection != null)
         {
            if (!allConnections.contains(connection) || !availableConnections.contains(connection))
            {
               // No i18n on this exception since it is more of an assert of private code.
               throw new IllegalStateException("Cannot acquire [allConnections = " + NameableUtils.listNames(allConnections)
                     + "], availableConnections = " + NameableUtils.listNames(availableConnections) + "], connection = "
                     + connection.getName() + "]");
            }

            availableConnections.remove(connection);
            acquiredConnections.add(connection);

            if (log.isTraceEnabled())
            {
               log.trace("[availableConnections = " + availableConnections + "], [acquiredConnections = " + acquiredConnections
                     + "]");
            }

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.acquire_connection.success", name, connection.getName()));
            }
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      return connection;
   }

   protected abstract Connection<?> doAcquireConnection() throws Exception;

   @Override
   public void releaseConnection(final Connection<?> connection) throws ReleaseConnectionException, CloseConversationException,
         DisconnectException, InterruptedException
   {
      if (connection == null)
      {
         throw new NullPointerException("connection");
      }

      if (connection.isAcquired())
      {
         // Call back into release connection on this instance via the connection instance.
         connection.release();
         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.release_connection", name, connection.getName()));
      }

      connectionAdapterLock.lock();
      try
      {
         if (!isActive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.invalid_state", name,
                     OenModelI18n.get("oen.connection_adapter.state." + connectionAdapterState.name())));
            }

            return;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[allConnections = " + allConnections + "], [availableConnections = " + availableConnections
                  + "], [acquiredConnections = " + acquiredConnections + "]");
         }

         if (!allConnections.contains(connection))
         {
            throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.unknown_connection", name,
                  connection.getName()));
         }

         if (availableConnections.contains(connection))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.already_released", name, connection.getName()));
            }

            return;
         }

         // Release it at the logical layer before allowing the implementation layer to release.
         availableConnections.add(connection);
         acquiredConnections.remove(connection);

         if (log.isTraceEnabled())
         {
            log.trace("[availableConnections = " + availableConnections + "], [acquiredConnections = " + acquiredConnections + "]");
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      ReleaseConnectionException exception = null;
      try
      {
         OenModuleBoundary.execute(new Callable<Object>()
         {
            @Override
            public Object call() throws Exception
            {
               if (log.isDebugEnabled())
               {
                  log.debug(OenModelI18n.get("oen.connection_adapter.do_release_connection", name));
               }
               try
               {
                  doReleaseConnection(connection);
               }
               finally
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenModelI18n.get("oen.connection_adapter.do_release_connection.complete", name));
                  }
               }
               return null;
            }
         }, classLoader);
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (ReleaseConnectionException e)
      {
         exception = e;
      }
      catch (Exception e)
      {
         exception = new ReleaseConnectionException(e, endpoint);
      }

      connectionAdapterLock.lock();
      try
      {
         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.connection_adapter.err.release_connection_exception", name, connection.getName()),
                     exception);
            }

            // Since the connection wasn't successfully released at the implementation layer,
            // re-acquire it.
            availableConnections.remove(connection);
            acquiredConnections.add(connection);

            if (log.isTraceEnabled())
            {
               log.trace("[availableConnections = " + availableConnections + "], [acquiredConnections = " + acquiredConnections
                     + "]");
            }

            setError(true);
            throw exception;
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.release_connection.success", name, connection.getName()));
      }
   }

   protected abstract void doReleaseConnection(Connection<?> connection) throws Exception;

   void removeConnection(final Connection<?> connection)
   {
      if (connection == null)
      {
         throw new NullPointerException("connection");
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.remove_connection", name, connection.getName()));
      }

      if (!connection.isDisconnected())
      {
         throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.cannot_remove_connected", name,
               connection.getName()));
      }

      connectionAdapterLock.lock();
      try
      {
         // Operation is valid while inactivating, though that is not an active state. Just check
         // inactive.
         if (isInactive())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.invalid_state", name,
                     OenModelI18n.get("oen.connection_adapter.state." + connectionAdapterState.name())));
            }

            return;
         }

         if (!allConnections.contains(connection))
         {
            throw new IllegalStateException(OenModelI18n.get("oen.connection_adapter.err.unknown_connection", name,
                  connection.getName()));
         }

         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.connection_adapter.do_remove_connection", name));
         }
         try
         {
            doRemoveConnection(connection);
         }
         finally
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.do_remove_connection.complete", name));
            }
         }

         allConnections.remove(connection);
         availableConnections.remove(connection);
         acquiredConnections.remove(connection);

         if (log.isTraceEnabled())
         {
            log.trace("[allConnections = " + allConnections + ", availableConnections = " + availableConnections
                  + ", acquiredConnections = " + acquiredConnections + "]");
         }

         if (ConnectionAdapterState.CONNECTION_BUSY.equals(connectionAdapterState))
         {
            changeState(ConnectionAdapterState.CONNECTION_READY);
            connectionReadyCondition.signalAll();
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.remove_connection.success", name, connection.getName()));
      }
   }

   protected abstract void doRemoveConnection(Connection<?> connection);

   @Override
   public void inactivate(final boolean force) throws InactivateConnectionAdapterException, InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.inactivate", name));
      }

      connectionAdapterLock.lock();
      try
      {
         if (isInactive() || (isInactivating() && !isError()))
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.err.invalid_state", name,
                     OenModelI18n.get("oen.connection_adapter.state." + connectionAdapterState.name())));
            }

            return;
         }

         // Inactivation interrupting prepare.
         if (isPreparingConnection() && !isError())
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.inactivate.interrupting", name));
            }

            interrupt = true;
         }

         changeState(ConnectionAdapterState.INACTIVATING);
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      InactivateConnectionAdapterException exception = null;

      try
      {
         transactionAdapter.inactivate(force);

         disconnectConnections(force);

         assert allConnections.size() == 0;
         assert availableConnections.size() == 0;
         assert acquiredConnections.size() == 0;

         connectionAdapterLock.lock();
         try
         {
            OenModuleBoundary.execute(new Callable<Object>()
            {
               @Override
               public Object call() throws Exception
               {
                  if (log.isDebugEnabled())
                  {
                     log.debug(OenModelI18n.get("oen.connection_adapter.do_inactivate", name));
                  }
                  try
                  {
                     doInactivate();
                  }
                  finally
                  {
                     if (log.isDebugEnabled())
                     {
                        log.debug(OenModelI18n.get("oen.connection_adapter.do_inactivate.complete", name));
                     }
                  }
                  return null;
               }
            }, classLoader);
         }
         finally
         {
            connectionAdapterLock.unlock();
         }
      }
      catch (InterruptedException e)
      {
         throw e;
      }
      catch (InactivateConnectionAdapterException e)
      {
         exception = e;
      }
      catch (Exception e)
      {
         exception = new InactivateConnectionAdapterException(e, endpoint);
      }

      connectionAdapterLock.lock();
      try
      {
         if (exception != null)
         {
            if (log.isWarnEnabled())
            {
               log.warn(OenModelI18n.get("oen.connection_adapter.err.inactivate_exception", name), exception);
            }

            setError(true);
            throw exception;
         }

         if (log.isTraceEnabled())
         {
            log.trace("[acquirers = " + acquirers + "], [interrupt = " + interrupt + "]");
         }

         // Pause inactivation until acquirers are interrupted/aborted.
         while (acquirers > 0)
         {
            noAcquirersCondition.await();
         }
         // Pause inactivation until the interrupt is cleared.
         while (isInterrupt())
         {
            interruptClearCondition.await();
         }

         assert acquirers == 0;
         assert !isInterrupt();

         setError(false);

         try
         {
            connectionUri = connectionURIAssembler.assembleConnectionURI();
         }
         catch (URISyntaxException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(OenModelI18n.get("oen.connection_adapter.err.inactive_connection_uri", name), e);
            }
         }

         interruptConnection = null;
         connectionTotalCount = 0;

         activeConnectionProperties = null;

         changeState(ConnectionAdapterState.INACTIVE);

         // May need to signal a pause in prepare connection if endpoint inactivating.
         connectionReadyCondition.signalAll();

         inactivatedCondition.signalAll();
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.inactivate.success", name));
      }
   }

   private void disconnectConnections(final boolean force) throws InactivateConnectionAdapterException, InterruptedException
   {
      final Set<Connection<?>> connections;

      connectionAdapterLock.lock();
      try
      {
         connections = new HashSet<Connection<?>>(allConnections);

         if (interruptConnection != null)
         {
            connections.add(interruptConnection);
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }

      final Collection<DisconnectException> exceptions = new LinkedList<DisconnectException>();

      for (Connection<?> connection : connections)
      {
         try
         {
            connection.disconnect(force);
         }
         catch (DisconnectException e)
         {
            exceptions.add(e);
         }
      }

      if (exceptions.size() > 0)
      {
         InactivateConnectionAdapterException inactivateException = new InactivateConnectionAdapterException(OenModelI18n.get(
               "oen.connection_adapter.err.disconnect_connections.exception", name, exceptions.size()), endpoint);

         inactivateException.getExceptionCascade().addAll(exceptions);
         throw inactivateException;
      }
   }

   protected abstract void doInactivate() throws Exception;

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public boolean isModified()
   {
      return modified;
   }

   @Override
   public void setModified(boolean modified)
   {
      this.modified = modified;
   }

   public ConnectionAdapterState getState()
   {
      return connectionAdapterState;
   }

   @Override
   public boolean isError()
   {
      return error;
   }

   private void setError(boolean error)
   {
      assert connectionAdapterLock.isHeldByCurrentThread() : "Calling thread must hold the connection adapter lock.";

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
            log.debug(OenModelI18n.get("oen.connection_adapter.is_error", name));
         }

         endpoint.getErrorNotifier().notifyError(this);
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenModelI18n.get("oen.connection_adapter.not_error", name));
         }

         endpoint.getErrorNotifier().notifyErrorRecovery(this);

         if (isConnectionReady())
         {
            connectionReadyCondition.signalAll();
         }
      }
   }

   protected void notifyError()
   {
      connectionAdapterLock.lock();
      try
      {
         setError(true);
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   private boolean isInterrupt()
   {
      return interrupt;
   }

   @Override
   public boolean isAsynchronous()
   {
      return isAsynchronous;
   }

   @Override
   @SuppressWarnings("unchecked")
   public P getConnectionProperties()
   {
      connectionAdapterLock.lock();
      try
      {
         return (P) connectionProperties.clone();
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   @Override
   @SuppressWarnings("unchecked")
   public void setConnectionProperties(ConnectionProperties connectionProperties)
   {
      connectionAdapterLock.lock();
      try
      {
         if (connectionProperties != null && !connectionProperties.equals(this.connectionProperties))
         {
            this.connectionProperties = (P) connectionProperties.clone();
            modified = true;

            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connection_adapter.properties_modified", name, connectionProperties));
            }
         }
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   @Override
   public long getPrepareConnectionTimeout()
   {
      return getDescriptor().getPrepareConnectionTimeout();
   }

   @Override
   public long getCloseConversationTimeout()
   {
      return getDescriptor().getCloseConversationTimeout();
   }

   @Override
   public int getMaxConnections()
   {
      return getDescriptor().getMaxConnections();
   }

   protected ConnectionAdapterDescriptor getDescriptor()
   {
      return activeConnectionProperties != null ? activeConnectionProperties : connectionProperties;
   }

   @Override
   public DescribedProperties getDescribedProperties()
   {
      return getConnectionProperties();
   }

   @Override
   public boolean isActive()
   {
      return connectionAdapterState.active;
   }

   @Override
   public boolean isInactive()
   {
      return ConnectionAdapterState.INACTIVE.equals(connectionAdapterState);
   }

   @Override
   public boolean isConnectionReady()
   {
      return ConnectionAdapterState.CONNECTION_READY.equals(connectionAdapterState);
   }

   @Override
   public boolean isPreparingConnection()
   {
      return ConnectionAdapterState.PREPARING_CONNECTION.equals(connectionAdapterState);
   }

   @Override
   public boolean isConnectionBusy()
   {
      return ConnectionAdapterState.CONNECTION_BUSY.equals(connectionAdapterState);
   }

   @Override
   public boolean isInactivating()
   {
      return ConnectionAdapterState.INACTIVATING.equals(connectionAdapterState);
   }

   @Override
   public int getAcquirerCount()
   {
      return acquirers;
   }

   @Override
   public int getConnectionTotalCount()
   {
      return connectionTotalCount;
   }

   @Override
   public URI getConnectionURI() throws URISyntaxException
   {
      synchronized (this)
      {
         connectionAdapterLock.lock();
         try
         {
            connectionUri = connectionURIAssembler.assembleConnectionURI();
            return connectionUri;
         }
         finally
         {
            connectionAdapterLock.unlock();
         }
      }
   }

   @Override
   public Set<ConnectionReference> getConnections()
   {
      connectionAdapterLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[allConnections = " + allConnections + "]");
         }

         return new HashSet<ConnectionReference>(allConnections);
      }
      finally
      {
         connectionAdapterLock.unlock();
      }
   }

   @Override
   public int getPendingMessagesCount()
   {
      return INT_VALUE_UNDEFINED;
   }

   @Override
   public ConnectionAdapterProfile getConnectionAdapterProfile()
   {
      return connectionAdapterProfile;
   }

   @Override
   public ConnectType getConnectType()
   {
      return getConnectionAdapterProfile().connectType();
   }

   @Override
   public ThreadPolicy getThreadPolicy()
   {
      return getConnectionAdapterProfile().threadPolicy();
   }

   @Override
   @SuppressWarnings("unchecked")
   public Class<? extends ConnectionAdapter<P>> getType()
   {
      return (Class<? extends ConnectionAdapter<P>>) this.getClass();
   }

   @Override
   public TransactionAdapter<?> getTransactionAdapter()
   {
      return transactionAdapter;
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   @Override
   public void setEndpoint(Endpoint endpoint)
   {
      if (this.endpoint != null && !this.endpoint.equals(endpoint))
      {
         throw new IllegalStateException("endpoint " + this.endpoint.getName() + " not equal to " + endpoint.getName());
      }
      this.endpoint = endpoint;

      initName();
   }

   @Override
   public boolean isMultiConnection()
   {
      return isMultiConnection;
   }

   @Override
   public boolean isTransactionsEnabled()
   {
      return isTransactional && ((TransactionalConnectionAdapterDescriptor) getDescriptor()).isTransactionsEnabled();
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return isPersistent && ((PersistentConnectionAdapterDescriptor) getDescriptor()).isPersistentEnabled();
   }

   @Override
   public boolean pauseUntilInactive(long timeout) throws InterruptedException
   {
      return new LockThreadPauser(connectionAdapterLock, inactivatedCondition)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return isInactive();
         }
      }.pause(timeout);
   }

   private void changeState(ConnectionAdapterState newState)
   {
      ConnectionAdapterState oldState = connectionAdapterState;

      assert oldState != newState : "Cannot change to a new state that is the same as the old state.";

      connectionAdapterState = newState;

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connection_adapter.state_change", name,
               OenModelI18n.get("oen.connection_adapter.state." + oldState.name()),
               OenModelI18n.get("oen.connection_adapter.state." + newState.name())));
      }
   }

   @Override
   public boolean equals(Object obj)
   {
      if (obj == this)
      {
         return true;
      }

      if (obj instanceof ConnectionAdapter)
      {
         ConnectionAdapter<?> that = (ConnectionAdapter<?>) obj;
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
      return "ConnectionAdapter [name=" + name + ", init=" + init + ", modified=" + modified + ", connectionAdapterState="
            + connectionAdapterState + ", error=" + error + ", interrupt=" + interrupt + ", connectionProperties="
            + connectionProperties + ", activeConnectionProperties=" + activeConnectionProperties + ", connectionURIAssembler="
            + connectionURIAssembler + ", connectionUri=" + connectionUri + ", allConnections=" + allConnections
            + ", availableConnections=" + availableConnections + ", acquiredConnections=" + acquiredConnections
            + ", interruptConnection=" + interruptConnection + ", acquirers=" + acquirers + ", connectionTotalCount="
            + connectionTotalCount + ", connectionAdapterLock=" + connectionAdapterLock + ", transactionAdapter="
            + transactionAdapter + ", endpoint=" + endpoint.getName() + ", connectionAdapterProfile=" + connectionAdapterProfile
            + ", isAsynchronous=" + isAsynchronous + ", isMultiConnection=" + isMultiConnection + ", isTransactional="
            + isTransactional + ", isPersistent=" + isPersistent + ", classLoader=" + classLoader + "]";
   }
}
