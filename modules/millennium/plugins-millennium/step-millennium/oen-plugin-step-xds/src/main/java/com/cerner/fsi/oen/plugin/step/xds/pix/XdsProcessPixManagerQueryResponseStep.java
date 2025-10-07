/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.pix;

import java.util.LinkedList;
import java.util.List;

import javax.xml.bind.JAXBElement;

import org.hl7.v3.II;
import org.hl7.v3.PIXManagerQueryMessageResponse.PIXQueryMessageResponseControlActProcess;
import org.hl7.v3.PRPAIN201310UV02MFMIMT700711UV01RegistrationEvent;
import org.hl7.v3.PRPAIN201310UV02MFMIMT700711UV01Subject2;
import org.hl7.v3.PRPAMT201304UV02OtherIDs;
import org.hl7.v3.PRPAMT201304UV02Patient;
import org.hl7.v3.PRPAMT201304UV02Person;
import org.hl7.v3.QueryResponseControlActProcess;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3MessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryResponseTranslatedEvent;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes(Hl7v3QueryResponseTranslatedEvent.class)
public class XdsProcessPixManagerQueryResponseStep extends BaseStep implements Hl7v3MessageHeaderConstants,
      Hl7v3QueryMessageHeaderConstants, XdsMessageHeaderConstants
{
   public XdsProcessPixManagerQueryResponseStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)
    */
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      processPixManagerQueryResponse((Hl7v3QueryResponseTranslatedEvent) event);
   }

   private void processPixManagerQueryResponse(Hl7v3QueryResponseTranslatedEvent event) throws XdsPixManagerQueryResponseException,
         InterruptedException
   {
      final AckMessageContext messageContext = event.getMessageContext();
      final QueryResponseControlActProcess hl7QueryResponseControlActProcess = event.getQueryResponseControlActProcess();

      if (!(hl7QueryResponseControlActProcess instanceof PIXQueryMessageResponseControlActProcess))
      {
         throw new XdsPixManagerQueryResponseException(XdsPixManagerQueryResponseException.ERROR_MNEMONIC_PIX_RESP_INVLD,
               messageContext);
      }

      final PIXQueryMessageResponseControlActProcess pixQueryMessageResponseControlActProcess = (PIXQueryMessageResponseControlActProcess) hl7QueryResponseControlActProcess;

      if (pixQueryMessageResponseControlActProcess.getSubject().size() != 1)
      {
         throw new XdsPixManagerQueryResponseException(XdsPixManagerQueryResponseException.ERROR_MNEMONIC_PIX_RESP_INVLD,
               messageContext);
      }

      setCrossReferencedPatientIdentifierMessageHeaders(messageContext, pixQueryMessageResponseControlActProcess);

      getStepManager(event).submitEvent(
            new XdsPixManagerQueryResponseProcessedEvent(messageContext, pixQueryMessageResponseControlActProcess));
   }

   private void setCrossReferencedPatientIdentifierMessageHeaders(MessageContext messageContext,
         PIXQueryMessageResponseControlActProcess pixQueryMessageResponseControlActProcess)
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      // Searching for patient identifiers with roots that should correspond to these request data
      // source roots.
      final String[] dataSourceRoots = (String[]) messageHeaders.get(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_DATA_SOURCE_ROOTS);
      if (dataSourceRoots == null)
      {
         return;
      }

      final List<String> patientIdentifierRoots = new LinkedList<String>();
      final List<String> patientIdentifierExtensions = new LinkedList<String>();

      final PRPAIN201310UV02MFMIMT700711UV01RegistrationEvent registrationEvent = pixQueryMessageResponseControlActProcess.getSubject()
            .get(0)
            .getRegistrationEvent();
      if (registrationEvent != null)
      {
         final PRPAIN201310UV02MFMIMT700711UV01Subject2 subject = registrationEvent.getSubject1();
         if (subject != null)
         {
            final PRPAMT201304UV02Patient patient = subject.getPatient();
            if (patient != null)
            {
               for (II patientId : patient.getId())
               {
                  for (String dataSourceRoot : dataSourceRoots)
                  {
                     // The patient id is one with a root we're looking for.
                     if (dataSourceRoot != null && dataSourceRoot.equals(patientId.getRoot()))
                     {
                        patientIdentifierRoots.add(patientId.getRoot());
                        patientIdentifierExtensions.add(patientId.getExtension());
                     }
                  }
               }

               final JAXBElement<PRPAMT201304UV02Person> patientPerson = patient.getPatientPerson();
               if (patientPerson != null)
               {
                  for (PRPAMT201304UV02OtherIDs asOtherIds : patientPerson.getValue().getAsOtherIDs())
                  {
                     for (II asOtherId : asOtherIds.getId())
                     {
                        for (String dataSourceRoot : dataSourceRoots)
                        {
                           // The patient id is one with a root we're looking for.
                           if (dataSourceRoot != null && dataSourceRoot.equals(asOtherId.getRoot()))
                           {
                              patientIdentifierRoots.add(asOtherId.getRoot());
                              patientIdentifierExtensions.add(asOtherId.getExtension());
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      final MessageHeaders messageExchangeHeaders = messageContext.getMessageExchange().getMessageHeaders();

      messageExchangeHeaders.set(
            XdsPixManagerQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_ROOTS,
            patientIdentifierRoots.toArray(new String[0]));
      messageExchangeHeaders.set(
            XdsPixManagerQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_PIX_MANAGER_QUERY_RESPONSE_PATIENT_IDENTIFIER_EXTENSIONS,
            patientIdentifierExtensions.toArray(new String[0]));
   }
}
