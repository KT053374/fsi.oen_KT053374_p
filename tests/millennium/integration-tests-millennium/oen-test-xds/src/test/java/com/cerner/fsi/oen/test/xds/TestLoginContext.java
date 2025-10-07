package com.cerner.fsi.oen.test.xds;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.callback.UnsupportedCallbackException;
import javax.security.auth.login.AppConfigurationEntry;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;

import com.cerner.security.enterprise.jaas.login.EnterpriseLoginModule;

public class TestLoginContext
{
   private String domain;
   private String user;
   private String password;

   LoginContext ctx;
   Subject subject;

   public TestLoginContext(String user, String password, String domain)
   {
      this.domain = domain;
      this.user = user;
      this.password = password;
   }

   public void login()
   {
      ctx = createDomainLoginContext(user, domain, password);
      try
      {
         ctx.login();
      }
      catch (LoginException e)
      {
         e.printStackTrace();
         return;
      }
   }

   public Subject getSubject()
   {
      return ctx.getSubject();
   }

   public void logout()
   {
      try
      {
         ctx.logout();
      }
      catch (LoginException e)
      {
         e.printStackTrace();
      }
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
      return EnterpriseLoginModule.class.getName();
   }

   protected Map<String, Object> getLoginOptions()
   {
      return Collections.emptyMap();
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
         return new LoginContext("Open Engine", handler);
      }
      catch (LoginException le)
      {
         IllegalStateException ise = new IllegalStateException();
         ise.initCause(le);
         throw ise;
      }
   }
}
