package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.sendmessagetimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.sendmessagetimeoutexception.description")
public class SendTimeoutException extends SendException
{
   private static final long serialVersionUID = 4957459287497774732L;

   public SendTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public SendTimeoutException(Exception parentException, DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(parentException, destinationEndpoint, sentMessage);
   }

   public SendTimeoutException(String message, DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(message, destinationEndpoint, sentMessage);
   }

   public SendTimeoutException(DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(destinationEndpoint, sentMessage);
   }
}
