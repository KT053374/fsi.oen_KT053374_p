package com.cerner.fsi.oen.plugin.step.xds.error;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.common.constants.datamap.ErrorReltnParentEntityName;
import com.cerner.fsi.common.dataaccess.SiErrorReltnDataAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiErrorObject;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3MessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3NonacknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3NegativeQueryResponseTranslatedException;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryResponseTranslatedEvent;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryResponseTranslationException;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsMetadataException;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsTranslateMetadataException;
import com.cerner.fsi.oen.plugin.step.xds.pix.XdsPixManagerQueryResponseException;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsDocumentException;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsMessageLevelDocumentException;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsProcessLevelDocumentException;
import com.cerner.fsi.oen.plugin.step.xds.transform.XdsTransformException;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlAcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlNonacknowledgmentReceivedException;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@HandledEventTypes({ XdsTransformException.class, EbXmlAcknowledgmentReceivedEvent.class,
      EbXmlNonacknowledgmentReceivedException.class, Hl7v3AcknowledgmentReceivedEvent.class,
      Hl7v3NonacknowledgmentReceivedException.class, Hl7v3QueryResponseTranslatedEvent.class,
      Hl7v3QueryResponseTranslationException.class, XdsPixManagerQueryResponseException.class, XdsTranslateMetadataException.class,
      XdsMetadataException.class, XdsMessageLevelDocumentException.class, XdsProcessLevelDocumentException.class,
      AcknowledgmentReceivedException.class, GeneralMessageLevelException.class, GeneralProcessLevelException.class,
        ReceiveAcknowledgmentException.class })
public class XdsErrorLogStep extends BaseStep implements XdsMessageHeaderConstants, Hl7v3MessageHeaderConstants
{
   protected static final String ERROR_MNEMONIC_GEN_MSG_ERR = "GEN_MSG_ERR";

   protected static final String ERROR_MNEMONIC_GEN_PROC_ERR = "GEN_PROC_ERR";

   protected volatile String domain;

   protected volatile SiErrorReltnDataAccessManager siErrorReltnDataAccessManager;
   
   private static final Logger log = LoggerFactory.getLogger(XdsErrorLogStep.class);

   public XdsErrorLogStep()
   {
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      xdsErrorLog(event, event.getMessageContext());
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      xdsErrorLog(event, event.getMessageContext());
   }

   private void xdsErrorLog(OpenEngineEvent event, MessageContext messageContext) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsTransformException)
      {
         logXdsTransformErrors((XdsTransformException) event, messageContext);
      }
      else if (event instanceof EbXmlAcknowledgmentReceivedEvent || event instanceof EbXmlNonacknowledgmentReceivedException)
      {
         logEbXmlErrors(event, messageContext);
      }
      else if (event instanceof Hl7v3AcknowledgmentReceivedEvent || event instanceof Hl7v3NonacknowledgmentReceivedException
            || event instanceof Hl7v3QueryResponseTranslatedEvent || event instanceof Hl7v3QueryResponseTranslationException)
      {
         logHl7v3Errors(event, messageContext);
      }
      else if (event instanceof XdsPixManagerQueryResponseException)
      {
         logPixResponseErrors((XdsPixManagerQueryResponseException) event, messageContext);
      }
      else if (event instanceof XdsTranslateMetadataException)
      {
         logTranslateMetadataErrors((XdsTranslateMetadataException) event, messageContext);
      }
      else if (event instanceof XdsMetadataException)
      {
         logMetadataErrors((XdsMetadataException) event, messageContext);
      }
      else if (event instanceof XdsMessageLevelDocumentException || event instanceof XdsProcessLevelDocumentException)
      {
         logDocumentErrors((XdsDocumentException) event, messageContext);
      }
      else
      {
         logGeneralErrors((OpenEngineException) event, messageContext);
      }
   }

   private void logXdsTransformErrors(XdsTransformException event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId,
            new String[] { event.getRootCauseErrorMnemonic() }, new String[] { event.getMessage() });
   }

   private void logEbXmlErrors(OpenEngineEvent event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      String[] errorCodes = (String[]) messageHeaders.get(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES);
      String[] errorCodeContexts = (String[]) messageHeaders.get(MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS);

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId, errorCodes,
            errorCodeContexts);
   }

   private void logHl7v3Errors(OpenEngineEvent event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      String[] ackDetailCodes = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_CODES);
      String[] ackDetailTexts = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_TEXTS);
      String[] ackDetailLocations = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_LOCATIONS);

      List<String> errorCodes = new LinkedList<String>();
      List<String> errorTexts = new LinkedList<String>();

      // If the event is a negative query response, then the first error code and text should be the
      // query response code and a plain-text description of the code, followed by acknowledgment
      // detail type codes if any exist.
      if (event instanceof Hl7v3NegativeQueryResponseTranslatedException)
      {
         String responseCode = ((Hl7v3NegativeQueryResponseTranslatedException) event).getResponseCode();
         if (responseCode == null)
         {
            throw new NullPointerException("responseCode");
         }

         errorCodes.add(responseCode);

         String responseCodeErrorText;
         if (Hl7v3QueryConstants.QUERY_RESPONSE_CODE_NF.equals(responseCode))
         {
            responseCodeErrorText = OenXdsStepI18n.get("oen.step.xds.error_log.hl7v3_query_response_code_nf");
         }
         else if (Hl7v3QueryConstants.QUERY_RESPONSE_CODE_QE.equals(responseCode))
         {
            responseCodeErrorText = OenXdsStepI18n.get("oen.step.xds.error_log.hl7v3_query_response_code_qe");
         }
         else
         {
            responseCodeErrorText = null;
         }
         errorTexts.add(responseCodeErrorText);
      }

      if (ackDetailCodes != null)
      {
         errorCodes.addAll(Arrays.asList(ackDetailCodes));
      }

      if (ackDetailTexts != null)
      {
         if (ackDetailLocations != null)
         {
            int len = ackDetailTexts.length;

            if (len != ackDetailLocations.length)
            {
               throw new IllegalStateException(OenXdsStepI18n.get("oen.step.xds.error_log.err.ack_detail_texts_locations_length",
                     ackDetailTexts.length, ackDetailLocations.length));
            }

            for (int i = 0; i < len; i++)
            {
               errorTexts.add((ackDetailTexts[i] != null ? ackDetailTexts[i] : "")
                     + (ackDetailLocations[i] != null && ackDetailLocations[i].length() > 0 ? " [" + ackDetailLocations[i] + "]"
                           : ""));
            }
         }
         else
         {
            errorTexts.addAll(Arrays.asList(ackDetailTexts));
         }
      }
      else if (ackDetailLocations != null)
      {
         errorTexts.addAll(Arrays.asList(ackDetailLocations));
      }

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId,
            errorCodes.toArray(new String[0]), errorTexts.toArray(new String[0]));
   }

   private void logPixResponseErrors(XdsPixManagerQueryResponseException event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId,
            new String[] { event.getRootCauseErrorMnemonic() }, new String[] { event.getMessage() });
   }

   private void logTranslateMetadataErrors(XdsTranslateMetadataException event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId,
            new String[] { event.getRootCauseErrorMnemonic() }, new String[] { event.getMessage() });
   }

   private void logMetadataErrors(XdsMetadataException event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId,
            new String[] { event.getRootCauseErrorMnemonic() }, new String[] { event.getMessage() });
   }

   private void logDocumentErrors(XdsDocumentException event, MessageContext messageContext)
   {
      XDSDocument document = event.getDocument();
      if (document == null)
      {
         throw new NullPointerException("document");
      }

      long siXdocMetadataId = document.getSiXdocMetadataId();

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_METADATA, siXdocMetadataId > 0 ? siXdocMetadataId : null,
            new String[] { event.getRootCauseErrorMnemonic() }, new String[] { event.getMessage() });

      if (document instanceof XDSOnDemandDocument)
      {
         long instanceSiXdocMetadataId = ((XDSOnDemandDocument) document).getInstanceSiXdocMetadataId();

         logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_METADATA,
               instanceSiXdocMetadataId > 0 ? instanceSiXdocMetadataId : null, new String[] { event.getRootCauseErrorMnemonic() },
               new String[] { event.getMessage() });
      }
   }

   private void logGeneralErrors(OpenEngineException event, MessageContext messageContext)
   {
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Number siXdocQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);

      String errorMnemonic = event instanceof MessageLevelEvent ? ERROR_MNEMONIC_GEN_MSG_ERR : ERROR_MNEMONIC_GEN_PROC_ERR;

      logErrors(event, messageContext, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId,
            new String[] { errorMnemonic }, new String[] { event.getMessage() });
   }

   private void logErrors(OpenEngineEvent event, MessageContext messageContext,
         ErrorReltnParentEntityName errorReltnParentEntityName, Number parentEntityId, String[] errorCodes, String[] errorTexts)
   {
      if (errorCodes == null)
      {
         return;
      }
      if (parentEntityId == null)
      {
         return;
      }

      if (errorTexts != null && errorTexts.length == 0)
      {
         errorTexts = null;
      }

      if (errorTexts != null && errorTexts.length != errorCodes.length)
      {
         throw new IllegalStateException(OenXdsStepI18n.get("oen.step.xds.error_log.err.error_texts_codes_length",
               errorTexts.length, errorCodes.length));
      }

      SiErrorReltnDataAccessManager siErrorReltnDataAccessManager = getSiErrorReltnDataAccessManager(event);

      for (int i = 0; i < errorCodes.length; i++)
      {
         String errorCode = errorCodes[i];
         String errorText = errorTexts != null ? errorTexts[i] : null;

         if (errorCode != null)
         {
            if (errorCode.length() > 50)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("Character length of errorCode is greater than 50. It will get trimmed.");
               }
               errorCode = errorCode.substring(0,50);
            }
            
            SiErrorObject siErrorObject = new SiErrorObject(errorReltnParentEntityName, parentEntityId.longValue(), errorCode,
                  errorText);

            Number messageLogId = (Number) messageContext.getMessageHeaders().get(
                  AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);
            if (messageLogId != null)
            {
               siErrorObject.setSiMessageLogId(messageLogId.longValue());
            }

            siErrorReltnDataAccessManager.writeSiErrorReltn(siErrorObject);
         }
      }
   }

   synchronized SiErrorReltnDataAccessManager getSiErrorReltnDataAccessManager(OpenEngineEvent event)
   {
      if (siErrorReltnDataAccessManager == null)
      {
         siErrorReltnDataAccessManager = SiErrorReltnDataAccessManager.getManager(getDomain(event));
      }
      return siErrorReltnDataAccessManager;
   }

   private synchronized String getDomain(OpenEngineEvent event)
   {
      if (domain == null)
      {
         MillenniumInfo millenniumInfo = event.getOenContext().getObject(MillenniumInfo.class,
               MillenniumInfo.MILLENNIUM_INFO_OBJECT_NAME);
         domain = millenniumInfo.getValueForKey(MillenniumInfo.MILLENNIUM_DOMAIN_NAME);
      }
      return domain;
   }

}
