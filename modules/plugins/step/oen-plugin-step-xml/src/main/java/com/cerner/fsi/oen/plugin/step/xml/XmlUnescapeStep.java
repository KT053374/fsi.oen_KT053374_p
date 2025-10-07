package com.cerner.fsi.oen.plugin.step.xml;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.protocol.TransportProtocolLayer;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

/**
 * The <code>XmlUnescapeStep</code> provides the ability to unescape characters, that were wrapped
 * with an XML element tag. The current version of this step provides two different options:
 * unescape XML, and unescape newlines. The unescape XML provides the ability to unescape XML
 * entities: (gt, lt, quot, amp, apos) to the corresponding Unicode characters: (&amp;, &lt;, &gt;, ', or ").
 * The unescape newlines will replace any combination of newline and carriage return characters, or
 * escaped newline characters, with a carriage return character. The following characters: (#13#10,
 * #10, #13, \r\n, or \n), will be replaced by the character (\r).
 * <p>
 * The unescape XML will always be executed first, just in case the payload was originally escaped
 * incorrectly. If the payload was escaped in the incorrect order the escaped line feed character
 * could have been modified from &amp;#13; to &amp;#13;. By executing the unescaping in this order, this
 * step can passively handle that incorrect escaping, and make sure the payload is unescaped
 * correctly.
 * </p>
 * 
 * @author [System Integration]
 */
@HandledEventTypes( { MessageLevelEvent.class })
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlunescapestep.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlunescapestep.description")
public class XmlUnescapeStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlunescapestep.unescapexml.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlunescapestep.unescapexml.description")
   @PropertyRequired(true)
   private boolean unescapeXml;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlunescapestep.unescapenewlines.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlunescapestep.unescapenewlines.description")
   @PropertyRequired(true)
   private boolean unescapeNewlines;

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      unescapePayload(event.getMessageContext());
   }

   private void unescapePayload(final MessageContext messageContext) throws GeneralMessageLevelTypeConversionException
   {
      //Get the AckMessageContext from the AcknowledgableMessageContext.AckMessageContext, 
      //or the AckMessageContext directly.
      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(messageContext);

      if (ackMessageContext != null)
      {
         String payload = null;

         try
         {
            payload = ackMessageContext.getMessagePayload().getContent(String.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralMessageLevelTypeConversionException(e, messageContext);
         }

         String unescapedPayload = null;

         //Unescape the XML escape entities first, so that incorrectly escaped characters are
         //handled correctly. If a carriage return or line feed is escaped incorrectly,
         //by making sure the XML escape characters are handled first, the following scenario
         //is handled passively, &amp;#13; is corrected to &#13;.
         //
         //Unescape payload containing XML entity escapes (gt, lt, quot, amp, apos) to a 
         //string containing the actual corresponding Unicode characters.
         if (unescapeXml)
         {
            unescapedPayload = StringEscapeUtils.unescapeXml(payload);
         }
         else
         {
            unescapedPayload = payload;
         }

         //Unescape any line feed or carriage return character, with a carriage return \r. 
         //Any combinations of carriage return-line feed combinations will be replaced 
         //by a carriage return \r. If the payload newline characters are not
         //escaped, but contain \r\n or \n, those characters will be replaced by \r.
         if (unescapeNewlines)
         {
            unescapedPayload = StringUtils.replaceEach(unescapedPayload, new String[] { "&#13;&#10;", "&#10;", "&#13;", "\r\n",
                  "\n" }, new String[] { "\r", "\r", "\r", "\r", "\r" });
         }

         MessagePayload<String> messagePayload = MessagePayloadBuilder.createStringPayload(unescapedPayload,
               new StringToBytesTypeConverter(getCharset(ackMessageContext)));

         ackMessageContext.transformMessagePayload(messagePayload);
      }
      else
      {
         throw new IllegalStateException(OenXmlStepI18n.get("com.cerner.fsi.oen.plugin.step.xml.err.no_ack_message_context"));
      }
   }

   /**
    * Get charset from the <code>MessageContext</code>. The default will be the
    * <code>TransportProtocolLayer</code> default value.
    * 
    * @param messageContext
    *           The <code>MessageContext</code> used to get the charset.
    * @return A charset
    */
   private String getCharset(final MessageContext messageContext)
   {
      String charset = TransportProtocolLayer.DEFAULT_CHARSET;

      try
      {
         charset = messageContext.getConnection().getEndpoint().getProtocol().getCharset();

         if (charset == null)
         {
            charset = TransportProtocolLayer.DEFAULT_CHARSET;
         }
      }
      catch (Exception e)
      {
         // Do nothing
      }

      return charset;
   }

   public boolean isUnescapeXml()
   {
      return unescapeXml;
   }

   public void setUnescapeXml(boolean unescapeXml)
   {
      this.unescapeXml = unescapeXml;
   }

   public boolean isUnescapeNewlines()
   {
      return unescapeNewlines;
   }

   public void setUnescapeNewlines(boolean unescapeNewlines)
   {
      this.unescapeNewlines = unescapeNewlines;
   }

}