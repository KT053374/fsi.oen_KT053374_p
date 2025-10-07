package com.cerner.fsi.oen.script.loader;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.script.ScriptException;
import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.script.compiler.ScriptCompilationException;

public abstract class BaseScriptLoaderTest
{
   protected static final String TEST_SCRIPT_NAME = "test.gy";

   protected static final String TEST_OBJECT_PARAM_NAME = "testObject";

   protected static final String[] TEST_SCRIPT_CONTEXT = { "level1", "level2" };

   protected static final String[] TEST_SCRIPT_NAMES = { "test1.gy", "test2.gy" };

   protected ScriptLoader scriptLoader;

   protected TestObject testObject;

   @Before
   public void setUp()
   {
      testObject = new TestObject();
      scriptLoader.clear();
   }

   @Test(expected = ScriptLoadingException.class)
   public void testLoadNonexistantScript() throws ScriptException
   {
      scriptLoader.loadScript("nonexistant");
   }

   @Test
   public void testRunScript() throws ScriptException
   {
      Map<String, Object> parameters = new HashMap<String, Object>();
      parameters.put(TEST_OBJECT_PARAM_NAME, testObject);

      scriptLoader.loadScript(TEST_SCRIPT_NAME).run(parameters);

      Assert.assertEquals(1, testObject.count);
   }

   @Test
   public void testRunScriptFromCache() throws ScriptException
   {
      Map<String, Object> parameters = new HashMap<String, Object>();
      parameters.put(TEST_OBJECT_PARAM_NAME, testObject);

      scriptLoader.loadScript(TEST_SCRIPT_NAME).run(parameters);

      Assert.assertTrue(scriptLoader.isCached(TEST_SCRIPT_NAME));

      // Second execution should run the script from cache.
      scriptLoader.loadScript(TEST_SCRIPT_NAME).run(parameters);

      Assert.assertEquals(2, testObject.count);
   }

   @Test
   @Ignore
   public void testLoadScriptsWithContext() throws ScriptException
   {
      ScriptReference[] scriptRefs = scriptLoader.findScripts(TEST_SCRIPT_CONTEXT);
      Assert.assertNotNull(scriptRefs);
      Assert.assertEquals(TEST_SCRIPT_NAMES.length, scriptRefs.length);

      for (int i = 0; i < TEST_SCRIPT_NAMES.length; i++)
      {
         Assert.assertEquals(TEST_SCRIPT_NAMES[i], scriptRefs[i].scriptName);
         Assert.assertEquals(TEST_SCRIPT_CONTEXT, scriptRefs[i].context);
         Assert.assertNotNull(scriptRefs[i].scriptPath);
         Assert.assertTrue(scriptRefs[i].scriptPath.endsWith(TEST_SCRIPT_NAMES[i]));

         System.out.println("script path: " + scriptRefs[i].scriptPath);

         Script script = scriptLoader.loadScript(scriptRefs[0]);
         Assert.assertNotNull(script);
      }
   }

   @Test
   @Ignore
   public void testCacheScriptsWithContext() throws ScriptException
   {
      ScriptReference[] level1Scripts = scriptLoader.findScripts(new String[] { "level1" });
      loadScripts(level1Scripts);
      Assert.assertEquals(1, level1Scripts.length);
      Assert.assertEquals("test0.gy", level1Scripts[0].scriptName);
      Assert.assertTrue(scriptLoader.isCached(level1Scripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level1Scripts[0]));

      ScriptReference[] level2Scripts = scriptLoader.findScripts(new String[] { "level1", "level2" });
      loadScripts(level2Scripts);
      Assert.assertEquals(2, level2Scripts.length);
      Assert.assertEquals("test1.gy", level2Scripts[0].scriptName);
      Assert.assertEquals("test2.gy", level2Scripts[1].scriptName);
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[0]));
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[1].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[1]));

      ScriptReference[] level2bScripts = scriptLoader.findScripts(new String[] { "level1", "level2b" });
      loadScripts(level2bScripts);
      Assert.assertEquals(2, level2bScripts.length);
      Assert.assertEquals("test3.gy", level2bScripts[0].scriptName);
      Assert.assertEquals("test4.gy", level2bScripts[1].scriptName);
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[0]));
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[1].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[1]));

      ScriptReference[] level3Scripts = scriptLoader.findScripts(new String[] { "level1", "level2b", "level3" });
      loadScripts(level3Scripts);
      Assert.assertEquals("test5.gy", level3Scripts[0].scriptName);
      Assert.assertEquals("test6.gy", level3Scripts[1].scriptName);
      Assert.assertEquals(2, level3Scripts.length);
      Assert.assertTrue(scriptLoader.isCached(level3Scripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level3Scripts[0]));
      Assert.assertTrue(scriptLoader.isCached(level3Scripts[1].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level3Scripts[1]));

      scriptLoader.clear(new String[] { "level1", "level2b", null });
      
      Assert.assertTrue(scriptLoader.isCached(level1Scripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level1Scripts[0]));
      
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[0]));
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[1].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2Scripts[1]));
      
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[0]));
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[1].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level2bScripts[1]));
      
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[0].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[0]));
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[1].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[1]));

      scriptLoader.clear(new String[] { "level1", null });
      
      Assert.assertTrue(scriptLoader.isCached(level1Scripts[0].scriptName));
      Assert.assertTrue(scriptLoader.isCached(level1Scripts[0]));
      
      Assert.assertFalse(scriptLoader.isCached(level2Scripts[0].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level2Scripts[0]));
      Assert.assertFalse(scriptLoader.isCached(level2Scripts[1].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level2Scripts[1]));
      
      Assert.assertFalse(scriptLoader.isCached(level2bScripts[0].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level2bScripts[0]));
      Assert.assertFalse(scriptLoader.isCached(level2bScripts[1].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level2bScripts[1]));
      
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[0].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[0]));
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[1].scriptName));
      Assert.assertFalse(scriptLoader.isCached(level3Scripts[1]));
   }

   private void loadScripts(ScriptReference[] scriptRefs) throws ScriptLoadingException, ScriptCompilationException
   {
      for (ScriptReference scriptRef : scriptRefs)
      {
         scriptLoader.loadScript(scriptRef);
      }
   }

   @Autowired
   public void setScriptLoader(ScriptLoader scriptLoader)
   {
      this.scriptLoader = scriptLoader;
   }

   private static class TestObject
   {
      public int count;
   }
}
