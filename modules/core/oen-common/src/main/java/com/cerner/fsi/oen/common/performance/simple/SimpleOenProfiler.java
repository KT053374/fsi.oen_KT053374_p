package com.cerner.fsi.oen.common.performance.simple;

import com.cerner.fsi.oen.common.performance.BaseOenProfiler;
import com.cerner.fsi.oen.common.performance.OenTimer;

public class SimpleOenProfiler extends BaseOenProfiler
{
   public OenTimer doCreateTimer(String name)
   {
      return new SimpleOenTimer(name);
   }
}
