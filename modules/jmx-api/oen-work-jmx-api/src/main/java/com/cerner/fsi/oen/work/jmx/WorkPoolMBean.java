package com.cerner.fsi.oen.work.jmx;

import com.cerner.fsi.oen.common.jmx.NameableMBean;

public interface WorkPoolMBean extends NameableMBean
{
   int getCorePoolSize();

   void setCorePoolSize(int corePoolSize);

   int getKeepAliveSeconds();

   void setKeepAliveSeconds(int keepAliveSeconds);

   int getMaxPoolSize();

   void setMaxPoolSize(int maxPoolSize);

   void setQueueCapacity(int queueCapacity);

   boolean isRestricted();

   int getPoolSize();

   int getActiveCount();

   boolean isRunning();
}
