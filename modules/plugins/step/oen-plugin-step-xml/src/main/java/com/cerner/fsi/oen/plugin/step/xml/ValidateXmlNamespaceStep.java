package com.cerner.fsi.oen.plugin.step.xml;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@HandledEventTypes(ProcessLevelEvent.class)
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.validatexmlnamespacestep.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.validatexmlnamespacestep.description")
public class ValidateXmlNamespaceStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(ValidateXmlNamespaceStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.validatexmlnamespacestep.validnamespaces.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.validatexmlnamespacestep.validnamespaces.description")
   @PropertyRequired(true)
   private List<String> validNamespaces;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.validatexmlnamespacestep.namespacemessageclassmapping.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.validatexmlnamespacestep.namespacemessageclassmapping.description")
   @PropertyRequired(true)
   private List<String> namespaceMessageClassMappings;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.validatexmlnamespacestep.addclasstomessageheader.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.validatexmlnamespacestep.addclasstomessageheader.description")
   @PropertyRequired(false)
   private boolean addMessageClassToMessageHeaders = true;

   private List<Pattern> namespacePatterns;

   public ValidateXmlNamespaceStep()
   {
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException
   {
      final MessageContext messageContext = event.getMessageContext();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final String payload;
      try
      {
         payload = messagePayload.getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      final List<Pattern> namespacePatterns = getNamespacePatterns();

      String messageClass = null;

      for (int i = 0; i < namespacePatterns.size(); i++)
      {
         String namespace = validNamespaces.get(i);
         Pattern pattern = namespacePatterns.get(i);

         if (log.isTraceEnabled())
         {
            log.trace("[namespace = " + namespace + ", [pattern = " + pattern + "]");
         }

         if (pattern.matcher(payload).find())
         {
            if (i < namespaceMessageClassMappings.size())
            {
               messageClass = namespaceMessageClassMappings.get(i);
            }
            else
            {
               messageClass = namespace;
            }

            break;
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[messagePayload =\n" + payload + "\n]");
      }

      if (messageClass == null)
      {
         throw new InvalidXmlNamespaceException(event.getMessageContext());
      }

      String existingMessageClass = (String) messageHeaders.get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);
      if (existingMessageClass != null)
      {
         if (log.isWarnEnabled())
         {
            log.warn("[existingMessageClass = " + existingMessageClass + "]");
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[messageClass = " + messageClass + "]");
      }

      messageHeaders.set(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS, messageClass);
   }

   private List<Pattern> getNamespacePatterns()
   {
      if (namespacePatterns == null)
      {
         namespacePatterns = new ArrayList<Pattern>(validNamespaces.size());
         for (String namespace : validNamespaces)
         {
            Pattern pattern = Pattern.compile("<.*?xmlns([:].*?)?=\\Q\"" + namespace + "\"\\E");
            namespacePatterns.add(pattern);
         }
      }

      assert namespacePatterns.size() == validNamespaces.size();

      return namespacePatterns;
   }

   public List<String> getValidNamespaces()
   {
      return validNamespaces;
   }

   public void setValidNamespaces(List<String> validNamespaces)
   {
      this.validNamespaces = validNamespaces;
   }

   public List<String> getNamespaceMessageClassMappings()
   {
      return namespaceMessageClassMappings;
   }

   public void setNamespaceMessageClassMappings(List<String> namespaceMessageClassMappings)
   {
      this.namespaceMessageClassMappings = namespaceMessageClassMappings;
   }

   public boolean isAddMessageClassToMessageHeaders()
   {
      return addMessageClassToMessageHeaders;
   }

   public void setAddMessageClassToMessageHeaders(boolean addMessageClassToMessageHeaders)
   {
      this.addMessageClassToMessageHeaders = addMessageClassToMessageHeaders;
   }
}
