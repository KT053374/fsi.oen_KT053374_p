package com.cerner.fsi.oen.model.endpoint;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.connection.AcquireConnectionException;
import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.ConnectEvent;
import com.cerner.fsi.oen.model.connection.ConnectException;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionEstablishedEvent;
import com.cerner.fsi.oen.model.connection.DisconnectEvent;
import com.cerner.fsi.oen.model.connection.DisconnectException;
import com.cerner.fsi.oen.model.connection.InactivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.PrepareConnectionException;
import com.cerner.fsi.oen.model.connection.PushBasedConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ReleaseConnectionException;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.work.OenWork;

public abstract class BaseConnector extends OenWork implements Connector
{
   protected static final Logger log = LoggerFactory.getLogger(Connector.class);

   protected final String name;

   protected final Endpoint endpoint;

   protected volatile ConnectionAdapter<?> connectionAdapter;

   protected volatile boolean active;

   protected final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

   public BaseConnector(Endpoint endpoint)
   {
      super(endpoint);

      this.endpoint = endpoint;

      this.name = "{Connector:" + endpoint.getName() + "}";
   }

   @Override
   public synchronized void activate() throws InterruptedException
   {
      if (active)
      {
         return;
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connector.activate", name));
      }

      connectionAdapter = endpoint.getConnectionAdapter();
      if (connectionAdapter == null)
      {
         throw new NullPointerException("connectionAdapter");
      }

      if (connectionAdapter instanceof PushBasedConnectionAdapter)
      {
         PushBasedConnectionAdapter<?> pushBasedConn = (PushBasedConnectionAdapter<?>) connectionAdapter;
         pushBasedConn.setConnectWork(this);
      }

      active = true;

      try
      {
         connectionAdapter.activate();
      }
      catch (ActivateConnectionAdapterException e)
      {
         active = false;
         handleException(e);
      }

      handle(new ConnectEvent(endpoint));

      doActivate();

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.connector.activate.success", name));
      }
   }

   protected abstract void doActivate();

   protected Conversation<?> connect() throws InterruptedException
   {
      Connection<?> connection = null;
      BaseEndpointLevelException exception = null;

      try
      {
         connection = connectionAdapter.acquireConnection();
      }
      catch (AcquireConnectionException e)
      {
         exception = e;
      }
      catch (PrepareConnectionException e)
      {
         exception = e;
      }

      Conversation<?> conversation = null;

      if (exception == null)
      {
         if (connection != null)
         {
            try
            {
               conversation = connection.connect();
            }
            catch (ConnectException e)
            {
               exception = e;
            }
         }
         else
         {
            if (log.isDebugEnabled())
            {
               log.debug(OenModelI18n.get("oen.connector.err.null_connection", name));
            }
         }
      }

      if (exception != null)
      {
         handleException(exception);
         return null;
      }

      if (connection != null)
      {
         endpoint.getErrorNotifier().notifyErrorRecovery(this);
      }

      if (conversation != null)
      {
         handle(new ConnectionEstablishedEvent(conversation));
      }

      return conversation;
   }

   protected void releaseConnection(Connection<?> connection) throws InterruptedException
   {
      try
      {
         connection.release();
      }
      catch (ReleaseConnectionException e)
      {
         handleException(e);
      }
      catch (CloseConversationException e)
      {
         handleException(e);
      }
      catch (DisconnectException e)
      {
         handleException(e);
      }
   }

   @Override
   public synchronized void inactivate() throws InterruptedException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenModelI18n.get("oen.connector.inactivate", name));
      }

      active = false;

      try
      {
         connectionAdapter.inactivate(false);
      }
      catch (InactivateConnectionAdapterException e)
      {
         handleException(e);
      }

      handle(new DisconnectEvent(endpoint));

      if (log.isInfoEnabled())
      {
         log.info(OenModelI18n.get("oen.connector.inactivate.success", name));
      }
   }

   @Override
   public void handleException(Exception e)
   {
      endpoint.getErrorNotifier().notifyError(this);

      super.handleException(e);
   }

   @Override
   public boolean isActive()
   {
      return active;
   }

   @Override
   public String getName()
   {
      return name;
   }

   @Override
   public ConnectionAdapter<?> getConnectionAdapter()
   {
      return connectionAdapter;
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   public void addPropertyChangeListener(String propertyName, PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyName, propertyChangeListener);
   }

   public void removePropertyChangeListener(String propertyName, PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyName, propertyChangeListener);
   }

   public void addPropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyChangeListener);
   }

   public void removePropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyChangeListener);
   }

}
