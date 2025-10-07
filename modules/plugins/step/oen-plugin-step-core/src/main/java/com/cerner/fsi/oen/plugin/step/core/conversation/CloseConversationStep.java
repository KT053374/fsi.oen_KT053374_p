package com.cerner.fsi.oen.plugin.step.core.conversation;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.event.ConversationLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

@HandledEventTypes(ConversationLevelEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.closeconversationstep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.closeconversationstep.description")
public class CloseConversationStep extends BaseStep
{
   @Property
   @PropertyRequired(false)
   private volatile boolean force;

   @Override
   protected void handleEvent(ConversationLevelEvent event) throws OpenEngineException, InterruptedException
   {
      Conversation<?> conversationAdapter = event.getConversation();

      if (conversationAdapter.isOpen())
      {
         conversationAdapter.close(force);
      }
   }

   public boolean isForce()
   {
      return force;
   }

   public void setForce(boolean force)
   {
      this.force = force;
   }
}
