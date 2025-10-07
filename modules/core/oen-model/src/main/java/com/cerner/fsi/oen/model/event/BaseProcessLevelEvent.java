package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseProcessLevelEvent extends BaseChannelLevelEvent implements ProcessLevelEvent
{
   protected FlowMessageContext messageContext;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.processlevelevent.acknowledgable.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.processlevelevent.acknowledgable.description")
   protected Boolean acknowledgable;

   @Property
   protected String messageClass;

   public BaseProcessLevelEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseProcessLevelEvent(FlowMessageContext messageContext)
   {
      super(messageContext.getComChannel());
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
   public Nameable getLevelObject()
   {
      return getMessageContext();
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof BaseProcessLevelEvent)
         {
            BaseProcessLevelEvent that = (BaseProcessLevelEvent) event;
            return (that.acknowledgable == null || that.acknowledgable.equals(this.acknowledgable))
                  && (that.messageClass == null || that.messageClass.equals(this.messageClass));
         }
      }

      return false;
   }
}
