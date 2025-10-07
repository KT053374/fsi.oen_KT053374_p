package com.cerner.fsi.oen.config.dao;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.dao.data.OenContextualDo;

@Transactional
public interface OenContextualDao<D extends OenContextualDo> extends NameableDao<D>
{
   List<D> findAll(String context);
}