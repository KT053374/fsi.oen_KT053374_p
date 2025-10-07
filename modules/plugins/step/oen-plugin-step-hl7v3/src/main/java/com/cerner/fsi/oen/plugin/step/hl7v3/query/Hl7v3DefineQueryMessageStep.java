/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3.query;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import javax.xml.bind.JAXBElement;

import org.hl7.v3.CS;
import org.hl7.v3.II;
import org.hl7.v3.ObjectFactory;
import org.hl7.v3.PRPAMT201307UV02DataSource;
import org.hl7.v3.PRPAMT201307UV02ParameterList;
import org.hl7.v3.PRPAMT201307UV02PatientIdentifier;
import org.hl7.v3.PRPAMT201307UV02QueryByParameter;
import org.hl7.v3.QueryControlActProcess;
import org.hl7.v3.QueryMessageRequest;
import org.hl7.v3.ST;

import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3Constants;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3MessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3StringUtils;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ ProcessLevelEvent.class })
public class Hl7v3DefineQueryMessageStep extends BaseStep implements Hl7v3MessageHeaderConstants, Hl7v3Constants
{
   private static final ObjectFactory hl7v3ObjectFactory = new ObjectFactory();

   @Property
   private volatile String statusCode = "new";

   @Property
   private volatile String responsePriorityCode = "I";

   public Hl7v3DefineQueryMessageStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      defineHl7v3QueryMessage(event, event.getMessageContext());
   }

   private void defineHl7v3QueryMessage(final OpenEngineEvent event, final FlowMessageContext messageContext)
         throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      @SuppressWarnings("unchecked")
      final QueryMessageRequest<QueryControlActProcess> hl7QueryMessage = (QueryMessageRequest<QueryControlActProcess>) messageHeaders.get(MESSAGE_HEADER_HL7V3_MESSAGE);
      if (hl7QueryMessage == null)
      {
         throw new NullPointerException("hl7QueryMessage");
      }

      final QueryControlActProcess hl7QueryControlActProcess = hl7QueryMessage.getControlActProcess();
      if (hl7QueryControlActProcess == null)
      {
         throw new NullPointerException("hl7QueryControlActProcess");
      }

      final String interaction = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_INTERACTION);
      if (interaction == null)
      {
         throw new NullPointerException("interaction");
      }

      final String controlActProcess = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_CONTROL_ACT_PROCESS);
      if (controlActProcess == null)
      {
         throw new NullPointerException("controlActProcess");
      }

      final JAXBElement<PRPAMT201307UV02QueryByParameter> hl7QueryByParameter = createHl7QueryByParameter(event, messageContext,
            interaction, controlActProcess);

      hl7QueryControlActProcess.setQueryByParameter(hl7QueryByParameter);
   }

   @SuppressWarnings("unchecked")
   private JAXBElement<PRPAMT201307UV02QueryByParameter> createHl7QueryByParameter(final OpenEngineEvent event,
         final FlowMessageContext messageContext, final String interaction, final String controlActProcess)
         throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      // TODO configurable type behind QueryByParameter interface
      final PRPAMT201307UV02QueryByParameter hl7QueryByParameter = hl7v3ObjectFactory.createPRPAMT201307UV02QueryByParameter();

      final JAXBElement<PRPAMT201307UV02QueryByParameter> hl7QueryByParameterElement;
      try
      {
         hl7QueryByParameterElement = (JAXBElement<PRPAMT201307UV02QueryByParameter>) hl7v3ObjectFactory.getClass()
               .getMethod(
                     "create" + Hl7v3StringUtils.convertArtifactIdentiferToSchemaName(interaction)
                           + Hl7v3StringUtils.convertArtifactIdentiferToSchemaName(controlActProcess)
                           + "ControlActProcessQueryByParameter", PRPAMT201307UV02QueryByParameter.class)
               .invoke(hl7v3ObjectFactory, hl7QueryByParameter);
      }
      catch (Exception e)
      {
         throw new GeneralProcessLevelException(e, messageContext);
      }

      // <queryId>

      final II queryId = hl7v3ObjectFactory.createII();
      queryId.setRoot(UUID.randomUUID().toString());

      hl7QueryByParameter.setQueryId(queryId);

      // </queryId>

      // <statusCode>

      final String statusCode = getStatusCode();
      if (statusCode != null)
      {
         CS statusCodeCS = hl7v3ObjectFactory.createCS();
         statusCodeCS.setCode(statusCode);

         hl7QueryByParameter.setStatusCode(statusCodeCS);
      }

      // </statusCode>

      // <responsePriorityCode>

      final String responsePriorityCode = getResponsePriorityCode();
      if (responsePriorityCode != null)
      {
         CS responsePriorityCodeCS = hl7v3ObjectFactory.createCS();
         responsePriorityCodeCS.setCode(statusCode);

         hl7QueryByParameter.setResponsePriorityCode(responsePriorityCodeCS);
      }

      // </responsePriorityCode>

      // <parameterList>

      final PRPAMT201307UV02ParameterList parameterList = hl7v3ObjectFactory.createPRPAMT201307UV02ParameterList();

      hl7QueryByParameter.setParameterList(parameterList);

      //    <dataSource>

      final String[] dataSourceRoots = (String[]) messageHeaders.get(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_DATA_SOURCE_ROOTS);
      if (dataSourceRoots != null)
      {
         for (int i = 0; i < dataSourceRoots.length; i++)
         {
            PRPAMT201307UV02DataSource dataSource = hl7v3ObjectFactory.createPRPAMT201307UV02DataSource();

            parameterList.getDataSource().add(dataSource);

            //       <value>

            II dataSourceValue = hl7v3ObjectFactory.createII();
            dataSourceValue.setRoot(dataSourceRoots[i]);

            dataSource.setValue(new ArrayList<II>(Collections.singletonList(dataSourceValue)));

            //       </value>

            //       <semanticsText>

            ST dataSourceSemanticsText = hl7v3ObjectFactory.createST();
            dataSourceSemanticsText.setContent(Arrays.asList(new Serializable[] { "DataSource.Id" }));

            dataSource.setSemanticsText(dataSourceSemanticsText);

            //       </semanticsText>
         }
      }

      //    </dataSource>

      //    <patientIdentifier>

      final String[] patientIdentifierRoots = (String[]) messageHeaders.get(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_PATIENT_IDENTIFIER_ROOTS);
      if (patientIdentifierRoots != null)
      {
         final String[] patientIdentifierExtensions = (String[]) messageHeaders.get(Hl7v3QueryMessageHeaderConstants.MESSAGE_HEADER_HL7V3_QUERY_PARAMETER_PATIENT_IDENTIFIER_EXTENSIONS);
         if (patientIdentifierExtensions.length != patientIdentifierRoots.length)
         {
            throw new IllegalStateException(OenHl7v3StepI18n.get("oen.step.hl7v3.err.patient_identifier_extensions_roots_length",
                  patientIdentifierExtensions.length, patientIdentifierRoots.length));
         }

         for (int i = 0; i < patientIdentifierRoots.length; i++)
         {
            PRPAMT201307UV02PatientIdentifier patientIdentifier = hl7v3ObjectFactory.createPRPAMT201307UV02PatientIdentifier();

            parameterList.getPatientIdentifier().add(patientIdentifier);

            //       <value>

            II patientIdentifierValue = hl7v3ObjectFactory.createII();
            patientIdentifierValue.setRoot(patientIdentifierRoots[i]);

            if (patientIdentifierExtensions[i] != null)
            {
               patientIdentifierValue.setExtension(patientIdentifierExtensions[i]);
            }

            patientIdentifier.setValue(new ArrayList<II>(Collections.singletonList(patientIdentifierValue)));

            //       </value>

            //       <semanticsText>

            ST patientIdentifierSemanticsText = hl7v3ObjectFactory.createST();
            patientIdentifierSemanticsText.setContent(Arrays.asList(new Serializable[] { "Patient.Id" }));

            patientIdentifier.setSemanticsText(patientIdentifierSemanticsText);

            //       </semanticsText>
         }
      }

      //    </patientIdentifier>

      // </parameterList>

      return hl7QueryByParameterElement;
   }

   /**
    * @return the statusCode
    */
   public synchronized String getStatusCode()
   {
      return statusCode;
   }

   /**
    * @param statusCode
    *           the statusCode to set
    */
   public synchronized void setStatusCode(String statusCode)
   {
      this.statusCode = statusCode;
   }

   /**
    * @return the responsePriorityCode
    */
   public synchronized String getResponsePriorityCode()
   {
      return responsePriorityCode;
   }

   /**
    * @param responsePriorityCode
    *           the responsePriorityCode to set
    */
   public synchronized void setResponsePriorityCode(String responsePriorityCode)
   {
      this.responsePriorityCode = responsePriorityCode;
   }

}