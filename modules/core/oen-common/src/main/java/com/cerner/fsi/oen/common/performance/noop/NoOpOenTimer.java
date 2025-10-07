package com.cerner.fsi.oen.common.performance.noop;

import com.cerner.fsi.oen.common.performance.OenTimer;

public class NoOpOenTimer implements OenTimer
{
   private final String name;
   
   public NoOpOenTimer(String name)
   {
      this.name = name;
   }
   
   public void start()
   {
   }
   
   public void stop()
   {
   }
   
   public String toString()
   {
      return "timer-" + name + "-no-op";
   }
}
