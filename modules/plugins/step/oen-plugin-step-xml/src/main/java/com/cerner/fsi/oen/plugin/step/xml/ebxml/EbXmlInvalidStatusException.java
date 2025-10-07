package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.receiveack.MalformedAcknowledgmentReceivedException;

@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.ebxmlinvalidstatusexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.ebxmlinvalidstatusexception.description")
public class EbXmlInvalidStatusException extends MalformedAcknowledgmentReceivedException
{
   private static final long serialVersionUID = -4005565704610323361L;

   public EbXmlInvalidStatusException(Exception parentException, AckMessageContext ackMessage)
   {
      super(parentException, ackMessage);
   }

   public EbXmlInvalidStatusException(AckMessageContext ackMessage)
   {
      super(ackMessage);
   }

   public EbXmlInvalidStatusException(OenContext oenContext)
   {
      super(oenContext);
   }

   public EbXmlInvalidStatusException(String message, AckMessageContext ackMessage)
   {
      super(message, ackMessage);
   }
}