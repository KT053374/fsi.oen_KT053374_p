package com.cerner.fsi.oen.controller.millennium.service;
/**
 * 
 */


import java.util.Date;

/**
 * @author SS6485
 */
public class ChannelProcessingStat
{
   private final String channelName;
   private final String state;
   private final int nbrMessagesProcessed;
   private final boolean isInError;
   private final int nbrMessagesPending;
   private final Date lastReceivedDateTime;
   private final Date lastSendDateTime;
   private final Date lastSubmitDateTime;
   private final Date lastCompletedDateTime;

   public ChannelProcessingStat(String channelName, String state, int nbrMessagesProcessed, boolean isInError,
         int nbrMessagesPending, Date lastReceivedDateTime, Date lastSendDateTime, Date lastSubmitDateTime,
         Date lastCompletedDateTime)
   {
      super();
      this.channelName = channelName;
      this.state = state;
      this.nbrMessagesProcessed = nbrMessagesProcessed;
      this.isInError = isInError;
      this.nbrMessagesPending = nbrMessagesPending;
      this.lastReceivedDateTime = lastReceivedDateTime;
      this.lastSendDateTime = lastSendDateTime;
      this.lastSubmitDateTime = lastSubmitDateTime;
      this.lastCompletedDateTime = lastCompletedDateTime;
   }

   public String getChannelName()
   {
      return channelName;
   }

   public String getState()
   {
      return state;
   }

   public int getNbrMessagesProcessed()
   {
      return nbrMessagesProcessed;
   }

   public boolean isInError()
   {
      return isInError;
   }

   public int getNbrMessagesPending()
   {
      return nbrMessagesPending;
   }

   public Date getLastReceivedDateTime()
   {
      return lastReceivedDateTime;
   }

   public Date getLastSendDateTime()
   {
      return lastSendDateTime;
   }

   /**
    * @return the lastSubmitDateTime
    */
   public Date getLastSubmitDateTime()
   {
      return lastSubmitDateTime;
   }

   /**
    * @return the lastCompletedDateTime
    */
   public Date getLastCompletedDateTime()
   {
      return lastCompletedDateTime;
   }

}
