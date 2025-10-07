package com.cerner.fsi.oen.plugin.step.core.mllp;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

/**
 * The <code>MllpProtocolWrapStep</code> will wrap the payload, using the MLLP Protocol. The
 * protocol adds the following characters:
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
@HandledEventTypes({ ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.mllpprotocolwrapstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.mllpprotocolwrapstep.description")
public class MllpProtocolWrapStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(MllpProtocolWrapStep.class);
   private static final char START_OF_BLOCK = '\u000b'; //(vt) 11 0x0b
   private static final char END_OF_BLOCK = '\u001c'; //(fs) 28 0x1c
   private static final char CARRIAGE_RETURN = 13; //(cr) 13  0x0d

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      wrapPayload(event.getMessageContext());
   }

   /**
    * Wrap the payload adding the MLLP begin and end characters.
    * 
    * @param messageContext
    *           The message context
    * @throws GeneralProcessLevelTypeConversionException
    *            If an issue occurs converting the payload.
    */
   private void wrapPayload(final MessageContext messageContext) throws GeneralProcessLevelTypeConversionException
   {
      FlowMessageContext flowMessageContext = MessageContextUtils.getFlowMessage(messageContext);

      try
      {
         String payload = flowMessageContext.getMessagePayload().getContent(String.class);

         //The payload needs to contain at least one character per the MLLP Protocol specification:
         //1. Start Block character (1 byte). ASCII VT, i.e., 0x0B. 
         //2. Data (variable number of bytes). This is the HL7 data content of the Block. The data can 
         //contain any single-byte values greater than 0x1F (see below for a discussion of issues related 
         //to character encodings) and the ASCII carriage return character, CR. 
         //3. End Block character (1 byte). ASCII FS, i.e., 0x1C. 
         //4. Carriage Return (1 byte). ASCII CR character, i.e., 0x0D. 
         if (StringUtils.isNotBlank(payload))
         {
            StringBuilder builder = new StringBuilder();
            builder.append(START_OF_BLOCK);
            builder.append(payload);
            builder.append(END_OF_BLOCK);
            builder.append(CARRIAGE_RETURN);

            String wrappedPayload = builder.toString();

            MessagePayload<String> messagePayload = MessagePayloadBuilder.createStringPayload(wrappedPayload);

            flowMessageContext.transformMessagePayload(messagePayload);

            if (log.isTraceEnabled())
            {
               log.trace("The payload is being wrapped with the MLLP start, end and carriage return characters.");
            }
         }
         else
         {
            if (log.isTraceEnabled())
            {
               log.trace("The payload must conatin at least 1 character to qualify for MLLP wrapping.");
            }
         }
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, flowMessageContext);
      }
   }

}