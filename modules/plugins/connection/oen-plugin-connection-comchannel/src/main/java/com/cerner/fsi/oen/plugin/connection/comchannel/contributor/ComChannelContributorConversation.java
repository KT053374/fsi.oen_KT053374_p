package com.cerner.fsi.oen.plugin.connection.comchannel.contributor;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.Map;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageExchange;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.protocol.decoder.NullProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.NullProtocolEncoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentBroker;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentManager;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker.ListenerAcknowledgment;
import com.cerner.fsi.oen.queue.model.ManagedQueueContributor;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.queue.model.QueueException;

public class ComChannelContributorConversation extends BaseConversation<ComChannelContributorConnectionAdapter> implements
      ComChannelMessageHeaderConstants
{
   protected final NullProtocolDecoder protocolDecoder;

   protected final NullProtocolEncoder protocolEncoder;

   protected final ManagedQueueContributor managedQueueContributor;

   protected final ComChannelContributorAcknowledgmentManager acknowledgmentManager;

   private volatile String currentCorrelationId;

   public ComChannelContributorConversation(ManagedQueueContributor managedQueueContributor,
         ComChannelContributorAcknowledgmentManager acknowledgmentManager, ComChannelContributorConnection connection,
         OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.acknowledgmentManager = acknowledgmentManager;
      this.managedQueueContributor = managedQueueContributor;

      this.protocolDecoder = new NullProtocolDecoder();
      this.protocolEncoder = new NullProtocolEncoder();
   }

   @Override
   protected void doOpen() throws Exception
   {
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      final QueueEntry queueEntry = managedQueueContributor.createQueueEntry(((DestinationMessageContext) messageContext).getComChannel()
            .getName());

      final byte[] payload = messageContext.getMessagePayload().getContent(byte[].class,
            protocol.getCharset() != null ? new StringToBytesTypeConverter(protocol.getCharset()) : null);
      final ByteArrayOutputStream out = new ByteArrayOutputStream(payload.length);
      protocolEncoder.encode(out, payload);

      queueEntry.setPayload(out.toByteArray());

      final Map<String, Serializable> headers = messageContext.getMessageHeaders().getAll(Serializable.class);
      final FlowMessageContext flowMessage = ((DestinationMessageContext) messageContext).getFlowMessage();
      headers.put(MESSAGE_HEADER_COMCHANNEL_SPLIT_INDEX, flowMessage.getSplitIndex());
      headers.put(MESSAGE_HEADER_COMCHANNEL_SPLIT_COUNT, flowMessage.getSplitCount());
      headers.put(MESSAGE_HEADER_COMCHANNEL_CONTRIBUTOR_CONTEXT, queueEntry.getContributorName()
            + DELIMITER_COMCHANNEL_CONTRIBUTOR_CONTEXT_INSTANCE + connection.getInstance());

      final String contributorName = flowMessage.getComChannel().getName();

      if (endpoint.isAcknowledgmentDriven())
      {
         String currentCorrelationId = messageContext.getId().toString();
         this.currentCorrelationId = currentCorrelationId;
         headers.put(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_ACK_CORRELATION_ID, currentCorrelationId);

         prepareAcknowledgment(currentCorrelationId, contributorName);
      }

      queueEntry.setHeaders(headers);

      try
      {
         managedQueueContributor.enqueue(queueEntry);
      }
      catch (QueueException e)
      {
         abortAcknowledgment(contributorName);
         throw e;
      }
   }

   @Override
   protected void doFlush() throws Exception
   {
      managedQueueContributor.commitEnqueued();

// FIXME - one managedQueueContributor is being shared by many conversations that can
      // cross-wire their written/enqueued and flushed/broadcasted queue entries
      MessageHeaders headers = currentWrittenMessageContext.getMessageHeaders();
      for (QueueEntry queueEntry : managedQueueContributor.getCommitted())
      {
         headers.append(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS,
               new Number[] { queueEntry.getQueueId() });
      }

      managedQueueContributor.broadcastNotification();
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      if (!isAwaitingReadAcknowledgment())
      {
         return null;
      }

      final DestinationMessageContext currentUnackedWrittenMessageContext = this.currentUnackedWrittenMessageContext;
      if (currentUnackedWrittenMessageContext == null)
      {
         return null;
      }

      final String contributorName = currentUnackedWrittenMessageContext.getComChannel().getName();
      final String currentCorrelationId = this.currentCorrelationId;

      MessagePayload<byte[]> payload = null;
      byte[] payloadBytes = null;

      final ListenerAcknowledgment acknowledgment = receiveAcknowledgment(currentCorrelationId, contributorName);
      if (acknowledgment != null)
      {
         headers.putAll(acknowledgment.getHeaders());
         payloadBytes = acknowledgment.getPayloadBytes();
         payloadBytes = payloadBytes != null ? payloadBytes : new byte[0];
      }

      payloadBytes = protocolDecoder.decode(payloadBytes);

      if (payloadBytes != null)
      {
         payload = MessagePayloadBuilder.createBytesPayload(payloadBytes, protocol.getCharset());

         abortAcknowledgment(contributorName);
         this.currentCorrelationId = null;
      }

      return payload;
   }

   @Override
   protected void doClose() throws RemoteException
   {
      DestinationMessageContext currentUnackedWrittenMessageContext = this.currentUnackedWrittenMessageContext;
      if (currentUnackedWrittenMessageContext != null)
      {
         abortAcknowledgment(currentUnackedWrittenMessageContext.getComChannel().getName());
      }

      managedQueueContributor.cancelEnqueued();
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return protocolDecoder;
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return protocolEncoder;
   }

   private void prepareAcknowledgment(String correlationId, String contributorName) throws RemoteException
   {
      assert endpoint.isAcknowledgmentDriven();

      ComChannelContributorAcknowledgmentBroker ackBroker = acknowledgmentManager.getAcknowledgmentBroker(contributorName);
      if (ackBroker == null)
      {
         throw new IllegalStateException();
      }

      ackBroker.prepareReceive(correlationId);
   }

   private ListenerAcknowledgment receiveAcknowledgment(String correlationId, String contributorName) throws RemoteException,
         InterruptedException
   {
      assert isAwaitingReadAcknowledgment();

      ComChannelContributorAcknowledgmentBroker ackBroker = acknowledgmentManager.getAcknowledgmentBroker(contributorName);
      if (ackBroker == null)
      {
         throw new IllegalStateException();
      }

      if (correlationId == null)
      {
         return null;
      }

      ListenerAcknowledgment listenerAck = ackBroker.receive(correlationId, endpoint.getAcknowledgmentTimeout());

      return listenerAck;
   }

   private void abortAcknowledgment(String contributorName) throws RemoteException
   {
      String currentCorrelationId = this.currentCorrelationId;
      if (currentCorrelationId == null)
      {
         return;
      }

      if (acknowledgmentManager != null)
      {
         ComChannelContributorAcknowledgmentBroker ackBroker = acknowledgmentManager.getAcknowledgmentBroker(contributorName);
         if (ackBroker != null)
         {
            MessageExchange currentMessageExchange = this.currentMessageExchange;
            if (currentMessageExchange != null)
            {
               ackBroker.abort(currentCorrelationId);
            }
         }
      }
   }

}
