package com.cerner.fsi.oen.script.loader;

import com.cerner.fsi.oen.script.ScriptException;

public class ScriptLoadingException extends ScriptException
{
   private static final long serialVersionUID = 4661598124715765396L;

   public ScriptLoadingException()
   {
   }

   public ScriptLoadingException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public ScriptLoadingException(String message)
   {
      super(message);
   }

   public ScriptLoadingException(Throwable cause)
   {
      super(cause);
   }

}