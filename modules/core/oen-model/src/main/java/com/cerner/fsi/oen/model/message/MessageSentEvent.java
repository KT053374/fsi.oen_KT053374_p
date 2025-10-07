package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagesentevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagesentevent.description")
public class MessageSentEvent extends BaseMessageLevelEvent
{
   public MessageSentEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageSentEvent(DestinationMessageContext sentMessage)
   {
      super(sentMessage);
   }

   public DestinationEndpoint getEndpoint()
   {
      return (DestinationEndpoint) super.getEndpoint();
   }

   @Override
   public DestinationMessageContext getMessageContext()
   {
      return (DestinationMessageContext) super.getMessageContext();
   }
}
