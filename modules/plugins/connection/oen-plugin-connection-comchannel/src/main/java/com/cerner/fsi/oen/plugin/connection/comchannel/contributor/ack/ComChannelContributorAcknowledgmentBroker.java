/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack;

import java.io.IOException;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.common.util.ThreadPauser;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ComChannelContributorAcknowledgmentBroker implements RemoteComChannelContributorAcknowledgmentBroker
{
   private static final Logger log = LoggerFactory.getLogger(RemoteComChannelContributorAcknowledgmentBroker.class);

   private final ReentrantLock ackLock = new ReentrantLock();

   private final Map<String, ListenerAcknowledgment> listenerAcks = new HashMap<String, ListenerAcknowledgment>();

   public void prepareReceive(String correlationId)
   {
      ListenerAcknowledgment listenerAck = new ListenerAcknowledgmentImpl(correlationId);

      ackLock.lock();
      try
      {
         if (listenerAcks.containsKey(correlationId))
         {
            throw new IllegalArgumentException(correlationId);
         }

         listenerAcks.put(correlationId, listenerAck);

         if (log.isTraceEnabled())
         {
            log.trace("[listenerAcks = " + listenerAcks + "]");
         }
      }
      finally
      {
         ackLock.unlock();
      }
   }

   public ListenerAcknowledgment receive(String correlationId, long timeout) throws InterruptedException
   {
      final ListenerAcknowledgment listenerAck;

      ackLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[listenerAcks = " + listenerAcks + "]");
         }

         listenerAck = listenerAcks.get(correlationId);
         if (listenerAck == null)
         {
            return null;
         }
      }
      finally
      {
         ackLock.unlock();
      }

      new ThreadPauser.ObjectMonitorThreadPauser(listenerAck)
      {
         @Override
         protected boolean wakeupCondition()
         {
            return listenerAck.isCompleted() || listenerAck.isAborted();
         }
      }.pause(timeout);

      return listenerAck.isCompleted() ? listenerAck : null;
   }

   @Override
   public boolean send(String correlationId, Map<String, Serializable> headers, Serializable payload) throws RemoteException
   {
      ListenerAcknowledgmentImpl listenerAck;

      ackLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[listenerAcks = " + listenerAcks + "]");
         }

         listenerAck = (ListenerAcknowledgmentImpl) listenerAcks.get(correlationId);
         if (listenerAck == null)
         {
            return false;
         }
      }
      finally
      {
         ackLock.unlock();
      }

      synchronized (listenerAck)
      {
         listenerAck.complete(headers, payload);
         listenerAck.notify();
      }

      return true;
   }

   @Override
   public boolean abort(String correlationId) throws RemoteException
   {
      ListenerAcknowledgmentImpl listenerAck;

      ackLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[listenerAcks = " + listenerAcks + "]");
         }

         listenerAck = (ListenerAcknowledgmentImpl) listenerAcks.remove(correlationId);
         if (listenerAck == null)
         {
            return false;
         }
      }
      finally
      {
         ackLock.unlock();
      }

      synchronized (listenerAck)
      {
         listenerAck.abort();
         listenerAck.notify();
      }

      return true;
   }

   @Override
   public void abortAll() throws RemoteException
   {
      ackLock.lock();
      try
      {
         if (log.isTraceEnabled())
         {
            log.trace("[listenerAcks = " + listenerAcks + "]");
         }

         for (String correlationId : new ArrayList<String>(listenerAcks.keySet()))
         {
            ListenerAcknowledgmentImpl listenerAck = (ListenerAcknowledgmentImpl) listenerAcks.remove(correlationId);
            if (listenerAck != null)
            {
               synchronized (listenerAck)
               {
                  listenerAck.abort();
                  listenerAck.notify();
               }
            }
         }
      }
      finally
      {
         ackLock.unlock();
      }
   }

   private static class ListenerAcknowledgmentImpl implements ListenerAcknowledgment
   {
      private static final long serialVersionUID = -1782769198022074546L;

      volatile boolean completed;

      volatile boolean aborted;

      final String correlationId;

      volatile Map<String, Serializable> headers;

      volatile Serializable payload;

      ListenerAcknowledgmentImpl(String correlationId)
      {
         this.correlationId = correlationId;
      }

      /**
       * @see com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker.ListenerAcknowledgment#getHeaders()
       */
      @Override
      public Map<String, Serializable> getHeaders()
      {
         return headers;
      }

      /**
       * @see com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker.ListenerAcknowledgment#getPayload()
       */
      @Override
      public Serializable getPayload()
      {
         return payload;
      }

      /**
       * @see com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker.ListenerAcknowledgment#getPayloadBytes()
       */
      @Override
      public byte[] getPayloadBytes() throws IOException
      {
         return SerializationUtils.serialize(payload);
      }

      public String getCorrelationId()
      {
         return correlationId;
      }

      void complete(Map<String, Serializable> headers, Serializable payload)
      {
         this.headers = headers;
         this.payload = payload;
         completed = true;
      }

      void abort()
      {
         this.headers = null;
         this.payload = null;
         completed = false;
         aborted = true;
      }

      @Override
      public boolean isCompleted()
      {
         return completed;
      }

      @Override
      public boolean isAborted()
      {
         return aborted;
      }

   }
}
