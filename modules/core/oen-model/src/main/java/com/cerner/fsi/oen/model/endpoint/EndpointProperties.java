package com.cerner.fsi.oen.model.endpoint;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DirtyProperties;

public interface EndpointProperties extends EndpointDescriptor, DescribedProperties, DirtyProperties, Cloneable
{
   boolean DEFAULT_ACKNOWLEDGMENT_DRIVEN = true;

   String DEFAULT_ACKNOWLEDGMENT = null;

   String DEFAULT_NEGATIVE_ACKNOWLEDGMENT = null;

   long DEFAULT_ACKNOWLEDGMENT_TIMEOUT = 140000;

   boolean DEFAULT_AUDIT_SENDS_ENABLED = true;

   boolean DEFAULT_AUDIT_RECEIVES_ENABLED = true;

   /**
    * Sets whether acknowledgments are enabled (see {@link EndpointDescriptor#isAcknowledgmentDriven()}).
    * 
    * @param acknowledgmentsEnabled
    */
   void setAcknowledgmentDriven(boolean acknowledgmentsEnabled);

   /**
    * Sets the acknowledgment (see {@link EndpointDescriptor#getAcknowledgment()}).
    * 
    * @param acknowledgment
    */
   void setAcknowledgment(String acknowledgment);

   /**
    * Sets the negative acknowledgment (see {@link EndpointDescriptor#getNegativeAcknowledgment()}).
    * 
    * @param negativeAcknowledgment
    */
   void setNegativeAcknowledgment(String negativeAcknowledgment);

   /**
    * Sets acknowledgment timeout value in milliseconds (see {@link EndpointDescriptor#getAcknowledgmentTimeout()}).
    * 
    * @param acknowledgmentTimeout
    */
   void setAcknowledgmentTimeout(long acknowledgmentTimeout);

   /**
    * Sets whether auditing sends is enabled (see {@link EndpointDescriptor#isAuditSendsEnabled()}).
    * 
    * @param auditSendsEnabled
    */
   void setAuditSendsEnabled(boolean auditSendsEnabled);

   /**
    * Sets whether auditing receives is enabled (see {@link EndpointDescriptor#isAuditReceivesEnabled()}).
    * 
    * @param auditReceivesEnabled
    */
   void setAuditReceivesEnabled(boolean auditReceivesEnabled);

   EndpointProperties clone();
}