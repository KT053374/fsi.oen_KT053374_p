package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.common.error.ErrorMnemonic;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.XDSValueObject;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransformexception.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransformexception.description")
public class XdsTransformException extends BaseProcessLevelException implements ErrorMnemonic
{
   private static final long serialVersionUID = 1546984512387970868L;

   public static final String ERROR_MNEMONIC_DOC_META_NOPID = "DOC_META_NOPID";

   public static final String ERROR_MNEMONIC_DOC_META_NODOCINFOID = "DOC_META_NODOCINFOID";

   public static final String ERROR_MNEMONIC_QRY_INCMPLT_PARAMS = "QRY_INCMPLT_PARAMS";

   public static final String ERROR_MNEMONIC_QRY_INVLD_PARAMS = "QRY_INVLD_PARAMS";

   public static final String ERROR_MNEMONIC_RETRV_ILLGL_MOD = "RETRV_ILLGL_MO";

   protected volatile transient XDSValueObject valueObject;

   @Property
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdstransformexception.rootcauseerrormnemonic.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdstransformexception.rootcauseerrormnemonic.description")
   protected String rootCauseErrorMnemonic;

   @Property
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdstransformexception.processtype.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.properties.xdstransformexception.processtype.description")
   protected String processType;

   public XdsTransformException(String rootCauseErrorMnemonic, Exception parentException, FlowMessageContext messageContext,
         XDSValueObject valueObject)
   {
      super(parentException, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
      this.valueObject = valueObject;
      this.processType = valueObject.getClass().getSimpleName();
   }

   public XdsTransformException(String rootCauseErrorMnemonic, FlowMessageContext messageContext, XDSValueObject valueObject)
   {
      super(messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
      this.valueObject = valueObject;
      this.processType = valueObject.getClass().getSimpleName();
   }

   public XdsTransformException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsTransformException(String rootCauseErrorMnemonic, String message, FlowMessageContext messageContext,
         XDSValueObject valueObject)
   {
      super(message, messageContext);
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
      this.valueObject = valueObject;
   }

   public XDSValueObject getValueObject()
   {
      return valueObject;
   }

   @Override
   public String getRootCauseErrorMnemonic()
   {
      return rootCauseErrorMnemonic;
   }

   public void setRootCauseErrorMnemonic(String rootCauseErrorMnemonic)
   {
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public String getProcessType()
   {
      return processType;
   }

   public void setProcessType(String processType)
   {
      this.processType = processType;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof XdsTransformException)
         {
            XdsTransformException that = (XdsTransformException) event;

            return (that.rootCauseErrorMnemonic == null || that.rootCauseErrorMnemonic.equals(this.rootCauseErrorMnemonic))
                  && (that.processType == null || that.processType.equals(this.processType));
         }
      }

      return false;
   }
}