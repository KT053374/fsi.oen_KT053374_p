package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import javax.xml.bind.JAXBElement;
import javax.xml.transform.sax.SAXSource;

import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryError;
import oasis.names.tc.ebxml_regrep.xsd.rs._3.RegistryResponseType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.core.receiveack.MalformedAcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

public abstract class BaseEbXmlProcessRegistryResponseStep extends BaseStep implements EbXmlConstants
{
   private static final Logger log = LoggerFactory.getLogger(BaseEbXmlProcessRegistryResponseStep.class);

   protected void handleEvent(final MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      final AcknowledgmentReceivedEvent ackEvent = (AcknowledgmentReceivedEvent) event;
      final AckMessageContext messageContext = ackEvent.getMessageContext();
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      // Short-circuit determining the disposition if it's already been determined.
      if (messageHeaders.isHeaderSet(MESSAGE_HEADER_EBXML_RESPONSE_DISPOSITION))
      {
         return;
      }

      preProcessRegistryResponse(ackEvent, messageContext);

      final String status = (String) messageHeaders.get(MESSAGE_HEADER_EBXML_RESPONSE_STATUS);
      final String[] errorCodes = (String[]) messageHeaders.get(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES);

      if (log.isTraceEnabled())
      {
         log.trace("[status = " + status + "], [errorCodes = " + Arrays.toString(errorCodes) + "]");
      }

      processResponse(ackEvent, messageContext, status, errorCodes);
   }

   protected abstract void processResponse(AcknowledgmentReceivedEvent ackEvent, AckMessageContext messageContext, String status,
         String[] errorCodes) throws OpenEngineException, InterruptedException;

   private void preProcessRegistryResponse(final AcknowledgmentReceivedEvent ackEvent, final MessageContext messageContext)
         throws GeneralMessageLevelTypeConversionException, MalformedAcknowledgmentReceivedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      // Short-circuit processing the response if it's already been processed.
      if (messageHeaders.isHeaderSet(MESSAGE_HEADER_EBXML_RESPONSE_STATUS))
      {
         return;
      }

      if (!extractAckDataUsingSAX(ackEvent, messageContext))
      {
         // If SAX failed to extract the data without a parsing error, try using JAXB instead.
         extractAckDataUsingJAXB(ackEvent, messageContext);
      }

      if (log.isDebugEnabled())
      {
         String payload = null;
         try
         {
            payload = messagePayload.getContent(String.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
         }

         log.debug(OenXmlStepI18n.get("oen.step.xml.ebxmlacknowledgmentreceived.response", ackEvent, payload));
      }
   }

   private boolean extractAckDataUsingSAX(final AcknowledgmentReceivedEvent ackEvent, final MessageContext messageContext)
         throws GeneralMessageLevelTypeConversionException, MalformedAcknowledgmentReceivedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      final SAXSource source;
      try
      {
         source = messagePayload.getContent(SAXSource.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      source.getXMLReader().setContentHandler(new DefaultHandler()
      {
         String status;

         List<String> errors = new LinkedList<String>();
         List<String> locations = new LinkedList<String>();
         List<String> contexts = new LinkedList<String>();

         public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException
         {
            if (NAMESPACE_RS.equals(uri))
            {
               if ("RegistryResponse".equals(localName))
               {
                  status = attributes.getValue("status");
               }
               else if ("RegistryError".equals(localName))
               {
                  errors.add(attributes.getValue("", "errorCode"));
                  locations.add(attributes.getValue("", "location"));
                  contexts.add(attributes.getValue("", "codeContext"));
               }
            }
         }

         public void endDocument() throws SAXException
         {
            if (status != null)
            {
               messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_STATUS, status);
            }
            if (errors.size() > 0)
            {
               messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES, errors.toArray(new String[0]));
               messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS, contexts.toArray(new String[0]));
            }
         }
      });

      try
      {
         source.getXMLReader().parse(source.getInputSource());
      }
      catch (Exception e)
      {
         throw new MalformedAcknowledgmentReceivedException(ackEvent.getMessageContext());
      }

      return messageHeaders.isHeaderSet(MESSAGE_HEADER_EBXML_RESPONSE_STATUS);
   }

   private boolean extractAckDataUsingJAXB(final AcknowledgmentReceivedEvent ackEvent, final MessageContext messageContext)
         throws GeneralMessageLevelTypeConversionException, MalformedAcknowledgmentReceivedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      final JAXBElement<?> ebXml;
      try
      {
         ebXml = messagePayload.getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      if (!(ebXml.getValue() instanceof RegistryResponseType))
      {
         throw new MalformedAcknowledgmentReceivedException(ackEvent.getMessageContext());
      }

      final RegistryResponseType registryResponse = (RegistryResponseType) ebXml.getValue();

      final String status = registryResponse.getStatus();

      final List<String> errors = new LinkedList<String>();
      final List<String> contexts = new LinkedList<String>();
      final List<String> locations = new LinkedList<String>();

      if (registryResponse.getRegistryErrorList() != null)
      {
         for (RegistryError registryError : registryResponse.getRegistryErrorList().getRegistryError())
         {
            errors.add(registryError.getErrorCode());
            locations.add(registryError.getLocation());
            contexts.add(registryError.getCodeContext());
         }
      }

      if (status != null)
      {
         messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_STATUS, status);
      }
      if (errors.size() > 0)
      {
         messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES, errors.toArray(new String[0]));
         messageHeaders.set(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS, contexts.toArray(new String[0]));

         // TODO locations?
      }

      return status != null;
   }

}
