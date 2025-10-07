package com.cerner.fsi.oen.plugin.step.erx;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;

import com.cerner.fsi.common.xml.XMLUtilities;
import com.cerner.fsi.oen.millennium.common.MillenniumInfoImpl;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.erx.exception.EnvironmentValueLookupFailureException;
import com.cerner.fsi.oen.plugin.step.erx.i18n.OenErxStepI18n;
import com.cerner.fsi.oen.step.erx.util.EnvironmentVariable;

/**
 * Step class for eRx inbound workflows which builds custom acknowledgement xml message and
 * sends it to source endpoint.
 *
 * @author [System Integration]
 */
@HandledEventTypes(ProcessLevelEvent.class)
public class ErxBuildAcknowledgementXmlStep extends BaseStep
{

   private static final Logger log = LoggerFactory.getLogger(ErxBuildAcknowledgementXmlStep.class);

   @Override
   public void handleEvent(ProcessLevelEvent event) throws GeneralProcessLevelTypeConversionException, EnvironmentValueLookupFailureException
   {
      FlowMessageContext messageContext = event.getMessageContext();
      SourceMessageContext sourceMessageContext = messageContext.getSourceMessage();
      EnvironmentVariable logical = new EnvironmentVariable();
      
      // extract domain name from the event
      MillenniumInfoImpl millenniumInfo = event.getOenContext().getObject(MillenniumInfoImpl.class,
            MillenniumInfoImpl.MILLENNIUM_INFO_OBJECT_NAME);
      String domain = millenniumInfo.getValueForKey(MillenniumInfoImpl.MILLENNIUM_DOMAIN_NAME);

      String inboundErxMsg = null;
      String ackCode = "000";
      try
      {
         inboundErxMsg = messageContext.getMessagePayload().getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, messageContext);
      }

      Document document = XMLUtilities.getDocumentWithNamespace(inboundErxMsg);

      /* If the xml is malformed, then we will log the error and skip the processing. */
      if (document == null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenErxStepI18n.get("oen.step.erx.ErxBuildRequestXmlStep.err.malformed_xml"), event, event.getName());
         }
         return;
      }
      
      //Check if the message is med history response, verify, status or error.
      if ((XMLUtilities.elementExists(document, "/*:Message/*:Body/*:RxHistoryResponse")) || (XMLUtilities.elementExists(document, "/*:Message/*:Body/*:Status"))
            || (XMLUtilities.elementExists(document, "/*:Message/*:Body/*:Error")) || (XMLUtilities.elementExists(document, "/*:Message/*:Body/*:Verify")))
      {
         ackCode = "010";
      }

      String relatesToMessageID = StringUtils.defaultString(XMLUtilities.getElementValueByName(document, "/*:Message/*:Header/*:MessageID"));
      String to = StringUtils.defaultString(XMLUtilities.getElementValueByName(document, "/*:Message/*:Header/*:From"));
      String from = StringUtils.defaultString(XMLUtilities.getElementValueByName(document, "/*:Message/*:Header/*:To"));
      String rxReferenceNumber = StringUtils.defaultString(XMLUtilities.getElementValueByName(document, "/*:Message/*:Header/*:RxReferenceNumber"));
      String tertiaryId = StringUtils.defaultString(XMLUtilities.getElementValueByName(document, "/*:Message/*:Header/*:Security/*:Receiver/*:TertiaryIdentification"));
          
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
      sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
      String sentTime = sdf.format(new Date());
      
      StringBuilder ackMessage = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
            + "<Message DatatypesVersion=\"20170715\" TransportVersion=\"20170715\" TransactionDomain=\"SCRIPT\" TransactionVersion=\"20170715\" StructuresVersion=\"20170715\" ECLVersion=\"20170715\">\n");
      
      String uuid = UUID.randomUUID().toString();
      
      ackMessage.append("<Header>\n" + "<To Qualifier=\"P\">")
            .append(to)
            .append("</To>\n")
            .append("<From Qualifier=\"D\">")
            .append(from)
            .append("</From>\n")
            .append("<MessageID>")
            .append(uuid.substring(0, Math.min(uuid.length(), 30))) //Make sure that it has maximum of 30 characters.
            .append("</MessageID>\n")
            .append("<RelatesToMessageID>")
            .append(relatesToMessageID)
            .append("</RelatesToMessageID>\n")
            .append("<SentTime>")
            .append(sentTime)
            .append("</SentTime>\n");
      
      if (StringUtils.isNotBlank(tertiaryId))
      {
         ackMessage.append("<Security>\n<Sender>\n<TertiaryIdentification>")
               .append(tertiaryId)
               .append("</TertiaryIdentification>\n</Sender>\n</Security>");
      }
      
      ackMessage.append("<SenderSoftware>\n" + "<SenderSoftwareDeveloper>Cerner Corporation</SenderSoftwareDeveloper>\n"
            + "            <SenderSoftwareProduct>PowerChart</SenderSoftwareProduct>\n"
            + "            <SenderSoftwareVersionRelease>2018.01</SenderSoftwareVersionRelease>\n" + "</SenderSoftware>\n");
      
      // append <TestMessage> element only if environment is not PROD
      if (logical.getTestMessageIndicator(domain, messageContext))
      {
         ackMessage.append("<TestMessage>1</TestMessage>\n");
      }
      
      if (StringUtils.isNotBlank(rxReferenceNumber))
      {
         ackMessage.append("<RxReferenceNumber>").append(rxReferenceNumber).append("</RxReferenceNumber>\n");
      }
      
      ackMessage.append("</Header>\n" + "<Body>\n" + " <Status>\n" + "<Code>"+ackCode+"</Code>\n"
            + "</Status>\n" + "</Body>\n" + "</Message>");

      sourceMessageContext.transformAckMessagePayload(MessagePayloadBuilder.create(ackMessage.toString()));

   }
   
}