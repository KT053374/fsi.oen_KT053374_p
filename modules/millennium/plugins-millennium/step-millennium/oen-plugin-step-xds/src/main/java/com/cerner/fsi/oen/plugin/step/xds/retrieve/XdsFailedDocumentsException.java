package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.xds.failedocumentsexception.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.xds.failedocumentsexception.description")
public class XdsFailedDocumentsException extends BaseProcessLevelException
{
   private static final long serialVersionUID = 7083264073101932259L;

   protected final List<XDSDocument> failedDocuments = new LinkedList<XDSDocument>();

   public XdsFailedDocumentsException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsFailedDocumentsException(Exception parentException, FlowMessageContext messageContext,
         List<XDSDocument> failedDocuments)
   {
      super(parentException, messageContext);

      this.failedDocuments.addAll(failedDocuments);
   }

   public XdsFailedDocumentsException(FlowMessageContext messageContext, List<XDSDocument> failedDocuments)
   {
      super(messageContext);

      this.failedDocuments.addAll(failedDocuments);
   }

   public XdsFailedDocumentsException(String message, FlowMessageContext messageContext, List<XDSDocument> failedDocuments)
   {
      super(message, messageContext);

      this.failedDocuments.addAll(failedDocuments);
   }

   public List<XDSDocument> getFailedDocuments()
   {
      return failedDocuments;
   }
}