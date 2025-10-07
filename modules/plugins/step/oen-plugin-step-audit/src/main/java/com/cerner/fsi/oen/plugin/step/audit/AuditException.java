package com.cerner.fsi.oen.plugin.step.audit;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.audit.i18n.OenAuditStepI18n;

@TypeDisplay(i18nClass = OenAuditStepI18n.class, i18nKey = "oen.event.auditexception.display")
@TypeDescription(i18nClass = OenAuditStepI18n.class, i18nKey = "oen.event.auditexception.description")
public class AuditException extends BaseMessageLevelException
{
   private static final long serialVersionUID = -2000225865466106841L;

   public AuditException(Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public AuditException(MessageContext messageContext)
   {
      super(messageContext);
   }

   public AuditException(OenContext oenContext)
   {
      super(oenContext);
   }

   public AuditException(String message, MessageContext messageContext)
   {
      super(message, messageContext);
   }   
}
