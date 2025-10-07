package com.cerner.fsi.oen.common.jmx.spring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jmx.export.MBeanExporter;

public abstract class OenServerMBeanExporter extends MBeanExporter
{
   public static final long STOPPING_WAIT_TIME = 60000;
   
   private static final Logger log = LoggerFactory.getLogger(OenServerMBeanExporter.class);
   
   private boolean autoLoad;

   private boolean autoStart;

   public void afterPropertiesSet()
   {
      super.afterPropertiesSet();
      
      try
      {
         if (autoLoad)
         {
            doAutoLoad();
         }
         
         if (autoStart)
         {
            doAutoStart();
         }
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }
   }

   public void destroy()
   {
      try
      {
         doDestroy();
      }
      catch (Throwable e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }
      
      super.destroy();
   }
   
   protected abstract void doAutoLoad() throws Exception;
   
   protected abstract void doAutoStart() throws Exception;
   
   protected abstract void doDestroy() throws Exception;

   public void setAutoLoad(boolean autoLoad)
   {
      this.autoLoad = autoLoad;
   }

   public void setAutoStart(boolean autoStart)
   {
      this.autoStart = autoStart;
   }
}
