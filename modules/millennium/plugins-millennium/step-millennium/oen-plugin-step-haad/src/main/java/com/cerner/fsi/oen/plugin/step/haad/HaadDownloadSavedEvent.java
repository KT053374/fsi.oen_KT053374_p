package com.cerner.fsi.oen.plugin.step.haad;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public class HaadDownloadSavedEvent extends BaseProcessLevelEvent
{
   private String fileId;

   public HaadDownloadSavedEvent(FlowMessageContext messageContext, String fileId)
   {
      super(messageContext);
      this.fileId = fileId;
   }

   public HaadDownloadSavedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public String getFileId()
   {
      return fileId;
   }
}
