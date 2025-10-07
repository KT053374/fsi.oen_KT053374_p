package com.cerner.fsi.oen.stats;

import java.io.Serializable;

public class ComChannelStats implements Serializable
{
   private static final long serialVersionUID = -2661207315394581279L;

   public static enum ChannelState
   {
      CLOSED,
      OPENING,
      OPEN,
      PARTIAL_OPEN,
      CLOSING
   }

   private String name;

   private int numMessageProcessed;

   private int state;

   private boolean error;

   private long lastSubmittedTime;

   private long lastCompletedTime;

   public ComChannelStats()
   {
   }

   public ComChannelStats(String name, int numMessageProcessed, int state, boolean error, long lastSubmittedTime,
         long lastCompletedTime)
   {
      this.name = name;
      this.numMessageProcessed = numMessageProcessed;
      this.state = state;
      this.error = error;
      this.lastSubmittedTime = lastSubmittedTime;
      this.lastCompletedTime = lastCompletedTime;
   }

   public long getLastSubmittedTime()
   {
      return lastSubmittedTime;
   }

   public void setLastSubmittedTime(long lastSubmittedTime)
   {
      if (lastSubmittedTime > 0)
      {
         this.lastSubmittedTime = lastSubmittedTime;
      }
   }

   public long getLastCompletedTime()
   {
      return lastCompletedTime;
   }

   public void setLastCompletedTime(long lastCompletedTime)
   {
      if (lastCompletedTime > 0)
      {
         this.lastCompletedTime = lastCompletedTime;
      }
   }

   public int getState()
   {
      return state;
   }

   public void setState(int state)
   {
      this.state = state;
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public int getNumMessageProcessed()
   {
      return numMessageProcessed;
   }

   public void setNumMessageProcessed(int numMessageProcessed)
   {
      this.numMessageProcessed = numMessageProcessed;
   }

   public boolean isError()
   {
      return error;
   }

   public void setError(boolean error)
   {
      this.error = error;
   }

   public String toString()
   {
      return ComChannelStats.class.getSimpleName() + "{name = " + name + ", numMessagesProcessed = " + numMessageProcessed
            + ", state = " + state + ", error = " + error + ", lastReceivedTime = " + lastSubmittedTime + ", lastSentTime = "
            + lastCompletedTime + "}";
   }
}
