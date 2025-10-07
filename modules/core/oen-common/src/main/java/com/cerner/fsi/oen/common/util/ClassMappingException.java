package com.cerner.fsi.oen.common.util;

public class ClassMappingException extends IllegalArgumentException
{
   private static final long serialVersionUID = -3909059795159825103L;

   public ClassMappingException()
   {
      super();
   }

   public ClassMappingException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public ClassMappingException(String s)
   {
      super(s);
   }

   public ClassMappingException(Throwable cause)
   {
      super(cause);
   }
}
