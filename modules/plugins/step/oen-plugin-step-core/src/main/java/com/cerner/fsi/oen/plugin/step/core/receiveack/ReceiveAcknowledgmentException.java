package com.cerner.fsi.oen.plugin.step.core.receiveack;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.receiveacknowledgmentexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.receiveacknowledgmentexception.description")
public class ReceiveAcknowledgmentException extends BaseMessageLevelException implements CascadingException<OpenEngineException>
{
   private static final long serialVersionUID = 8979858675409610610L;
   
   protected Collection<OpenEngineException> exceptionCascade = new LinkedList<OpenEngineException>();

   public ReceiveAcknowledgmentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ReceiveAcknowledgmentException(DestinationMessageContext sentMessage)
   {
      super(sentMessage);
   }

   public ReceiveAcknowledgmentException(Exception parentException, DestinationMessageContext sentMessage)
   {
      super(parentException, sentMessage);
   }

   public ReceiveAcknowledgmentException(String message, DestinationMessageContext sentMessage)
   {
      super(message, sentMessage);
   }

   @Override
   public DestinationMessageContext getMessageContext()
   {
      return (DestinationMessageContext) super.getMessageContext();
   }

   public DestinationEndpoint getEndpoint()
   {
      return (DestinationEndpoint) super.getEndpoint();
   }
   
   @Override
   public Collection<OpenEngineException> getExceptionCascade()
   {
      return exceptionCascade;
   }
   
}
