package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.calludoparserserviceprocesslevelexception.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.calludoparserserviceprocesslevelexception.description")
public class XdsCallUdoParserServiceProcessLevelException extends XdsProcessLevelDocumentException implements XdsDocumentEvent
{
   private static final long serialVersionUID = -2676155321112418436L;

   public static final String MNEMONIC_ERROR_DOC_UDO_SRV_ERR = "DOC_UDO_SRV_ERR";

   public XdsCallUdoParserServiceProcessLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsCallUdoParserServiceProcessLevelException(String rootCauseErrorMnemonic, Exception parentException,
         FlowMessageContext messageContext, XDSDocument document)
   {
      super(rootCauseErrorMnemonic, parentException, messageContext, document);
   }

   public XdsCallUdoParserServiceProcessLevelException(String rootCauseErrorMnemonic, FlowMessageContext messageContext,
         XDSDocument document)
   {
      super(rootCauseErrorMnemonic, messageContext, document);
   }

   public XdsCallUdoParserServiceProcessLevelException(String rootCauseErrorMnemonic, String message,
         FlowMessageContext messageContext, XDSDocument document)
   {
      super(rootCauseErrorMnemonic, message, messageContext, document);
   }
}