package com.cerner.fsi.oen.plugin.step.xds.filter;

import java.util.ArrayList;
import java.util.List;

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
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

@HandledEventTypes({ XdsProcessEvent.class })
public class XdsFilterStep extends BaseStep
{
   @Property
   private volatile List<String> states;

   public XdsFilterStep()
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

         List<XDSDocument> filteredDocuments = filterXDSDocuments(event, retrieveDocumentSet.getDocumentSet());

         retrieveDocumentSet.getDocumentSet().removeAll(filteredDocuments);

         if (retrieveDocumentSet.getDocumentSet().size() == 0)
         {
            event.getMessageContext().skip();
         }

         for (XDSDocument document : filteredDocuments)
         {
            getStepManager(event).submitEvent(new XdsDocumentFilteredProcessLevelEvent(messageContext, document));
         }
      }
   }

   private List<XDSDocument> filterXDSDocuments(OpenEngineEvent event, List<XDSDocument> documents)
   {
      List<String> states = getStates();

      List<XDSDocument> filteredDocuments = new ArrayList<XDSDocument>(documents.size());

      for (XDSDocument document : documents)
      {
    	  if (states != null && states.size() > 0 && document.getState() != null
					&& states.contains(document.getState().name()))
         {
            filteredDocuments.add(document);
         }
      }

      return filteredDocuments;
   }

   public List<String> getStates()
   {
      return states;
   }

   public void setStates(List<String> states)
   {
      this.states = states;
   }
}
