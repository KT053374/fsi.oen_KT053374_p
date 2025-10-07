package com.cerner.fsi.oen.common.jmx.spring;

import java.io.IOException;

import javax.management.JMException;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.jmx.support.ConnectorServerFactoryBean;

/**
 * A {@link ConnectorServerFactoryBean} that lazily initializes the service url from a System
 * property, rather than during the {@link BeanPostProcessor} phase of ApplicationContext
 * initialization. This is to allow the System property to be set later than when this
 * {@link ApplicationContext} refresh is initially started.
 */
public class LazyServiceUrlConnectorServerFactoryBean extends ConnectorServerFactoryBean
{
   protected String serviceUrlPropName;

   public void setServiceUrlPropName(String serviceUrlPropName)
   {
      this.serviceUrlPropName = serviceUrlPropName;
   }

   @Override
   public void afterPropertiesSet() throws JMException, IOException
   {
      String serviceUrl = System.getProperty(serviceUrlPropName);

      setServiceUrl(serviceUrl);

      super.afterPropertiesSet();
   }
}
