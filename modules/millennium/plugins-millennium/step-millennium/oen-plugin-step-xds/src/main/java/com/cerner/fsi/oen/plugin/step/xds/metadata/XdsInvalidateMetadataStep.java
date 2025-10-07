package com.cerner.fsi.oen.plugin.step.xds.metadata;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry.DocumentState;

@HandledEventTypes(XdsMetadataEvent.class)
public class XdsInvalidateMetadataStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(XdsInvalidateMetadataStep.class);

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsMetadataEvent)
      {
         StepManager stepManager = getStepManager(event);
         invalidateMetadata(((XdsMetadataEvent) event).getRetrievedDocumentEntry(), event.getMessageContext(), stepManager);
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void invalidateMetadata(XDSRetrievedDocumentEntry retrievedDocumentEntry, MessageContext messageContext,
         StepManager stepManager)
   {
      if (retrievedDocumentEntry != null)
      {
         retrievedDocumentEntry.setState(DocumentState.INVALIDATED);

         if (log.isErrorEnabled())
         {
            log.error(OenXdsStepI18n.get("com.cerner.fsi.oen.plugin.step.xds.metadata.err.invalidated",
                  retrievedDocumentEntry.getUniqueId()));
         }
      }
   }
}
