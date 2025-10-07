package com.cerner.fsi.oen.config.dao.context;

import java.util.Collections;
import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;

public class OenContextHibernateDao implements OenContextDao
{
   protected SessionFactory sessionFactory;
   
   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   public List<OenContextDo> findAnyByName(String name)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findOenContextByName").setParameter("name", name).list();
   }

   @SuppressWarnings("unchecked")
   public List<OenContextDo> findAll()
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllOenContexts").list();
   }

   public List<OenContextDo> findAll(String contextName)
   {
      return Collections.singletonList(findByName(contextName));
   }

   public OenContextDo findById(long id)
   {
      return (OenContextDo) sessionFactory.getCurrentSession().byId(OenContextDo.class).load(id);
   }

   @SuppressWarnings("unchecked")
   public OenContextDo findByName(String name)
   {
      List<OenContextDo> oenContextDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findOenContextByName")
            .setParameter("name", name)
            .list();

      if (oenContextDos.size() == 0)
      {
         return null;
      }

      if (oenContextDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.context.err.find_by_name.size", name,
               oenContextDos.size()));
      }

      return oenContextDos.get(0);
   }

   public void add(OenContextDo oenContextDo)
   {
      sessionFactory.getCurrentSession().persist(oenContextDo);
   }

   public void update(OenContextDo oenContextDo)
   {
      sessionFactory.getCurrentSession().merge(oenContextDo);
   }

   public void delete(OenContextDo oenContextDo)
   {
      sessionFactory.getCurrentSession().delete(oenContextDo);
   }
}
