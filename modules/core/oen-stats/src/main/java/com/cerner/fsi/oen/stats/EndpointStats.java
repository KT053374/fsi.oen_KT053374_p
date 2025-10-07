package com.cerner.fsi.oen.stats;

import java.io.Serializable;

/*
 * File - EndpointStats.java
 * Created May 28, 2009
 * ***************************** MOD BLOCK *****************************
 * MOD # FEATURE #   DATE           NAME     DESCRIPTION
 * 000              May 28, 2009    JS011247 Initial Creation
 * ***************************** MOD BLOCK *****************************
 */
/**
 * Copyright (c) 2009 Cerner Corporation
 * 
 * @author JS011247 Shah,Jigar [FSI Engineering]
 */
public class EndpointStats implements Serializable
{
   private static final long serialVersionUID = 5327232888843171818L;

   public enum ConnectionState
   {
      DISCONNECTED,
      CONNECTING,
      CONNECTED,
      DISCONNECTING
   }

   private String name;

   private ConnectionState state;

   private boolean activeState;

   private int pendingMessagesCount;

   private long lastReceivedTime;

   private long lastSentTime;

   private long listenerId = -1;

   private boolean error;

   public EndpointStats()
   {
   }

   public EndpointStats(String name, int state, boolean activeState, int pendingMessagesCount, long lastReceivedTime,
         long lastSentTime, long listenerId, boolean error)
   {
      this.name = name;
      setState(state);
      this.activeState = activeState;
      this.pendingMessagesCount = pendingMessagesCount;
      this.lastReceivedTime = lastReceivedTime;
      this.lastSentTime = lastSentTime;
      this.listenerId = listenerId;
      this.error = error;
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public ConnectionState getState()
   {
      return state;
   }

   public void setState(int state)
   {
      switch (state)
      {
         case 0:
            this.state = ConnectionState.DISCONNECTED;
            break;
         case 1:
            this.state = ConnectionState.CONNECTING;
            break;
         case 2:
            this.state = ConnectionState.CONNECTED;
            break;
         case 3:
            this.state = ConnectionState.DISCONNECTING;
            break;
         default:
            this.state = ConnectionState.DISCONNECTED;
      }
   }

   public void setState(ConnectionState state)
   {
      this.state = state;
   }

   public int getStateInt()
   {
      return state != null ? state.ordinal() : 0;
   }

   public void setStateInt(int stateInt)
   {
      setState(stateInt);
   }

   /**
    * Indicates if endpoint is active and processing.
    * 
    * @return true if endpoint is active and processing else returns false
    */
   public boolean isActiveState()
   {
      return activeState;
   }

   /**
    * Set the active status of the end point.
    * 
    * @param activeState a value indicating the active status
    */
   public void setActiveState(boolean activeState)
   {
      this.activeState = activeState;
   }

   /**
    * Method to deliver time statistics for message received/read by end point.
    * 
    * @return string representing time last message was received by the end point.
    */
   public long getLastReceivedTime()
   {
      return lastReceivedTime;
   }

   /**
    * Method to set the time statistics representing when message was last received/read by end
    * point.
    * 
    * @param lastReceivedTime time the message was last received/read by end point
    */
   public void setLastReceivedTime(long lastReceivedTime)
   {
      if (lastReceivedTime > 0)
      {
         this.lastReceivedTime = lastReceivedTime;
      }
   }

   /**
    * Method to deliver time statics for message sent by end point.
    * 
    * @return String representing time when end point sent message to its destination.
    */
   public long getLastSentTime()
   {
      return lastSentTime;
   }

   /**
    * @param lastSentTime value representing the last sent time
    */
   public void setLastSentTime(long lastSentTime)
   {
      if (lastSentTime > 0)
      {
         this.lastSentTime = lastSentTime;
      }
   }

   /**
    * Method to get the pending messages count for the Managed Queue Listener End point.
    * 
    * @return int representing the number of messages waiting in the queue of the end point to be
    *         process.
    */
   public int getPendingMessagesCount()
   {
      return pendingMessagesCount;
   }

   public void setPendingMessagesCount(int pendingMessagesCount)
   {
      this.pendingMessagesCount = pendingMessagesCount;
   }

   public void incrementPendingMessagesCount(int incrementBy)
   {
      pendingMessagesCount = pendingMessagesCount + incrementBy;
   }

   /**
    * @param listenerId
    *           the listenerId to set
    */
   public void setListenerId(long listenerId)
   {
      this.listenerId = listenerId;
   }

   /**
    * @return the listenerId
    */
   public long getListenerId()
   {
      return listenerId;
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
      return EndpointStats.class.getSimpleName() + "{name = " + name + ", state = " + state + ", activeState = " + activeState
            + ", pendingMessagesCount = " + pendingMessagesCount + ", lastReceivedTime = " + lastReceivedTime + ", lastSentTime = "
            + lastSentTime + ", error = " + error + "}";
   }
}
