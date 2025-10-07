package com.cerner.fsi.oen.common.performance.noop;

import com.cerner.fsi.oen.common.performance.BaseOenProfiler;
import com.cerner.fsi.oen.common.performance.OenTimer;

public class NoOpOenProfiler extends BaseOenProfiler
{
   public OenTimer doCreateTimer(String name)
   {
      return new NoOpOenTimer(name);
   }
}
