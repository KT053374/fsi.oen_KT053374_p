/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.query.XdsQueryEvent;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.query.XDSQuery;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseXdsQueryTransformer<V extends XDSQuery> extends BaseXdsTransformer<V>
{
   public BaseXdsQueryTransformer(V query)
   {
      super(query);
   }

   @Override
   protected void doTransform(MessageContextTemplate messageContextTemplate) throws XdsTransformException
   {
      final V query = valueObject;

      final MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      messageHeaders.set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_QUERY_NAME, query.getQueryName());
      
      setQueryHeaders(messageContextTemplate, query);

      // Allow the query value object to be serialized by default, unless another transform later in the process flow overwrites it.
      // (For instance, this is how the query will be audited in the PIX channel.)
      messageContextTemplate.setMessagePayload(MessagePayloadBuilder.create(XDSValueObject.class, query,
            new MessagePayloadTypeConverter<XDSValueObject, byte[]>(XDSValueObject.class, byte[].class)
            {
               @Override
               public byte[] convert(Object content) throws UnsupportedTypeConversionException
               {
                  try
                  {
                     return SerializationUtils.serialize(content);
                  }
                  catch (IOException e)
                  {
                     throw new UnsupportedTypeConversionException(e);
                  }
               }
            }));
   }

   protected abstract void setQueryHeaders(MessageContextTemplate messageContextTemplate, V query) throws XdsTransformException;

   @Override
   protected List<? extends XdsProcessEvent> doEmitEvents(List<FlowMessageContext> messageContexts)
   {
      List<XdsQueryEvent> events = new ArrayList<XdsQueryEvent>(messageContexts.size());
      for (FlowMessageContext messageContext : messageContexts)
      {
         events.add(new XdsQueryEvent(messageContext, valueObject));
      }

      return events;
   }
}
