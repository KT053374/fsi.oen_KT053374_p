package com.cerner.fsi.oen.queue.cqm.dao;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;

public class CqmQueueContributorHibernateDao implements CqmQueueContributorDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   public CqmContributorDo findById(long id)
   {
      return (CqmContributorDo) sessionFactory.getCurrentSession().byId(CqmContributorDo.class).load(id);
   }

   @SuppressWarnings("unchecked")
   public CqmContributorDo findByAlias(String alias)
   {
      List<CqmContributorDo> contributorDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findCqmContributorByAlias")
            .setParameter("alias", alias)
            .list();

      if (contributorDos.size() == 0)
      {
         return null;
      }

      if (contributorDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.cqm.contributor.err.find_by_name.size", alias,
               contributorDos.size()));
      }

      return contributorDos.get(0);
   }

   public void add(CqmContributorDo contributorDo)
   {
      sessionFactory.getCurrentSession().persist(contributorDo);
   }

   public void update(CqmContributorDo contributorDo)
   {
      sessionFactory.getCurrentSession().merge(contributorDo);
   }

   public void delete(CqmContributorDo contributorDo)
   {
      sessionFactory.getCurrentSession().delete(contributorDo);
   }
}
