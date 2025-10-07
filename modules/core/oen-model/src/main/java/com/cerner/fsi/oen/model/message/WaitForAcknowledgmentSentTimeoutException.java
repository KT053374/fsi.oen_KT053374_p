package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConversationLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.waitforacknowledgmentsenttimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.waitforacknowledgmentsenttimeoutexception.description")
public class WaitForAcknowledgmentSentTimeoutException extends BaseConversationLevelException
{
   private static final long serialVersionUID = 3566354762334070811L;

   public WaitForAcknowledgmentSentTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public WaitForAcknowledgmentSentTimeoutException(Conversation<?> conversation)
   {
      super(conversation);
   }

   public WaitForAcknowledgmentSentTimeoutException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public WaitForAcknowledgmentSentTimeoutException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }
}
