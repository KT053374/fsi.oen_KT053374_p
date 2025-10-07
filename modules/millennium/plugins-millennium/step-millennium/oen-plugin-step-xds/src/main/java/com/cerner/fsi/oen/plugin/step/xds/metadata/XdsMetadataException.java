package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.metadataexception.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.metadataexception.description")
public class XdsMetadataException extends BaseMessageLevelException implements XdsMetadataEvent
{
   private static final long serialVersionUID = 779249925902508346L;

   private XDSRetrievedDocumentEntry retrievedDocumentEntry;

   private String rootCauseErrorMnemonic;

   public XdsMetadataException(String rootCauseErrorMnemonic, Exception parentException, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(parentException, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
      this.retrievedDocumentEntry = retrievedDocumentEntry;
   }

   public XdsMetadataException(String rootCauseErrorMnemonic, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
      this.retrievedDocumentEntry = retrievedDocumentEntry;
   }

   public XdsMetadataException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsMetadataException(String rootCauseErrorMnemonic, String message, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(message, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
      this.retrievedDocumentEntry = retrievedDocumentEntry;
   }

   public String getRootCauseErrorMnemonic()
   {
      return rootCauseErrorMnemonic;
   }

   public XDSRetrievedDocumentEntry getRetrievedDocumentEntry()
   {
      return retrievedDocumentEntry;
   }

}
