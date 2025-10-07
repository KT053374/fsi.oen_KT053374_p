package com.cerner.fsi.oen.config.dao.step;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.dao.DataIntegrityViolationException;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.config.dao.data.step.StepDo;

public class StepHibernateDao implements StepDao
{
   protected SessionFactory sessionFactory;

   public void setSessionFactory(SessionFactory sessionFactory)
   {
      this.sessionFactory = sessionFactory;
   }

   @SuppressWarnings("unchecked")
   public List<StepDo> findAnyByName(String name)
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findStepByName").setParameter("name", name).list();
   }

   @SuppressWarnings("unchecked")
   public List<StepDo> findAll()
   {
      return sessionFactory.getCurrentSession().getNamedQuery("findAllSteps").list();
   }

   public StepDo findById(long id)
   {
      return (StepDo) sessionFactory.getCurrentSession().byId(StepDo.class).load(id);
   }

   @SuppressWarnings("unchecked")
   public StepDo findByName(String name)
   {
      List<StepDo> stepDos = sessionFactory.getCurrentSession().getNamedQuery("findStepByName").setParameter("name", name).list();

      if (stepDos.size() == 0)
      {
         return null;
      }

      if (stepDos.size() > 1)
      {
         throw new DataIntegrityViolationException(OenCommonI18n.get("oen.dao.step.err.find_by_name.size", name, stepDos.size()));
      }

      return stepDos.get(0);
   }

   public void add(StepDo stepDo)
   {
      sessionFactory.getCurrentSession().persist(stepDo);
   }

   public void update(StepDo stepDo)
   {
      sessionFactory.getCurrentSession().merge(stepDo);
   }

   public void delete(StepDo stepDo)
   {
      sessionFactory.getCurrentSession().delete(stepDo);
   }
}
