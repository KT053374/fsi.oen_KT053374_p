package com.cerner.fsi.oen.model.router;

import java.util.Collection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.SendException;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.partialrouteexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.partialrouteexception.description")
public class PartialRouteException extends RouteException
{
   private static final long serialVersionUID = 2625777187308283487L;

   public PartialRouteException(OenContext oenContext)
   {
      super(oenContext);
   }

   public PartialRouteException(Exception parentException, FlowMessageContext messageContext, Collection<SendException> failedSends)
   {
      super(parentException, messageContext);
      this.exceptionCascade.addAll(failedSends);
   }

   public PartialRouteException(FlowMessageContext messageContext, Collection<SendException> failedSends)
   {
      super(messageContext);
      this.exceptionCascade.addAll(failedSends);
   }

   public PartialRouteException(String message, FlowMessageContext messageContext, Collection<SendException> failedSends)
   {
      super(message, messageContext);
      this.exceptionCascade.addAll(failedSends);
   }
}
