package com.cerner.fsi.oen.plugin.step.xml;

import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;

@HandledEventTypes(ProcessLevelEvent.class)
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.appendmessagecontextxmlstep.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.appendmessagecontextxmlstep.description")
public class AppendMessageContextXmlStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(AppendMessageContextXmlStep.class);

   public AppendMessageContextXmlStep()
   {
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      final FlowMessageContext messageContext = event.getMessageContext();
      final MessagePayload<?> messagePayload = messageContext.getMessagePayload();
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final String payload;
      try
      {
         payload = messagePayload.getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, messageContext);
      }

      StringBuilder headerBuilder = new StringBuilder();
      headerBuilder.append("<MessageContext>");
      headerBuilder.append("<MessageHeaders>");

      for (Entry<String, Object> header : messageHeaders.getAll().entrySet())
      {
         String name = header.getKey();
         String value = String.valueOf(header.getValue());
         headerBuilder.append("<MessageHeader ");
         headerBuilder.append("name=\"");
         headerBuilder.append(name);
         headerBuilder.append("\" value=\"");
         headerBuilder.append(value);
         headerBuilder.append("\" />");
      }

      headerBuilder.append("</MessageHeaders>");
      headerBuilder.append("</MessageContext>");

      final String xmlMessageContextHeaders = headerBuilder.toString();

      if (log.isTraceEnabled())
      {
         log.trace("[xmlMessageContextHeaders = " + xmlMessageContextHeaders + "]");
      }

      StringBuilder payloadBuilder = new StringBuilder(xmlMessageContextHeaders.length() + payload.length());
      payloadBuilder.append(xmlMessageContextHeaders);
      payloadBuilder.append(payload);

      messageContext.transformMessagePayload(MessagePayloadBuilder.createStringPayload(payloadBuilder.toString()));
   }
}
