package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumentarchivedevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumentarchivedevent.description")
public class XdsDocumentArchivedEvent extends BaseXdsMessageLevelDocumentEvent
{
   public XdsDocumentArchivedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsDocumentArchivedEvent(MessageContext messageContext, XDSDocument document)
   {
      super(messageContext, document);
   }
}