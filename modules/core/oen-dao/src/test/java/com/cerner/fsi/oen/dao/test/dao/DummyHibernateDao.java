package com.cerner.fsi.oen.dao.test.dao;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.dao.test.dao.data.DummyDo;

public class DummyHibernateDao implements DummyDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   @Override
   public List<DummyDo> findAll()
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllDummies").list();
   }

   @Override
   public DummyDo findById(long id)
   {
      return (DummyDo) sessionFactory.getCurrentSession().byId(DummyDo.class).load(id);
   }

   @Override
   public DummyDo findByAlias(String alias)
   {
      @SuppressWarnings("unchecked")
      List<DummyDo> dummyDos = sessionFactory.getCurrentSession().getNamedQuery("findDummyByAlias").setParameter("alias", alias).list();

      if (dummyDos.size() == 0)
      {
         return null;
      }

      if (dummyDos.size() > 1)
      {
         throw new DataIntegrityViolationException("dummyDos.size() = " + dummyDos.size());
      }

      return dummyDos.get(0);
   }

   @Override
   public void add(DummyDo dummy)
   {
      sessionFactory.getCurrentSession().persist(dummy);
   }

   @Override
   public void update(DummyDo dummy)
   {
      sessionFactory.getCurrentSession().merge(dummy);
   }

   @Override
   public void delete(DummyDo dummy)
   {
      sessionFactory.getCurrentSession().delete(dummy);
   }

}
