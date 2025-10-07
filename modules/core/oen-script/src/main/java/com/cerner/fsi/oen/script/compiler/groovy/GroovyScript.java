package com.cerner.fsi.oen.script.compiler.groovy;

import com.cerner.fsi.oen.script.compiler.BaseScript;
import com.cerner.fsi.oen.script.loader.ScriptReference;

public class GroovyScript extends BaseScript
{
   private final groovy.lang.Script groovyScript;

   public GroovyScript(ScriptReference scriptRef, groovy.lang.Script groovyScript)
   {
      super(scriptRef);
      this.groovyScript = groovyScript;
   }

   protected void doRun() throws Exception
   {
      groovyScript.run();
   }

   protected void bindObject(String name, Object value)
   {
      groovyScript.getBinding().setVariable(name, value);
   }

   protected void unbindObject(String name)
   {
      groovyScript.getBinding().getVariables().remove(name);
   }
}