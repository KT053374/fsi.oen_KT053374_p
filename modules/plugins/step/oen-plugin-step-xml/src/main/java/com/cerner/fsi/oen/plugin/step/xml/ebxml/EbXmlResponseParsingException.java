package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.ebxmlresponseparsingexception.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.ebxmlresponseparsingexception.description")
public class EbXmlResponseParsingException extends BaseMessageLevelException
{
   private static final long serialVersionUID = 7174686828538608720L;

   public EbXmlResponseParsingException(Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public EbXmlResponseParsingException(MessageContext messageContext)
   {
      super(messageContext);
   }

   public EbXmlResponseParsingException(OenContext oenContext)
   {
      super(oenContext);
   }

   public EbXmlResponseParsingException(String message, MessageContext messageContext)
   {
      super(message, messageContext);
   }
}