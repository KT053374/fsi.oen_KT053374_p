package com.cerner.fsi.oen.config.defaults;

import java.io.IOException;
import java.util.Map;

import org.junit.Assert;

import org.junit.Test;


public class OenDefaultLaunchParametersTest
{
   private OenDefaultLaunchParameters launchParams = new OenDefaultLaunchParametersImpl();
   
   @Test
   public void testLoad() throws IOException
   {
      launchParams.load();
      
      Map<String, String> launchParamMap = launchParams.get();
      
      Assert.assertEquals("a", launchParamMap.get("param1"));
      Assert.assertEquals("b", launchParamMap.get("param2"));
      Assert.assertEquals("d", launchParamMap.get("param.with.dots1"));
      Assert.assertEquals("e", launchParamMap.get("param3"));
      Assert.assertEquals("f", launchParamMap.get("param4"));
      Assert.assertEquals("g", launchParamMap.get("param.with.dots2"));
      Assert.assertEquals("-Darg1=i -Darg2=iv -Darg3=iii -Darg4", launchParamMap.get("jvmargs"));
   }
}
