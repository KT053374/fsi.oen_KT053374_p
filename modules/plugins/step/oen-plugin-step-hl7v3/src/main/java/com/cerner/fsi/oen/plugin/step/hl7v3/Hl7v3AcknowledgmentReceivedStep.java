package com.cerner.fsi.oen.plugin.step.hl7v3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.xml.bind.JAXBElement;

import org.apache.commons.lang.StringUtils;
import org.hl7.v3.MCCIMT000300UV01Acknowledgement;
import org.hl7.v3.MCCIMT000300UV01AcknowledgementDetail;
import org.hl7.v3.MessageResponse;
import org.hl7.v3.ST;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.core.receiveack.MalformedAcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;
import com.cerner.fsi.oen.xml.bind.JaxbUtils;

@HandledEventTypes(AcknowledgmentReceivedEvent.class)
public class Hl7v3AcknowledgmentReceivedStep extends BaseStep implements Hl7v3MessageHeaderConstants, Hl7v3Constants
{
   private static final Logger log = LoggerFactory.getLogger(Hl7v3AcknowledgmentReceivedStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.typecodes.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.typecodes.description")
   @PropertyRequired
   private List<String> typeCodes;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.detailcodes.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.detailcodes.description")
   @PropertyRequired
   private List<String> detailCodes;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.success.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.success.description")
   @PropertyRequired
   private boolean success = true;

   @Property
   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.disposition.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.step.properties.hl7v3acknowledgmentreceived.disposition.description")
   @PropertyRequired
   private String disposition;

   public Hl7v3AcknowledgmentReceivedStep()
   {
   }

   protected void handleEvent(final MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      final AcknowledgmentReceivedEvent ackEvent = (AcknowledgmentReceivedEvent) event;
      final AckMessageContext messageContext = ackEvent.getMessageContext();
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      // Short-circuit determining the disposition if it's already been determined.
      if (messageHeaders.isHeaderSet(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DISPOSITION))
      {
         return;
      }

      processResponse(ackEvent, messageContext);

      final String typeCode = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_TYPE_CODE);
      final String[] ackDetailCodes = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_CODES);

      if (log.isTraceEnabled())
      {
         log.trace("[typeCode = " + typeCode + "], [ackDetailCodes = " + Arrays.toString(ackDetailCodes) + "]");
      }

      if (typeCode == null)
      {
         throw new MalformedAcknowledgmentReceivedException(messageContext);
      }

      boolean dispositionDetermined = false;

      final List<String> typeCodes = getTypeCodes();
      final boolean success = isSuccess();

      String disposition = getDisposition();
      if (disposition == null)
      {
         disposition = success ? "success" : "failure";
      }

      if (typeCodes == null || typeCodes.contains(typeCode))
      {
         final List<String> matchDetailCodes = getDetailCodes();
         if (matchDetailCodes != null)
         {
            if (ackDetailCodes != null)
            {
               for (String detailCode1 : matchDetailCodes)
               {
                  for (String detailCode2 : ackDetailCodes)
                  {
                     if (detailCode1.equals(detailCode2))
                     {
                        dispositionDetermined = true;
                        break;
                     }
                  }
               }
            }
         }
         else
         {
            dispositionDetermined = true;
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[dispositionDetermined = " + dispositionDetermined + "]");
      }

      if (dispositionDetermined)
      {
         messageHeaders.set(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DISPOSITION, disposition);

         if (log.isTraceEnabled())
         {
            log.trace("[success = " + success + "], [disposition = " + disposition + "]");
         }

         getStepManager(event).submitEvent(
               success ? new Hl7v3AcknowledgmentReceivedEvent(messageContext, typeCode, disposition)
                     : new Hl7v3NonacknowledgmentReceivedException(messageContext, typeCode, disposition));
      }
   }

   private void processResponse(final AcknowledgmentReceivedEvent ackEvent, final MessageContext messageContext)
         throws GeneralMessageLevelTypeConversionException, MalformedAcknowledgmentReceivedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      // Short-circuit processing the acknowledgment if it's already been processed.
      if (messageHeaders.isHeaderSet(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_TYPE_CODE))
      {
         return;
      }

      extractAckDataUsingJAXB(ackEvent, messageContext);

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

         log.debug(OenHl7v3StepI18n.get("oen.step.xml.ebxmlacknowledgmentreceived.response", ackEvent, payload));
      }
   }

   private void extractAckDataUsingJAXB(final AcknowledgmentReceivedEvent ackEvent, final MessageContext messageContext)
         throws GeneralMessageLevelTypeConversionException, MalformedAcknowledgmentReceivedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      final JAXBElement<?> hl7Xml;
      try
      {
         hl7Xml = messagePayload.getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      if (!(hl7Xml.getValue() instanceof MessageResponse))
      {
         throw new MalformedAcknowledgmentReceivedException(ackEvent.getMessageContext());
      }

      final MessageResponse<?> hl7MessageResponse = (MessageResponse<?>) hl7Xml.getValue();

      final List<MCCIMT000300UV01Acknowledgement> hl7Acknowledgements = hl7MessageResponse.getAcknowledgement();

      // Only support acknowledgment of a single message for now.
      if (hl7Acknowledgements.size() != 1)
      {
         throw new MalformedAcknowledgmentReceivedException(ackEvent.getMessageContext());
      }

      final MCCIMT000300UV01Acknowledgement hl7Acknowledgement = hl7Acknowledgements.get(0);

      // Set the acknowledgement type code if it exists.
      if (hl7Acknowledgement.getTypeCode() != null)
      {
         if (hl7Acknowledgement.getTypeCode().getCode() != null)
         {
            messageHeaders.set(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_TYPE_CODE, hl7Acknowledgement.getTypeCode().getCode());
         }
      }

      final List<String> ackDetailCodes = new ArrayList<String>();
      final List<String> ackDetailTexts = new ArrayList<String>();
      final List<String> ackDetailLocations = new ArrayList<String>();

      for (int i = 0; i < hl7Acknowledgement.getAcknowledgementDetail().size(); i++)
      {
         final MCCIMT000300UV01AcknowledgementDetail ackDetail = hl7Acknowledgement.getAcknowledgementDetail().get(i);

         // Associated arrays, should all have the same number of indices reflecting the detail
         // count,
         // with nulls when there was no value for the detail.
         ackDetailCodes.add(i, null);
         ackDetailTexts.add(i, null);
         ackDetailLocations.add(i, null);

         if (ackDetail.getCode() != null)
         {
            ackDetailCodes.set(i, ackDetail.getCode().getCode());
         }
         if (ackDetail.getText() != null)
         {
            ackDetailTexts.set(i, JaxbUtils.getStringContent(ackDetail.getText().getContent()));
         }
         if (ackDetail.getLocation() != null)
         {
            ackDetailLocations.set(i, concatenateSTs(ackDetail.getLocation()));
         }
      }

      assert ackDetailCodes.size() == ackDetailTexts.size() && ackDetailCodes.size() == ackDetailLocations.size();

      messageHeaders.set(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_CODES, ackDetailCodes.toArray(new String[0]));
      messageHeaders.set(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_TEXTS, ackDetailTexts.toArray(new String[0]));
      messageHeaders.set(MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_LOCATIONS, ackDetailLocations.toArray(new String[0]));
   }

   private String concatenateSTs(List<ST> sts)
   {
      List<String> content = new ArrayList<String>(sts.size());
      for (ST st : sts)
      {
         content.add(JaxbUtils.getStringContent(st.getContent()));
      }

      return StringUtils.join(content, ",");
   }

   public List<String> getTypeCodes()
   {
      return typeCodes;
   }

   public void setTypeCodes(List<String> typeCodes)
   {
      this.typeCodes = typeCodes;
   }

   public List<String> getDetailCodes()
   {
      return detailCodes;
   }

   public void setDetailCodes(List<String> detailCodes)
   {
      this.detailCodes = detailCodes;
   }

   public boolean isSuccess()
   {
      return success;
   }

   public void setSuccess(boolean success)
   {
      this.success = success;
   }

   public String getDisposition()
   {
      return disposition;
   }

   public void setDisposition(String disposition)
   {
      this.disposition = disposition;
   }
}
