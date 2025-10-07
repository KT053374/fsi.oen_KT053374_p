package com.cerner.fsi.oen.work.jmx.impl;

import java.io.IOException;
import java.util.concurrent.Executor;

import javax.management.NotCompliantMBeanException;
import javax.management.StandardMBean;

import com.cerner.fsi.oen.work.WorkManagerExecutor;
import com.cerner.fsi.oen.work.WorkPool;
import com.cerner.fsi.oen.work.jmx.WorkPoolMBean;

public class WorkPoolMBeanFacade extends StandardMBean implements WorkPoolMBean
{
   private final WorkManagerExecutor workManagerExecutor;

   public WorkPoolMBeanFacade(WorkPool workPool) throws NotCompliantMBeanException
   {
      super(WorkPoolMBean.class);

      final Executor executor = workPool.getExecutor();
      if (!(executor instanceof WorkManagerExecutor))
      {
         throw new IllegalArgumentException(workPool.getName());
      }

      this.workManagerExecutor = (WorkManagerExecutor) executor;
   }

   public int getActiveCount()
   {
      return workManagerExecutor.getActiveCount();
   }

   public int getCorePoolSize()
   {
      return workManagerExecutor.getCorePoolSize();
   }

   public int getKeepAliveSeconds()
   {
      return workManagerExecutor.getKeepAliveSeconds();
   }

   public int getMaxPoolSize()
   {
      return workManagerExecutor.getMaxPoolSize();
   }

   public String getName()
   {
      return workManagerExecutor.getPoolName();
   }
   
   public String getDescription() throws IOException
   {
      return workManagerExecutor.getDescription();
   }
   
   public void setDescription(String description) throws IOException
   {
      workManagerExecutor.setDescription(description);
   }

   public int getPoolSize()
   {
      return workManagerExecutor.getPoolSize();
   }

   public boolean isRestricted()
   {
      return workManagerExecutor.isRestricted();
   }

   public boolean isRunning()
   {
      return workManagerExecutor.isRunning();
   }

   public void setCorePoolSize(int corePoolSize)
   {
      workManagerExecutor.setCorePoolSize(corePoolSize);
   }

   public void setKeepAliveSeconds(int keepAliveSeconds)
   {
      workManagerExecutor.setKeepAliveSeconds(keepAliveSeconds);
   }

   public void setMaxPoolSize(int maxPoolSize)
   {
      workManagerExecutor.setMaxPoolSize(maxPoolSize);
   }

   public void setQueueCapacity(int queueCapacity)
   {
      workManagerExecutor.setQueueCapacity(queueCapacity);
   }
}
