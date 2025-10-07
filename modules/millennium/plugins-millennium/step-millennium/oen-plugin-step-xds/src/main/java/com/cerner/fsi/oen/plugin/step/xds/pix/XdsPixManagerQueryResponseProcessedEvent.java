package com.cerner.fsi.oen.plugin.step.xds.pix;

import org.hl7.v3.PIXManagerQueryMessageResponse.PIXQueryMessageResponseControlActProcess;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdspixmanagerqueryresponseprocessedevent.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdspixmanagerqueryresponseprocessed.description")
public class XdsPixManagerQueryResponseProcessedEvent extends BaseMessageLevelEvent
{
   protected PIXQueryMessageResponseControlActProcess pixQueryMessageResponseControlActProcess;

   public XdsPixManagerQueryResponseProcessedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsPixManagerQueryResponseProcessedEvent(AckMessageContext messageContext,
         PIXQueryMessageResponseControlActProcess pixQueryMessageResponseControlActProcess)
   {
      super(messageContext);
      this.pixQueryMessageResponseControlActProcess = pixQueryMessageResponseControlActProcess;
   }

   public PIXQueryMessageResponseControlActProcess getPixQueryMessageResponseControlActProcess()
   {
      return pixQueryMessageResponseControlActProcess;
   }
}