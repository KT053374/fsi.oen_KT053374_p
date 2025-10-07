package com.cerner.fsi.oen.config.dao;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.dao.data.NameableDo;

@Transactional
public interface NoncontextualNameableDao<D extends NameableDo> extends NameableDao<D>
{
   D findByName(String name);
}
