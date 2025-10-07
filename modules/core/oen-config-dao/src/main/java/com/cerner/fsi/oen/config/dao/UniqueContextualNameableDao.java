package com.cerner.fsi.oen.config.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.dao.data.OenContextualDo;

@Transactional
public interface UniqueContextualNameableDao<D extends OenContextualDo> extends ContextualNameableDao<D>
{
   D findByName(String name);
}
