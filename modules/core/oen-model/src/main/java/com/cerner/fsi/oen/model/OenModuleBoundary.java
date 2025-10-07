package com.cerner.fsi.oen.model;

import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.util.concurrent.Callable;

import javax.security.auth.Subject;
import javax.security.auth.login.LoginContext;

import com.cerner.fsi.oen.common.context.OenGlobalContext;

public class OenModuleBoundary
{
   public static <V> V execute(final Callable<V> call, final ClassLoader classLoader) throws Exception
   {
      if (classLoader == null)
      {
         return call.call();
      }

      Thread currentThread = Thread.currentThread();
      ClassLoader savedClassLoader = currentThread.getContextClassLoader();
      currentThread.setContextClassLoader(classLoader);
      try
      {
         LoginContext loginContext = OenGlobalContext.get().getObject(LoginContext.class, "oenLoginContext");
         Subject subject = loginContext != null ? loginContext.getSubject() : null;
         if (subject != null)
         {
            try
            {
               return (V) Subject.doAs(subject, new PrivilegedExceptionAction<V>()
               {
                  public V run() throws Exception
                  {
                     return call.call();
                  };
               });
            }
            catch (PrivilegedActionException e)
            {
               throw extractException(e);
            }
         }
         else
         {
            return call.call();
         }
      }
      finally
      {
         currentThread.setContextClassLoader(savedClassLoader);
      }
   }

   private static Exception extractException(PrivilegedActionException e)
   {
      Throwable cause = e.getCause();
      if (cause != null && cause instanceof Exception)
      {
         if (cause instanceof Exception)
         {
            return (Exception) cause;
         }
         else
         {
            return new RuntimeException(cause);
         }
      }
      else
      {
         return e;
      }
   }
}
