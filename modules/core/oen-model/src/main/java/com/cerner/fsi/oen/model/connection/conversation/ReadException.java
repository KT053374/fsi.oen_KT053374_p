package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConversationLevelException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.readexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.readexception.description")
public class ReadException extends BaseConversationLevelException
{
   private static final long serialVersionUID = -6229826845050089360L;

   public ReadException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ReadException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public ReadException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public ReadException(Conversation<?> conversation)
   {
      super(conversation);
   }
}
