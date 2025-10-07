package com.cerner.fsi.oen.plugin.step.xml;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.invalidxmlnamespaceexception.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.invalidxmlnamespaceexception.description")
public class InvalidXmlNamespaceException extends BaseProcessLevelException
{
   private static final long serialVersionUID = -1764115092884049731L;

   public InvalidXmlNamespaceException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public InvalidXmlNamespaceException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public InvalidXmlNamespaceException(OenContext oenContext)
   {
      super(oenContext);
   }

   public InvalidXmlNamespaceException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }

}
