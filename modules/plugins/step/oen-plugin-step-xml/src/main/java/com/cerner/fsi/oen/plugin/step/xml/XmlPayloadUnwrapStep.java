package com.cerner.fsi.oen.plugin.step.xml;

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
 * The <code>XmlPayloadUnwrapStep</code> will take a required element name and unwrap the payload.
 * If the payload is also wrapped in a CDATA tag, the tag will be passively removed.
 * <p>
 * If the payload has characters escaped the <code>XmlUnescapeStep</code> step can be used for
 * unescaping.
 * 
 * @author [System Integration]
 */
@HandledEventTypes( { MessageLevelEvent.class })
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlpayloadunwrapstep.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlpayloadunwrapstep.description")
public class XmlPayloadUnwrapStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadunwrapstep.elementname.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadunwrapstep.elementname.description")
   @PropertyRequired(true)
   private String elementName;

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      unwrapPayload(event.getMessageContext());
   }

   private void unwrapPayload(final MessageContext messageContext) throws GeneralMessageLevelTypeConversionException
   {
      //Get the AckMessageContext from the AcknowledgableMessageContext.AckMessageContext, 
      //or the AckMessageContext directly.
      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(messageContext);

      if (ackMessageContext != null)
      {
         String charset = getCharset(ackMessageContext);
         String elementStartTag = "<" + elementName;
         String elementEndTag = "</" + elementName + ">";

         String wrappedPayload = null;

         try
         {
            wrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralMessageLevelTypeConversionException(e, messageContext);
         }

         //Remove start payload element, and ignore the namespace.
         int elementIndex = StringUtils.indexOf(wrappedPayload, elementStartTag);

         if (elementIndex == -1)
         {
            throw new IllegalStateException(OenXmlStepI18n.get("com.cerner.fsi.oen.plugin.step.xml.err.unsupported_element_name",
                  elementName));
         }

         int charIndex = StringUtils.indexOf(wrappedPayload, ">", elementIndex);
         String payload = StringUtils.substring(wrappedPayload, (charIndex + 1));

         //Remove end payload element
         payload = StringUtils.removeEnd(payload, elementEndTag);

         //Remove CDATA wrapper, if it exists.         
         if (StringUtils.startsWith(payload, "<![CDATA["))
         {
            payload = StringUtils.replaceEach(payload, new String[] { "<![CDATA[", "]]>" }, new String[] { "", "", });
         }

         MessagePayload<String> messagePayload = MessagePayloadBuilder.createStringPayload(payload, new StringToBytesTypeConverter(
               charset));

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

   public String getElementName()
   {
      return elementName;
   }

   public void setElementName(String elementName)
   {
      this.elementName = elementName;
   }

}