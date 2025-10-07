package com.cerner.fsi.oen.model.endpoint;

public interface EndpointDescriptor
{
   int INT_VALUE_NOT_SET = -1;

   /**
    * When enabled the {@link Endpoint} will expect an acknowledgment for each message it sends or receives.
    * 
    * @return true if acknowledgments are enabled
    */
   boolean isAcknowledgmentDriven();

   /**
    * The format, template, or exact value of acknowledgments to be sent or received by the {@link Endpoint}.
    * 
    * @return the acknowledgment
    */
   String getAcknowledgment();

   /**
    * The format, template, or exact value of negative acknowledgments to be sent or received by the {@link Endpoint}.
    * 
    * @return the negative acknowledgment
    */
   String getNegativeAcknowledgment();

   /**
    * Time to wait in milliseconds before the {@link Endpoint} times-out while waiting for an acknowledgment.
    * 
    * @return timeout value in milliseconds
    */
   long getAcknowledgmentTimeout();

   /**
    * When enabled the {@link Endpoint} will audit all messages it sends, if subscribed to auditing step(s).
    * 
    * @return true if auditing sends is enabled
    */
   boolean isAuditSendsEnabled();

   /**
    * When enabled the {@link Endpoint} will audit all messages it receives, if subscribed to auditing step(s).
    * 
    * @return true if auditing receives is enabled
    */
   boolean isAuditReceivesEnabled();
}
