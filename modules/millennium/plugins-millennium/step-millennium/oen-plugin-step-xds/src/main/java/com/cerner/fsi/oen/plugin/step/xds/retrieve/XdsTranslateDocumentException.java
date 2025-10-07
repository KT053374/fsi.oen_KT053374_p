package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.translatedocumentexception.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.translatedocumentexception.description")
public class XdsTranslateDocumentException extends XdsMessageLevelDocumentException
{
   private static final long serialVersionUID = -4041764360066872816L;

   public static final String ERROR_MNEMONIC_DOC_TRANS_INCMPLT = "DOC_TRANS_INCMPLT";

   public static final String ERROR_MNEMONIC_DOC_TRANS_CONFLCT = "DOC_TRANS_CONFLCT";

   public XdsTranslateDocumentException(String rootCauseErrorMnemonic, Exception parentException, MessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, parentException, messageContext, document);
   }

   public XdsTranslateDocumentException(String rootCauseErrorMnemonic, MessageContext messageContext, XDSDocument document)
   {
      super(rootCauseErrorMnemonic, messageContext, document);
   }

   public XdsTranslateDocumentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsTranslateDocumentException(String rootCauseErrorMnemonic, String message, MessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, message, messageContext, document);
   }
}