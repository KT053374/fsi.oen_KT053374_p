package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.xds.corruptdocumentexeption.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.xds.corruptdocumentexeption.description")
public class XdsCorruptDocumentException extends XdsMessageLevelDocumentException implements XdsDocumentEvent
{
   private static final long serialVersionUID = -2676155321112418436L;

   public static final String MNEMONIC_ERROR_DOC_SIZE_ERR = "DOC_SIZE_ERR";

   public static final String MNEMONIC_ERROR_DOC_HASH_ERR = "DOC_HASH_ERR";

   public static final String MNEMONIC_ERROR_DOC_PARSE_ERR = "DOC_PARSE_ERR";

   public XdsCorruptDocumentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsCorruptDocumentException(String rootCauseErrorMnemonic, Exception parentException, MessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, parentException, messageContext, document);
   }

   public XdsCorruptDocumentException(String rootCauseErrorMnemonic, MessageContext messageContext, XDSDocument document)
   {
      super(rootCauseErrorMnemonic, messageContext, document);
   }

   public XdsCorruptDocumentException(String rootCauseErrorMnemonic, String message, MessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, message, messageContext, document);
   }
}