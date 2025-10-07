package com.cerner.fsi.oen.script.compiler;

import java.util.Map;

import com.cerner.fsi.oen.script.ScriptExecutionException;
import com.cerner.fsi.oen.script.loader.ScriptReference;

public interface Script
{
   ScriptReference getRef();

   void run(Map<String, Object> parameters) throws ScriptExecutionException;

   void bindObjects(Map<String, Object> bindObjects);
}
