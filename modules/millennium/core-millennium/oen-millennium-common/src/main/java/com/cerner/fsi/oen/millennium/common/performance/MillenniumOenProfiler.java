package com.cerner.fsi.oen.millennium.common.performance;

import com.cerner.fsi.oen.common.performance.BaseOenProfiler;
import com.cerner.fsi.oen.common.performance.OenTimer;
import com.cerner.system.instrument.measurement.MeasurementFactory;

public class MillenniumOenProfiler extends BaseOenProfiler
{
   public void init()
   {
      MeasurementFactory.getInstance();
   }

   public OenTimer doCreateTimer(String name)
   {
      return new MillenniumOenTimer(name);
   }
}
