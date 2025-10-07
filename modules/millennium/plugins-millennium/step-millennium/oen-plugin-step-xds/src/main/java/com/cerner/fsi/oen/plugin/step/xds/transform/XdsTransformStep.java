package com.cerner.fsi.oen.plugin.step.xds.transform;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.model.connection.transaction.TransactionException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.connection.webservice.WebserviceClientMessageHeadersConstants;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.exception.ClearProcessLevelExceptionHistoryEvent;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.query.XdsQueryEvent;
import com.cerner.fsi.xds.common.XDSCompositeValueObject;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSAction;

@HandledEventTypes(ProcessLevelEvent.class)
public class XdsTransformStep extends BaseStep implements XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsTransformStep.class);

   private static final String TRANSACTION_NAME_TRANSFORM = "transform";

   private final ClassLoader classLoader;

   private final XdsTransformerFactory xdsTransformerFactory;

   public XdsTransformStep()
   {
      this.classLoader = getClass().getClassLoader();
      this.xdsTransformerFactory = new XdsTransformerFactory();
   }

   @Override
   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      FlowMessageContext messageContext = event.getMessageContext();

      XDSValueObject xdsValueObject = deserializeValueObject(event, messageContext);

      if (xdsValueObject instanceof XDSCompositeValueObject)
      {
         XDSCompositeValueObject xdsCompositeValueObject = (XDSCompositeValueObject) xdsValueObject;
         if (xdsCompositeValueObject.getValueObjects() == null || xdsCompositeValueObject.getValueObjects().length == 0)
         {
            throw new IllegalArgumentException("xdsCompositeValueObject=" + xdsCompositeValueObject);
         }

         // Create a continuation event which may or may not be needed, and iterate.
         XdsTransformContinuationEvent continuationEvent = (event instanceof XdsTransformContinuationEvent) ? (XdsTransformContinuationEvent) event
               : new XdsTransformContinuationEvent(messageContext, xdsCompositeValueObject);
         int iteration = continuationEvent.iterate();

         if (iteration < xdsCompositeValueObject.getValueObjects().length)
         {
            XDSValueObject iterationValueObject = xdsCompositeValueObject.getValueObjects()[iteration];

            if (interrupted(event, messageContext, iterationValueObject))
            {
               return;
            }

            transform(event, messageContext, iterationValueObject);

            // Only submit the continuation if there are more objects to transform.
            if (continuationEvent.getIteration() < xdsCompositeValueObject.getValueObjects().length)
            {
               getStepManager(event).submitEvent(continuationEvent);
            }
         }
      }
      else
      {
         if (interrupted(event, messageContext, xdsValueObject))
         {
            return;
         }

         transform(event, messageContext, xdsValueObject);
      }
   }

   private XDSValueObject deserializeValueObject(OpenEngineEvent event, FlowMessageContext messageContext)
         throws GeneralProcessLevelTypeConversionException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      final XDSValueObject xdsValueObject;

      if (!messageHeaders.isHeaderSet(MESSAGE_HEADER_XDS_VALUE_OBJECT))
      {
         // Deserialize proprietary data.
         try
         {
            xdsValueObject = messagePayload.getContent(XDSValueObject.class,
                  new MessagePayloadTypeConverter<byte[], XDSValueObject>(byte[].class, XDSValueObject.class)
                  {
                     @Override
                     public XDSValueObject convert(Object content) throws UnsupportedTypeConversionException
                     {
                        try
                        {
                           return (XDSValueObject) SerializationUtils.deserialize((byte[]) content, classLoader);
                        }
                        catch (Exception e)
                        {
                           if (log.isErrorEnabled())
                           {
                              log.error(OenXdsStepI18n.get("oen.step.xds.err.deserialize", Arrays.toString((byte[]) content)), e);
                           }

                           throw new UnsupportedTypeConversionException(e);
                        }
                     }
                  });

            messageHeaders.set(MESSAGE_HEADER_XDS_VALUE_OBJECT, xdsValueObject);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralProcessLevelTypeConversionException(e, messageContext);
         }
      }
      else
      {
         xdsValueObject = (XDSValueObject) messageHeaders.get(MESSAGE_HEADER_XDS_VALUE_OBJECT);
      }

      if (xdsValueObject == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.err.invalid_class", event, null));
      }

      return xdsValueObject;
   }

   private boolean interrupted(OpenEngineEvent event, FlowMessageContext messageContext, XDSValueObject xdsValueObject)
         throws InterruptedException
   {
      Boolean interrupt = (Boolean) messageContext.getMessageHeaders().get(MESSAGE_HEADER_XDS_INTERRUPT);
      if (interrupt != null && interrupt.equals(Boolean.TRUE))
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenXdsStepI18n.get("oen.step.xds.interrupt"));
         }

         return true;
      }

      return false;
   }

   private void transform(OpenEngineEvent event, FlowMessageContext messageContext, XDSValueObject xdsValueObject)
         throws XdsTransformException, TransactionException, InterruptedException
   {
      XDSAction action = xdsValueObject.getAction();
      if (action == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.err.no_action", event));
      }

      messageContext.newTransaction(TRANSACTION_NAME_TRANSFORM + "-" + xdsValueObject.getClass().getSimpleName());
      getStepManager(event).submitEvent(new XdsTransformEvent(messageContext, xdsValueObject));

      MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      messageHeaders.set(WebserviceClientMessageHeadersConstants.MESSAGE_HEADER_SOAP_ACTION, xdsValueObject.getAction()
            .getSoapActionUri());

      XdsTransformer transformer = xdsTransformerFactory.createTransformer(xdsValueObject);

      List<? extends XdsProcessEvent> emittedEvents = transformer.transformMessage(messageContext);

      for (int i = 0; i < emittedEvents.size(); i++)
      {
         XdsProcessEvent emittedEvent = emittedEvents.get(i);

         emittedEvent.getMessageContext().newTransaction(
               (emittedEvent instanceof XdsQueryEvent ? ((XdsQueryEvent) emittedEvent).getQueryName()
                     : emittedEvent.getProcessType()) + "(" + i + ")");

         getStepManager(event).submitEvent(emittedEvent);

         /*
          * Clear all the process level exception from the exception history, so the next
          * set of emitted transaction does not reuse older set of exception history.
          * Reason for this is, if the retry has occurred on the exception and then the
          * next event continues, this will use the old retry count.
          */
         getStepManager(event).submitEvent(new ClearProcessLevelExceptionHistoryEvent(emittedEvent.getMessageContext()));
      }

      getStepManager(event).submitEvent(new XdsTransformCompleteEvent(messageContext, xdsValueObject));
   }
}
