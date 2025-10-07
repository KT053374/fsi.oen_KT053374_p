package com.cerner.fsi.oen.plugin.step.core.message;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.SendException;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.resendmessageexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.resendmessageexception.description")
public class ResendMessageException extends BaseMessageLevelException implements CascadingException<SendException>
{
   private static final long serialVersionUID = 704606993924907532L;

   protected Collection<SendException> exceptionCascade = new LinkedList<SendException>();

   private DestinationEndpoint endpoint;

   public ResendMessageException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ResendMessageException(Exception parentException, DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(parentException, sentMessage);
      this.endpoint = destinationEndpoint;
   }

   public ResendMessageException(String message, DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(message, sentMessage);
      this.endpoint = destinationEndpoint;
   }

   public ResendMessageException(DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(sentMessage);
      this.endpoint = destinationEndpoint;
   }

   @Override
   public DestinationEndpoint getEndpoint()
   {
      return endpoint;
   }

   @Override
   public FlowMessageContext getMessageContext()
   {
      return (FlowMessageContext) super.getMessageContext();
   }

   @Override
   public Collection<SendException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
