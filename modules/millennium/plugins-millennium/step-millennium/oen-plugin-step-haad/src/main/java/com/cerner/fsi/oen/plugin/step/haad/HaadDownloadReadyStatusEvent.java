package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public class HaadDownloadReadyStatusEvent extends BaseProcessLevelEvent implements HaadMessageHeaderConstants
{
   private String fileId;

   public HaadDownloadReadyStatusEvent(FlowMessageContext messageContext, String fileId)
   {
      super(messageContext);
      this.fileId = fileId;

      messageContext.getMessageHeaders().set(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID, fileId);
   }

   public HaadDownloadReadyStatusEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public String getFileId()
   {
      return fileId;
   }
}
