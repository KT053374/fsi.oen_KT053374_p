package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.haad.dataaccess.SiHaadFilePollDBManager;
import com.cerner.fsi.haad.dataaccess.objects.HAADTransactionType;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.haad.i18n.OenHaadStepI18n;

@HandledEventTypes({ ProcessLevelEvent.class })
public class HaadCheckDownloadsReadyStep extends BaseStep implements HaadMessageHeaderConstants
{
   public static final String SPLIT_CONTEXT_LABEL = "downloadContext";
   
   public static final int DEFAULT_MAX_DOWNLOADS_PER_POLL = 32;
      
   //TODO: even though OE Manager can't display these yet, adding the i18n for when it can
   @Property
   @PropertyDisplay(i18nClass = OenHaadStepI18n.class, i18nKey = "oen.step.haad.HaadCheckDownloadsReadyStep.maxDownloadsPerPoll.display")
   @PropertyDescription(i18nClass = OenHaadStepI18n.class, i18nKey = "oen.step.haad.HaadCheckDownloadsReadyStep.maxDownloadsPerPoll.description")
   @PropertyRequired(false)
   private volatile int maxDownloadsPerPoll = checkSystemPropertyOverride(DEFAULT_MAX_DOWNLOADS_PER_POLL);
   
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      FlowMessageContext messageContext = event.getMessageContext();

      MessageHeaders exchangeMessageHeaders = messageContext.getMessageExchange().getMessageHeaders();

      // Get all of the downloadable file ids found with the GetNewPriorAuthorziationRequestResponse
      // associated with the current transaction. The file ids will be associated to many different
      // transactions, not just the current one associated to this message exchange.
      String[] fileIds = (String[]) exchangeMessageHeaders.get(MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS);
      boolean successful = false;
      
      if (fileIds != null && fileIds.length > 0)
      {
         successful = true;
      }
      
      try
      {
         long setPollId = SiHaadFilePollDBManager.getInstance(new MillenniumSupport().getDomain(event.getOenContext()))
               .logPoll(
                     (String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_POLL_CALLER_LICENSE),
                     HAADTransactionType.valueOf(((Number)messageContext.getMessageHeaders().get(MESSAGE_HEADER_POLL_TRANSACTION_TYPE)).intValue()),
                     successful);
   
         messageContext.getMessageHeaders().set(MESSAGE_HEADER_FILE_POLL_ID, setPollId);
      }
      catch(Exception e)
      {
         getStepManager(event).submitEvent(new HaadUpdateTroubleshootingInfoException(e, MessageContextUtils.getFlowMessage(messageContext)));
      }
      
      if(successful)
      {
         // Each file id represents a file ready to be downloaded. Submit the corresponding event
         // for each one.
         for (int i=0; i<fileIds.length && i<maxDownloadsPerPoll; i++)
         {
            //create a unique message context per download branch
            FlowMessageContext branchContext = messageContext.split(SPLIT_CONTEXT_LABEL);
            getStepManager(event).submitEvent(new HaadDownloadReadyStatusEvent(branchContext, fileIds[i]));
         }
      }
   }
   
   public void setMaxDownloadsPerPoll(int maxDownloadsPerPoll)
   {
      this.maxDownloadsPerPoll = checkSystemPropertyOverride(maxDownloadsPerPoll);
   }
   
   public int getMaxDownloadsPerPoll()
   {
      return this.maxDownloadsPerPoll;
   }
   
   private static int checkSystemPropertyOverride(int setValue)
   {
      String propVal = System.getProperty("oen.step.haad.HaadCheckDownloadsReadyStep.maxDownloadsPerPoll");
      if(propVal != null)
      {
         try
         {
            int max = Integer.parseInt(propVal);
            return max;
         }
         catch(NumberFormatException e)
         {
            e.printStackTrace();
         }
      }
      
      return setValue;
   }
}
