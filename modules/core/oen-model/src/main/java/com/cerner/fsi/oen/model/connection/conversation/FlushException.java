package com.cerner.fsi.oen.model.connection.conversation;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.flushexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.flushexception.description")
public class FlushException extends WriteException
{
   private static final long serialVersionUID = 847523446096126648L;

   public FlushException(OenContext oenContext)
   {
      super(oenContext);
   }

   public FlushException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public FlushException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public FlushException(Conversation<?> conversation)
   {
      super(conversation);
   }
}
