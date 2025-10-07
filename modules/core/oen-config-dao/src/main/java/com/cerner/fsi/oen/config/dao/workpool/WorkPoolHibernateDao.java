package com.cerner.fsi.oen.config.dao.workpool;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.config.dao.data.workpool.WorkPoolDo;

public class WorkPoolHibernateDao implements WorkPoolDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   public List<WorkPoolDo> findAnyByName(String name)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findWorkPoolsByName").setParameter("name", name).list();
   }

   @SuppressWarnings("unchecked")
   public List<WorkPoolDo> findAll()
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllWorkPools").list();
   }

   @SuppressWarnings("unchecked")
   public List<WorkPoolDo> findAll(String contextName)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllWorkPoolsByContextName").setParameter("contextName", contextName).list();
   }

   @SuppressWarnings("unchecked")
   public WorkPoolDo findByNameAndContext(String name, String context)
   {
      List<WorkPoolDo> workPoolDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findWorkPoolByNameAndContext")
            .setParameter("name", name)
            .setParameter("context", context)
            .list();

      if (workPoolDos.size() == 0)
      {
         return null;
      }

      if (workPoolDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.work_pool.err.find_by_name.size", name,
               workPoolDos.size()));
      }

      return workPoolDos.get(0);
   }

   public WorkPoolDo findById(long id)
   {
      return (WorkPoolDo) sessionFactory.getCurrentSession().byId(WorkPoolDo.class).load(id);
   }

   public void add(WorkPoolDo workPoolDo)
   {
      sessionFactory.getCurrentSession().persist(workPoolDo);
   }

   public void update(WorkPoolDo workPoolDo)
   {
      sessionFactory.getCurrentSession().merge(workPoolDo);
   }

   public void delete(WorkPoolDo workPoolDo)
   {
      sessionFactory.getCurrentSession().delete(workPoolDo);
   }
}
