package com.cerner.fsi.oen.config.dao.endpoint;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;

public class EndpointHibernateDao implements EndpointDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   public List<EndpointDo> findAnyByName(String name)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findEndpointByName").setParameter("name", name).list();
   }

   @SuppressWarnings("unchecked")
   public List<EndpointDo> findAll()
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllEndpoints").list();
   }

   @SuppressWarnings("unchecked")
   public List<EndpointDo> findAll(String contextName)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllEndpointsByContextName").setParameter("contextName", contextName).list();
   }

   public EndpointDo findById(long id)
   {
      return (EndpointDo) sessionFactory.getCurrentSession().byId(EndpointDo.class).load(id);
   }

   @SuppressWarnings("unchecked")
   public EndpointDo findByNameAndContext(String name, String context)
   {
      List<EndpointDo> endpointDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findEndpointByNameAndContext")
            .setParameter("name", name)
            .setParameter("context", context)
            .list();

      if (endpointDos.size() == 0)
      {
         return null;
      }

      if (endpointDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.endpoint.err.find_by_name.size", name,
               endpointDos.size()));
      }

      return endpointDos.get(0);
   }

   @SuppressWarnings("unchecked")
   public EndpointDo findByName(String name)
   {
      List<EndpointDo> endpointDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findEndpointByName")
            .setParameter("name", name)
            .list();

      if (endpointDos.size() == 0)
      {
         return null;
      }

      if (endpointDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.endpoint.err.find_by_name.size", name,
               endpointDos.size()));
      }

      return endpointDos.get(0);
   }

   public void add(EndpointDo endpointDo)
   {
      sessionFactory.getCurrentSession().persist(endpointDo);
   }

   public void update(EndpointDo endpointDo)
   {
      sessionFactory.getCurrentSession().merge(endpointDo);
   }

   public void delete(EndpointDo endpointDo)
   {
      sessionFactory.getCurrentSession().delete(endpointDo);
   }
}
