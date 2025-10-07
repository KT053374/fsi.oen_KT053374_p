/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.document.metadata.object.SiXDocMetadataMID;
import com.cerner.fsi.document.metadata.object.XDSDocumentEntryType;
import com.cerner.fsi.document.metadata.util.SiXDocMetadataUtil;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import com.cerner.mid.person.PersonMID;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ XdsProcessEvent.class })
public class XdsPrepareDocumentRetrieveStep extends BaseStep implements XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsPrepareDocumentRetrieveStep.class);

   private final MillenniumSupport millenniumSupport = new MillenniumSupport();

   @Property
   private volatile int batchSize = 0;

   public XdsPrepareDocumentRetrieveStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      FlowMessageContext messageContext = event.getMessageContext();
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      XDSRetrieveDocumentSet retrieveDocumentSet = (XDSRetrieveDocumentSet) ((XdsProcessEvent) event).getValueObject();
      prepareDocumentRetrieve(event, messageContext, retrieveDocumentSet);

      if (retrieveDocumentSet.getDocumentSet().size() > 0)
      {
         int batchSize = getBatchSize();
         messageHeaders.set(MESSAGE_HEADER_XDS_RETRIEVE_BATCH_SIZE, batchSize);

         getStepManager(event).submitEvent(new XdsDocumentRetrieveReadyEvent(messageContext));
      }
      else
      {
         if (log.isInfoEnabled())
         {
            log.info(OenXdsStepI18n.get("oen.step.xds.prepare_document_retrieve.no_documents",
                  messageHeaders.get(MESSAGE_HEADER_PERSON_ID), messageHeaders.get(MESSAGE_HEADER_XDS_SENDING_ORG_OID)));
         }
      }
   }

   private void prepareDocumentRetrieve(OpenEngineEvent event, FlowMessageContext messageContext,
         XDSRetrieveDocumentSet retrieveDocumentSet)
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final XDSRetrievedDocumentEntry[] retrievedDocumentEntries = (XDSRetrievedDocumentEntry[]) messageHeaders.get(MESSAGE_HEADER_XDS_RETRIEVED_DOCUMENT_ENTRIES);

      if (log.isTraceEnabled())
      {
         log.trace("[retrievedDocumentEntries = " + Arrays.toString(retrievedDocumentEntries) + "]");
      }

      if (retrievedDocumentEntries != null)
      {
         final List<XDSDocument> documentSet = new ArrayList<XDSDocument>(retrievedDocumentEntries.length);

         final String domain = millenniumSupport.getDomain(event.getOenContext());

         for (XDSRetrievedDocumentEntry retrievedDocumentEntry : retrievedDocumentEntries)
         {
            if (retrievedDocumentEntry.getSiXdocMetadataId() == 0)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenXdsStepI18n.get("oen.step.xds.prepare_document_retrieve.err.metadata_not_saved",
                        retrievedDocumentEntry));
               }
               continue;
            }

            validateRetrievedDocumentEntry(retrievedDocumentEntry);

            XDSDocument document;

            if (XDSDocumentEntryType.ON_DEMAND.getUrn().equals(retrievedDocumentEntry.getObjectType()))
            {
               document = new XDSOnDemandDocument();
            }
            else
            {
               document = new XDSDocument();
            }

            document.setUniqueId(retrievedDocumentEntry.getUniqueId());
            document.setRepositoryUniqueId(retrievedDocumentEntry.getRepositoryUniqueId());
            document.setHomeCommunityId(retrievedDocumentEntry.getHomeCommunityId());
            document.setDocumentTitle(retrievedDocumentEntry.getDocumentTitle());
            document.setMimeType(retrievedDocumentEntry.getMimeType());
            document.setContentTypeKey(SiXDocMetadataUtil.formatCodeUIDToContentTypeKey(domain,
                  retrievedDocumentEntry.getFormatCode().getInternalCode()).getMeaning());
            document.setOwnerUID(SiXDocMetadataMID.create(domain, retrievedDocumentEntry.getSiXdocMetadataId()).value());
            document.setPersonUID(PersonMID.create(domain, retrievedDocumentEntry.getPersonId()).value());
            document.setSiXdocMetadataId(retrievedDocumentEntry.getSiXdocMetadataId());
            document.setSiXdocQueryPersonReltnId(retrievedDocumentEntry.getSiXdocQueryPersonReltnId());
            document.setSize(retrievedDocumentEntry.getSize());
            document.setHash(retrievedDocumentEntry.getHash());

            documentSet.add(document);
         }

         retrieveDocumentSet.setDocumentSet(documentSet);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[retrieveDocumentSet = " + retrieveDocumentSet + "]");
      }
   }

   private void validateRetrievedDocumentEntry(XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      if (retrievedDocumentEntry.getUniqueId() == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.prepare_document_retrieve.err.no_unique_id",
               retrievedDocumentEntry));
      }
      if (retrievedDocumentEntry.getRepositoryUniqueId() == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get(
               "oen.step.xds.prepare_document_retrieve.err.no_repository_unique_id", retrievedDocumentEntry));
      }
      if (retrievedDocumentEntry.getPersonId() <= 0)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.prepare_document_retrieve.err.no_person_id",
               retrievedDocumentEntry));
      }
      if (retrievedDocumentEntry.getSiXdocMetadataId() <= 0)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.prepare_document_retrieve.err.no_si_xdoc_metadata_id",
               retrievedDocumentEntry));
      }
      if (retrievedDocumentEntry.getFormatCode() == null || retrievedDocumentEntry.getFormatCode().getInternalCode() == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xds.prepare_document_retrieve.err.no_format_code",
               retrievedDocumentEntry));
      }
   }

   public int getBatchSize()
   {
      return batchSize;
   }

   public void setBatchSize(int batchSize)
   {
      this.batchSize = batchSize;
   }
}
