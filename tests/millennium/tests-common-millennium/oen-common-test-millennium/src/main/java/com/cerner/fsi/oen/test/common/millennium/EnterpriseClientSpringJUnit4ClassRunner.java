package com.cerner.fsi.oen.test.common.millennium;

/**
 * @author [System Integration]
 *
 */

import static org.junit.Assert.assertNotNull;

import java.security.PrivilegedAction;

import javax.security.auth.Subject;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;

import org.junit.runner.notification.RunNotifier;
import org.junit.runners.model.InitializationError;
import org.junit.runners.model.Statement;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.junit.madhatter.enterprise.jaas.EnterpriseLoginCallbackHandler;
import com.cerner.junit.madhatter.enterprise.jaas.EnterpriseLoginConfiguration;

public class EnterpriseClientSpringJUnit4ClassRunner extends SpringJUnit4ClassRunner
{
   public EnterpriseClientSpringJUnit4ClassRunner(Class<?> clazz) throws InitializationError
   {
      super(clazz);
   }

   @Override
   protected Statement classBlock(RunNotifier notifier)
   {
      final Statement statementNeedingPriviledges = super.classBlock(notifier);

      return new Statement()
      {
         @Override
         public void evaluate() throws Throwable
         {
            Subject.doAs(getSubject(), new PrivilegedAction<Void>()
            {
               @Override
               public Void run()
               {
                  try
                  {
                     statementNeedingPriviledges.evaluate();
                  }
                  catch (Throwable e)
                  {
                     throw new RuntimeException(e);
                  }
                  return null;
               }
            });
         }
      };
   }

   protected CallbackHandler getCallbackHandler()
   {
      return new EnterpriseLoginCallbackHandler(getClass().getClassLoader());
   }

   protected Configuration getConfiguration()
   {
      return new EnterpriseLoginConfiguration(getClass().getClassLoader());
   }

   protected Subject getSubject()
   {
      Configuration configuration = getConfiguration();
      assertNotNull("Must supply JAAS configuration.", configuration);

      CallbackHandler handler = getCallbackHandler();
      assertNotNull("Must supply JAAS callback handler.", handler);

      try
      {
         LoginContext ctx = new LoginContext(getName(), null, handler, configuration);
         ctx.login();
         return ctx.getSubject();
      }
      catch (LoginException e)
      {
         throw new RuntimeException(e);
      }
   }
}
