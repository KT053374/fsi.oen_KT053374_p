package com.cerner.fsi.oen.plugin.step.core.message;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.messagesplitevent.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.messagesplitevent.description")
public class MessageSplitEvent extends BaseProcessLevelEvent
{
   @Property
   protected Integer splitDepth;

   @Property
   protected Integer splitIndex;

   @Property
   protected String splitLabel;

   public MessageSplitEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public MessageSplitEvent(FlowMessageContext messageContext)
   {
      super(messageContext);
      this.splitDepth = messageContext.getSplitDepth();
      this.splitIndex = messageContext.getSplitIndex();
      this.splitLabel = messageContext.getSplitLabel();
   }

   public Integer getSplitDepth()
   {
      return splitDepth;
   }

   public void setSplitDepth(Integer splitDepth)
   {
      this.splitDepth = splitDepth;
   }

   public Integer getSplitIndex()
   {
      return splitIndex;
   }

   public void setSplitIndex(Integer splitIndex)
   {
      this.splitIndex = splitIndex;
   }

   public String getSplitLabel()
   {
      return splitLabel;
   }

   public void setSplitLabel(String splitLabel)
   {
      this.splitLabel = splitLabel;
   }

   @Override
   public FlowMessageContext getMessageContext()
   {
      return (FlowMessageContext) super.getMessageContext();
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof MessageSplitEvent)
         {
            MessageSplitEvent that = (MessageSplitEvent) event;
            return (that.splitDepth == null || that.splitDepth.equals(this.splitDepth))
                  && (that.splitIndex == null || that.splitIndex.equals(this.splitIndex))
                  && (that.splitLabel == null || that.splitLabel.equals(this.splitLabel));
         }
      }

      return false;
   }
}
