package com.cerner.fsi.oen.queue.cqm.dao;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;

public class CqmQueueListenerHibernateDao implements CqmQueueListenerDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   public CqmListenerDo findById(long id)
   {
      return (CqmListenerDo) sessionFactory.getCurrentSession().byId(CqmListenerDo.class).load(id);
   }

   public CqmListenerDo findByAlias(String alias)
   {
      return findByAlias(alias, CqmConstants.APPLICATION_NAME);
   }

   @SuppressWarnings("unchecked")
   public CqmListenerDo findByAlias(String alias, String applicationName)
   {
      List<CqmListenerDo> listenerDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findCqmListenerByAlias")
            .setParameter("alias", alias)
            .setParameter("applicationName", applicationName)
            .list();

      if (listenerDos.size() == 0)
      {
         return null;
      }

      if (listenerDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.cqm.listener.err.find_by_name.size", alias,
               listenerDos.size()));
      }

      return listenerDos.get(0);
   }

   public void add(CqmListenerDo listenerDo)
   {
      sessionFactory.getCurrentSession().persist(listenerDo);
   }

   public void update(CqmListenerDo listenerDo)
   {
      sessionFactory.getCurrentSession().merge(listenerDo);
   }

   public void delete(CqmListenerDo listenerDo)
   {
      sessionFactory.getCurrentSession().delete(listenerDo);
   }
}
