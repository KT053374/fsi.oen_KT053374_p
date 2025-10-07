package com.cerner.fsi.oen.script.compiler;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.script.i18n.OenScriptI18n;
import com.cerner.fsi.oen.script.loader.ScriptReference;
import com.cerner.fsi.oen.script.shell.ScriptShell;

public abstract class BaseScriptCompiler implements ScriptCompiler
{
   protected static final Logger log = LoggerFactory.getLogger(ScriptCompiler.class);

   protected ClassLoader classLoader;

   public BaseScriptCompiler()
   {
   }

   public Script compileScript(ScriptReference scriptRef, String script) throws ScriptCompilationException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenScriptI18n.get("oen.script.compiler.compiling_script", scriptRef.getScriptName(),
               Arrays.toString(scriptRef.getContext()), scriptRef.getScriptPath(), script));
      }

      final Script compiledScript;
      try
      {
         compiledScript = doCompileScript(scriptRef, script);
      }
      catch (Exception e)
      {
         throw new ScriptCompilationException(OenScriptI18n.get("oen.script.compiler.err.compile_error", scriptRef.getScriptName(),
               Arrays.toString(scriptRef.getContext()), scriptRef.getScriptPath()), e);
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenScriptI18n.get("oen.script.compiler.compiling_script.success", scriptRef.getScriptName()));
      }

      return compiledScript;
   }

   protected abstract Script doCompileScript(ScriptReference scriptRef, String script) throws Exception;

   public ScriptShell createShell()
   {
      ScriptShell scriptShell = doCreateShell();

      return scriptShell;
   }

   protected abstract ScriptShell doCreateShell();

   public ClassLoader getClassLoader()
   {
      if (classLoader == null)
      {
         classLoader = getClass().getClassLoader();
      }

      return classLoader;
   }

   public void setClassLoader(ClassLoader classLoader)
   {
      this.classLoader = classLoader;
   }
}
