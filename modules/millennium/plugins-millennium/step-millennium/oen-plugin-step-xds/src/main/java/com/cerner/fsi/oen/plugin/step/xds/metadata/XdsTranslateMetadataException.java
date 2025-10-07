package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.common.error.ErrorMnemonic;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.translatemetadataexception.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.translatemetadataexception.description")
public class XdsTranslateMetadataException extends BaseMessageLevelException implements ErrorMnemonic
{
   private static final long serialVersionUID = 5775656153880037441L;

   public static final String ERROR_MNEMONIC_DOC_META_TRLT_INVLD = "DOC_META_TRLT_INVLD";

   private String rootCauseErrorMnemonic;

   public XdsTranslateMetadataException(String rootCauseErrorMnemonic, Exception parentException, MessageContext messageContext)
   {
      super(parentException, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public XdsTranslateMetadataException(String rootCauseErrorMnemonic, MessageContext messageContext)
   {
      super(messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public XdsTranslateMetadataException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsTranslateMetadataException(String rootCauseErrorMnemonic, String message, MessageContext messageContext)
   {
      super(message, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public String getRootCauseErrorMnemonic()
   {
      return rootCauseErrorMnemonic;
   }
}