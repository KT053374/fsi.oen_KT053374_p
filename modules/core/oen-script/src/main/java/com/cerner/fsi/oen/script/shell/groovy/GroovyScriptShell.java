package com.cerner.fsi.oen.script.shell.groovy;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import groovy.lang.Script;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.script.shell.BaseScriptShell;

public class GroovyScriptShell extends BaseScriptShell
{
   private static final int DEFAULT_CAPACITY = 36;

   private static Map<String, Script> scriptCache = Collections.synchronizedMap(new HashMap<String, Script>(DEFAULT_CAPACITY));

   public GroovyScriptShell()
   {
   }

   @Override
   protected Object doEvaluate(String eval, Map<String, Object> parameters)
   {
      Map<String, Object> bindingMap = new HashMap<String, Object>(environmentObjects);
      bindingMap.putAll(parameters);

      Binding binding = new Binding(bindingMap);

      Script script;

      synchronized (scriptCache)
      {
         script = scriptCache.get(eval);
         if (script == null)
         {
            GroovyShell shell = new GroovyShell();
            script = shell.parse(eval);
            scriptCache.put(eval, script);
         }
      }

      synchronized (script)
      {
         script.setBinding(binding);
         return script.run();
      }
   }

}
