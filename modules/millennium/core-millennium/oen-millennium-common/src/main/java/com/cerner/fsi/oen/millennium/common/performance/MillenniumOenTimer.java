package com.cerner.fsi.oen.millennium.common.performance;

import com.cerner.fsi.oen.common.performance.OenTimer;
import com.cerner.system.instrument.measurement.Measurement;
import com.cerner.system.instrument.measurement.MeasurementFactory;

public class MillenniumOenTimer implements OenTimer
{
   private final Measurement measurement;
   
   public MillenniumOenTimer(String name)
   {
      measurement = MeasurementFactory.getInstance().newMeasurement(name);      
   }
   
   public void start()
   {
      measurement.start();
   }
   
   public void stop()
   {
      measurement.stop();
   }
   
   public String toString()
   {
      return measurement.toString();
   }
}
