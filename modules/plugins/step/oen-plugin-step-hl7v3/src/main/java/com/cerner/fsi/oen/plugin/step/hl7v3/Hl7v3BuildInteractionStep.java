/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;

import org.hl7.v3.Message;

import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ ProcessLevelEvent.class })
public class Hl7v3BuildInteractionStep extends BaseStep implements Hl7v3MessageHeaderConstants, Hl7v3Constants
{
   public Hl7v3BuildInteractionStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      buildHl7v3Interaction(event, event.getMessageContext());
   }

   private void buildHl7v3Interaction(final OpenEngineEvent event, final FlowMessageContext messageContext)
         throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final String interaction = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_INTERACTION);
      if (interaction == null)
      {
         throw new NullPointerException("interaction");
      }

      final Message<?> hl7Message = (Message<?>) messageHeaders.get(MESSAGE_HEADER_HL7V3_MESSAGE);
      if (hl7Message == null)
      {
         throw new NullPointerException("hl7Message");
      }

      final QName hl7Qname = new QName(NAMESPACE_HL7V3, interaction);

      @SuppressWarnings({ "rawtypes", "unchecked" })
      final JAXBElement<?> hl7Xml = new JAXBElement(hl7Qname, hl7Message.getClass(), hl7Message);

      try
      {
         messageContext.transformMessagePayload(XmlMessagePayloadBuilder.createJAXBElementPayload(hl7Xml, JaxbContextCache.get()
               .getOrCreateJaxbContext(JAXB_CONTEXT_PATH, getClass().getClassLoader(), true), "UTF-8"));
      }
      catch (JAXBException e)
      {
         throw new GeneralProcessLevelException(e, messageContext);
      }

      messageHeaders.clear(MESSAGE_HEADER_HL7V3_MESSAGE);
   }
}
