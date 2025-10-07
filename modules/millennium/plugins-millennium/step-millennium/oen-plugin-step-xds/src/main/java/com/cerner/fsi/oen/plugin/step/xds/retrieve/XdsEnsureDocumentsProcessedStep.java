package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.xds.XdsProcessEvent;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentManager;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentManagerFactory;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocumentStatus;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

@HandledEventTypes({ XdsProcessEvent.class })
public class XdsEnsureDocumentsProcessedStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(XdsEnsureDocumentsProcessedStep.class);

   private volatile XDSDocumentManager xdsDocumentManager;

   @Property
   private volatile List<String> failStates;

   public XdsEnsureDocumentsProcessedStep()
   {
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      XdsProcessEvent processEvent = (XdsProcessEvent) event;

      FlowMessageContext messageContext = event.getMessageContext();

      if (processEvent.getValueObject() instanceof XDSRetrieveDocumentSet)
      {
         XDSRetrieveDocumentSet retrieveDocumentSet;
         try
         {
            retrieveDocumentSet = (XDSRetrieveDocumentSet) messageContext.getMessagePayload().getContent(XDSValueObject.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralProcessLevelTypeConversionException(e, messageContext);
         }

         List<XDSDocument> failedDocuments = ensureProcessed(event, retrieveDocumentSet.getDocumentSet());

         if (log.isTraceEnabled())
         {
            log.trace("[failedDocuments = " + failedDocuments + "]");
         }

         if (failedDocuments.size() > 0)
         {
            getStepManager(event).submitEvent(new XdsFailedDocumentsException(messageContext, failedDocuments));
         }
      }
   }

   private List<XDSDocument> ensureProcessed(OpenEngineEvent event, List<XDSDocument> documents)
   {
      List<XDSDocument> failedDocuments = new ArrayList<XDSDocument>(documents.size());

      XDSDocumentManager xdsDocumentManager = getXDSDocumentManager(event);

      List<String> failStates = getFailStates();

      for (XDSDocument document : documents)
      {
         XDSDocumentStatus status = new XDSDocumentStatus();
         status.setDocument(document);
         
         status.setEnsureProcessEvent(true);

         xdsDocumentManager.refreshStatus(status);

         // Consider a document failed if errored in one of the given fail states.
         if (status.getError() && (failStates == null || failStates.isEmpty() || failStates.contains(document.getState().name())))
         {
            failedDocuments.add(document);
         }
      }

      return failedDocuments;
   }

   private synchronized XDSDocumentManager getXDSDocumentManager(OpenEngineEvent event)
   {
      if (xdsDocumentManager == null)
      {
         XDSDocumentManagerFactory factory = event.getOenContext().getObject(XDSDocumentManagerFactory.class,
               "xdsDocumentManagerFactory");

         if (factory == null)
         {
            throw new NullPointerException("[factory = null]");
         }

         xdsDocumentManager = factory.createXDSDocumentManager();
      }
      return xdsDocumentManager;
   }

   public List<String> getFailStates()
   {
      return failStates;
   }

   public void setFailStates(List<String> failStates)
   {
      this.failStates = failStates;
   }
}
