package com.cerner.fsi.oen.config.dao;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.dao.data.NameableDo;

@Transactional
public interface NameableDao<D extends NameableDo>
{
   List<D> findAnyByName(String name);

   List<D> findAll();

   D findById(long id);

   void add(D o);

   void update(D nameable);

   void delete(D nameable);
}
