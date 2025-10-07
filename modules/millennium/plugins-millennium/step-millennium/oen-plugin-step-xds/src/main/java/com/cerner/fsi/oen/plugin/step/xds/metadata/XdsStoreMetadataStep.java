package com.cerner.fsi.oen.plugin.step.xds.metadata;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.document.metadata.SiXDocMetadataDataAccessManager;
import com.cerner.fsi.document.metadata.access.SiXDocMetadataFullCriteria;
import com.cerner.fsi.document.metadata.object.SiXDocMetadataFull;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.XDSCode;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSMetaDataStore;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSMetaDataStoreFactory;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry.DocumentState;
import com.cerner.mid.person.PersonMID;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.step.xdsstoremetadata.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.step.xdsstoremetadata.description")
@HandledEventTypes(XdsMetadataTranslatedEvent.class)
public class XdsStoreMetadataStep extends BaseStep
{
   private static final String XDS_METADATA_STORE_FACTORY_NAME = "xdsMetadataStoreFactory";

   private static final Logger log = LoggerFactory.getLogger(XdsStoreMetadataStep.class);

   private volatile XDSMetaDataStore xdsMetaDataStore;

   public XdsStoreMetadataStep()
   {
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsMetadataTranslatedEvent)
      {
         storeMetadata(event, ((XdsMetadataTranslatedEvent) event).getRetrievedDocumentEntry(), event.getMessageContext());
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void storeMetadata(OpenEngineEvent event, XDSRetrievedDocumentEntry retrievedDocumentEntry, MessageContext messageContext)
         throws XdsStoreMetadataException
   {
      if (log.isTraceEnabled())
      {
         log.trace("[retrievedDocumentEntry = " + retrievedDocumentEntry + "]");
      }

      if (retrievedDocumentEntry == null || !DocumentState.TRANSLATED.equals((retrievedDocumentEntry.getState())))
      {
         if (log.isTraceEnabled())
         {
            log.trace("retrievedDocumentEntry not in valid state to store.");
         }

         return;
      }

      SiXDocMetadataFull entryRow = getEntryRow(event, retrievedDocumentEntry);

      if (entryRow != null)
      {
         //Copy over data from the entry row, disregard potentially mismatched cloud data
         retrievedDocumentEntry.setRepositoryUniqueId(entryRow.getRepositoryUniqueIdent());
         retrievedDocumentEntry.setHomeCommunityId(entryRow.getHomeCommunityIdent());
         retrievedDocumentEntry.setDocumentTitle(entryRow.getDocTitle());
         retrievedDocumentEntry.setMimeType(entryRow.getMimeType());
         retrievedDocumentEntry.setSize(entryRow.getXdocSize());
         retrievedDocumentEntry.setHash(entryRow.getXdocHash());
         XDSCode formatCode = new XDSCode();
         formatCode.setInternalCode(entryRow.getFormatCd());
         retrievedDocumentEntry.setFormatCode(formatCode);
         retrievedDocumentEntry.setSiXdocMetadataId(entryRow.getSiXDocMetadataId());
      }
      else
      {
         try
         {
            //Entry row does not exist, call store to create one.
            getXdsMetaDataStore(event).storeRetrievedDocumentEntry(retrievedDocumentEntry);
         }
         catch (Exception e)
         {
            throw new XdsStoreMetadataException(XdsStoreMetadataException.ERROR_MNEMONIC_DOC_META_STOR_ERR, e, messageContext,
                  retrievedDocumentEntry);
         }
      }

      retrievedDocumentEntry.setState(XDSRetrievedDocumentEntry.DocumentState.STORED);

      if (log.isDebugEnabled())
      {
         log.debug("[siXdocMetadataId = " + retrievedDocumentEntry.getSiXdocMetadataId() + "]");
      }
   }

   private synchronized XDSMetaDataStore getXdsMetaDataStore(OpenEngineEvent event)
   {
      if (xdsMetaDataStore == null)
      {
         XDSMetaDataStoreFactory factory = event.getOenContext().getObject(XDSMetaDataStoreFactory.class,
               XDS_METADATA_STORE_FACTORY_NAME);
         if (factory == null)
         {
            throw new NullPointerException("[factory = null]");
         }
         xdsMetaDataStore = factory.createXdsMetaDataStore();
      }

      return xdsMetaDataStore;
   }

   /**
    * Using the current document information to get, if it exists, the entry row on the SI_XDOC_METADATA table.
    * Doing this to avoid passing in mismatched cloud data, and avoid unneeded document processing logic.
    */
   private SiXDocMetadataFull getEntryRow(OpenEngineEvent event, XDSRetrievedDocumentEntry retrievedDocumentEntry)
   {
      String domain = new MillenniumSupport().getDomain(event.getOenContext());

      SiXDocMetadataFullCriteria criteria = new SiXDocMetadataFullCriteria();
      criteria.setPersonMid(PersonMID.create(domain, retrievedDocumentEntry.getPersonId()));
      criteria.setHomeCommunityIdent(retrievedDocumentEntry.getHomeCommunityId());
      criteria.setRepoDocumentUniqueIdent(retrievedDocumentEntry.getEntryUUID());
      criteria.setRepositoryUniqueIdent(retrievedDocumentEntry.getRepositoryUniqueId());

      List<SiXDocMetadataFull> existingOnDemandRows = SiXDocMetadataDataAccessManager.getManager(domain).getSiXDocMetadataFull(
            criteria);

      SiXDocMetadataFull entryRow = null;
      for (SiXDocMetadataFull row : existingOnDemandRows)
      {
         if (!row.isInstance())
         {
            if (entryRow == null)
            {
               entryRow = row;
            }
            else
            {
               throw new IllegalStateException("There were two entry rows in domain " + domain + " for document with person ID "
                     + retrievedDocumentEntry.getPersonId() + ", home community ID " + retrievedDocumentEntry.getHomeCommunityId()
                     + ", repo document unique ID " + retrievedDocumentEntry.getEntryUUID() + ", and repository unique ID "
                     + retrievedDocumentEntry.getRepositoryUniqueId() + ".");
            }
         }
      }

      return entryRow;
   }

}
