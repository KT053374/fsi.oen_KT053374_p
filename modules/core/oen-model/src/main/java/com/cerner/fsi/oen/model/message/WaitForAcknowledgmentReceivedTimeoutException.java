package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConversationLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.waitforacknowledgmentreceivedtimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.waitforacknowledgmentreceivedtimeoutexception.description")
public class WaitForAcknowledgmentReceivedTimeoutException extends BaseConversationLevelException
{
   private static final long serialVersionUID = 5048632270901312084L;

   public WaitForAcknowledgmentReceivedTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public WaitForAcknowledgmentReceivedTimeoutException(Conversation<?> conversation)
   {
      super(conversation);
   }

   public WaitForAcknowledgmentReceivedTimeoutException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public WaitForAcknowledgmentReceivedTimeoutException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }
}
