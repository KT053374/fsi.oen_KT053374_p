package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.Map;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.BasePushBasedConversation;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.protocol.decoder.NullProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.NullProtocolEncoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.ComChannelContributorAcknowledgmentManager;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack.RemoteComChannelContributorAcknowledgmentBroker;
import com.cerner.fsi.oen.plugin.connection.comchannel.i18n.OenComChannelConnI18n;
import com.cerner.fsi.oen.queue.model.ContributorClosureQueueEntry;
import com.cerner.fsi.oen.queue.model.ManagedQueueListener;
import com.cerner.fsi.oen.queue.model.ManagedQueueStatus;
import com.cerner.fsi.oen.queue.model.QueueEntry;
import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemoteRegistration;
import com.cerner.fsi.oen.remote.RemotingManager;

public class ComChannelListenerConversation extends BasePushBasedConversation<ComChannelListenerConnectionAdapter> implements
      ComChannelMessageHeaderConstants
{
   private final ManagedQueueListener managedQueueListener;

   private final ManagedQueueListenerConnectorWorker connectorWorker;

   private final RemotingManager remotingManager;

   private volatile RemoteComChannelContributorAcknowledgmentBroker acknowledgmentBroker;

   private final String contributorContext;

   private final String contributorName;

   private final NullProtocolDecoder protocolDecoder;

   private final NullProtocolEncoder protocolEncoder;

   public ComChannelListenerConversation(ManagedQueueListener managedQueueListener,
         ManagedQueueListenerConnectorWorker connectorWorker, RemotingManager remotingManager,
         ComChannelListenerConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.managedQueueListener = managedQueueListener;
      this.connectorWorker = connectorWorker;
      this.remotingManager = remotingManager;

      contributorContext = connectorWorker.getCurrentContributorContext();
      contributorName = extractContributorName(contributorContext);

      protocolDecoder = new NullProtocolDecoder();
      protocolEncoder = new NullProtocolEncoder();
   }

   @Override
   protected void doOpen() throws Exception
   {
      if (endpoint.isAcknowledgmentDriven())
      {
         refreshAcknowledgmentBroker();
      }

      connectorWorker.openContributorContext(this);
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      MessagePayload<byte[]> payload = null;

      QueueEntry queueEntry = managedQueueListener.dequeuePeek(-1);
      if (queueEntry != null)
      {
         if (!queueEntry.getContributorName().equals(contributorName))
         {
            // No need to i18n following exception since it is more like an assert of private code.
            throw new IllegalStateException("Incompatible contributor context; [" + queueEntry.getContributorName()
                  + "] not equal to [" + contributorName + "].");
         }

         byte[] payloadBytes;

         if (!(queueEntry instanceof ContributorClosureQueueEntry))
         {
            payloadBytes = queueEntry.getPayloadBytes();

            // Don't want to EOF with null payload bytes unless the queue entry is explicitly meant
            // to notify the listener of a closed contributor context.
            if (payloadBytes == null)
            {
               payloadBytes = new byte[0];
            }

            headers.putAll(queueEntry.getHeaders());

            if (endpoint.isAcknowledgmentDriven()
                  && !headers.containsKey(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_ACK_CORRELATION_ID))
            {
               throw new IllegalStateException(OenComChannelConnI18n.get(
                     "oen.connection.comchannel.listener.err.sender_not_ackable", name, queueEntry.getContributorName()));
            }
         }
         else
         {
            assert queueEntry.getPayloadBytes() == null : "A contributor closure queue entry should not have payload bytes.";
            payloadBytes = null;
         }

         payloadBytes = protocolDecoder.decode(payloadBytes);

         managedQueueListener.dequeueNuke(-1);

         if (payloadBytes != null)
         {
            if (!connectionAdapter.isTransactionsEnabled())
            {
               managedQueueListener.commitNuked(queueEntry.getTriggerId(), ManagedQueueStatus.PROCESSED);
            }

            payload = MessagePayloadBuilder.createBytesPayload(payloadBytes, protocol.getCharset());
         }
      }

      return payload;
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      if (!endpoint.isAcknowledgmentDriven())
      {
         throw new IllegalStateException(OenComChannelConnI18n.get("oen.connection.comchannel.listener.err.writes_only_acks", name));
      }

      final byte[] payload = messageContext.getMessagePayload().getContent(byte[].class,
            protocol.getCharset() != null ? new StringToBytesTypeConverter(protocol.getCharset()) : null);
      final ByteArrayOutputStream out = new ByteArrayOutputStream(payload != null ? payload.length : 0);
      protocolEncoder.encode(out, payload);

      // Get the correlation id used to ensure an ack is part of the correct message exchange
      // (not responding to a stale exchange).
      String correlationId = (String) messageContext.getMessageHeaders().getRequired(
            ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_ACK_CORRELATION_ID);

      boolean success = getAcknowledgmentBroker().send(correlationId,
            messageContext.getMessageHeaders().getAll(Serializable.class), payload);
      if (!success)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenComChannelConnI18n.get("oen.connection.comchannel.listener.err.skip_send_ack", this, correlationId,
                  correlationId));
         }
      }
   }

   private RemoteComChannelContributorAcknowledgmentBroker getAcknowledgmentBroker() throws WriteException
   {
      try
      {
         refreshAcknowledgmentBroker();
      }
      catch (RemoteException e)
      {
         throw new WriteException(e, this);
      }

      if (acknowledgmentBroker == null)
      {
         throw new WriteException(this);
      }

      return acknowledgmentBroker;
   }

   private void refreshAcknowledgmentBroker() throws RemoteException
   {
      RemoteRegistration registration = remotingManager.retrieveObject(new RemoteObjectKey(
            ComChannelContributorAcknowledgmentManager.buildRemoteObjectKeyName(managedQueueListener.getListenerAlias(),
                  contributorName), RemoteComChannelContributorAcknowledgmentBroker.class));

      if (registration != null)
      {
         acknowledgmentBroker = (RemoteComChannelContributorAcknowledgmentBroker) registration.getRegisteredObject();
      }
   }

   @Override
   protected void doClose() throws Exception
   {
      connectorWorker.closeContributorContext(contributorContext);

      // TODO just abort the single context

      RemoteComChannelContributorAcknowledgmentBroker acknowledgmentBroker = this.acknowledgmentBroker;
      if (acknowledgmentBroker != null)
      {
         acknowledgmentBroker.abortAll();
      }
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

   public String getContributorContext()
   {
      return contributorContext;
   }

   private static String extractContributorName(String contributorContext)
   {
      if (contributorContext == null)
         return null;
      int delimIdx = contributorContext.indexOf(DELIMITER_COMCHANNEL_CONTRIBUTOR_CONTEXT_INSTANCE);
      return (delimIdx == -1) ? contributorContext : contributorContext.substring(0, delimIdx);
   }

}
