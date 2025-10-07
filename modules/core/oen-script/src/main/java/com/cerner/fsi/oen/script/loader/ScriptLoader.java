package com.cerner.fsi.oen.script.loader;

import java.util.Map;

import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.script.compiler.ScriptCompilationException;
import com.cerner.fsi.oen.script.shell.ScriptShell;

public interface ScriptLoader
{
   Script loadScript(String scriptName) throws ScriptLoadingException, ScriptCompilationException;

   Script loadScript(ScriptReference scriptReference) throws ScriptLoadingException, ScriptCompilationException;

   Script loadScript(String scriptName, ClassLoader classLoader) throws ScriptLoadingException, ScriptCompilationException;

   Script loadScript(ScriptReference scriptReference, ClassLoader classLoader) throws ScriptLoadingException,
         ScriptCompilationException;

   ScriptReference[] findScripts(String[] context) throws ScriptLoadingException;

   ScriptReference[] findScripts(String[] context, ClassLoader classLoader) throws ScriptLoadingException;

   ScriptShell getScriptShell();

   ScriptShell getScriptShell(ClassLoader classLoader);

   boolean isCached(String scriptName);

   boolean isCached(ScriptReference scriptReference);

   void clear();
   
   void clear(String[] context);

   void setEnvironmentObjects(Map<String, Object> environmentObjects);

   Map<String, Object> getEnvironmentObjects();
}
