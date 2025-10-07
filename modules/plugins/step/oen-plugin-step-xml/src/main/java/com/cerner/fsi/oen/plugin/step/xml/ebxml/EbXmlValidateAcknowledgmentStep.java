package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@HandledEventTypes(AcknowledgmentReceivedEvent.class)
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.ebxmlvalidateacknowledgment.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.ebxmlvalidateacknowledgment.description")
public class EbXmlValidateAcknowledgmentStep extends BaseEbXmlProcessRegistryResponseStep
{
   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlvalidateacknowledgment.statuses.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlvalidateacknowledgment.statuses.description")
   @PropertyRequired
   private volatile List<String> statuses;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlvalidateacknowledgment.statuses.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.properties.ebxmlvalidateacknowledgment.statuses.description")
   @PropertyRequired
   private volatile boolean statusRequired = true;

   public EbXmlValidateAcknowledgmentStep()
   {
   }

   @Override
   protected void processResponse(AcknowledgmentReceivedEvent ackEvent, AckMessageContext messageContext, String status,
         String[] errorCodes) throws OpenEngineException, InterruptedException
   {
      if (status == null)
      {
         if (isStatusRequired())
         {
            throw new EbXmlInvalidStatusException(messageContext);
         }
      }
      else
      {
         List<String> statuses = getStatuses();

         if (statuses != null && !statuses.contains(status))
         {
            throw new EbXmlInvalidStatusException(messageContext);
         }
      }
   }

   public List<String> getStatuses()
   {
      return statuses;
   }

   public void setStatuses(List<String> statuses)
   {
      this.statuses = statuses;
   }

   public boolean isStatusRequired()
   {
      return statusRequired;
   }

   public void setStatusRequired(boolean statusRequired)
   {
      this.statusRequired = statusRequired;
   }
}
