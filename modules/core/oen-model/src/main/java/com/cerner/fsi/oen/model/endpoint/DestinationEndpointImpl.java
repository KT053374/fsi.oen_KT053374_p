package com.cerner.fsi.oen.model.endpoint;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.MessageSender;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.protocol.Protocol;

public class DestinationEndpointImpl extends BaseEndpoint implements DestinationEndpoint
{
   private volatile MessageSender messageSender;

   private final PropertyChangeListener messageSenderPropertyChangeListener;

   public DestinationEndpointImpl(OenContext oenContext)
   {
      super(oenContext);

      this.messageSenderPropertyChangeListener = new PropertyChangeListener()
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
      return new DestinationEndpointPropertiesImpl();
   }

   @Override
   protected Connector initConnector()
   {
      return new DestinationConnector(this);
   }

   @Override
   protected void doInit()
   {
      messageSender = new MessageSender(this);
      messageSender.addPropertyChangeListener(messageSenderPropertyChangeListener);
   }

   @Override
   protected void initAckNackProperties(EndpointProperties props, Protocol activeProtocol)
   {
      StringBuilder startDelims = new StringBuilder();
      StringBuilder endDelims = new StringBuilder();

      try
      {
         startDelims.append(!protocol.isStripDelimiters() ? (protocol.getStartByteSequence() != null ? new String(
               protocol.getStartByteSequence(), protocol.getCharset()) : "") : "");
         endDelims.append(!protocol.isStripDelimiters() ? (protocol.getEndByteSequence() != null ? new String(
               protocol.getEndByteSequence(), protocol.getCharset()) : "") : "");
      }
      catch (UnsupportedEncodingException e)
      {
         if (log.isErrorEnabled())
         {
            log.error("", e);
         }
      }

      props.setAcknowledgment(startDelims
            + (props.getAcknowledgment() != null ? props.getAcknowledgment() : protocol.getDefaultAck()) + endDelims);
      props.setNegativeAcknowledgment(startDelims
            + (props.getNegativeAcknowledgment() != null ? props.getNegativeAcknowledgment() : protocol.getDefaultNack())
            + endDelims);
   }

   @Override
   protected void doActivate()
   {
   }

   @Override
   protected void doInactivate() throws InterruptedException
   {
      MessageSender messageSender = this.messageSender;
      if (messageSender != null)
      {
         messageSender.pauseUntilNotSending(-1);
      }
   }

   @Override
   protected void doDispose()
   {
      MessageSender messageSender = this.messageSender;
      if (messageSender != null)
      {
         messageSender.removePropertyChangeListener(messageSenderPropertyChangeListener);
         messageSender.dispose();
         this.messageSender = null;
      }
   }

   @Override
   public void send(FlowMessageContext messageContext) throws SendException, MessageNotSentException, InterruptedException
   {
      MessageSender messageSender = this.messageSender;
      if (messageSender != null)
      {
         messageSender.send(messageContext);
      }
   }

   @Override
   public int getActiveSendingCount()
   {
      MessageSender messageSender = this.messageSender;
      return messageSender != null ? messageSender.getActiveSendingCount() : 0;
   }

   @Override
   public long getLastSentTimestamp()
   {
      MessageSender messageSender = this.messageSender;
      return messageSender != null ? messageSender.getLastSentTimestamp() : INT_VALUE_NOT_SET;
   }

   @Override
   public DestinationEndpointProperties getEndpointProperties()
   {
      return (DestinationEndpointProperties) super.getEndpointProperties();
   }
}
