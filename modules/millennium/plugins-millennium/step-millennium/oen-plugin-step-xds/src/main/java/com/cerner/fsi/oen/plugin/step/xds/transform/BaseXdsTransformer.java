/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.xds.common.XDSValueObject;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseXdsTransformer<V extends XDSValueObject> implements XdsTransformer, XdsMessageHeaderConstants
{
   protected V valueObject;

   public BaseXdsTransformer(V valueObject)
   {
      this.valueObject = valueObject;
   }

   @Override
   public List<? extends XdsProcessEvent> transformMessage(FlowMessageContext messageContext) throws XdsTransformException
   {
      messageContext.transformMessagePayload(MessagePayloadBuilder.create(XDSValueObject.class, valueObject,
            new MessagePayloadTypeConverter<XDSValueObject, String>(XDSValueObject.class, String.class)
            {
               @Override
               public String convert(Object content) throws UnsupportedTypeConversionException
               {
                  return String.valueOf(content);
               }
            }));

      MessageContextTemplate messageContextTemplate = new MessageContextTemplate(messageContext);

      doTransform(messageContextTemplate);

      List<FlowMessageContext> messageContexts = doSplits(messageContextTemplate);

      return doEmitEvents(messageContexts);
   }

   protected abstract void doTransform(MessageContextTemplate messageContextTemplate) throws XdsTransformException;

   protected List<FlowMessageContext> doSplits(MessageContextTemplate messageContextTemplate) throws XdsTransformException
   {
      return new ArrayList<FlowMessageContext>(Collections.singletonList(messageContextTemplate.split()));
   }

   protected List<? extends XdsProcessEvent> doEmitEvents(List<FlowMessageContext> messageContexts)
   {
      List<XdsProcessEvent> events = new ArrayList<XdsProcessEvent>(messageContexts.size());
      for (FlowMessageContext messageContext : messageContexts)
      {
         events.add(new XdsProcessEvent(messageContext, valueObject));
      }

      return events;
   }
}
