package com.cerner.fsi.oen.script.compiler;

import com.cerner.fsi.oen.script.ScriptException;

public final class ScriptCompilationException extends ScriptException
{
   private static final long serialVersionUID = -1389333124271792265L;

   public ScriptCompilationException()
   {
   }

   public ScriptCompilationException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public ScriptCompilationException(String message)
   {
      super(message);
   }

   public ScriptCompilationException(Throwable cause)
   {
      super(cause);
   }

}