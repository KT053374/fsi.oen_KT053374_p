package com.cerner.fsi.oen.config.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.dao.data.OenContextualDo;

@Transactional
public interface ContextualNameableDao<D extends OenContextualDo> extends OenContextualDao<D>
{
   D findByNameAndContext(String name, String context);
}
