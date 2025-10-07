package com.cerner.fsi.oen.script;

public class ScriptExecutionException extends ScriptException
{
   private static final long serialVersionUID = -8634689478799367326L;

   public ScriptExecutionException()
   {
   }

   public ScriptExecutionException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public ScriptExecutionException(String message)
   {
      super(message);
   }

   public ScriptExecutionException(Throwable cause)
   {
      super(cause);
   }

}
