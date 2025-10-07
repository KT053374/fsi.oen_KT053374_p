package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ XdsFailedDocumentsException.class })
public class XdsReprocessFailedDocumentsStep extends BaseStep implements XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsReprocessFailedDocumentsStep.class);

   public static final int DEFAULT_MAX_ATTEMPTS_SENTINAL = 5;

   @Property
   private volatile int maxAttemptsSentinal = DEFAULT_MAX_ATTEMPTS_SENTINAL;

   public XdsReprocessFailedDocumentsStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsFailedDocumentsException)
      {
         reprocessFailedDocuments((XdsFailedDocumentsException) event, event.getMessageContext());
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void reprocessFailedDocuments(XdsFailedDocumentsException event, FlowMessageContext messageContext)
         throws InterruptedException, GeneralProcessLevelTypeConversionException
   {
      List<XDSDocument> failedDocuments = event.getFailedDocuments();

      if (failedDocuments.size() > 0)
      {
         resetDocumentInstances(failedDocuments);

         XDSRetrieveDocumentSet retrieveDocumentSet;
         try
         {
            retrieveDocumentSet = getRetrieveDocumentSet(messageContext);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralProcessLevelTypeConversionException(e, messageContext);
         }
         retrieveDocumentSet.setDocumentSet(failedDocuments);

         if (log.isTraceEnabled())
         {
            log.trace("[retrieveDocumentSet = " + retrieveDocumentSet + "]");
         }

         final int responseAttempts = determineReprocessAttempts(event, messageContext);

         if (responseAttempts > maxAttemptsSentinal)
         {
            if (log.isWarnEnabled())
            {
               log.warn("XDS re-processing attempts exceeds max. Ending now.");
            }

            return;
         }
         else
         {
            getStepManager(event).submitEvent(new XdsProcessEvent(messageContext, retrieveDocumentSet));
         }
      }
   }

   private static int determineReprocessAttempts(OpenEngineEvent event, MessageContext messageContext)
   {
      MessageHeaders exchangeHeaders = messageContext.getMessageExchange().getMessageHeaders();

      Integer reprocessAttempts = (Integer) exchangeHeaders.get(MESSAGE_HEADER_XDS_REPROCESS_ATTEMPTS);
      if (reprocessAttempts == null)
      {
         reprocessAttempts = 1;
      }
      else
      {
         reprocessAttempts++;
      }

      exchangeHeaders.set(MESSAGE_HEADER_XDS_REPROCESS_ATTEMPTS, reprocessAttempts);

      return reprocessAttempts;
   }

   private static XDSRetrieveDocumentSet getRetrieveDocumentSet(MessageContext messageContext)
         throws UnsupportedTypeConversionException
   {
      XDSRetrieveDocumentSet retrieveDocumentSet = (XDSRetrieveDocumentSet) MessageContextUtils.getFlowMessage(messageContext)
            .getOriginalMessagePayload()
            .getContent(XDSValueObject.class);
      return retrieveDocumentSet;
   }

   private void resetDocumentInstances(List<XDSDocument> documents)
   {
      for (XDSDocument document : documents)
      {
         if (document instanceof XDSOnDemandDocument)
         {
            if (log.isTraceEnabled())
            {
               log.trace("resetting instance: " + document);
            }

            ((XDSOnDemandDocument) document).resetInstance();
         }
      }
   }

   public int getMaxAttemptsSentinal()
   {
      return maxAttemptsSentinal;
   }

   public void setMaxAttemptsSentinal(int maxAttemptsSentinal)
   {
      this.maxAttemptsSentinal = maxAttemptsSentinal;
   }
}
