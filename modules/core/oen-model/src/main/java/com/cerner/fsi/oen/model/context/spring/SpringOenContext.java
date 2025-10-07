
package com.cerner.fsi.oen.model.context.spring;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import com.cerner.fsi.oen.model.context.BaseOenContext;

public class SpringOenContext extends BaseOenContext implements ApplicationContextAware
{
   private ApplicationContext applicationContext;
   
   public SpringOenContext(String name)
   {
      super(name);
   }
   
   public synchronized void setApplicationContext(ApplicationContext applicationContext) throws BeansException
   {
      this.applicationContext = applicationContext;
   }
   
   public <T> T doGetContextObject(Class<T> expectedClass, String name)
   {
      try
      {
         return expectedClass.cast(applicationContext.getBean(name));
      }
      catch(BeansException be)
      {
         return null;
      }
   }
}
