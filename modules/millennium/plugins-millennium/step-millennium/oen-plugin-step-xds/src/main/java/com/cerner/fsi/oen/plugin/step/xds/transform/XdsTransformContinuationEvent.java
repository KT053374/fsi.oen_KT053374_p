package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.XDSCompositeValueObject;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.query.XDSQuery;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransformcontinuation.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.event.xdstransformcontinuation.description")
public class XdsTransformContinuationEvent extends XdsTransformEvent
{
   protected int iteration;

   public XdsTransformContinuationEvent(FlowMessageContext messageContext, XDSCompositeValueObject valueObject)
   {
      super(messageContext, valueObject);

      resetProperties();
   }

   public XdsTransformContinuationEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public int iterate()
   {
      int i = iteration++;
      resetProperties();
      return i;
   }

   private void resetProperties()
   {
      XDSValueObject valueObject = getIterationValueObject();
      if (valueObject != null)
      {
         this.processType = valueObject.getClass().getSimpleName();

         if (valueObject instanceof XDSQuery)
         {
            this.queryName = ((XDSQuery) valueObject).getQueryName();
         }
         else
         {
            this.queryName = null;
         }
      }
      else
      {
         this.processType = null;
         this.queryName = null;
      }
   }

   public int getIteration()
   {
      return iteration;
   }

   public XDSValueObject getIterationValueObject()
   {
      XDSValueObject[] valueObjects = getValueObject().getValueObjects();
      return valueObjects != null && iteration < valueObjects.length ? valueObjects[iteration] : null;
   }

   @Override
   public XDSCompositeValueObject getValueObject()
   {
      return (XDSCompositeValueObject) super.getValueObject();
   }
}
