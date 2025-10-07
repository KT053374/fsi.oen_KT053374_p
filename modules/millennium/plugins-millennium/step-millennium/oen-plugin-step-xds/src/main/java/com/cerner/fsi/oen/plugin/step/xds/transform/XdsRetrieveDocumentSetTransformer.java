/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;

import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.plugin.step.xds.protocol.XdsRetrieveProtocol;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsSchemaUtils;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlSchemaConstants;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsRetrieveDocumentSetTransformer extends BaseXdsTransformer<XDSRetrieveDocumentSet>
{
   private final ihe.iti.xds_b._2007.ObjectFactory iheObjectFactory = new ihe.iti.xds_b._2007.ObjectFactory();

   private static String[] JAXB_CONTEXT_PATH = new String[] { XdsEbXmlSchemaConstants.JAXB_CONTEXT_PATH_XDS,
           EbXmlSchemaConstants.JAXB_CONTEXT_PATH_LCM, EbXmlSchemaConstants.JAXB_CONTEXT_PATH_RIM,
           EbXmlSchemaConstants.JAXB_CONTEXT_PATH_RS };

   XdsRetrieveDocumentSetTransformer(XDSRetrieveDocumentSet retrieveDocumentSet)
   {
      super(retrieveDocumentSet);
   }

   @Override
   protected void doTransform(MessageContextTemplate messageContextTemplate)
   {
      XDSRetrieveDocumentSet retrieveDocumentSet = valueObject;

      // Register a type converter to change the payload into bytes if it is serialized to another
      // channel.
      messageContextTemplate.setMessagePayload(MessagePayloadBuilder.create(XDSValueObject.class, retrieveDocumentSet,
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

   @Override
   protected List<FlowMessageContext> doSplits(MessageContextTemplate messageContextTemplate)
   {
      Protocol endpointProtocol = getProtocol(messageContextTemplate);
      long maxDocumentBytes = endpointProtocol instanceof  XdsRetrieveProtocol ?
              ((XdsRetrieveProtocol) endpointProtocol).getMaxDocumentBytes() : XdsRetrieveProtocol.DEFAULT_MAX_DOCUMENT_BYTES;
      boolean splitOnDemand = endpointProtocol instanceof  XdsRetrieveProtocol ?
              ((XdsRetrieveProtocol) endpointProtocol).isSplitOnDemand() : XdsRetrieveProtocol.DEFAULT_SPLIT_ON_DEMAND;
      long estimatedOnDemandSize = endpointProtocol instanceof  XdsRetrieveProtocol ?
              ((XdsRetrieveProtocol) endpointProtocol).getEstimatedOnDemandSize() : XdsRetrieveProtocol.DEFAULT_ESTIMATED_ON_DEMAND_SIZE;

      List<FlowMessageContext> splitMessageContexts = new ArrayList<>();
      int documentCount = valueObject.getDocumentSet().size();
      if(documentCount == 0)
      {
         FlowMessageContext splitMessageContext = splitMessageContext(messageContextTemplate, new ArrayList<XDSDocument>());
         splitMessageContexts.add(splitMessageContext);
      }

      List<Integer> individualIndexes = new ArrayList<>();
      List<Integer> batchIndexes = new ArrayList<>();
      // Separate the documents into those that will be on their own and those that will be in batches
      for(int i = 0; i < documentCount; i++)
      {
         if (splitOnDemand && valueObject.getDocumentSet().get(i) instanceof XDSOnDemandDocument)
         {
            individualIndexes.add(i);
         }
         else
         {
            batchIndexes.add(i);
         }
      }

      // This will be indexes of on demand documents if splitOnDemand is turned on
      for(int individualIndex : individualIndexes)
      {
         List<XDSDocument> documentSet = new ArrayList<>();
         documentSet.add(valueObject.getDocumentSet().get(individualIndex));
         FlowMessageContext splitMessageContext = splitMessageContext(messageContextTemplate, documentSet);
         splitMessageContexts.add(splitMessageContext);
      }

      List<List<XDSDocument>> batchDocumentSets = new ArrayList<>();

      for(int batchIndex : batchIndexes)
      {
         boolean added = false;
         long documentSize = valueObject.getDocumentSet().get(batchIndex) instanceof XDSOnDemandDocument ?
                 estimatedOnDemandSize : valueObject.getDocumentSet().get(batchIndex).getSize();

         // Iterate over all created document sets
         for(List<XDSDocument> batchDocumentSet : batchDocumentSets)
         {
            // If it fits in the set, add it to the set and stop stop iterating
            if(getTotalBytes(batchDocumentSet, estimatedOnDemandSize) + documentSize <= maxDocumentBytes)
            {
               batchDocumentSet.add(valueObject.getDocumentSet().get(batchIndex));
               added = true;
               break;
            }
         }

         // If it wasn't added to a document set then a new one needs to be created for the document
         if (!added)
         {
            List<XDSDocument> documentSet = new ArrayList<>();
            documentSet.add(valueObject.getDocumentSet().get(batchIndex));
            batchDocumentSets.add(documentSet);
         }
      }

      // Now create contexts for each split document set
      for (List<XDSDocument> documentSet : batchDocumentSets)
      {
         FlowMessageContext splitMessageContext = splitMessageContext(messageContextTemplate, documentSet);
         splitMessageContexts.add(splitMessageContext);
      }

      return splitMessageContexts;
   }

   @SuppressWarnings("rawtypes")
   private FlowMessageContext splitMessageContext(MessageContextTemplate messageContextTemplate, List<XDSDocument> documentSet) {
      FlowMessageContext splitMessageContext = messageContextTemplate.split();

      if (valueObject.getDocumentSet().size() > 0)
      {
         // Transform the payload by splitting it on the split message context.
         splitMessageContext.transformMessagePayload(MessagePayloadBuilder.create(XDSValueObject.class,
                 splitRetrieveDocumentSet(documentSet)));
      }

      // Register a type converter to convert the split payload into XML when it is sent to a
      // webservice.
      splitMessageContext.getMessagePayload().registerTypeConverter(
              new MessagePayloadTypeConverter<XDSValueObject, JAXBElement>(XDSValueObject.class, JAXBElement.class)
              {
                 @Override
                 public JAXBElement<?> convert(Object content)
                 {
                    return iheObjectFactory.createRetrieveDocumentSetRequest(XdsSchemaUtils.createRetrieveDocumentSetRequestType((XDSRetrieveDocumentSet) content));
                 }
              });
      try
      {
         XmlMessagePayloadBuilder.registerJAXBElementTypeConverters(splitMessageContext.getMessagePayload(), JaxbContextCache.get()
                 .getOrCreateJaxbContext(Arrays.asList(JAXB_CONTEXT_PATH), getClass().getClassLoader(), true), "UTF-8");
      }
      catch (JAXBException e)
      {
         throw new RuntimeException(e);
      }

      return splitMessageContext;
   }

   private XDSRetrieveDocumentSet splitRetrieveDocumentSet(List<XDSDocument> documentSet)
   {
      XDSRetrieveDocumentSet splitRetrieveDocumentSet;

      // If there are no documents, or there is no split to be done
      if(valueObject.getDocumentSet().size() == documentSet.size())
      {
         splitRetrieveDocumentSet = valueObject;
      }
      else
      {
         splitRetrieveDocumentSet = new XDSRetrieveDocumentSet();
         splitRetrieveDocumentSet.setDocumentSet(documentSet);
      }

      return splitRetrieveDocumentSet;
   }

   Protocol getProtocol(MessageContextTemplate messageContextTemplate)
   {
      return messageContextTemplate.getMessageContext().getComChannel().getDestinationEndpoints().iterator().next().getProtocol();
   }

   private long getTotalBytes(List<XDSDocument> documentSet, long estimatedOnDemandSize)
   {
      long totalBytes = 0;
      for(XDSDocument document : documentSet)
      {
         totalBytes += document instanceof XDSOnDemandDocument ? estimatedOnDemandSize : document.getSize();
      }

      return totalBytes;
   }
}
