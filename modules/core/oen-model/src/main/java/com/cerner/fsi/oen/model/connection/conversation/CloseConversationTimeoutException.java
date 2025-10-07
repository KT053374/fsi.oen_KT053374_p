package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closeconversationtimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closeconversationtimeoutexception.description")
public class CloseConversationTimeoutException extends CloseConversationException
{
   private static final long serialVersionUID = -4436286614493262583L;

   public CloseConversationTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public CloseConversationTimeoutException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public CloseConversationTimeoutException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public CloseConversationTimeoutException(Conversation<?> conversation)
   {
      super(conversation);
   }
}
