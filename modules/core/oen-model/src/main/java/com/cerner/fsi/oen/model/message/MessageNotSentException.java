package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.message_not_sent_exception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.message_not_sent_exception.description")
public class MessageNotSentException extends BaseMessageLevelException
{
   private static final long serialVersionUID = 4680563660128976006L;

   private DestinationEndpoint endpoint;

   public MessageNotSentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageNotSentException(DestinationEndpoint destinationEndpoint, FlowMessageContext unsentMessage)
   {
      super(unsentMessage);
      this.endpoint = destinationEndpoint;
   }

   public MessageNotSentException(Exception parentException, DestinationEndpoint destinationEndpoint,
         FlowMessageContext unsentMessage)
   {
      super(parentException, unsentMessage);
      this.endpoint = destinationEndpoint;
   }

   public MessageNotSentException(String message, DestinationEndpoint destinationEndpoint, FlowMessageContext unsentMessage)
   {
      super(message, unsentMessage);
      this.endpoint = destinationEndpoint;
   }

   @Override
   public DestinationEndpoint getEndpoint()
   {
      return endpoint;
   }

   @Override
   public FlowMessageContext getMessageContext()
   {
      return (FlowMessageContext) super.getMessageContext();
   }

}
