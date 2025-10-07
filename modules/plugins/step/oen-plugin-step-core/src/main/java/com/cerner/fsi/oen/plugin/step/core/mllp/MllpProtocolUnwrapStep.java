package com.cerner.fsi.oen.plugin.step.core.mllp;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

/**
 * The <code>MllpProtocolUnwrapStep</code> will unwrap the payload, that supports the MLLP Protocol.
 * The protocol removes the following characters, if the payload is properly wrapped i.e.
 * <tt>VTpayloadFSCR</tt>:
 * <ul>
 * <li>Start Block character (1 byte). ASCII <tt>VT</tt> , i.e., <tt>0x0B</tt>, Unicode
 * <tt>\u000b</tt></li>
 * <li>End Block character (1 byte). ASCII <tt>FS</tt> , i.e., <tt>0x1C</tt>, Unicode
 * <tt>\u001c</tt></li>
 * <li>Carriage Return (1 byte). The ASCII carriage return character, i.e., <tt>0x0D</tt>, character
 * <tt>13</tt></li>
 * </ul>
 * 
 * @author [System Integration]
 */
@HandledEventTypes({ MessageLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.mllpprotocolunwrapstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.mllpprotocolunwrapstep.description")
public class MllpProtocolUnwrapStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(MllpProtocolUnwrapStep.class);
   private static final char START_OF_BLOCK = '\u000b'; //(vt) 11 0x0b
   private static final char END_OF_BLOCK = '\u001c'; //(fs) 28 0x1c
   private static final char CARRIAGE_RETURN = 13; //(cr) 13  0x0d

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      unwrapPayload(event.getMessageContext());
   }

   /**
    * Unwrap the payload removing the MLLP begin and end characters.
    * 
    * @param messageContext
    *           The message context
    * @throws GeneralMessageLevelTypeConversionException
    *            If an issue occurs converting the payload.
    */
   private void unwrapPayload(final MessageContext messageContext) throws GeneralMessageLevelTypeConversionException
   {
      //Get the AckMessageContext from the AcknowledgableMessageContext.AckMessageContext, 
      //or the AckMessageContext directly.
      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(messageContext);

      if (ackMessageContext != null)
      {
         String wrappedPayload = null;

         try
         {
            wrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralMessageLevelTypeConversionException(e, messageContext);
         }

         //The wrapped payload needs to contain the minimum 3 protocol characters, and at
         //least 1 additional character. We don't validate the single data character, just that
         //one exists.
         //Per the MLLP Protocol specification:
         //1. Start Block character (1 byte). ASCII VT, i.e., 0x0B. 
         //2. Data (variable number of bytes). This is the HL7 data content of the Block. The data can 
         //contain any single-byte values greater than 0x1F (see below for a discussion of issues related 
         //to character encodings) and the ASCII carriage return character, CR. 
         //3. End Block character (1 byte). ASCII FS, i.e., 0x1C. 
         //4. Carriage Return (1 byte). ASCII CR character, i.e., 0x0D.
         if (StringUtils.isNotBlank(wrappedPayload) && wrappedPayload.length() >= 4)
         {
            String payload = wrappedPayload;
            int payloadLength = payload.length();

            if (payload.charAt(0) == START_OF_BLOCK && payload.charAt(payloadLength - 2) == END_OF_BLOCK
                  && payload.charAt(payloadLength - 1) == CARRIAGE_RETURN)
            {
               StringBuilder build = new StringBuilder(payload);
               build.delete(payloadLength - 2, payloadLength);
               build.deleteCharAt(0);
               payload = build.toString();

               if (log.isTraceEnabled())
               {
                  log.trace("The payload contains the required MLLP start, end or carriage return characters for unwrapping.");
               }
            }
            else
            {
               if (log.isTraceEnabled())
               {
                  log.trace("The payload does not contain the required MLLP start, end or carriage return characters.");
               }
            }

            MessagePayload<String> messagePayload = MessagePayloadBuilder.createStringPayload(payload,
                  new StringToBytesTypeConverter(getCharset(ackMessageContext)));

            ackMessageContext.transformMessagePayload(messagePayload);
         }
         else
         {
            if (log.isTraceEnabled())
            {
               log.trace("The payload must be at least 4 characters to qualify for MLLP unwrapping.");
            }
         }
      }
      else
      {
         throw new IllegalStateException(OenCoreStepI18n.get("com.cerner.fsi.oen.plugin.step.core.err.no_ack_message_context"));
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

}