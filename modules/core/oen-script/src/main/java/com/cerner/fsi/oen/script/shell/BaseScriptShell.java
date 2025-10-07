package com.cerner.fsi.oen.script.shell;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.script.BaseScriptExecutionEnvironment;
import com.cerner.fsi.oen.script.ScriptExecutionException;

public abstract class BaseScriptShell extends BaseScriptExecutionEnvironment implements ScriptShell
{
   private static final Logger log = LoggerFactory.getLogger(ScriptShell.class);

   public BaseScriptShell()
   {
   }

   public Object evaluate(String eval, Map<String, Object> parameters) throws ScriptExecutionException
   {
      try
      {
         return doEvaluate(eval, parameters);
      }
      catch (Exception e)
      {
         throw new ScriptExecutionException(e);
      }
   }

   protected abstract Object doEvaluate(String eval, Map<String, Object> parameters) throws Exception;
}
