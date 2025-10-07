package com.cerner.fsi.oen.osgi.compat.jaas;

import java.util.HashMap;
import java.util.Map;

import javax.security.auth.Subject;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.login.LoginException;
import javax.security.auth.spi.LoginModule;

import org.osgi.framework.Bundle;

public class LoginModuleOsgiCompatibilityWrapper implements LoginModule
{
   public static final String PROPERTY_MODULE = "com.cerner.oen.jaas.module";

   public static final String PROPERTY_BUNDLE = "com.cerner.oen.jaas.bundle";

   private volatile LoginModule target;

   /*
    * (non-Javadoc)
    * 
    * @see javax.security.auth.spi.LoginModule#initialize(javax.security.auth.Subject, javax.security.auth.callback.CallbackHandler,
    * java.util.Map, java.util.Map)
    */
   public void initialize(Subject subject, CallbackHandler callbackHandler, Map<String, ?> sharedState, Map<String, ?> options)
   {
      Map<String, ?> newOptions = new HashMap<String, Object>(options);
      String module = (String) newOptions.remove(PROPERTY_MODULE);
      if (module == null)
      {
         throw new IllegalStateException("Option " + PROPERTY_MODULE + " must be set to the name of the factory service");
      }

      Bundle bundle = (Bundle) newOptions.remove(PROPERTY_BUNDLE);
      if (bundle == null)
      {
         throw new IllegalStateException("Option " + PROPERTY_BUNDLE + " must be set to the name of the factory service");
      }

      try
      {
         target = (LoginModule) bundle.loadClass(module).newInstance();
      }
      catch (Exception e)
      {
         throw new IllegalStateException("Can not load or create login module " + module + " for bundle " + bundle.getBundleId(), e);
      }

      target.initialize(subject, callbackHandler, sharedState, options);
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.security.auth.spi.LoginModule#login()
    */
   public boolean login() throws LoginException
   {
      return target.login();
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.security.auth.spi.LoginModule#commit()
    */
   public boolean commit() throws LoginException
   {
      return target.commit();
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.security.auth.spi.LoginModule#abort()
    */
   public boolean abort() throws LoginException
   {
      return target.abort();
   }

   /*
    * (non-Javadoc)
    * 
    * @see javax.security.auth.spi.LoginModule#logout()
    */
   public boolean logout() throws LoginException
   {
      return target.logout();
   }
}
