package com.cerner.fsi.oen.script.dao;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.script.dao.data.LegacyScriptDo;
import com.cerner.fsi.oen.script.dao.data.ScriptDo;

public class LegacyScriptHibernateDao implements ScriptDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   public LegacyScriptDo findByName(String name)
   {
      name = StringUtils.rightPad(name, LegacyScriptDo.NAME_FIXED_LENGTH);

      List<LegacyScriptDo> scriptDos = (List<LegacyScriptDo>) sessionFactory.getCurrentSession()
            .getNamedQuery("findLegacyScriptByName")
            .setParameter("name", name)
            .list();

      if (scriptDos.size() == 0)
      {
         return null;
      }

      if (scriptDos.size() > 1)
      {
         throw new DataIntegrityViolationException(
               OenCommonI18n.get("oen.dao.script.err.find_by_name.size", name, scriptDos.size()));
      }

      return scriptDos.get(0);
   }

   @SuppressWarnings("unchecked")
   public List<ScriptDo> findAll()
   {
      return (List<ScriptDo>) sessionFactory.getCurrentSession().getNamedQuery("findAllLegacyScripts").list();
   }

   @SuppressWarnings("unchecked")
   public List<ScriptDo> findAllByLanguage(String language)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllLegacyScriptsByLanguage").setParameter("language", language).list();
   }

   @SuppressWarnings("unchecked")
   public List<ScriptDo> findAllByType(String type)
   {
      type = StringUtils.rightPad(type, LegacyScriptDo.TYPE_FIXED_LENGTH);

      return sessionFactory.getCurrentSession().getNamedQuery("findAllLegacyScriptsByType").setParameter("type", type).list();
   }

   @SuppressWarnings("unchecked")
   public List<ScriptDo> findAllByLanguageAndType(String language, String type)
   {
      type = StringUtils.rightPad(type, LegacyScriptDo.TYPE_FIXED_LENGTH);

      return sessionFactory.getCurrentSession()
            .getNamedQuery("findAllLegacyScriptsByLanguageAndType")
            .setParameter("language", language)
            .setParameter("type", type)
            .list();
   }

   public void add(ScriptDo scriptDo)
   {
      sessionFactory.getCurrentSession().persist(scriptDo);
   }

   public void update(ScriptDo scriptDo)
   {
      sessionFactory.getCurrentSession().merge(scriptDo);
   }

   public void delete(ScriptDo scriptDo)
   {
      sessionFactory.getCurrentSession().delete(scriptDo);
   }
}
