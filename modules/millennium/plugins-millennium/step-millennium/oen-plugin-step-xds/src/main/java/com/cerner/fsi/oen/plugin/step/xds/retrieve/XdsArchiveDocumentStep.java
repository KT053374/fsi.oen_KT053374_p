/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.common.codes.uid.CodeUIDAssistant;
import com.cerner.fsi.common.constant.camm.ContentTypeKey;
import com.cerner.fsi.common.constants.datamap.SiCodeSetEnum;
import com.cerner.fsi.common.dataaccess.SiContributorSystemDataAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiContributorSystem;
import com.cerner.fsi.document.metadata.SiXDocMetadataDataAccessManager;
import com.cerner.fsi.document.metadata.access.SiXDocMetadataSimplifiedCriteria;
import com.cerner.fsi.document.metadata.object.SiXDocMetadataSimplified;
import com.cerner.fsi.document.storage.access.SiDocumentArchiver;
import com.cerner.fsi.document.storage.access.SiEmbeddedDocumentExtract;
import com.cerner.fsi.document.storage.exception.ExtractionFailedException;
import com.cerner.fsi.document.storage.exception.UnableToArchiveException;
import com.cerner.fsi.document.storage.object.ArchiveResult;
import com.cerner.fsi.document.storage.object.SiDocumentArchiveCriteria;
import com.cerner.fsi.document.storage.object.SiEmbeddedInput;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.xds.common.metadata.XDSCode;
import com.cerner.fsi.xds.common.metadata.XDSCodeType;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSMetadataCodeTranslator;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSMetadataCodeTranslatorFactory;
import com.cerner.fsi.xds.common.metadata.retrieved.millennium.MillenniumXDSMetadataCodeTranslator;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument.DocumentState;
import com.cerner.mid.core.ContributorSystemMID;
import com.cerner.mid.person.PersonMID;
import com.cerner.system.code.Code;
import com.cerner.system.code.CodeSet;
import com.cerner.system.code.Codes;
import com.cerner.system.util.io.ByteArrayInputStream;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes(XdsDocumentTranslatedEvent.class)
public class XdsArchiveDocumentStep extends BaseStep implements XdsMessageHeaderConstants, XdsEbXmlSchemaConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsArchiveDocumentStep.class);

   private static final String XDS_METADATA_CODE_TRANSLATOR_FACTORY_NAME = "xdsMetadataCodeTranslatorFactory";

   private static final String MIME_CONTRIBUTOR_SOURCE_CDF_MEANING = "IETF2048";

   private final MillenniumSupport millenniumSupport = new MillenniumSupport();

   private volatile SiXDocMetadataDataAccessManager siXDocMetadataDataAccessManager;

   private volatile SiDocumentArchiver documentArchiver;

   private volatile SiEmbeddedDocumentExtract embeddedDocumentExtractor;

   private volatile SiContributorSystemDataAccessManager siContributorSystemDataAccessManager;

   private volatile XDSMetadataCodeTranslatorFactory xdsMetadataCodeTranslatorFactory;

   private final Map<String, XDSMetadataCodeTranslator> xdsMetadataCodeTranslators = new ConcurrentHashMap<String, XDSMetadataCodeTranslator>();

   public XdsArchiveDocumentStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.MessageLevelEvent)
    */
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      XDSDocument document = ((XdsDocumentTranslatedEvent) event).getDocument();

      // If the document state is anything other than translated, do not archive.
      if (!DocumentState.TRANSLATED.equals(document.getState()))
      {
         return;
      }

      archiveDocument(event, event.getMessageContext(), document);
   }

   private void archiveDocument(OpenEngineEvent event, MessageContext messageContext, XDSDocument document)
         throws XdsArchiveDocumentException, InterruptedException, GeneralMessageLevelException
   {
      SiDocumentArchiver documentArchiver = getDocumentArchiver(event);

      if (log.isDebugEnabled())
      {
         log.debug("[document = " + document + "]");
      }

      if (document.getDocument() == null || document.getDocument().length == 0)
      {
         throw new XdsArchiveDocumentException(XdsArchiveDocumentException.ERROR_MNEMONIC_DOC_ARCHV_NONE, messageContext, document);
      }

      ArchiveResult archiveResult;
      String archivedMimeType;
      InputStream documentStream = null;
      try
      {
         documentStream = new ByteArrayInputStream(document.getDocument());
         SiDocumentArchiveCriteria criteria = new SiDocumentArchiveCriteria.Builder(documentStream, document.getUniqueId(),
               getDocumentTitle(event, document), document.getMimeType(), document.getContentTypeKey()).docPersonMID(
               PersonMID.create(document.getPersonUID()))
               .ownershipUID(document.getOwnerUID())
               .build();

         if (log.isTraceEnabled())
         {
            log.trace("[documentArchiveCriteria = " + criteria + "]");
         }

         if (document.getContentTypeKey() != null
               && ContentTypeKey.EMBEDDED.equals(ContentTypeKey.valueOf(document.getContentTypeKey())))
         {
            SiEmbeddedDocumentExtract extractor = getEmbeddedDocumentExtractor(event);
            criteria = extractor.extractEmbeddedDocument(new SiEmbeddedInput(criteria, documentStream));

            if (log.isTraceEnabled())
            {
               log.trace("[documentArchiveCriteria (extracted) = " + criteria + "]");
            }

            try
            {
               if (criteria == null || criteria.getDocumentInputStream().available() == 0)
               {
                  throw new XdsArchiveDocumentException(XdsArchiveDocumentException.ERROR_MNEMONIC_DOC_EXTRCT, OenXdsStepI18n.get(
                        "oen.step.xds.archive_document.err.document_not_embedded", document.getUniqueId()), messageContext,
                        document);
               }
            }
            catch (IOException e)
            {
               throw new GeneralMessageLevelException(e, messageContext);
            }
         }

         archiveResult = documentArchiver.archiveDocument(criteria);
         archivedMimeType = criteria.getDocumentMIMEType();
      }
      catch (ExtractionFailedException e)
      {
         throw new XdsArchiveDocumentException(XdsArchiveDocumentException.ERROR_MNEMONIC_DOC_EXTRCT, e, messageContext, document);
      }
      catch (UnableToArchiveException e)
      {
         throw new XdsArchiveDocumentException(XdsArchiveDocumentException.ERROR_MNEMONIC_DOC_ARCHV, e, messageContext, document);
      }
      finally
      {
         IOUtils.closeQuietly(documentStream);
      }

      document.setMediaObjectIdentifier(archiveResult.getIdentifier());
      document.setMediaObjectVersionNumber(archiveResult.getVersion());
      document.setMediaObjectTypeCode(createMediaObjectTypeCodeFromMimeType(event, archivedMimeType));
      document.setRetrievalTimestamp(System.currentTimeMillis());

      document.setState(DocumentState.ARCHIVED);

      XDSMetadataCodeTranslator xdsMetadataCodeTranslator = getXdsMetadataCodeTranslator(event, messageContext.getMessageHeaders());
      xdsMetadataCodeTranslator.translateCode(document.getMediaObjectTypeCode());

      if (document.getMediaObjectTypeCode().getInternalCode() == null)
      {
         // Try mapping the mime type directly to the CDF meaning.
         translateCodeCDF(event, document.getMediaObjectTypeCode());

         if (document.getMediaObjectTypeCode().getInternalCode() == null)
         {
            // Give up, log a warning.
            if (log.isWarnEnabled())
            {
               log.warn(OenXdsStepI18n.get("oen.step.xds.archive_document.err.mime_code_not_found",
                     document.getMediaObjectTypeCode().getExternalCode()));
            }
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug("[document = " + document + "]");
      }

      getStepManager(event).submitEvent(new XdsDocumentArchivedEvent(messageContext, document));
   }

   private String getDocumentTitle(OpenEngineEvent event, XDSDocument document)
   {
      String documentTitle = document.getDocumentTitle();

      if (documentTitle == null)
      {
         SiXDocMetadataDataAccessManager siXDocMetadataDataAccessManager = getSiXDocMetadataDataAccessManager(event);

         SiXDocMetadataSimplifiedCriteria criteria = new SiXDocMetadataSimplifiedCriteria();
         criteria.setSiXDocMetadataIds(Arrays.asList(new Long[] { document.getSiXdocMetadataId() }));
         List<SiXDocMetadataSimplified> metadatas = siXDocMetadataDataAccessManager.getSiXDocMetadata(criteria);
         if (metadatas.size() == 1)
         {
            documentTitle = metadatas.get(0).getTypeCodeDisplayName();
         }
      }

      return documentTitle;
   }

   private XDSCode createMediaObjectTypeCodeFromMimeType(OpenEngineEvent event, String mimeType)
   {
      final XDSCode mediaObjectTypeCode = new XDSCode();
      mediaObjectTypeCode.setExternalCode(mimeType != null ? mimeType.toUpperCase() : null);
      mediaObjectTypeCode.setCodeDisplayName(mimeType);
      mediaObjectTypeCode.setExternalCodeScheme(MIME_CONTRIBUTOR_SOURCE_CDF_MEANING);
      mediaObjectTypeCode.setCodeType(XDSCodeType.MIMETYPE);

      return mediaObjectTypeCode;
   }

   private void translateCodeCDF(OpenEngineEvent event, XDSCode xdsCode)
   {
      CodeSet docFormatCodeSet = millenniumSupport.getCodeSet(event.getOenContext(), SiCodeSetEnum.DocumentFormat_23.getCodeSet());
      if (docFormatCodeSet == null)
      {
         return;
      }

      String cdf = null;

      // Extract the base of the mime type; i.e. application/pdf, would be "PDF".
      // A hypothetical mime type, text/cda+xml, would be CDAXML.
      String mimeType = xdsCode.getExternalCode();
      if (!StringUtils.isBlank(mimeType))
      {
         int slashPos = mimeType.indexOf('/');
         if (slashPos != -1)
         {
            int startPos = Math.min(slashPos + 1, mimeType.length() - 1);
            cdf = mimeType.substring(startPos).toUpperCase();

            // Remove all special characters.
            cdf = cdf.replaceAll("[^A-Z0-9_]", "");
         }
      }

      // A CDF meaning was derived.
      if (cdf != null)
      {
         Code docFormatCode = docFormatCodeSet.getCode(cdf);

         // And a CDF meaning to doc format code mapping was found.
         if (docFormatCode != null)
         {
            xdsCode.setInternalCode(CodeUIDAssistant.newCodeUID(millenniumSupport.getDomain(event.getOenContext()),
                  docFormatCode.getValue()));
         }
      }
   }

   private synchronized SiXDocMetadataDataAccessManager getSiXDocMetadataDataAccessManager(OpenEngineEvent event)
   {
      if (siXDocMetadataDataAccessManager == null)
      {
         siXDocMetadataDataAccessManager = SiXDocMetadataDataAccessManager.getManager(millenniumSupport.getDomain(event.getOenContext()));
      }
      return siXDocMetadataDataAccessManager;
   }

   private synchronized SiDocumentArchiver getDocumentArchiver(OpenEngineEvent event)
   {
      if (documentArchiver == null)
      {
         documentArchiver = SiDocumentArchiver.getArchiver(millenniumSupport.getDomain(event.getOenContext()));
      }
      return documentArchiver;
   }

   private synchronized SiEmbeddedDocumentExtract getEmbeddedDocumentExtractor(OpenEngineEvent event)
   {
      if (embeddedDocumentExtractor == null)
      {
         embeddedDocumentExtractor = SiEmbeddedDocumentExtract.getExtractor(millenniumSupport.getDomain(event.getOenContext()));
      }
      return embeddedDocumentExtractor;
   }

   private synchronized SiContributorSystemDataAccessManager getSiContributorSystemDataAccessManager(OpenEngineEvent event)
   {
      if (siContributorSystemDataAccessManager == null)
      {
         siContributorSystemDataAccessManager = SiContributorSystemDataAccessManager.getManager(millenniumSupport.getDomain(event.getOenContext()));
      }
      return siContributorSystemDataAccessManager;
   }

   private synchronized XDSMetadataCodeTranslator getXdsMetadataCodeTranslator(OpenEngineEvent event, MessageHeaders messageHeaders)
   {
      final String affinityDomainOid = (String) messageHeaders.getRequired(MESSAGE_HEADER_XDS_AFFINITY_DOMAIN_OID);
      final Number contributorSystemCd = (Number) messageHeaders.getRequired(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE);

      XDSMetadataCodeTranslator xdsMetadataCodeTranslator = xdsMetadataCodeTranslators.get(affinityDomainOid);
      if (xdsMetadataCodeTranslator == null)
      {
         if (xdsMetadataCodeTranslatorFactory == null)
         {
            xdsMetadataCodeTranslatorFactory = event.getOenContext().getObject(XDSMetadataCodeTranslatorFactory.class,
                  XDS_METADATA_CODE_TRANSLATOR_FACTORY_NAME);
            if (xdsMetadataCodeTranslatorFactory == null)
            {
               throw new IllegalStateException("xdsMetadataCodeTranslatorFactory not set");
            }
         }

         Code affinityDomainContributorSource;

         SiContributorSystemDataAccessManager siContributorSystemDataAccessManager = getSiContributorSystemDataAccessManager(event);
         SiContributorSystem contributorSystem = siContributorSystemDataAccessManager.getContributorSystem(ContributorSystemMID.create(
               millenniumSupport.getDomain(event.getOenContext()), contributorSystemCd.longValue()));
         if (contributorSystem != null)
         {
            affinityDomainContributorSource = Codes.getCode(contributorSystem.getContributorSourceCd().getId());
         }
         else
         {
            affinityDomainContributorSource = null;
         }

         // Create non-OID translator.
         xdsMetadataCodeTranslator = xdsMetadataCodeTranslatorFactory.createXDSMetadataCodeTranslator(affinityDomainContributorSource);
         // TODO perhaps a cleaner way to skip OIDs.
         ((MillenniumXDSMetadataCodeTranslator) xdsMetadataCodeTranslator).setSiCachedOIDDataAccessManager(null);

         xdsMetadataCodeTranslators.put(affinityDomainOid, xdsMetadataCodeTranslator);
      }

      return xdsMetadataCodeTranslator;
   }
}
