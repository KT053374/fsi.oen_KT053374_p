package com.cerner.fsi.oen.millennium.common;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.callback.UnsupportedCallbackException;
import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.osgi.compat.jaas.LoginModuleOsgiCompatibilityWrapper;
import com.cerner.security.enterprise.jaas.login.EnterpriseLoginModule;

/**
 * @author JS011247
 */
public class MillenniumInfoImpl implements MillenniumInfo
{
   private static final Logger log = LoggerFactory.getLogger(MillenniumInfoImpl.class);

   private static final String BUNDLE_CONTEXT_NAME = "oenMillenniumCommonBundleContext";

   private final Map<String, String> millenniumInfoMap = new HashMap<String, String>();

   private volatile LoginContext loginContext = null;

   private static volatile boolean isLoggedin = false;

   private volatile Bundle bundle;

   public MillenniumInfoImpl()
   {
   }

   public synchronized void setMillenniumInfoMap(Map<String, String> infoMap)
   {
      millenniumInfoMap.clear();
      millenniumInfoMap.putAll(infoMap);
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.millennium.common.MillenniumInfo1#getValueForKey(java.lang.String)
    */
   public synchronized String getValueForKey(String key)
   {
      if (millenniumInfoMap.containsKey(key))
      {
         return millenniumInfoMap.get(key);
      }
      return null;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.millennium.common.MillenniumInfo1#login()
    */
   public synchronized void login() throws LoginException
   {
      if (!isLoggedin)
      {
         BundleContext bundleContext = OenGlobalContext.get().getObject(BundleContext.class, BUNDLE_CONTEXT_NAME);
         if (bundleContext != null)
         {
            bundle = bundleContext.getBundle();
         }

         final ClassLoader savedClassLoader = Thread.currentThread().getContextClassLoader();
         Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
         try
         {
            loginContext = createDomainLoginContext(millenniumInfoMap.get(MILLENNIUM_USER_NAME),
                  millenniumInfoMap.get(MILLENNIUM_DOMAIN_NAME), millenniumInfoMap.get(MILLENNIUM_PASSWORD));

            loginContext.login();
            isLoggedin = true;
         }
         catch (LoginException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("LoginException: Could not login into millennium domain", e);
            }
            throw e;
         }
         catch (Throwable t)
         {
            if (log.isErrorEnabled())
            {
               log.error("LoginException: Could not login into millennium domain", t);
            }
            LoginException loginExp = new LoginException();
            loginExp.setStackTrace(t.getStackTrace());
            throw loginExp;
         }
         finally
         {
            Thread.currentThread().setContextClassLoader(savedClassLoader);
         }
      }

      OenGlobalContext.get().setObject("oenLoginContext", loginContext);
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.millennium.common.MillenniumInfo1#getLoginContext()
    */
   public synchronized LoginContext getLoginContext()
   {
      if (loginContext == null)
      {
         try
         {
            login();
         }
         catch (LoginException e)
         {
            if (log.isErrorEnabled())
            {
               log.error("LoginException: Could not login into millennium domain", e);
            }
         }
      }

      return loginContext;
   }

   private Configuration getConfiguration()
   {
      return new Configuration()
      {
         @Override
         public AppConfigurationEntry[] getAppConfigurationEntry(String applicationName)
         {
            return new AppConfigurationEntry[] { new AppConfigurationEntry(getLoginModuleClass(),
                  AppConfigurationEntry.LoginModuleControlFlag.REQUIRED, getLoginOptions()) };
         }

         @Override
         public void refresh()
         {
         }
      };
   }

   protected String getLoginModuleClass()
   {
      return bundle != null ? LoginModuleOsgiCompatibilityWrapper.class.getName() : EnterpriseLoginModule.class.getName();
   }

   protected Map<String, Object> getLoginOptions()
   {
      Map<String, Object> options = new HashMap<String, Object>(2);

      if (bundle != null)
      {
         options.put(LoginModuleOsgiCompatibilityWrapper.PROPERTY_BUNDLE, bundle);
         options.put(LoginModuleOsgiCompatibilityWrapper.PROPERTY_MODULE, EnterpriseLoginModule.class.getName());
      }

      return options;
   }

   private static CallbackHandler getCallbackHandler(final String user, final String domain, final String password)
   {
      return new CallbackHandler()
      {
         public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException
         {
            for (int i = 0; i < callbacks.length; i++)
            {
               Callback cb = callbacks[i];
               if (cb instanceof NameCallback)
               {
                  NameCallback nc = (NameCallback) cb;
                  nc.setName(user + "@" + domain);
               }
               else if (cb instanceof PasswordCallback)
               {
                  PasswordCallback pc = (PasswordCallback) cb;
                  pc.setPassword(password.toCharArray());
               }
               else
               {
                  throw new UnsupportedCallbackException(cb);
               }
            }
         }
      };
   }

   private LoginContext createDomainLoginContext(final String user, final String domain, final String password)
   {
      Configuration conf = getConfiguration();

      Configuration.setConfiguration(conf);

      CallbackHandler handler = getCallbackHandler(user, domain, password);

      try
      {
         return new LoginContext("MillenniumInfo", handler);
      }
      catch (LoginException le)
      {
         IllegalStateException ise = new IllegalStateException();
         ise.initCause(le);
         throw ise;
      }
      catch (Exception e)
      {
         IllegalStateException ise = new IllegalStateException();
         ise.initCause(e);
         throw ise;
      }
   }
}
