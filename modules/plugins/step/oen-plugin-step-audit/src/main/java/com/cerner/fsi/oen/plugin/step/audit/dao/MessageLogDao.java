package com.cerner.fsi.oen.plugin.step.audit.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.plugin.step.audit.dao.data.MessageLogDo;

@Transactional
public interface MessageLogDao
{
   MessageLogDo findById(long id);

   Number add(MessageLogDo messageLogDo);

   void update(MessageLogDo messageLogDo);

   void delete(MessageLogDo messageLogDo);
}
