package com.cerner.fsi.oen.queue.model;

import java.io.Serializable;
import java.util.Map;

public interface QueueEntry extends Serializable
{
   long getTriggerId();

   void setTriggerId(long triggerId);

   long getQueueId();

   void setQueueId(long queueId);

   long getScheduledTime();

   void setScheduledTime(long scheduledTime);

   long getUpdateStartTime();

   void setUpdateStartTime(long updateStartTime);

   Map<String, Serializable> getHeaders();

   void setHeaders(Map<String, Serializable> headers);

   Serializable getPayload();

   void setPayload(Serializable payload);

   byte[] getPayloadBytes();

   String getContributorName();

   void setContributorName(String contributorName);

   String getListenerEndpointName();

   void setListenerEndpointName(String listenerName);

   ManagedQueueStatus getStatus();
   
   void setStatus(ManagedQueueStatus status);
}
