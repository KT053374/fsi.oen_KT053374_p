package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.common.error.ErrorMnemonic;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.storemetadataexception.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.storemetadataexception.description")
public class XdsStoreMetadataException extends XdsMetadataException implements ErrorMnemonic
{
   private static final long serialVersionUID = 965318384439150523L;

   public static final String ERROR_MNEMONIC_DOC_META_STOR_ERR = "DOC_META_STOR_ERR";

   public XdsStoreMetadataException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsStoreMetadataException(String rootCauseErrorMnemonic, Exception parentException, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(rootCauseErrorMnemonic, parentException, messageContext, retrievedDocumentEntry);
   }

   public XdsStoreMetadataException(String rootCauseErrorMnemonic, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(rootCauseErrorMnemonic, messageContext, retrievedDocumentEntry);
   }

   public XdsStoreMetadataException(String rootCauseErrorMnemonic, String message, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(rootCauseErrorMnemonic, message, messageContext, retrievedDocumentEntry);
   }

}