package com.cerner.fsi.oen.plugin.step.xds.pix;

import com.cerner.fsi.common.error.ErrorMnemonic;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.pixmanagerresponseexception.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.pixmanagerresponseexception.description")
public class XdsPixManagerQueryResponseException extends BaseMessageLevelException implements ErrorMnemonic
{
   private static final long serialVersionUID = -7149862548921212399L;

   public static final String ERROR_MNEMONIC_PIX_RESP_INCMPLT = "PIX_RESP_INCMPLT";

   public static final String ERROR_MNEMONIC_PIX_RESP_INVLD = "PIX_RESP_INVLD";

   private String rootCauseErrorMnemonic;

   public XdsPixManagerQueryResponseException(String rootCauseErrorMnemonic, Exception parentException,
         MessageContext messageContext)
   {
      super(parentException, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public XdsPixManagerQueryResponseException(String rootCauseErrorMnemonic, MessageContext messageContext)
   {
      super(messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public XdsPixManagerQueryResponseException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsPixManagerQueryResponseException(String rootCauseErrorMnemonic, String message, MessageContext messageContext)
   {
      super(message, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public String getRootCauseErrorMnemonic()
   {
      return rootCauseErrorMnemonic;
   }
}
