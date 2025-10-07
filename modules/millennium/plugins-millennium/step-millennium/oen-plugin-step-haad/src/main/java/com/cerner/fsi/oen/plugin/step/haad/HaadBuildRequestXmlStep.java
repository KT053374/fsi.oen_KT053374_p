package com.cerner.fsi.oen.plugin.step.haad;

import java.util.Arrays;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;

import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.haad.request.builder.DownloadTransactionFileRequestBuilder;
import com.cerner.fsi.oen.plugin.step.haad.request.builder.SearchTransactionsRequestBuilder;
import com.cerner.fsi.oen.plugin.step.haad.request.builder.SetTransactionDownloadedRequestBuilder;
import com.cerner.fsi.oen.plugin.step.haad.request.builder.UploadTransactionRequestBuilder;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;

@HandledEventTypes(ProcessLevelEvent.class)
public class HaadBuildRequestXmlStep extends BaseStep implements HaadMessageHeaderConstants, HaadSchemaConstants
{
   @Property
   private volatile String requestType;

   @Override
   public void handleEvent(ProcessLevelEvent event) throws GeneralProcessLevelTypeConversionException
   {
      FlowMessageContext messageContext = event.getMessageContext();

      JAXBElement<?> requestXml = createRequestXml(messageContext);
      try
      {
         messageContext.transformMessagePayload(XmlMessagePayloadBuilder.createJAXBElementPayload(requestXml,
               JaxbContextCache.get().getOrCreateJaxbContext(Arrays.asList(JAXB_CONTEXT_PATH), getClass().getClassLoader(), true),
               "UTF-8"));
      }
      catch (JAXBException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, messageContext);
      }
   }

   private JAXBElement<?> createRequestXml(MessageContext messageContext)
   {
      final String requestType = getRequestType();

      JAXBElement<?> requestXml;

      if ("UploadTransaction".equals(requestType))
      {
         requestXml = new UploadTransactionRequestBuilder(messageContext).build();
      }
      else if ("SearchTransactions".equals(requestType))
      {
         requestXml = new SearchTransactionsRequestBuilder(messageContext).build();
      }
      else if ("DownloadTransactionFile".equals(requestType))
      {
         requestXml = new DownloadTransactionFileRequestBuilder(messageContext).build();
      }
      else if ("SetTransactionDownloaded".equals(requestType))
      {
         requestXml = new SetTransactionDownloadedRequestBuilder(messageContext).build();
      }
      else
      {
         throw new IllegalArgumentException("requestType = " + requestType);
      }

      return requestXml;
   }

   public String getRequestType()
   {
      return requestType;
   }

   public void setRequestType(String requestType)
   {
      this.requestType = requestType;
   }

}
