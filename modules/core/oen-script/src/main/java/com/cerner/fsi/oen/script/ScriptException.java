package com.cerner.fsi.oen.script;

public abstract class ScriptException extends Exception
{
   private static final long serialVersionUID = 8863686826554652522L;

   public ScriptException()
   {
   }

   public ScriptException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public ScriptException(String message)
   {
      super(message);
   }

   public ScriptException(Throwable cause)
   {
      super(cause);
   }
}