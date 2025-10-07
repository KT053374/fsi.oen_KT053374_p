package com.cerner.fsi.oen.plugin.connection.file.poller;

import java.io.File;
import java.io.FileInputStream;
import java.util.Map;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.decoder.StreamProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;

public class FileSystemPollerConversation extends BaseConversation<FileSystemPollerConnectionAdapter>
{
   private final StreamProtocolDecoder<FileInputStream> protocolDecoder;

   private volatile FileInputStream in;

   private final File file;

   private final long startPos;

   private final FilePointer filePointer;

   public FileSystemPollerConversation(FileSystemPollerConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.file = connection.getFile();
      this.startPos = connection.getStartPos();
      this.filePointer = connection.getFilePointer();

      protocolDecoder = new StreamProtocolDecoder<FileInputStream>();
   }

   @Override
   protected void doOpen() throws Exception
   {
      if (!file.canRead())
      {
         throw new IllegalStateException();
      }

      in = new FileInputStream(file);

      if (startPos > 0)
      {
         long len = in.skip(startPos);

         if (log.isDebugEnabled())
         {
            log.debug(OenFileConnI18n.get("oen.conversation.file_system.skip_to_position", this, startPos, len));
         }
      }
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      final byte[] payloadBytes = protocolDecoder.decode(in);
      MessagePayload<byte[]> messagePayload = null;

      if (payloadBytes != null)
      {
         if (connectionAdapter.isSaveFilePointer())
         {
            final long bytePosition = startPos + protocolDecoder.getTotalDecodedLength();

            filePointer.setPointer(file, bytePosition);

            if (!connectionAdapter.isTransactionsEnabled())
            {
               filePointer.commitPointer();
            }
         }

         messagePayload = MessagePayloadBuilder.createBytesPayload(payloadBytes, protocol.getCharset());
      }

      return messagePayload;
   }

   @Override
   protected void doClose() throws Exception
   {
      FileInputStream in = this.in;
      if (in != null)
      {
         in.close();
         this.in = null;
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
      return null;
   }

}
