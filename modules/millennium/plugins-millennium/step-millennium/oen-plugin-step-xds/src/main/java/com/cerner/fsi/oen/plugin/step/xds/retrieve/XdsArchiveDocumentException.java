package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.archivedocumentexception.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.archivedocumentexception.description")
public class XdsArchiveDocumentException extends XdsMessageLevelDocumentException
{
   private static final long serialVersionUID = 6618639781770705100L;

   public static final String ERROR_MNEMONIC_DOC_ARCHV = "DOC_ARCHV_ERR";

   public static final String ERROR_MNEMONIC_DOC_ARCHV_NONE = "DOC_ARCHV_NONE";

   public static final String ERROR_MNEMONIC_DOC_EXTRCT = "DOC_EXTRCT_ERR";

   public XdsArchiveDocumentException(String rootCauseErrorMnemonic, Exception parentException, MessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, parentException, messageContext, document);
   }

   public XdsArchiveDocumentException(String rootCauseErrorMnemonic, MessageContext messageContext, XDSDocument document)
   {
      super(rootCauseErrorMnemonic, messageContext, document);
   }

   public XdsArchiveDocumentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsArchiveDocumentException(String rootCauseErrorMnemonic, String message, MessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, message, messageContext, document);
   }
}