package com.cerner.fsi.oen.script.compiler.groovy;

import groovy.lang.GroovyClassLoader;

import com.cerner.fsi.oen.script.compiler.BaseScriptCompiler;
import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.script.loader.ScriptReference;
import com.cerner.fsi.oen.script.shell.ScriptShell;
import com.cerner.fsi.oen.script.shell.groovy.GroovyScriptShell;

public class GroovyScriptCompiler extends BaseScriptCompiler
{
   private GroovyClassLoader gcl;

   public GroovyScriptCompiler()
   {
   }

   protected Script doCompileScript(ScriptReference scriptRef, String script) throws Exception
   {
      final GroovyClassLoader gcl = getGroovyClassLoader();

      Object groovyObj = gcl.parseClass(script).newInstance();
      
      if (!(groovyObj instanceof groovy.lang.Script))
      {
         throw new IllegalStateException();
      }

      groovy.lang.Script groovyScript = (groovy.lang.Script) groovyObj;

      return new GroovyScript(scriptRef, groovyScript);
   }

   protected ScriptShell doCreateShell()
   {
      return new GroovyScriptShell();
   }

   private GroovyClassLoader getGroovyClassLoader()
   {
      if (gcl == null)
      {
         gcl = new GroovyClassLoader(getClassLoader());
      }

      return gcl;
   }
}
