package com.cerner.fsi.oen.queue.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.queue.dao.data.ContributorDo;

@Transactional
public interface QueueContributorDao<D extends ContributorDo>
{
   D findById(long id);

   D findByAlias(String alias);

   void add(D contributorDo);

   void update(D contributorDo);

   void delete(D contributorDo);
}
