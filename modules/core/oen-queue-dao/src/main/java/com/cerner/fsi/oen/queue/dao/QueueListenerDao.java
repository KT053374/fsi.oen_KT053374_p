package com.cerner.fsi.oen.queue.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.queue.dao.data.ListenerDo;

@Transactional
public interface QueueListenerDao<D extends ListenerDo>
{
   D findById(long id);

   D findByAlias(String alias);

   D findByAlias(String alias, String applicationName);

   void add(D listenerDo);

   void update(D listenerDo);

   void delete(D listenerDo);
}
