package com.cerner.fsi.oen.dao.test.dao;

import java.util.List;

import com.cerner.fsi.oen.dao.test.dao.data.DummyDo;

public interface DummyDao
{
   List<DummyDo> findAll();

   DummyDo findById(long id);

   DummyDo findByAlias(String alias);

   void add(DummyDo o);

   void update(DummyDo nameable);

   void delete(DummyDo nameable);

}
