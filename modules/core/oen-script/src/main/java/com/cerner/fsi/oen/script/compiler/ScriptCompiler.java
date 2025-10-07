package com.cerner.fsi.oen.script.compiler;

import com.cerner.fsi.oen.script.loader.ScriptReference;
import com.cerner.fsi.oen.script.shell.ScriptShell;

public interface ScriptCompiler
{
   Script compileScript(ScriptReference scriptRef, String script) throws ScriptCompilationException;

   ScriptShell createShell();

   void setClassLoader(ClassLoader classLoader);
}
