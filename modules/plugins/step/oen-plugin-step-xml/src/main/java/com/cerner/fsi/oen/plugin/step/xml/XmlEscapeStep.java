package com.cerner.fsi.oen.plugin.step.xml;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

/**
 * The <code>XmlEscapeStep</code> provides the ability to escape characters that are expected to be
 * wrapped with an XML element tag. The current version of this step provides two different options:
 * escape XML, and escape newlines. The escape XML provides the ability to escape characters: (&amp;, &lt;,
 * &gt;, ', or ") to the corresponding XML entities: (gt, lt, quot, amp, apos). The escape newlines
 * will replace any combination of newline and carriage return with a carriage return escape. The
 * following characters: \r\n, \n, \r, will be replaced by escape character #13.
 * <p>
 * The escape XML will always be executed first. If the escaping happened in the incorrect order the
 * escaped line feed character would be modified from &amp;#13; to &amp;#13;.
 * 
 * @author [System Integration]
 */
@HandledEventTypes( { ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlescapestep.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlescapestep.description")
public class XmlEscapeStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlescapestep.escapexml.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlescapestep.escapexml.description")
   @PropertyRequired(true)
   private boolean escapeXml;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlescapestep.escapenewlines.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlescapestep.escapenewlines.description")
   @PropertyRequired(true)
   private boolean escapeNewlines;

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      escapePayload(event.getMessageContext());
   }

   private void escapePayload(final MessageContext messageContext) throws GeneralProcessLevelTypeConversionException
   {
      FlowMessageContext flowMessageContext = MessageContextUtils.getFlowMessage(messageContext);

      String payload = null;

      try
      {
         payload = flowMessageContext.getMessagePayload().getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, flowMessageContext);
      }

      //Escapes the characters: &, <, >, ', or ", in the payload using 
      //XML entities (gt, lt, quot, amp, apos).
      String escapedPayload = null;

      //The XML must be escaped before the carriage returns and line feed characters. If
      //done in the incorrect order &#13; is replaced with &amp;#13;.
      if (escapeXml)
      {
         escapedPayload = StringEscapeUtils.escapeXml(payload);
      }
      else
      {
         escapedPayload = payload;
      }

      if (escapeNewlines)
      {
         //Escape any newline character, with the entity escape character for
         //a carriage return &#13;. Any combinations of carriage return-line feed
         //combinations will be the first replaced replaced by &#13;.
         escapedPayload = StringUtils.replaceEach(escapedPayload, new String[] { "\r\n", "\n", "\r" }, new String[] { "&#13;",
               "&#13;", "&#13;" });
      }

      MessagePayload<String> messagePayload = MessagePayloadBuilder.createStringPayload(escapedPayload);

      flowMessageContext.transformMessagePayload(messagePayload);
   }

   public boolean isEscapeXml()
   {
      return escapeXml;
   }

   public void setEscapeXml(boolean escapeXml)
   {
      this.escapeXml = escapeXml;
   }

   public boolean isEscapeNewlines()
   {
      return escapeNewlines;
   }

   public void setEscapeNewlines(boolean escapeNewlines)
   {
      this.escapeNewlines = escapeNewlines;
   }

}