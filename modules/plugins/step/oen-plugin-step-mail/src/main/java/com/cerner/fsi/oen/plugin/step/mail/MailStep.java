/**
 * Created: Nov 23, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 23, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.step.mail;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.util.EventContextBuilder;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.mail.i18n.OenMailStepI18n;

/**
 * <p>
 * This class utilizes {@link org.springframework.mail.javamail.JavaMailSenderImpl} to send e-mails. It assumes that port for 
 * the SMTP server is default port 25. If your mail server is listening on a different port, specify the correct port number 
 * using the port property. If from is not specified from address takes form of "comservername@nodename"</p>
 * 
 * @author Jigar Shah
 * @author [System Integration]
 *
 */
@HandledEventTypes(OpenEngineEvent.class)
@TypeDisplay(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.mail.display")
@TypeDescription(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.mail.description")
public class MailStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.properties.mail.toaddresslist.display")
   @PropertyDescription(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.properties.mail.toaddresslist.description")
   @PropertyRequired(true)
   private List<String> toAddressList;
   
   @Property
   @PropertyDisplay(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.properties.mail.from.display")
   @PropertyDescription(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.properties.mail.from.description")
   @PropertyRequired(false)
   private String from;
   
   @Property
   @PropertyDisplay(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.properties.mail.subject.display")
   @PropertyDescription(i18nClass = OenMailStepI18n.class, i18nKey = "oen.step.properties.mail.subject.description")
   @PropertyRequired(false)
   private String subject = "OpenEngine Mail Step";
   
   private JavaMailSenderImpl mailSender = null;
   
   private static final Logger log = LoggerFactory.getLogger(MailStep.class);

   public MailStep ()
   {
      super();
   }

   protected void handleEvent (final OpenEngineEvent event) throws OpenEngineException
   {
      if (mailSender == null)
      {
         mailSender = (JavaMailSenderImpl) OenGlobalContext.get().getObject(JavaMailSenderImpl.class, "mailSender");
         
      }

      String message = EventContextBuilder.buildContext(event);

      if (from == null || from.length() == 0)
      {
         from = event.getOenContext().getName() + "@" + event.getOenContext().getResourceGroup();
      }

      send(message);
   }

   protected void handleEvent (final OpenEngineException event) throws OpenEngineException
   {
      if (mailSender == null)
      {
         mailSender = (JavaMailSenderImpl) OenGlobalContext.get().getObject(JavaMailSenderImpl.class, "mailSender");
      }

      String message = EventContextBuilder.buildContext(event);
      message += "\n" + event.getStackTrace();

      if (from == null || from.length() == 0)
      {
         from = event.getOenContext().getName() + "@" + event.getOenContext().getResourceGroup();
      }

      send(message);
   }

   public boolean send (String message)
   {
      try
      {
         SimpleMailMessage mailMessage = new SimpleMailMessage();
         mailMessage.setTo(toAddressList.toArray(new String[0]));
         mailMessage.setFrom(from);
         mailMessage.setSubject(subject);
         mailMessage.setText(message);
         mailSender.send(mailMessage);
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(OenMailStepI18n.get("com.cerner.fsi.oen.libstep.mail.senderror"), e);
         }
         return false;
      }
      return true;
   }

   public void setMailSender (JavaMailSenderImpl mailSender)
   {
      this.mailSender = mailSender;
   }

   public void setToAddressList (ArrayList<String> toAddressList)
   {
      this.toAddressList = new ArrayList<String>();
      this.toAddressList.addAll(toAddressList);
   }
   
   public List<String> getToAddressList()
   {
      return toAddressList;
   }

   public void setFrom (String from)
   {
      this.from = from;
   }
   
   public String getFrom ()
   {
      return from;
   }

   public String getSubject ()
   {
      return subject;
   }

   public void setSubject (String subject)
   {
      this.subject = subject;
   }
}
