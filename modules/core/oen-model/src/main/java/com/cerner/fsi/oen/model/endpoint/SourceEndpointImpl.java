package com.cerner.fsi.oen.model.endpoint;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.protocol.Protocol;

public class SourceEndpointImpl extends BaseEndpoint implements SourceEndpoint
{
   private final PropertyChangeListener connectorPropertyChangeListener;

   public SourceEndpointImpl(OenContext oenContext)
   {
      super(oenContext);

      this.connectorPropertyChangeListener = new PropertyChangeListener()
      {
         @Override
         public void propertyChange(PropertyChangeEvent evt)
         {
            propertyChangeSupport.firePropertyChange(evt.getPropertyName(), evt.getOldValue(), evt.getNewValue());
         }
      };
   }

   @Override
   protected EndpointProperties initEndpointProperties()
   {
      return new SourceEndpointPropertiesImpl();
   }

   @Override
   protected Connector initConnector()
   {
      return new SourceConnector(this);
   }

   @Override
   protected void doInit()
   {
      getConnector().addPropertyChangeListener(connectorPropertyChangeListener);
   }

   @Override
   protected void initAckNackProperties(EndpointProperties props, Protocol activeProtocol)
   {
      props.setAcknowledgment(props.getAcknowledgment() != null ? props.getAcknowledgment() : protocol.getDefaultAck());
      props.setNegativeAcknowledgment(props.getNegativeAcknowledgment() != null ? props.getNegativeAcknowledgment()
            : protocol.getDefaultNack());
   }

   @Override
   protected void doActivate()
   {
   }

   @Override
   protected void doInactivate()
   {
   }

   @Override
   protected void doDispose()
   {
      getConnector().removePropertyChangeListener(connectorPropertyChangeListener);
   }

   @Override
   public int getActiveReceivingCount()
   {
      return getConnector().getActiveReceivingCount();
   }

   @Override
   public long getLastReceivedTimestamp()
   {
      return getConnector().getLastReceivedTimestamp();
   }

   @Override
   public SourceEndpointProperties getEndpointProperties()
   {
      return (SourceEndpointProperties) super.getEndpointProperties();
   }

   private SourceConnector getConnector()
   {
      return (SourceConnector) connector;
   }
}
