package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumenttranslatedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumenttranslatedevent.description")
public class XdsDocumentTranslatedEvent extends BaseXdsMessageLevelDocumentEvent
{
   public XdsDocumentTranslatedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsDocumentTranslatedEvent(MessageContext messageContext, XDSDocument document)
   {
      super(messageContext, document);
   }
}