package com.cerner.fsi.oen.plugin.step.xds.filter;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.BaseXdsProcessLevelDocumentEvent;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumentfilteredevent.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.xdsdocumentfilteredevent.description")
public class XdsDocumentFilteredProcessLevelEvent extends BaseXdsProcessLevelDocumentEvent
{
   public XdsDocumentFilteredProcessLevelEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsDocumentFilteredProcessLevelEvent(FlowMessageContext messageContext, XDSDocument document)
   {
      super(messageContext, document);
   }
}