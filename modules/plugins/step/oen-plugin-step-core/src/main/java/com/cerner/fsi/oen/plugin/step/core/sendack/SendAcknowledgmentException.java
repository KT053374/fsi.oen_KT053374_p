package com.cerner.fsi.oen.plugin.step.core.sendack;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.plugin.step.core.BaseAcknowledgmentException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

import java.util.Collection;
import java.util.LinkedList;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.sendacknowledgmentexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.sendacknowledgmentexception.description")
public class SendAcknowledgmentException extends BaseAcknowledgmentException implements CascadingException<WriteException>
{
   private static final long serialVersionUID = 7082059279087907085L;

   protected Collection<WriteException> exceptionCascade = new LinkedList<>();

   public SendAcknowledgmentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public SendAcknowledgmentException(AckMessageContext ackMessage)
   {
      super(ackMessage);
   }

   public SendAcknowledgmentException(Exception parentException, AckMessageContext ackMessage)
   {
      super(parentException, ackMessage);
   }

   public SendAcknowledgmentException(String message, AckMessageContext ackMessage)
   {
      super(message, ackMessage);
   }

   public SourceMessageContext getAckSubjectMessage()
   {
      return (SourceMessageContext) super.getAckSubjectMessage();
   }

   @Override
   public Collection<WriteException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
