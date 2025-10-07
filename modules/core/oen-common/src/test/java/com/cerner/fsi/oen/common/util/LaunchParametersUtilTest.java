package com.cerner.fsi.oen.common.util;

import org.junit.Assert;

import org.junit.Test;

import com.cerner.fsi.oen.common.util.LaunchParametersUtil;

public class LaunchParametersUtilTest
{
   @Test
   public void test()
   {
      String jvmargs = LaunchParametersUtil.mergeJvmArgs(
            "-Dcerner.boot.trace=on -Xms64m -XX:MaxPermSize=256M -Xmx256m -Xclasspath:c:\\blah;c:\\blah2 -XX:-UseParallelGC -Dtest -Dtest2=true",
            "-Xmx512m -XX:MaxPermSize=512M -Xms28m -Xclasspath:c:\\blah3 -XX:+UseParallelGC -Dcerner.boot.trace=off -Dtest3 -test4=true");

      Assert.assertEquals(
            "-Dcerner.boot.trace=off -Dtest -Dtest2=true -Dtest3 -XX:+UseParallelGC -XX:MaxPermSize=512M -Xclasspath:c:\\blah3 -Xms28m -Xmx512m -test4=true",
            jvmargs);
   }

}
