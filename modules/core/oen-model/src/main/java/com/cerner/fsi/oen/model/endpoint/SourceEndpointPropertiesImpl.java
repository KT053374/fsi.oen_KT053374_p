package com.cerner.fsi.oen.model.endpoint;

public class SourceEndpointPropertiesImpl extends BaseEndpointProperties implements SourceEndpointProperties
{
   private static final long serialVersionUID = 1476379779529297999L;

   public SourceEndpointPropertiesImpl()
   {
   }

   public SourceEndpointPropertiesImpl(boolean acknowledgmentsEnabled, String acknowledgment, String negativeAcknowledgment,
         long acknowledgmentTimeout, boolean auditSendsEnabled, boolean auditReceivesEnabled)
   {
      super(acknowledgmentsEnabled, acknowledgment, negativeAcknowledgment, acknowledgmentTimeout, auditSendsEnabled,
            auditReceivesEnabled);
   }

   @Override
   public EndpointProperties clone()
   {
      return new SourceEndpointPropertiesImpl(acknowledgmentDriven, acknowledgment, negativeAcknowledgment,
            acknowledgmentTimeout, auditSendsEnabled, auditReceivesEnabled);
   }

}
