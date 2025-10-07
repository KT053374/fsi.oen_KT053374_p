package com.cerner.fsi.oen.script.shell;

import java.util.Map;

import com.cerner.fsi.oen.script.ScriptExecutionException;

public interface ScriptShell
{
   Object evaluate(String eval, Map<String, Object> parameters) throws ScriptExecutionException;

   void setEnvironmentObjects(Map<String, Object> environmentObjects);
}
