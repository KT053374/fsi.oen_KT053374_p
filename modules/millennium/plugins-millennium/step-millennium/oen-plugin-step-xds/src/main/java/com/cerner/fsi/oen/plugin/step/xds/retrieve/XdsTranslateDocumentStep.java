package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import ihe.iti.xds_b._2007.RetrieveDocumentSetResponseType;
import ihe.iti.xds_b._2007.RetrieveDocumentSetResponseType.DocumentResponse;

import javax.xml.bind.JAXBElement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.common.util.FieldUtility;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralMessageLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlAcknowledgmentReceivedEvent;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument.DocumentState;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

@HandledEventTypes(EbXmlAcknowledgmentReceivedEvent.class)
public class XdsTranslateDocumentStep extends BaseStep implements XdsEbXmlSchemaConstants, XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsTranslateDocumentStep.class);

   public XdsTranslateDocumentStep()
   {
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      MessageContext messageContext = event.getMessageContext();

      RetrieveDocumentSetResponseType retrieveDocumentSetResponse = getRetrieveDocumentSetResponse(event, messageContext);

      XDSRetrieveDocumentSet retrieveDocumentSet;
      try
      {
         retrieveDocumentSet = (XDSRetrieveDocumentSet) MessageContextUtils.getFlowMessage(messageContext)
               .getMessagePayload()
               .getContent(XDSValueObject.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralMessageLevelTypeConversionException(e, messageContext);
      }

      for (XDSDocument document : retrieveDocumentSet.getDocumentSet())
      {
         try
         {
            translate(event, messageContext, document, retrieveDocumentSetResponse);
         }
         catch (XdsTranslateDocumentException e)
         {
            getStepManager(event).submitEvent(e);
         }
      }
   }

   private static RetrieveDocumentSetResponseType getRetrieveDocumentSetResponse(OpenEngineEvent event,
         MessageContext messageContext) throws GeneralMessageLevelTypeConversionException
   {
      JAXBElement<?> ebXml = null;
      try
      {
         ebXml = messageContext.getMessagePayload().getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }

      RetrieveDocumentSetResponseType retrieveDocumentSetResponse = null;

      if (ebXml != null && ebXml.getValue() != null && ebXml.getValue() instanceof RetrieveDocumentSetResponseType)
      {
         retrieveDocumentSetResponse = (RetrieveDocumentSetResponseType) ebXml.getValue();
      }

      return retrieveDocumentSetResponse;
   }

   private void translate(OpenEngineEvent event, MessageContext messageContext, XDSDocument document,
         RetrieveDocumentSetResponseType retrieveDocumentSetResponse) throws XdsTranslateDocumentException, InterruptedException
   {
      if (retrieveDocumentSetResponse == null || document.getUniqueId() == null)
      {
         throw new XdsTranslateDocumentException(XdsTranslateDocumentException.ERROR_MNEMONIC_DOC_TRANS_INCMPLT, messageContext,
               document);
      }

      DocumentResponse documentResponse = findCorrespondingDocumentResponse(event, messageContext, document,
            retrieveDocumentSetResponse);

      //
      // Set data from the response.
      //

      // Overwrite document bytes always in case retrying for a corrupt document. 
      document.setDocument(documentResponse.getDocument());

      if (document.getHomeCommunityId() == null)
      {
         document.setHomeCommunityId(documentResponse.getHomeCommunityId());
      }
      if (document.getMimeType() == null)
      {
         document.setMimeType(documentResponse.getMimeType());
      }

      document.setState(DocumentState.TRANSLATED);

      if (document instanceof XDSOnDemandDocument)
      {
         XDSOnDemandDocument onDemandDocument = (XDSOnDemandDocument) document;

         if (!FieldUtility.fieldEmpty(documentResponse.getNewDocumentUniqueId()))
         {
            onDemandDocument.setNewUniqueId(documentResponse.getNewDocumentUniqueId());
         }

         if (!FieldUtility.fieldEmpty(documentResponse.getNewRepositoryUniqueId()))
         {
            onDemandDocument.setNewRepositoryUniqueId(documentResponse.getNewRepositoryUniqueId());
         }
      }

      getStepManager(event).submitEvent(new XdsDocumentTranslatedEvent(messageContext, document));
   }

   private static DocumentResponse findCorrespondingDocumentResponse(OpenEngineEvent event, MessageContext messageContext,
         XDSDocument document, RetrieveDocumentSetResponseType retrieveDocumentSetResponse) throws XdsTranslateDocumentException
   {
      for (DocumentResponse documentResponse : retrieveDocumentSetResponse.getDocumentResponse())
      {
         if (document.getUniqueId().equals(documentResponse.getDocumentUniqueId()))
         {
            if (!document.getRepositoryUniqueId().equals(documentResponse.getRepositoryUniqueId()))
            {
               throw new XdsTranslateDocumentException(XdsTranslateDocumentException.ERROR_MNEMONIC_DOC_TRANS_CONFLCT,
                     OenXdsStepI18n.get("oen.step.xds.translate_document.err.repository_unique_id_mismatch",
                           document.getUniqueId(), document.getRepositoryUniqueId(), documentResponse.getRepositoryUniqueId()),
                     messageContext, document);
            }

            if (document.getHomeCommunityId() != null && documentResponse.getHomeCommunityId() != null
                  && !(document.getHomeCommunityId().equals(documentResponse.getHomeCommunityId())))
            {
               throw new XdsTranslateDocumentException(XdsTranslateDocumentException.ERROR_MNEMONIC_DOC_TRANS_CONFLCT,
                     OenXdsStepI18n.get("oen.step.xds.translate_document.err.home_community_id_mismatch", document.getUniqueId(),
                           document.getHomeCommunityId(), documentResponse.getHomeCommunityId()), messageContext, document);
            }

            return documentResponse;
         }
      }

      throw new XdsTranslateDocumentException(XdsTranslateDocumentException.ERROR_MNEMONIC_DOC_TRANS_CONFLCT, OenXdsStepI18n.get(
            "oen.step.xds.translate_document.err.unique_id_not_found", document.getUniqueId()), messageContext, document);
   }
}
