package com.cerner.fsi.oen.model.comchannel;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DirtyProperties;

public interface ComChannelProperties extends ComChannelDescriptor, DescribedProperties, DirtyProperties, Cloneable
{
   int DEFAULT_MAX_WAITING_MESSAGES = 1;

   int DEFAULT_MAX_ACTIVE_MESSAGES = 1;

   long DEFAULT_TRANSACTION_TIMEOUT = -1;
   
   boolean DEFAULT_ENABLE_MESSAGE_THROTTLE = true;

   /**
    * Sets the maximum waiting messages (see {@link ComChannelDescriptor#getMaxWaitingMessages()}).
    * 
    * @param maxWaitingMessages maximum active messages count
    */
   void setMaxWaitingMessages(int maxWaitingMessages);

   /**
    * Sets the maximum active messages (see {@link ComChannelDescriptor#getMaxActiveMessages()}).
    *
    * Set to {@link ComChannelProperties#INT_VALUE_NOT_SET} to disable all message throttling, which means
    * the {@link ComChannelDescriptor#getMaxActiveMessages()} will be ignored and instead maximum number of messages is
    * driven by the request handling threads of the {@link com.cerner.fsi.oen.model.endpoint.SourceEndpoint}s associated
    * to the comchannel.
    * 
    * @param maxActiveMessages maximum active messages count
    */
   void setMaxActiveMessages(int maxActiveMessages);

   /**
    * Sets the transaction timeout (see {@link ComChannelDescriptor#getTransactionTimeout()}).
    * 
    * @param transactionTimeout the transaction timeout
    */
   void setTransactionTimeout(long transactionTimeout);
   
   /**
    * Sets the inbound transaction flag (see {@link ComChannelDescriptor#isEnableMessageThrottle()}
    * 
    * 
    * @param enableMessageThrottle
    *           flag for indicating the inbound transaction messages are throttled
    */
   void setEnableMessageThrottle(boolean enableMessageThrottle);

   ComChannelProperties clone();
}
