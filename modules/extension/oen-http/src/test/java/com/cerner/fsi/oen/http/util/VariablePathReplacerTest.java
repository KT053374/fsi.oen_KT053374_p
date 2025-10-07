package com.cerner.fsi.oen.http.util;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import org.junit.Test;

public class VariablePathReplacerTest
{
   @Test
   public void testLiteralOnlyPath()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/literal/");

      Map<String, String> params = new HashMap<String, String>();
      Assert.assertEquals("/literal/", replacer.replacePathVariables(params));
   }

   @Test
   public void testLiteralFollowedBySingleVariablePath()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/literal/:var1/");

      Map<String, String> params = new HashMap<String, String>();
      params.put("var1", "val1");
      Assert.assertEquals("/literal/val1/", replacer.replacePathVariables(params));
   }
   
   @Test
   public void testSingleVariableOnlyPath()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/:var1/");

      Map<String, String> params = new HashMap<String, String>();
      params.put("var1", "val1");
      Assert.assertEquals("/val1/", replacer.replacePathVariables(params));
   }

   @Test
   public void testSingleInlineVariableOnlyPath()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/test[:var1]test/");

      Map<String, String> params = new HashMap<String, String>();
      params.put("var1", "val1");
      Assert.assertEquals("/testval1test/", replacer.replacePathVariables(params));
   }

   @Test
   public void testLiteralFollowedByMultipleVariablePath()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/literal/:var1/:var2/");

      Map<String, String> params = new HashMap<String, String>();
      params.put("var1", "val1");
      params.put("var2", "val2");
      Assert.assertEquals("/literal/val1/val2/", replacer.replacePathVariables(params));

      params = new HashMap<String, String>();
      params.put("var1", "val1");
      Assert.assertEquals("/literal/val1/", replacer.replacePathVariables(params));

      params = new HashMap<String, String>();
      params.put("var2", "val2");
      Assert.assertEquals("/literal/val2/", replacer.replacePathVariables(params));
   }

   @Test
   public void testMultipleInterlevingLiteralAndVariablePath()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/literal1/:var1/literal2/:var2/");

      Map<String, String> params = new HashMap<String, String>();
      params.put("var1", "val1");
      params.put("var2", "val2");
      Assert.assertEquals("/literal1/val1/literal2/val2/", replacer.replacePathVariables(params));

      params = new HashMap<String, String>();
      params.put("var1", "val1");
      Assert.assertEquals("/literal1/val1/literal2/", replacer.replacePathVariables(params));

      params = new HashMap<String, String>();
      params.put("var2", "val2");
      Assert.assertEquals("/literal1/literal2/val2/", replacer.replacePathVariables(params));
   }
   
   @Test
   public void testDoNotReplace()
   {
      VariablePathReplacer replacer = new VariablePathReplacer("/:var1/:var2/test[:var3]test/");

      Map<String, String> params = new HashMap<String, String>();
      Assert.assertEquals("/testtest/", replacer.replacePathVariables(params));
   }

}
