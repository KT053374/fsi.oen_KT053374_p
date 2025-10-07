/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3;

import org.hl7.v3.ActClassControlAct;
import org.hl7.v3.CD;
import org.hl7.v3.ControlActProcess;
import org.hl7.v3.Message;
import org.hl7.v3.ObjectFactory;
import org.hl7.v3.XActMoodIntentEvent;

import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ ProcessLevelEvent.class })
public class Hl7v3DefineControlActProcessStep extends BaseStep implements Hl7v3MessageHeaderConstants, Hl7v3Constants
{
   private static final ObjectFactory hl7v3ObjectFactory = new ObjectFactory();

   @Property
   private volatile String controlActProcess;

   @Property
   private volatile String triggerEvent;

   public Hl7v3DefineControlActProcessStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      defineHl7v3ControlActProcess(event, event.getMessageContext());
   }

   private void defineHl7v3ControlActProcess(final OpenEngineEvent event, final FlowMessageContext messageContext)
         throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final String controlActProcess = getControlActProcess();
      if (controlActProcess == null)
      {
         throw new NullPointerException("[controlActProcess = null]");
      }
      messageHeaders.set(MESSAGE_HEADER_HL7V3_CONTROL_ACT_PROCESS, controlActProcess);

      final String triggerEvent = getTriggerEvent();
      messageHeaders.set(MESSAGE_HEADER_HL7V3_CONTROL_ACT_PROCESS_TRIGGER_EVENT, triggerEvent);

      final String interaction = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_INTERACTION);
      if (interaction == null)
      {
         throw new NullPointerException("interaction");
      }

      @SuppressWarnings("unchecked")
      final Message<ControlActProcess> hl7Message = (Message<ControlActProcess>) messageHeaders.get(MESSAGE_HEADER_HL7V3_MESSAGE);
      if (hl7Message == null)
      {
         throw new NullPointerException("hl7Message");
      }

      final ControlActProcess hl7ControlActProcess = createHl7ControlActProcess(event, messageContext, interaction,
            controlActProcess, triggerEvent);
      hl7Message.setControlActProcess(hl7ControlActProcess);
   }

   private ControlActProcess createHl7ControlActProcess(final OpenEngineEvent event, final FlowMessageContext messageContext,
         final String interaction, final String controlActProcess, final String triggerEvent) throws GeneralProcessLevelException
   {
      final ControlActProcess hl7ControlActProcess;
      try
      {
         hl7ControlActProcess = (ControlActProcess) hl7v3ObjectFactory.getClass()
               .getMethod(
                     "create" + Hl7v3StringUtils.convertArtifactIdentiferToSchemaName(interaction)
                           + Hl7v3StringUtils.convertArtifactIdentiferToSchemaName(controlActProcess) + "ControlActProcess")
               .invoke(hl7v3ObjectFactory);
      }
      catch (Exception e)
      {
         throw new GeneralProcessLevelException(e, messageContext);
      }

      hl7ControlActProcess.setClassCode(ActClassControlAct.CACT);
      hl7ControlActProcess.setMoodCode(XActMoodIntentEvent.EVN);

      // <code>

      final CD code = hl7v3ObjectFactory.createCD();
      code.setCode(triggerEvent);
      code.setCodeSystem(HL7V3_CODE_SYSTEM_OID);

      hl7ControlActProcess.setCode(code);

      // </code>

      return hl7ControlActProcess;
   }

   /**
    * @return the controlActProcess
    */
   public synchronized String getControlActProcess()
   {
      return controlActProcess;
   }

   /**
    * @param controlActProcess
    *           the controlActProcess to set
    */
   public synchronized void setControlActProcess(String controlActProcess)
   {
      this.controlActProcess = controlActProcess;
   }

   /**
    * @return the triggerEvent
    */
   public synchronized String getTriggerEvent()
   {
      return triggerEvent;
   }

   /**
    * @param triggerEvent
    *           the triggerEvent to set
    */
   public synchronized void setTriggerEvent(String triggerEvent)
   {
      this.triggerEvent = triggerEvent;
   }

}
