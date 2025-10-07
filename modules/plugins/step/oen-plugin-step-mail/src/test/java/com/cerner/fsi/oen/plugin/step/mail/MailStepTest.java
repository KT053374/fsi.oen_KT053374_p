/**
 * Created: Dec 11, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Dec 11, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.step.mail;

import java.util.ArrayList;

import junit.framework.TestCase;

import org.junit.Ignore;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/**
 * @author [System Integration]
 * 
 */
@Ignore
public class MailStepTest extends TestCase
{

   public void testSendMailSuccess()
   {      
      JavaMailSenderImpl sender = new JavaMailSenderImpl ();
      sender.setHost("smtprr.cerner.com");
      MailStep step = new MailStep();
      step.setMailSender(sender);
      step.setFrom("ComserverJunit@cerner.com");
      
      ArrayList<String> toAddressList = new ArrayList<String> ();
      toAddressList.add("test@cerner.com");
      step.setToAddressList(toAddressList);
      assertTrue( step.send("TestMessage"));
       
   }
   
   public void testSendMailBasSmptServer()
   {

      JavaMailSenderImpl sender = new JavaMailSenderImpl ();
      MailStep step = new MailStep();
      step.setMailSender(sender);
      step.setFrom("ComserverJunit@yahoo.com");
      
      ArrayList<String> toAddressList = new ArrayList<String> ();
      toAddressList.add("test@cerner.com");
      step.setToAddressList(toAddressList);
      assertFalse( step.send("TestMessage"));  
   }
   
   public void testSendMailNoFrom()
   {
      JavaMailSenderImpl sender = new JavaMailSenderImpl ();
      sender.setHost("smtprr.cerner.com");
      MailStep step = new MailStep();
      step.setMailSender(sender);
      step.setFrom("JS011247");
      
      ArrayList<String> toAddressList = new ArrayList<String> ();
      toAddressList.add("test@cerner.com");
      step.setToAddressList(toAddressList);
      assertFalse( step.send("TestMessage"));
   }
   
   public void testSendMailNoToAddress()
   {
      JavaMailSenderImpl sender = new JavaMailSenderImpl ();
      sender.setHost("smtprr.cerner.com");
      MailStep step = new MailStep();
      step.setMailSender(sender);
      step.setFrom("test@cerner.com");
      assertFalse( step.send("TestMessage"));
   }
   

}
