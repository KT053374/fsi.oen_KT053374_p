package com.cerner.fsi.oen.model.message.payload;

public class UnsupportedTypeConversionException extends Exception
{
   private static final long serialVersionUID = 7830686489860702595L;

   public UnsupportedTypeConversionException()
   {
   }

   public UnsupportedTypeConversionException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public UnsupportedTypeConversionException(String message)
   {
      super(message);
   }

   public UnsupportedTypeConversionException(Throwable cause)
   {
      super(cause);
   }
}
