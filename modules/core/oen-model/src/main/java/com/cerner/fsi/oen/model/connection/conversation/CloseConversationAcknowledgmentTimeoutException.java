package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closeconversationacknowledgmenttimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closeconversationtacknowledgmentimeoutexception.description")
public class CloseConversationAcknowledgmentTimeoutException extends CloseConversationTimeoutException
{
   private static final long serialVersionUID = 3765430786278675985L;

   public CloseConversationAcknowledgmentTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public CloseConversationAcknowledgmentTimeoutException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public CloseConversationAcknowledgmentTimeoutException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public CloseConversationAcknowledgmentTimeoutException(Conversation<?> conversation)
   {
      super(conversation);
   }
}
