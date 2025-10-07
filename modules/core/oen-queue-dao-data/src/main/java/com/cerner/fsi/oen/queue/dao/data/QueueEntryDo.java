
package com.cerner.fsi.oen.queue.dao.data;

public interface QueueEntryDo
{
   long getTriggerId();
   
   MessagePayloadDo getMessagePayload();
}
