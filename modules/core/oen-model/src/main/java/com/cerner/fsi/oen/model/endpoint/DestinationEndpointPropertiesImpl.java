package com.cerner.fsi.oen.model.endpoint;

public class DestinationEndpointPropertiesImpl extends BaseEndpointProperties implements DestinationEndpointProperties
{
   private static final long serialVersionUID = 3310198323809558625L;

   public DestinationEndpointPropertiesImpl()
   {
   }

   public DestinationEndpointPropertiesImpl(boolean acknowledgmentsEnabled, String acknowledgment, String negativeAcknowledgment,
         long acknowledgmentTimeout, boolean auditSendsEnabled, boolean auditReceivesEnabled)
   {
      super(acknowledgmentsEnabled, acknowledgment, negativeAcknowledgment, acknowledgmentTimeout, auditSendsEnabled,
            auditReceivesEnabled);
   }

   @Override
   public EndpointProperties clone()
   {
      return new DestinationEndpointPropertiesImpl(acknowledgmentDriven, acknowledgment, negativeAcknowledgment,
            acknowledgmentTimeout, auditSendsEnabled, auditReceivesEnabled);
   }

}
