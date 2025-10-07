package com.cerner.fsi.oen.queue.cqm.dao;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;

@Transactional
public interface CqmQueueEntryDao extends QueueEntryDao<CqmQueueEntryDo>
{
   CqmQueueEntryDo findByTriggerId(long triggerId);

   List<CqmQueueEntryDo> findEntriesByListenerId(long listenerId, int processStatusFlag);
   
   List<Long> findEntryIdsByListenerId(long listenerId, int processStatusFlag);

   Number add(CqmQueueEntryDo queueEntryDo);

   Number add(CqmMessagePayloadDo messagePayloadDo);

   void update(CqmQueueEntryDo queueEntryDo);

   void update(CqmMessagePayloadDo messagePayloadDo);

   void delete(CqmQueueEntryDo queueEntryDo);

   void delete(CqmMessagePayloadDo messagePayloadDo);

   void flagEntryByTriggerId(long triggerId, int processStatusFlag, long processStopTime);
   
   void flagEntriesByTriggerIds(long[] triggerIds, int processStatusFlag, long processStopTime);
   
   void flagEntryByTriggerId(long triggerId, int processStatusFlag, long processStopTime, long scheduledTime, long lastRetryTime);
   
   void flagEntryByTriggerId(long triggerId, int processStatusFlag, long processStopTime, long scheduledTime, long lastRetryTime, long updateStartDateTime);
}
