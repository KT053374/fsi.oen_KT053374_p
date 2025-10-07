package com.cerner.fsi.oen.common.jmx.spring;

import java.net.MalformedURLException;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.jmx.access.MBeanProxyFactoryBean;

/**
 * An {@link MBeanProxyFactoryBean} that lazily initializes the service url from a System property,
 * rather than during the {@link BeanPostProcessor} phase of ApplicationContext initialization. This
 * is to allow the System property to be set later than when this {@link ApplicationContext} refresh
 * is initially started.
 */
public class LazyMBeanProxyFactoryBean extends MBeanProxyFactoryBean
{
   protected String serviceUrlPropName;

   public void setServiceUrlPropName(String serviceUrlPropName)
   {
      this.serviceUrlPropName = serviceUrlPropName;
   }

   @Override
   public void afterPropertiesSet()
   {
      String serviceUrl = System.getProperty(serviceUrlPropName);

      try
      {
         setServiceUrl(serviceUrl);
      }
      catch (MalformedURLException e)
      {
         throw new RuntimeException(e);
      }

      super.afterPropertiesSet();
   }
}
