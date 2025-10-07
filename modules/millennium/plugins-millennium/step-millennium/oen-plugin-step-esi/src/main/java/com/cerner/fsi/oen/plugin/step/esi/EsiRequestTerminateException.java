package com.cerner.fsi.oen.plugin.step.esi;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.esi.i18n.OenEsiStepI18n;

@TypeDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.esirequestterminateexception.display")
@TypeDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.event.esirequestterminateexception.description")
public class EsiRequestTerminateException extends BaseEsiStepException
{
   private static final long serialVersionUID = 8928881528612714565L;

   public EsiRequestTerminateException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public EsiRequestTerminateException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public EsiRequestTerminateException(OenContext oenContext)
   {
      super(oenContext);
   }

   public EsiRequestTerminateException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }
}
