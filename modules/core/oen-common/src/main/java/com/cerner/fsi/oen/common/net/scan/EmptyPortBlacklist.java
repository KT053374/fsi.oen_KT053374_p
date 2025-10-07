package com.cerner.fsi.oen.common.net.scan;

import com.cerner.fsi.oen.common.net.scan.PortBlacklist;

public class EmptyPortBlacklist implements PortBlacklist
{

   @Override
   public int[] getPortBlacklist()
   {
      return new int[0];
   }

}
