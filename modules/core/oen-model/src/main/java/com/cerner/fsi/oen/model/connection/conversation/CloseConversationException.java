package com.cerner.fsi.oen.model.connection.conversation;

import java.util.ArrayList;
import java.util.Collection;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseConversationLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closeconversationexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.closeconversationexception.description")
public class CloseConversationException extends BaseConversationLevelException
{
   private static final long serialVersionUID = 1043813043716731113L;

   private Collection<OpenEngineException> exceptionCascade = new ArrayList<OpenEngineException>(1);

   public CloseConversationException(OenContext oenContext)
   {
      super(oenContext);
   }

   public CloseConversationException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public CloseConversationException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public CloseConversationException(Conversation<?> conversation)
   {
      super(conversation);
   }

   public Collection<OpenEngineException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
