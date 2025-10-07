package com.cerner.fsi.oen.http.util;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Assert;

import org.junit.Test;

public class VariablePathParserTest
{
   @Test
   public void testStaticPath()
   {     
      VariablePathParser parser = new VariablePathParser("/erx/medhistory/");

      Assert.assertEquals(0, parser.getPathParameters().size());

      Assert.assertEquals("/erx/medhistory/", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();
      Matcher matcher;

      matcher = Pattern.compile(pathPattern).matcher("/erx/medhistory/");
      Assert.assertTrue(matcher.matches());

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/erx/medhistory");
      Assert.assertTrue(matcher.matches());

      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("//erx/medhistory/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/erx/medhistory//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//erx/medhistory//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/erx/medhistory/otherliteral/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral//erx/medhistory/");
      Assert.assertFalse(matcher.matches());
      
      parser = new VariablePathParser("/erx/medhistory");
      Assert.assertEquals(0, parser.getPathParameters().size());

      Assert.assertEquals("/erx/medhistory", parser.getWildcardMapping());
      
      pathPattern = parser.getPathPattern();

      matcher = Pattern.compile(pathPattern).matcher("/erx/medhistory/");
      Assert.assertTrue(matcher.matches());

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/erx/medhistory");
      Assert.assertTrue(matcher.matches());
      
   }
 
   @Test
   public void testLiteralOnlyPath()
   {
      VariablePathParser parser = new VariablePathParser("/literal/");

      Assert.assertEquals(0, parser.getPathParameters().size());

      Assert.assertEquals("/literal/", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();
      Matcher matcher;

      matcher = Pattern.compile(pathPattern).matcher("/literal/");
      Assert.assertTrue(matcher.matches());

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/literal");
      Assert.assertTrue(matcher.matches());

      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("//literal/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal/otherliteral/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral/literal/");
      Assert.assertFalse(matcher.matches());
      
      parser = new VariablePathParser("/literal");
      Assert.assertEquals(0, parser.getPathParameters().size());

      Assert.assertEquals("/literal", parser.getWildcardMapping());
      
      pathPattern = parser.getPathPattern();

      matcher = Pattern.compile(pathPattern).matcher("/literal/");
      Assert.assertTrue(matcher.matches());

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/literal");
      Assert.assertTrue(matcher.matches());
   }

   @Test
   public void testLiteralFollowedBySingleVariablePath()
   {
      VariablePathParser parser = new VariablePathParser("/literal/:var1/");

      Assert.assertEquals(1, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));

      Assert.assertEquals("/literal/*", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();
      Matcher matcher;

      matcher = Pattern.compile(pathPattern).matcher("/literal/val1/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));

      matcher = Pattern.compile(pathPattern).matcher("/literal//");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      
      matcher = Pattern.compile(pathPattern).matcher("/literal/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal/val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal//val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal//val1//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal/val1//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal//val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral/val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal/literal/val1/");
      Assert.assertFalse(matcher.matches());
   }

   @Test
   public void testSingleVariableOnlyPath()
   {
      VariablePathParser parser = new VariablePathParser("/:var1/");

      Assert.assertEquals(1, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));

      Assert.assertEquals("/*", parser.getWildcardMapping());

      String pathPattern;
      Matcher matcher;

      pathPattern = parser.getPathPattern();
      matcher = Pattern.compile(pathPattern).matcher("/val1/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));

      // Matches without trailing /
      pathPattern = parser.getPathPattern();
      matcher = Pattern.compile(pathPattern).matcher("/val1");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));

      matcher = Pattern.compile(pathPattern).matcher("/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));

      matcher = Pattern.compile(pathPattern).matcher("//");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("val1");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal");
      Assert.assertFalse(matcher.matches());
   }

   @Test
   public void testLiteralFollowedByMultipleVariablePath()
   {
      VariablePathParser parser = new VariablePathParser("/literal/:var1/:var2");

      Assert.assertEquals(2, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));
      Assert.assertEquals("var2", parser.getPathParameters().get(1));

      Assert.assertEquals("/literal/*", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();
      Matcher matcher;

      matcher = Pattern.compile(pathPattern).matcher("/literal/val1/val2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1/val2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));

      // Matches only one variable. (Empty string returned for second variable)
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("/literal/val1");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("/literal/val1//");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("/literal//");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      
      matcher = Pattern.compile(pathPattern).matcher("/literal///");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1///");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal/val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal//val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal//val1//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal//val1//val2//");
      Assert.assertFalse(matcher.matches());      
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral/val1/val2");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal/val1/val2/val3/");
      Assert.assertFalse(matcher.matches());
   }

   @Test
   public void testMultipleLiteralFollowedByMultipleVariablePath()
   {
      VariablePathParser parser = new VariablePathParser("/literal1/literal2/:var1/:var2/:var3/");
      
      Assert.assertEquals(3, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));
      Assert.assertEquals("var2", parser.getPathParameters().get(1));
      Assert.assertEquals("var3", parser.getPathParameters().get(2));
      
      Assert.assertEquals("/literal1/literal2/*", parser.getWildcardMapping());
      
      String pathPattern = parser.getPathPattern();
      Matcher matcher;

      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/val1/val2/val3/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("val3", matcher.group(3));

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/val1/val2/val3");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("val3", matcher.group(3));      
      
      // Matches only two variable. (Empty string returned for third variable)
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/val1/val2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));
      
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/val1/val2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));

      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/val1//");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));
      
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2//");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));

      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2///");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));

      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2////");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal1/literal2/val1");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("//literal2/val1/val2/val3");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal1//val1/val2/val3");
      Assert.assertFalse(matcher.matches());
   }
   
   @Test
   public void testMultipleInterlevingLiteralAndVariablePath()
   {
      VariablePathParser parser = new VariablePathParser("/literal1/:var1/literal2/:var2");

      Assert.assertEquals(2, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));
      Assert.assertEquals("var2", parser.getPathParameters().get(1));

      Assert.assertEquals("/literal1/*", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();
      Matcher matcher;

      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1/literal2/val2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));

      // Matches without trailing /
      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1/literal2/val2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));

      // Matches only one variable. (Empty string returned for second variable)
      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1/literal2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("/literal1//literal2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      
      matcher = Pattern.compile(pathPattern).matcher("/literal1//literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1///");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/otherliteral/val1/literal2/val2/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/literal1/val1/otherliteral/val2/");
      Assert.assertFalse(matcher.matches());
   }
   
   @Test
   public void testMultipleInterlevingLiteralAndVariablePathWithStartingEndingParam()
   {      
      VariablePathParser parser = new VariablePathParser("/:var1/literal1/literal2/:var2");

      Assert.assertEquals(2, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));
      Assert.assertEquals("var2", parser.getPathParameters().get(1));

      Assert.assertEquals("/*", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();

      Matcher matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/literal2/val2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/literal2/val2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/literal2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("//literal1/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));

      matcher = Pattern.compile(pathPattern).matcher("//literal1/literal2/val2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1///");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1//literal2/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1///val2");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1//literal2/val2");
      Assert.assertFalse(matcher.matches());
   }
   
   @Test
   public void testMultipleInterlevingLiteralAndVariablePathWithStartingParam()
   {            
      VariablePathParser parser = new VariablePathParser("/:var1/literal1/literal2");
      
      Assert.assertEquals(1, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));

      Assert.assertEquals("/*", parser.getWildcardMapping());
      
      String pathPattern = parser.getPathPattern();

      Matcher matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/literal2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));

      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));

      matcher = Pattern.compile(pathPattern).matcher("//literal1/literal2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      
      matcher = Pattern.compile(pathPattern).matcher("//literal1/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1//literal2/");
      Assert.assertFalse(matcher.matches());      
      matcher = Pattern.compile(pathPattern).matcher("/val1//literal2");
      Assert.assertFalse(matcher.matches());   
   }
   
   @Test
   public void testMultipleInterlevingLiteralAndVariablePathWithStartingParamAndMultipleMiddleParams()
   {             
      VariablePathParser parser = new VariablePathParser("/:var1/literal1/:var2/:var3/literal2");
      
      Assert.assertEquals(3, parser.getPathParameters().size());
      Assert.assertEquals("var1", parser.getPathParameters().get(0));
      Assert.assertEquals("var2", parser.getPathParameters().get(1));
      Assert.assertEquals("var3", parser.getPathParameters().get(2));
      
      Assert.assertEquals("/*", parser.getWildcardMapping());

      String pathPattern = parser.getPathPattern();
      
      Matcher matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/val2/val3/literal2/");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("val3", matcher.group(3));

      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/val2/val3/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("val3", matcher.group(3));

      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1//val3/literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("val3", matcher.group(3));
      
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/val2//literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("val2", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));
      
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1///literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("val1", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));

      matcher = Pattern.compile(pathPattern).matcher("//literal1///literal2");
      Assert.assertTrue(matcher.matches());
      Assert.assertEquals("", matcher.group(1));
      Assert.assertEquals("", matcher.group(2));
      Assert.assertEquals("", matcher.group(3));
      
      // Does not match
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/val2/val3//");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/val2/val3/");
      Assert.assertFalse(matcher.matches());
      matcher = Pattern.compile(pathPattern).matcher("/val1/literal1/val2/val3");
      Assert.assertFalse(matcher.matches());
   }
}
