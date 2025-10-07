package com.cerner.fsi.oen.plugin.connection.file.writer;

import java.io.File;
import java.io.FileOutputStream;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.model.protocol.encoder.StreamProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.file.pointer.FilePointer;

public class FileSystemWriterConversation extends BaseConversation<FileSystemWriterConnectionAdapter>
{
   private final File file;

   private final FilePointer filePointer;

   private volatile FileOutputStream out;

   private final StreamProtocolEncoder<FileOutputStream> protocolEncoder;

   public FileSystemWriterConversation(FileSystemWriterConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.file = connection.getFile();
      this.filePointer = connection.getFilePointer();

      protocolEncoder = new StreamProtocolEncoder<FileOutputStream>();
   }

   @Override
   protected void doOpen() throws Exception
   {
      if (!file.canWrite())
      {
         throw new IllegalStateException();
      }

      out = new FileOutputStream(file, connectionAdapter.isAppend());
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      protocolEncoder.encode(out,
            messageContext.getMessagePayload().getContent(byte[].class, new StringToBytesTypeConverter(protocol.getCharset())));
   }

   @Override
   protected void doFlush() throws Exception
   {
      out.flush();

      if (connectionAdapter.isSaveFilePointer())
      {
         filePointer.setPointer(file, 0);

         if (!connectionAdapter.isTransactionsEnabled())
         {
            filePointer.commitPointer();
         }
      }
   }

   @Override
   protected void doClose() throws Exception
   {
      FileOutputStream out = this.out;
      if (out != null)
      {
         out.close();
         this.out = null;
      }
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return null;
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return protocolEncoder;
   }

}
