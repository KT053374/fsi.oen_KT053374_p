package com.cerner.fsi.oen.work.jmx;

import java.io.IOException;

import javax.management.JMException;

public interface WorkManagerMBean
{
   void createWorkPool(String name, int corePoolSize, int maxPoolSize, int keepAliveSeconds, int queueCapacity) throws JMException, IOException;
}
