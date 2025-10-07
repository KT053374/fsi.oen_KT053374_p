package com.cerner.fsi.oen.queue.model;

import java.io.Serializable;

public class ContributorClosureQueueEntry extends BaseQueueEntry
{
   private static final long serialVersionUID = -7675644668446083125L;

   public long getTriggerId()
   {
      return -1;
   }

   public Serializable getPayload()
   {
      return null;
   }

   public byte[] getPayloadBytes()
   {
      return null;
   }
}
