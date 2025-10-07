package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseProcessLevelException extends BaseChannelLevelException implements ProcessLevelEvent
{
   private static final long serialVersionUID = 4031416952009485816L;

   protected FlowMessageContext messageContext;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.processlevelevent.acknowledgable.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.processlevelevent.acknowledgable.description")
   protected Boolean acknowledgable;

   @Property
   protected String messageClass;

   public BaseProcessLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseProcessLevelException(FlowMessageContext messageContext)
   {
      super(messageContext.getComChannel());
      this.messageContext = messageContext;
      this.acknowledgable = messageContext.getConversation().getEndpoint().isAcknowledgmentDriven();
      this.messageClass = (String) messageContext.getMessageHeaders().get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);
   }

   public BaseProcessLevelException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext.getComChannel());
      this.messageContext = messageContext;
      this.acknowledgable = messageContext.getConversation().getEndpoint().isAcknowledgmentDriven();
      this.messageClass = (String) messageContext.getMessageHeaders().get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);
   }

   public BaseProcessLevelException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext.getComChannel());
      this.messageContext = messageContext;
      this.acknowledgable = messageContext.getConversation().getEndpoint().isAcknowledgmentDriven();
      this.messageClass = (String) messageContext.getMessageHeaders().get(MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS);
   }

   @Override
   public FlowMessageContext getMessageContext()
   {
      return messageContext;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getMessageContext();
   }

   @Override
   public SourceEndpoint getSourceEndpoint()
   {
      return messageContext != null ? messageContext.getEndpoint() : null;
   }

   public Boolean getAcknowledgable()
   {
      return acknowledgable;
   }

   public void setAcknowledgable(Boolean acknowledgable)
   {
      this.acknowledgable = acknowledgable;
   }

   public String getMessageClass()
   {
      return messageClass;
   }

   public void setMessageClass(String messageClass)
   {
      this.messageClass = messageClass;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof BaseProcessLevelException)
         {
            BaseProcessLevelException that = (BaseProcessLevelException) event;
            return (that.acknowledgable == null || that.acknowledgable.equals(this.acknowledgable))
                  && (that.messageClass == null || that.messageClass.equals(this.messageClass));
         }
      }

      return false;
   }
}
