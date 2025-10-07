package com.cerner.fsi.oen.config.dao.comchannel;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;

public class ComChannelHibernateDao implements ComChannelDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   public List<ComChannelDo> findAnyByName(String name)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findComChannelByName").setParameter("name", name).list();
   }

   @SuppressWarnings("unchecked")
   public List<ComChannelDo> findAll()
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllComChannels").list();
   }

   @SuppressWarnings("unchecked")
   public List<ComChannelDo> findAll(String contextName)
   {
      return sessionFactory.getCurrentSession()
            .getNamedQuery("findAllComChannelsByContextName")
            .setParameter("contextName", contextName)
            .list();
   }

   public ComChannelDo findById(long id)
   {
      return (ComChannelDo) sessionFactory.getCurrentSession().byId(ComChannelDo.class).load(id);
   }

   @SuppressWarnings("unchecked")
   public ComChannelDo findByNameAndContext(String name, String context)
   {
      List<ComChannelDo> comChannelDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findComChannelByNameAndContext")
            .setParameter("name", name)
            .setParameter("context", context)
            .list();

      if (comChannelDos.size() == 0)
      {
         return null;
      }

      if (comChannelDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.comchannel.err.find_by_name.size", name,
               comChannelDos.size()));
      }

      return comChannelDos.get(0);
   }

   @SuppressWarnings("unchecked")
   public ComChannelDo findByName(String name)
   {
      List<ComChannelDo> comChannelDos = sessionFactory.getCurrentSession()
            .getNamedQuery("findComChannelByName")
            .setParameter("name", name)
            .list();

      if (comChannelDos.size() == 0)
      {
         return null;
      }

      if (comChannelDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.comchannel.err.find_by_name.size", name,
               comChannelDos.size()));
      }

      return comChannelDos.get(0);
   }

   public void add(ComChannelDo comChannelDo)
   {
      sessionFactory.getCurrentSession().persist(comChannelDo);
   }

   public void update(ComChannelDo comChannelDo)
   {
      sessionFactory.getCurrentSession().update(comChannelDo);
   }

   public void delete(ComChannelDo comChannelDo)
   {
      sessionFactory.getCurrentSession().delete(comChannelDo);
   }
}
