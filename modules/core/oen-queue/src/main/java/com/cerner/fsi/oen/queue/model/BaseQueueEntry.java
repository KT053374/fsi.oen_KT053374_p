package com.cerner.fsi.oen.queue.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseQueueEntry implements QueueEntry
{
   private static final long serialVersionUID = 2818832301112766538L;

   private transient long triggerId;

   private transient long queueId;

   private transient long scheduledTime;
   
   private transient long updateStartTime;

   protected final Map<String, Serializable> headers = new HashMap<String, Serializable>();

   protected Serializable payload;

   protected transient String contributorName;

   protected transient String listenerEndpointName;

   protected transient ManagedQueueStatus status;

   public BaseQueueEntry()
   {
   }

   @Override
   public long getTriggerId()
   {
      return triggerId;
   }

   @Override
   public void setTriggerId(long triggerId)
   {
      this.triggerId = triggerId;
   }

   @Override
   public long getQueueId()
   {
      return queueId;
   }

   @Override
   public void setQueueId(long queueId)
   {
      this.queueId = queueId;
   }

   @Override
   public long getScheduledTime()
   {
      return scheduledTime;
   }

   @Override
   public void setScheduledTime(long scheduledTime)
   {
      this.scheduledTime = scheduledTime;
   }
   
   @Override
   public long getUpdateStartTime()
   {
      return updateStartTime;
   }
   
   @Override
   public void setUpdateStartTime(long updateStartTime)
   {
      this.updateStartTime = updateStartTime;
   }

   @Override
   public Map<String, Serializable> getHeaders()
   {
      return headers;
   }

   @Override
   public void setHeaders(Map<String, Serializable> headers)
   {
      this.headers.clear();
      this.headers.putAll(headers);
   }

   @Override
   public Serializable getPayload()
   {
      return payload;
   }

   @Override
   public void setPayload(Serializable payload)
   {
      this.payload = payload;
   }

   @Override
   public String getContributorName()
   {
      return contributorName;
   }

   @Override
   public void setContributorName(String contributingComChannelName)
   {
      this.contributorName = contributingComChannelName;
   }

   @Override
   public String getListenerEndpointName()
   {
      return listenerEndpointName;
   }

   @Override
   public void setListenerEndpointName(String listenerEndpointName)
   {
      this.listenerEndpointName = listenerEndpointName;
   }

   @Override
   public ManagedQueueStatus getStatus()
   {
      return status;
   }

   public void setStatus(ManagedQueueStatus status)
   {
      this.status = status;
   }

   @Override
   public String toString()
   {
      StringBuilder queueEntryString = new StringBuilder(200);

      queueEntryString.append("[triggerId = ");
      queueEntryString.append(triggerId);
      queueEntryString.append(", queueId = ");
      queueEntryString.append(queueId);
      queueEntryString.append(", contributorName = ");
      queueEntryString.append(contributorName);
      queueEntryString.append(", listenerEndpointName = ");
      queueEntryString.append(listenerEndpointName);
      queueEntryString.append(", headers = ");
      queueEntryString.append(headers);
      queueEntryString.append(", payload = ");
      queueEntryString.append(payload);
      queueEntryString.append("]");

      return queueEntryString.toString();
   }
}
