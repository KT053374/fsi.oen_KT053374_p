package com.cerner.fsi.oen.work;

import java.util.concurrent.Executor;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

public class WorkManagerExecutor implements Executor
{
   private final ThreadPoolTaskExecutor executor;

   private final String name;

   private String description;

   private final boolean isRestricted;

   private boolean isRunning;

   public WorkManagerExecutor(WorkPoolDescriptor p)
   {
      name = p.getName();
      isRestricted = p.isRestricted();
      
      executor = new ThreadPoolTaskExecutor();
      executor.setThreadGroupName("pool-" + name);
      executor.setThreadNamePrefix(name + "-");
      executor.setDaemon(true);
      executor.setWaitForTasksToCompleteOnShutdown(true);

      if (p.getCorePoolSize() != null)
         executor.setCorePoolSize(p.getCorePoolSize());
      else
         executor.setCorePoolSize(0);

      if (p.getMaxPoolSize() != null)
         executor.setMaxPoolSize(p.getMaxPoolSize());

      if (p.getKeepAliveSeconds() != null && p.getKeepAliveSeconds() > 0)
         executor.setKeepAliveSeconds(p.getKeepAliveSeconds());

      if (p.getQueueCapacity() != null)
         executor.setQueueCapacity(p.getQueueCapacity());
      else
         executor.setQueueCapacity(0);

      executor.setAllowCoreThreadTimeOut(true);
   }

   public void startup()
   {
      isRunning = true;
      executor.initialize();
   }

   public void shutdown()
   {
      executor.shutdown();
      isRunning = false;
   }

   public void execute(Work command)
   {
      executor.execute(command);
   }

   public void execute(Runnable command)
   {
      executor.execute(command);
   }

   public String getPoolName()
   {
      return name;
   }

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public int getCorePoolSize()
   {
      return executor.getCorePoolSize();
   }

   public void setCorePoolSize(int corePoolSize)
   {
      executor.setCorePoolSize(corePoolSize);
   }

   public int getKeepAliveSeconds()
   {
      return executor.getKeepAliveSeconds();
   }

   public void setKeepAliveSeconds(int keepAliveSeconds)
   {
      executor.setKeepAliveSeconds(keepAliveSeconds);
   }

   public int getMaxPoolSize()
   {
      return executor.getMaxPoolSize();
   }

   public void setMaxPoolSize(int maxPoolSize)
   {
      executor.setMaxPoolSize(maxPoolSize);
   }

   public void setQueueCapacity(int queueCapacity)
   {
      executor.setQueueCapacity(queueCapacity);
   }

   public boolean isRestricted()
   {
      return isRestricted;
   }

   public int getPoolSize()
   {
      return executor.getPoolSize();
   }

   public int getActiveCount()
   {
      return executor.getActiveCount();
   }

   public boolean isRunning()
   {
      return isRunning;
   }
}
