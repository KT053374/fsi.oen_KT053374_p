package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalconversationlevelexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.generalconversationlevelexception.description")
public class GeneralConversationLevelException extends BaseConversationLevelException
{
   private static final long serialVersionUID = 1872022371109960781L;

   public GeneralConversationLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public GeneralConversationLevelException(Exception parentException, Conversation conversation)
   {
      super(parentException, conversation);
   }

   public GeneralConversationLevelException(Conversation conversation)
   {
      super(conversation);
   }

   public GeneralConversationLevelException(String message, Conversation conversation)
   {
      super(message, conversation);
   }
}
