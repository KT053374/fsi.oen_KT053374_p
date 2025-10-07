/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.common.constant.camm.ContentTypeKey;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument.DocumentState;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.system.enterprise.client.ConnectionFactory;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes(XdsDocumentEvent.class)
public class XdsCallUdoParserServiceStep extends BaseStep implements XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsCallUdoParserServiceStep.class);

   private volatile String domain;

   public XdsCallUdoParserServiceStep()
   {
   }

   @Override
   protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsDocumentEvent)
      {
         handleDocumentEvent((XdsDocumentEvent) event);
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void handleDocumentEvent(XdsDocumentEvent event) throws XdsCallUdoParserServiceMessageLevelException,
         XdsCallUdoParserServiceProcessLevelException
   {
      XDSDocument document = ((XdsDocumentEvent) event).getDocument();

      // If the document state is anything other than archived, do not call the parser.
      if (!DocumentState.ARCHIVED.equals(document.getState()))
      {
         return;
      }

      // If the content type is anything other than CDA, do not call the parser. 
      if (!ContentTypeKey.XDOC_CDA.name().equals(document.getContentTypeKey()))
      {
         return;
      }

      try
      {
         callUdoParserService(event, document);
      }
      catch (DomainCallException e)
      {
         if (event instanceof MessageLevelEvent)
         {
            throw new XdsCallUdoParserServiceMessageLevelException(
                  XdsCallUdoParserServiceMessageLevelException.MNEMONIC_ERROR_DOC_UDO_SRV_ERR, e,
                  ((MessageLevelEvent) event).getMessageContext(), document);
         }
         else
         {
            assert event instanceof ProcessLevelEvent;

            throw new XdsCallUdoParserServiceProcessLevelException(
                  XdsCallUdoParserServiceProcessLevelException.MNEMONIC_ERROR_DOC_UDO_SRV_ERR, e,
                  ((ProcessLevelEvent) event).getMessageContext(), document);
         }
      }
   }

   private void callUdoParserService(final OpenEngineEvent event, final XDSDocument document) throws DomainCallException
   {
      if (log.isDebugEnabled())
      {
         log.debug("[document = " + document + "]");
      }

      // Document belongs with specific metadata instance so ensure the instance and not the entry id is passed.
      long metadataId = document instanceof XDSOnDemandDocument ? ((XDSOnDemandDocument) document).getInstanceSiXdocMetadataId()
            : document.getSiXdocMetadataId();

      ConnectionFactory.getInstance()
            .getConnection(getDomain(event))
            .getServiceCall("1291101", new UdoParserServiceDelegate(metadataId, document.getMediaObjectIdentifier()))
            .call();
   }

   private synchronized String getDomain(OpenEngineEvent event)
   {
      if (domain == null)
      {
         MillenniumInfo millenniumInfo = event.getOenContext().getObject(MillenniumInfo.class,
               MillenniumInfo.MILLENNIUM_INFO_OBJECT_NAME);
         domain = millenniumInfo.getValueForKey(MillenniumInfo.MILLENNIUM_DOMAIN_NAME);
      }
      return domain;
   }

   private static class UdoParserServiceDelegate implements ServiceDelegate
   {
      private long siXdocMetadataId;

      private String transactionIdentifier;

      public UdoParserServiceDelegate(long siXdocMetadataId, String transactionIdentifier)
      {
         this.siXdocMetadataId = siXdocMetadataId;
         this.transactionIdentifier = transactionIdentifier;
      }

      public void begin(ServiceCall call)
      {
      }

      public void prepare(Instance req)
      {
         req.setLong("siXdocMetadataId", siXdocMetadataId);
         req.setString("transactionIdentifier", transactionIdentifier);
      }

      public Object translate(Instance rep)
      {
         return null;
      }

      public void error(Exception e)
      {
      }

      public void end()
      {
      }
   }
}
