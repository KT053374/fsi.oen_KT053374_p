package com.cerner.fsi.oen.plugin.step.xml;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.xml.transform.sax.SAXSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlConstants;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlResponseParsingException;

@HandledEventTypes(MessageLevelEvent.class)
public class MapXmlNodeSelectionsToHeadersStep extends BaseStep implements EbXmlConstants
{
   private static final Logger log = LoggerFactory.getLogger(MapXmlNodeSelectionsToHeadersStep.class);

   @Property
   private List<String> headers;

   @Property
   private List<String> xmlNodeSelections;

   @Property
   private boolean append;

   @Property
   private boolean overwrite = true;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapxmlnodeselectionstoheaders.exchange.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.mapxmlnodeselectionstoheaders.exchange.description")
   @PropertyRequired(false)
   private boolean exchange;

   private Map<String, String> xmlNodeSelectionToHeaderMappings;

   public MapXmlNodeSelectionsToHeadersStep()
   {
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      mapXmlNodeSelectionsToHeaders(event, event.getMessageContext());
   }

   private void mapXmlNodeSelectionsToHeaders(OpenEngineEvent event, MessageContext messageContext) throws OpenEngineException
   {
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      final MessageHeaders messageHeaders;
      if (isExchange())
      {
         messageHeaders = messageContext.getMessageExchange().getMessageHeaders();
      }
      else
      {
         messageHeaders = messageContext.getMessageHeaders();
      }

      final Map<String, String> xmlNodeSelectionToHeaderMappings = getXmlNodeSelectionToHeaderMappings();
      if (xmlNodeSelectionToHeaderMappings == null)
      {
         return;
      }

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
         Map<String, List<String>> headerToNodeSelectionValueMappings = new HashMap<String, List<String>>(
               xmlNodeSelectionToHeaderMappings.size());

         LinkedList<String> currentElementLevelHeader = new LinkedList<String>();

         public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException
         {
            // Check for an element-level match.
            currentElementLevelHeader.add(xmlNodeSelectionToHeaderMappings.get(uri + ":" + localName));

            // Check for attribute-level matches on the current element.
            for (int i = 0, sz = attributes.getLength(); i < sz; i++)
            {
               String attributeName = attributes.getLocalName(i);
               String currentAttributeLevelHeader = xmlNodeSelectionToHeaderMappings.get(uri + ":" + localName + "."
                     + attributeName);
               if (currentAttributeLevelHeader != null)
               {
                  String attributeValue = attributes.getValue(i);
                  if (attributeValue.length() > 0)
                  {
                     addHeaderToNodeSelectionValueMapping(currentAttributeLevelHeader, attributeValue);
                  }
               }
            }
         }

         public void characters(char[] ch, int start, int length) throws SAXException
         {
            String header = currentElementLevelHeader.peek();
            if (header != null)
            {
               addHeaderToNodeSelectionValueMapping(header, String.valueOf(ch));
            }
         }

         public void endElement(String uri, String localName, String qName) throws SAXException
         {
            currentElementLevelHeader.remove();
         }

         private void addHeaderToNodeSelectionValueMapping(String header, String value)
         {
            assert header != null;

            List<String> nodeSelectionValues = headerToNodeSelectionValueMappings.get(header);
            if (nodeSelectionValues == null)
            {
               nodeSelectionValues = new LinkedList<String>();
               headerToNodeSelectionValueMappings.put(header, nodeSelectionValues);
            }
            nodeSelectionValues.add(value);
         }

         public void endDocument() throws SAXException
         {
            boolean append = isAppend();
            boolean overwrite = isOverwrite();

            for (Entry<String, List<String>> headerToNodeSelectionValueMapping : headerToNodeSelectionValueMappings.entrySet())
            {
               String header = headerToNodeSelectionValueMapping.getKey();
               String[] values = headerToNodeSelectionValueMapping.getValue().toArray(new String[0]);

               if (append)
               {
                  messageHeaders.append(header, values);
               }
               else
               {
                  if (!messageHeaders.isHeaderSet(header) || overwrite)
                  {
                     messageHeaders.set(header, values);
                  }
               }
            }
         }
      });

      try
      {
         source.getXMLReader().parse(source.getInputSource());
      }
      catch (Exception e)
      {
         throw new EbXmlResponseParsingException(e, messageContext);
      }
   }

   private synchronized Map<String, String> getXmlNodeSelectionToHeaderMappings()
   {
      if (xmlNodeSelectionToHeaderMappings == null)
      {
         List<String> xmlNodeSelections = getXmlNodeSelections();
         List<String> headers = getHeaders();

         if (xmlNodeSelections == null || headers == null)
         {
            return null;
         }

         if (headers.size() != xmlNodeSelections.size())
         {
            throw new IllegalStateException();
         }

         Map<String, String> xmlNodeSelectionToHeaderMappings = new HashMap<String, String>(xmlNodeSelections.size());
         for (int i = 0, sz = xmlNodeSelections.size(); i < sz; i++)
         {
            xmlNodeSelectionToHeaderMappings.put(xmlNodeSelections.get(i), headers.get(i));
         }

         this.xmlNodeSelectionToHeaderMappings = xmlNodeSelectionToHeaderMappings;
      }

      return xmlNodeSelectionToHeaderMappings;
   }

   public List<String> getHeaders()
   {
      return headers;
   }

   public synchronized void setHeaders(List<String> headers)
   {
      this.headers = headers;
      xmlNodeSelectionToHeaderMappings = null;
   }

   public List<String> getXmlNodeSelections()
   {
      return xmlNodeSelections;
   }

   public synchronized void setXmlNodeSelections(List<String> xmlNodeSelections)
   {
      this.xmlNodeSelections = xmlNodeSelections;
      xmlNodeSelectionToHeaderMappings = null;
   }

   public boolean isAppend()
   {
      return append;
   }

   public void setAppend(boolean append)
   {
      this.append = append;
   }

   public boolean isOverwrite()
   {
      return overwrite;
   }

   public void setOverwrite(boolean overwrite)
   {
      this.overwrite = overwrite;
   }

   public boolean isExchange()
   {
      return exchange;
   }

   public void setExchange(boolean exchange)
   {
      this.exchange = exchange;
   }
}
