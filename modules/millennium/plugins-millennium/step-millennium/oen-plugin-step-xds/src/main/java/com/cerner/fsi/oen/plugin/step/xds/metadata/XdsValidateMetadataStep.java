package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.XDSMetadataValidator;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSInvalidMetadataException;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSInvalidMetadataException.ValidationFailure;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSInvalidMetadataException.ValidationFailure.FailureType;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;

@HandledEventTypes(XdsMetadataTranslatedEvent.class)
public class XdsValidateMetadataStep extends BaseStep
{

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsMetadataTranslatedEvent)
      {
         StepManager stepManager = getStepManager(event);
         validateMetadata(((XdsMetadataTranslatedEvent) event).retrievedDocumentEntry, event.getMessageContext(), stepManager);
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void validateMetadata(XDSRetrievedDocumentEntry retrievedDocumentEntry, MessageContext messageContext,
         StepManager stepManager) throws InterruptedException
   {
      XDSMetadataValidator validator = new XDSMetadataValidator();
      try
      {
         validator.validateMetadata(retrievedDocumentEntry);
      }
      catch (XDSInvalidMetadataException metadataException)
      {
         for (ValidationFailure failure : metadataException.getValidationFailures())
         {
            if (failure.getFailureType() == FailureType.MISSING)
            {
               XdsIncompleteMetadataTranslatedException incompleteMetadataException = new XdsIncompleteMetadataTranslatedException(
                     XdsIncompleteMetadataTranslatedException.ERROR_MNEMONIC_DOC_META_TRLT_INCMPLT, OenXdsStepI18n.get(
                           "com.cerner.fsi.oen.plugin.step.xds.metadata.err.validationFailure",
                           retrievedDocumentEntry.getUniqueId(), failure), messageContext,
                     retrievedDocumentEntry);
               incompleteMetadataException.setMetadataFieldType(failure.getMetadataFieldType());
               incompleteMetadataException.setMetadataFieldSubtype(failure.getMetadataFieldSubtype());
               stepManager.submitEvent(incompleteMetadataException);
            }
         }
      }
   }
}
