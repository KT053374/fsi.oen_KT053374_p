package com.cerner.fsi.oen.model.comchannel;

public interface ComChannelDescriptor
{
   int INT_VALUE_NOT_SET = -1;

   /**
    * Maximum number of messages the {@link ComChannel} may store in its in-memory queue as they await processing in addition to the
    * {@link ComChannelDescriptor#getMaxActiveMessages()} that are currently being processed.
    * 
    * @return maximum size of the waiting messages in the in-memory queue
    */
   int getMaxWaitingMessages();

   /**
    * Maximum number of messages the {@link ComChannel} may be actively processing.
    * 
    * @return maximum number of active messages
    */
   int getMaxActiveMessages();

   /**
    * Time to wait in milliseconds before the {@link ComChannel} times-out while waiting for a transaction to complete.
    * 
    * @return timeout value in milliseconds
    */
   long getTransactionTimeout();
   
   /**
    * Flag to indicate whether the messages of current transaction is throttled
    * 
    * @return true if Inbound transaction messages are throttled otherwise false
    */
   boolean isEnableMessageThrottle();
}
