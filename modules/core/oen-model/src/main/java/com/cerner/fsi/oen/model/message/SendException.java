package com.cerner.fsi.oen.model.message;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.sendexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.sendexception.description")
public class SendException extends BaseMessageLevelException implements CascadingException<OpenEngineException>
{
   private static final long serialVersionUID = 704606993924907532L;

   protected Collection<OpenEngineException> exceptionCascade = new LinkedList<OpenEngineException>();

   private DestinationEndpoint endpoint;

   public SendException(OenContext oenContext)
   {
      super(oenContext);
   }

   public SendException(Exception parentException, DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(parentException, sentMessage);
      this.endpoint = destinationEndpoint;
   }

   public SendException(String message, DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
   {
      super(message, sentMessage);
      this.endpoint = destinationEndpoint;
   }

   public SendException(DestinationEndpoint destinationEndpoint, FlowMessageContext sentMessage)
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
   public Collection<OpenEngineException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
