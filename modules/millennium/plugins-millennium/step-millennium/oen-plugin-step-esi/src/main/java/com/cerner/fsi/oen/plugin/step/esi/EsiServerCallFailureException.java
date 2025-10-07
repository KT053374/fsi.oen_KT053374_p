package com.cerner.fsi.oen.plugin.step.esi;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.esi.i18n.OenEsiStepI18n;

@TypeDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.esiservercallfailureexception.display")
@TypeDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.esiservercallfailureexception.description")
public class EsiServerCallFailureException extends EsiServerCallException
{
   private static final long serialVersionUID = -8509902363343812944L;

   public EsiServerCallFailureException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public EsiServerCallFailureException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public EsiServerCallFailureException(OenContext oenContext)
   {
      super(oenContext);
   }

   public EsiServerCallFailureException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
