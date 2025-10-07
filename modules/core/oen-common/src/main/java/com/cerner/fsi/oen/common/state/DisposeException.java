
package com.cerner.fsi.oen.common.state;

public class DisposeException extends IllegalStateException
{
   private static final long serialVersionUID = 449859191104172252L;
   
   public DisposeException()
   {
      super();
   }

   public DisposeException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public DisposeException(String s)
   {
      super(s);
   }

   public DisposeException(Throwable cause)
   {
      super(cause);
   }
}
