package com.cerner.fsi.oen.queue.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;

@Transactional
public interface QueueEntryDao<D extends QueueEntryDo>
{
   Number add(D queueEntryDo);

   int countByListenerId(long id);

   D findByTriggerId(long triggerId);
}
