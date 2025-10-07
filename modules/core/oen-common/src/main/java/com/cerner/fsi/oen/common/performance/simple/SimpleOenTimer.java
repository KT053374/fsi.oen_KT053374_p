package com.cerner.fsi.oen.common.performance.simple;

import org.springframework.util.StopWatch;

import com.cerner.fsi.oen.common.performance.OenTimer;

public class SimpleOenTimer implements OenTimer
{
   private final StopWatch stopWatch;
   
   public SimpleOenTimer(String name)
   {
      this.stopWatch = new StopWatch(name);      
   }
   
   public void start()
   {
      stopWatch.start();
   }
   
   public void stop()
   {
      stopWatch.stop();
   }
   
   public String toString()
   {
      return stopWatch.shortSummary();
   }
}
