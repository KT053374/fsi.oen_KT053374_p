package com.cerner.fsi.oen.plugin.step.xml;

import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.payload.ClassCastTypeConverter;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.protocol.TransportProtocolLayer;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.oen.xml.message.payload.StringToSAXSourceTypeConverter;

/**
 * The <code>XmlPayloadWrapStep</code> will take a required element name and wrap the payload. The
 * required namespace property along with the protocol charset attribute will be added to the
 * element tag. An optional use CDATA property will allow enclosing the payload in a CDATA tag, so
 * XML escaping is not required.
 * <p>
 * If the payload includes line feed or carriage return characters the escaping of those characters
 * with step <code>XmlEscapeStep</code> should always be considered.
 * 
 * @author [System Integration]
 */
@HandledEventTypes( { ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlpayloadwrapstep.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.xmlpayloadwrapstep.description")
public class XmlPayloadWrapStep extends BaseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadwrapstep.elementname.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadwrapstep.elementname.description")
   @PropertyRequired(true)
   private String elementName;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadwrapstep.namespace.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadwrapstep.namespace.description")
   @PropertyRequired(true)
   private String namespace;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadwrapstep.usecdata.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.xmlpayloadwrapstep.usecdata.description")
   @PropertyRequired(false)
   private boolean useCDATA;

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      wrapPayload(event.getMessageContext());
   }

   private void wrapPayload(final MessageContext messageContext) throws GeneralProcessLevelTypeConversionException
   {
      FlowMessageContext flowMessageContext = MessageContextUtils.getFlowMessage(messageContext);

      String charset = getCharset(flowMessageContext);
      String elementStartTag = "<" + elementName + " xmlns=\"" + namespace + "\" charset=\"" + charset + "\">";
      String elementEndTag = "</" + elementName + ">";

      if (useCDATA)
      {
         elementStartTag = elementStartTag + "<![CDATA[";
         elementEndTag = "]]>" + elementEndTag;
      }

      String payload = null;

      try
      {
         payload = flowMessageContext.getMessagePayload().getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, flowMessageContext);
      }

      String wrappedPayload = StringUtils.join(new String[] { elementStartTag, payload, elementEndTag });

      MessagePayload<String> messagePayload = MessagePayloadBuilder.createStringPayload(wrappedPayload,
            new ClassCastTypeConverter<SAXSource, Source>(SAXSource.class, Source.class), new StringToSAXSourceTypeConverter());

      flowMessageContext.transformMessagePayload(messagePayload);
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

   public String getNamespace()
   {
      return namespace;
   }

   public void setNamespace(String namespace)
   {
      this.namespace = namespace;
   }

   public boolean isUseCDATA()
   {
      return useCDATA;
   }

   public void setUseCDATA(boolean useCDATA)
   {
      this.useCDATA = useCDATA;
   }

}