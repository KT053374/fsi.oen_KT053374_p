package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.common.error.ErrorMnemonic;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.incompletemetadataexception.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.incompletemetadataexception.description")
public class XdsIncompleteMetadataTranslatedException extends XdsMetadataException implements ErrorMnemonic
{
   private static final long serialVersionUID = -2442392443317365952L;

   public static final String ERROR_MNEMONIC_DOC_META_TRLT_INCMPLT = "DOC_META_TRLT_INCMPLT";

   @Property
   private String metadataFieldType;

   @Property
   private String metadataFieldSubtype;

   public XdsIncompleteMetadataTranslatedException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsIncompleteMetadataTranslatedException(String rootCauseErrorMnemonic, Exception parentException,
         MessageContext messageContext, XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(rootCauseErrorMnemonic, parentException, messageContext, retrievedDocumentEntry);
   }

   public XdsIncompleteMetadataTranslatedException(String rootCauseErrorMnemonic, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(rootCauseErrorMnemonic, messageContext, retrievedDocumentEntry);
   }

   public XdsIncompleteMetadataTranslatedException(String rootCauseErrorMnemonic, String message, MessageContext messageContext,
         XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      super(rootCauseErrorMnemonic, message, messageContext, retrievedDocumentEntry);
   }

   public String getMetadataFieldType()
   {
      return metadataFieldType;
   }

   public void setMetadataFieldType(String metadataFieldType)
   {
      this.metadataFieldType = metadataFieldType;
   }

   public String getMetadataFieldSubtype()
   {
      return metadataFieldSubtype;
   }

   public void setMetadataFieldSubtype(String metadataFieldSubtype)
   {
      this.metadataFieldSubtype = metadataFieldSubtype;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof XdsIncompleteMetadataTranslatedException)
         {
            XdsIncompleteMetadataTranslatedException that = (XdsIncompleteMetadataTranslatedException) event;
            return ((that.getMetadataFieldType() == null || that.getMetadataFieldType().equals(this.getMetadataFieldType())
                  && (that.getMetadataFieldSubtype() == null || that.getMetadataFieldSubtype().equals(
                        this.getMetadataFieldSubtype()))));
         }
      }

      return false;
   }

}