package com.cerner.fsi.oen.plugin.step.ccl;

import java.io.IOException;
import java.util.Collections;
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

import junit.framework.TestCase;

import com.cerner.fsi.oen.plugin.step.ccl.CCLStep;
import com.cerner.security.enterprise.jaas.login.EnterpriseLoginModule;
import com.cerner.system.enterprise.data.Instance;



/*
 * File - TestCclStep.java
 * Created Apr 21, 2009
 *	***************************** MOD BLOCK *****************************
 *	MOD #	FEATURE #	DATE			NAME		DESCRIPTION
 *	000				  Apr 21,2009	JS011247	Initial Creation
 *	***************************** MOD BLOCK *****************************
 */
public class TestCclStep extends TestCase
{
  
   //private static LoginContext loginContext = createDomainLoginContext("FSIAUTOTESTUSER", "provide", "1FSIA1B2C3");

   private static String DOMAIN_NAME = "provide"; 
   public void testNothing() {};
   
   /*
   static
   {
      try
      {
         loginContext.login();
      }
      catch (LoginException e)
      {
         e.printStackTrace();
         fail();
      }
   }
   public void testCCLStepNoScript ()
   {
      CCLStep step = new CCLStep();
      Map<String, String> persnlity = new HashMap<String, String>();
      persnlity.put("typescript", "");
      persnlity.put("typescript_eng", "");
      persnlity.put("AutotypeTrig_ind", "1");
      persnlity.put("DYNAMICVERSIONIND", "1");
      persnlity.put("DelimDynLoad", "1");
      persnlity.put("segdelimiter", (char) 13 + "");
      persnlity.put("unpack1", "");
      persnlity.put("unpack2", "");
      persnlity.put("unpack3", "");
      persnlity.put("HL7DELIMS", "[\r][|,~][^,~][&]");
      
      step.setPersonalityTrait(persnlity);
      step.setLoginContext(loginContext);

      try
      {
        Instance rep = step
                  .sendToCCL("MSH|^~\\&|LAH_TEST|SENDFAC|CERNER|CERNER|200404191912||ADT^ADT|3|T|2.2"
                           + (char) 13
                           + "EVN|A01|200404191912"
                           + (char) 13
                           + "PID|1||MRN123400||Test^JIGAR||19781206|JYS_M|||||||||JYS_H|JFIN_05_10_J00|555555550"
                           + (char) 13
                           + "PV1|1|JYS_I|JIG_NU^100^B^JIG_ORG^^^JIG_BLDG||||3333^JACKSON^PHIL|3333^JACKSON^PHIL||JYS_P|||||||3333^JACKSON^PHIL|JYS_I||||||||||||||||||||||||||200704121200"
                           + (char) 13,  "MyComChannel", DOMAIN_NAME);
        
        String outTxt = step.processReply(rep);
        
        assert(outTxt != null);
        
      }
      catch (Exception e)
      {
         
         e.printStackTrace();
         fail();
      }
   }
   
   public void testCCLStepMapToLibPASS ()
   {
      CCLStep step = new CCLStep();
      Map<String, String> persnlity = new HashMap<String, String>();
      persnlity.put("typescript", "");
      persnlity.put("typescript_eng", "");
      persnlity.put("AutotypeTrig_ind", "1");
      persnlity.put("DYNAMICVERSIONIND", "1");
      persnlity.put("DelimDynLoad", "1");
      persnlity.put("segdelimiter", (char) 13 + "");
      persnlity.put("unpack1", "");
      persnlity.put("unpack2", "PASS");
      persnlity.put("unpack3", "");
      persnlity.put("HL7DELIMS", "[\r][|,~][^,~][&]");
      
      step.setPersonalityTrait(persnlity);
      step.setLoginContext(loginContext);

      try
      {
        Instance rep = step
                  .sendToCCL("MSH|^~\\&|LAH_TEST|SENDFAC|CERNER|CERNER|200404191912||ADT^ADT|3|T|2.2"
                           + (char) 13
                           + "EVN|A01|200404191912"
                           + (char) 13
                           + "PID|1||MRN123400||Test^JIGAR||19781206|JYS_M|||||||||JYS_H|JFIN_05_10_J00|555555550"
                           + (char) 13
                           + "PV1|1|JYS_I|JIG_NU^100^B^JIG_ORG^^^JIG_BLDG||||3333^JACKSON^PHIL|3333^JACKSON^PHIL||JYS_P|||||||3333^JACKSON^PHIL|JYS_I||||||||||||||||||||||||||200704121200"
                           + (char) 13,  "MyComChannel", DOMAIN_NAME);
        
        String outTxt = step.processReply(rep);
        
        assert(outTxt != null);
      }
      catch (Exception e)
      {
         
         e.printStackTrace();
         fail();
      }
   }
   public void testCCLStepModObj ()
   {
      CCLStep step = new CCLStep();
      Map<String, String> persnlity = new HashMap<String, String>();
      persnlity.put("typescript", "");
      persnlity.put("typescript_eng", "");
      persnlity.put("AutotypeTrig_ind", "1");
      persnlity.put("DYNAMICVERSIONIND", "1");
      persnlity.put("DelimDynLoad", "1");
      persnlity.put("segdelimiter", (char) 13 + "");
      persnlity.put("unpack1", "");
      persnlity.put("unpack2", "");
      persnlity.put("unpack3", "JavaCCLTest");
      persnlity.put("HL7DELIMS", "[\r][|,~][^,~][&]");
      
      step.setPersonalityTrait(persnlity);
      step.setLoginContext(loginContext);

      try
      {
        Instance rep = step
                  .sendToCCL("MSH|^~\\&|LAH_TEST|SENDFAC|CERNER|CERNER|200404191912||ADT^ADT|3|T|2.2"
                           + (char) 13
                           + "EVN|A01|200404191912"
                           + (char) 13
                           + "PID|1||MRN123400||Test^JIGAR||19781206|JYS_M|||||||||JYS_H|JFIN_05_10_J00|555555550"
                           + (char) 13
                           + "PV1|1|JYS_I|JIG_NU^100^B^JIG_ORG^^^JIG_BLDG||||3333^JACKSON^PHIL|3333^JACKSON^PHIL||JYS_P|||||||3333^JACKSON^PHIL|JYS_I||||||||||||||||||||||||||200704121200"
                           + (char) 13,  "MyComChannel", DOMAIN_NAME);
        
        String outTxt = step.processReply(rep);
        
        assert(outTxt != null);
      }
      catch (CCLStepScriptException e)
      {
         
      }
      catch (Exception e)
      {
         
         e.printStackTrace();
         fail();
      }
   }
   
   public void testCCLStepModObjFail ()
   {
      CCLStep step = new CCLStep();
      Map<String, String> persnlity = new HashMap<String, String>();
      persnlity.put("typescript", "");
      persnlity.put("typescript_eng", "");
      persnlity.put("AutotypeTrig_ind", "1");
      persnlity.put("DYNAMICVERSIONIND", "1");
      persnlity.put("DelimDynLoad", "1");
      persnlity.put("segdelimiter", (char) 13 + "");
      persnlity.put("unpack1", "");
      persnlity.put("unpack2", "PASS");
      persnlity.put("unpack3", "JavaCCLTest");
      persnlity.put("HL7DELIMS", "[\r][|,~][^,~][&]");
      
      step.setPersonalityTrait(persnlity);
      step.setLoginContext(loginContext);

      try
      {
        Instance rep = step
                  .sendToCCL("MSH|^~\\&|LAH_TEST|SENDFAC|CERNER|CERNER|200404191912||ADT^ADT|3|T|2.2"
                           + (char) 13
                           + "EVN|A01|200404191912"
                           + (char) 13
                           + "PID|1||MRN123400||Test^JIGAR||19781206|JYS_M|||||||||JYS_H|JFIN_05_10_J00|555555550"
                           + (char) 13
                           + "PV1|1|JYS_I|JIG_NU^100^B^JIG_ORG^^^JIG_BLDG||||3333^JACKSON^PHIL|3333^JACKSON^PHIL||JYS_P|||||||3333^JACKSON^PHIL|JYS_I||||||||||||||||||||||||||200704121200"
                           + (char) 13,  "MyComChannel", DOMAIN_NAME);
        
        String outTxt = step.processReply(rep);
        
      }
      catch (CCLStepScriptException cse)
      {
         
      }
      catch (Exception e)
      {
         
         e.printStackTrace();
         fail();
      }
   }
   
   
   
   private static CallbackHandler getCallbackHandler (final String user, final String domain, final String password)
   {
      return new CallbackHandler()
      {

         public void handle (Callback[] callbacks) throws IOException, UnsupportedCallbackException
         {
            for (int i = 0; i < callbacks.length; i++)
            {
               Callback cb = callbacks[i];
               if (callbacks[i] instanceof PasswordCallback)
               {
                  PasswordCallback pc = (PasswordCallback) callbacks[i];
                  pc.setPassword(password.toCharArray());

               }
               else if (callbacks[i] instanceof NameCallback)
               {
                  NameCallback nc = (NameCallback) callbacks[i];
                  nc.setName(user + "@" + domain);

               }
               else
               {
                  throw new UnsupportedCallbackException(cb);
               }
            }
         }
      };
   }

   private static LoginContext createDomainLoginContext (final String user, final String domain, final String password)
   {
      Configuration conf = getConfiguration();

      Configuration.setConfiguration(conf);
      CallbackHandler handler = getCallbackHandler(user, domain, password);

      try
      {
         return new LoginContext("CCLStep", handler);
      }
      catch (LoginException le)
      {
         IllegalStateException ise = new IllegalStateException();
         ise.initCause(le);
         throw ise;
      }
   }
   

   private static Configuration getConfiguration ()
   {
      return new Configuration()
      {

         public AppConfigurationEntry[] getAppConfigurationEntry (String applicationName)
         {
            Map<String, ?> emptyMap = Collections.emptyMap();
            return new AppConfigurationEntry[] { new AppConfigurationEntry(EnterpriseLoginModule.class.getName(),
                     AppConfigurationEntry.LoginModuleControlFlag.REQUIRED, emptyMap) };
         }

         public void refresh ()
         {

         }
      };
   }
   */
}
