package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagereceivedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagereceivedevent.description")
public class MessageReceivedEvent extends BaseMessageLevelEvent
{
   public MessageReceivedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageReceivedEvent(SourceMessageContext messageContext)
   {
      super(messageContext);
   }

   @Override
   public SourceMessageContext getMessageContext()
   {
      return (SourceMessageContext) super.getMessageContext();
   }
}
