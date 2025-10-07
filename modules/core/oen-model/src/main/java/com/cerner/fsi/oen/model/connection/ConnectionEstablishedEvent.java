package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConversationLevelEvent;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.connectionestablishedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.connectionestablishedevent.description")
public class ConnectionEstablishedEvent extends BaseConversationLevelEvent
{
   public ConnectionEstablishedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public ConnectionEstablishedEvent(Conversation<?> conversation)
   {
      super(conversation);
   }
}
