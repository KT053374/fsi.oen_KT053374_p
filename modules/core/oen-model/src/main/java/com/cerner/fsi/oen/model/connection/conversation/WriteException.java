package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConversationLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.writeexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.writeexception.description")
public class WriteException extends BaseConversationLevelException
{
   private static final long serialVersionUID = 7808333722223655883L;

   public WriteException(OenContext oenContext)
   {
      super(oenContext);
   }

   public WriteException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public WriteException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public WriteException(Conversation<?> conversation)
   {
      super(conversation);
   }
}
