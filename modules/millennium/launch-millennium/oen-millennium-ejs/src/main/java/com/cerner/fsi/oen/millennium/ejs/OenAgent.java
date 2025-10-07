package com.cerner.fsi.oen.millennium.ejs;

import java.util.Map;

import com.cerner.system.enterprise.agent.Agent;

public class OenAgent extends Agent
{
   private volatile boolean started;

   private final Object lock = new Object();

   @SuppressWarnings("unchecked")
   @Override
   public void start(@SuppressWarnings("rawtypes") final Map ejsProperties)
   {
      boolean started;

      synchronized (lock)
      {
         started = this.started;

         if (started)
         {
            return;
         }

         this.started = true;
      }

      OenEjs ejs = OenEjs.getInstance();

      if (!started && !ejs.isTerminated())
      {
         try
         {
            ejs.registerEjsAgent(this);
            ejs.start(ejsProperties);
         }
         catch (RuntimeException e)
         {
            e.printStackTrace();
            terminate();

            Runtime.getRuntime().exit(1);
            return;
         }
      }
   }

   @Override
   public void terminate()
   {
      if (started)
      {
         OenEjs.getInstance().terminate();
      }

      synchronized (lock)
      {
         started = false;
         lock.notifyAll();
      }
   }

   @Override
   public void waitfor() throws InterruptedException
   {
      while (started)
      {
         synchronized (lock)
         {
            lock.wait(5000);
         }
      }
   }

}
