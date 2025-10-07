package com.cerner.fsi.oen.plugin.step.esi;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.esi.i18n.OenEsiStepI18n;

@TypeDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.esiinvalidcontributorsystemexception.display")
@TypeDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.esiinvalidcontributorsystemexceptions.description")
public class EsiInvalidContributorSystemException extends BaseEsiStepException
{
   private static final long serialVersionUID = 3231569208812103193L;

   public EsiInvalidContributorSystemException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public EsiInvalidContributorSystemException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public EsiInvalidContributorSystemException(OenContext oenContext)
   {
      super(oenContext);
   }

   public EsiInvalidContributorSystemException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
