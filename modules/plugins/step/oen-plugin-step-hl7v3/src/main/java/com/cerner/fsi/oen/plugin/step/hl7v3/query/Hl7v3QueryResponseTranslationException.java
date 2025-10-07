package com.cerner.fsi.oen.plugin.step.hl7v3.query;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;

@TypeDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3queryresponsetranslationexception.display")
@TypeDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.event.hl7v3queryresponsetranslationexception.description")
public class Hl7v3QueryResponseTranslationException extends AcknowledgmentReceivedException
{
   private static final long serialVersionUID = -7142560722513151801L;

   public Hl7v3QueryResponseTranslationException(Exception parentException, AckMessageContext acknowledgment)
   {
      super(parentException, acknowledgment);
   }

   public Hl7v3QueryResponseTranslationException(AckMessageContext acknowledgment)
   {
      super(acknowledgment);
   }

   public Hl7v3QueryResponseTranslationException(OenContext oenContext)
   {
      super(oenContext);
   }

   public Hl7v3QueryResponseTranslationException(String message, AckMessageContext acknowledgment)
   {
      super(message, acknowledgment);
   }
}