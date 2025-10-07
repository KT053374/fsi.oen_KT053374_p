package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsmetadatatranslatedevent.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdsmetadatatranslatedevent.description")
public class XdsMetadataTranslatedEvent extends BaseMessageLevelEvent implements XdsMetadataEvent
{
   protected XDSRetrievedDocumentEntry retrievedDocumentEntry;

   public XdsMetadataTranslatedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsMetadataTranslatedEvent(MessageContext messageContext, XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(messageContext);
      this.retrievedDocumentEntry = retrievedDocumentEntry;
   }

   public XDSRetrievedDocumentEntry getRetrievedDocumentEntry()
   {
      return retrievedDocumentEntry;
   }
}