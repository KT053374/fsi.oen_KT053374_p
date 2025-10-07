package com.cerner.fsi.oen.config.generator;

public class NoTemplateFoundException extends IllegalArgumentException
{
   private static final long serialVersionUID = 4503892126010372677L;

   public NoTemplateFoundException()
   {
   }

   public NoTemplateFoundException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public NoTemplateFoundException(String s)
   {
      super(s);
   }

   public NoTemplateFoundException(Throwable cause)
   {
      super(cause);
   }
}
