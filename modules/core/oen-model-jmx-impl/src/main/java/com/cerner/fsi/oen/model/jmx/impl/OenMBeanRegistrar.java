package com.cerner.fsi.oen.model.jmx.impl;

import javax.management.JMException;
import javax.management.ObjectName;

import com.cerner.fsi.oen.common.jmx.NameableMBean;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.work.WorkPool;

public interface OenMBeanRegistrar
{
   void registerComserverMBean(OenContext context) throws JMException;

   void unregisterComserverMBean(String name) throws JMException;

   void registerComChannelMBean(ComChannel comChannel) throws JMException;

   void unregisterComChannelMBean(String name) throws JMException;

   void registerEndpointMBean(Endpoint endpoint) throws JMException;

   void unregisterEndpointMBean(String name) throws JMException;

   void registerStepMBean(Step step) throws JMException;

   void unregisterStepMBean(String name) throws JMException;

   void registerWorkPoolMBean(WorkPool pool) throws JMException;

   void unregisterWorkPoolMBean(String name) throws JMException;

   void clear();

   ObjectName getObjectName(Class<? extends Nameable> nameableClass, String name);

   <M extends NameableMBean> M getRegisteredMBean(Class<M> nameableMBeanClass, ObjectName objectName);
}
