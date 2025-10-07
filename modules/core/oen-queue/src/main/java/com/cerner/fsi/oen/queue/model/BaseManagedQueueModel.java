package com.cerner.fsi.oen.queue.model;

import java.io.IOException;
import java.io.InputStream;
import java.util.zip.DataFormatException;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.CompressionAssistant;
import com.cerner.fsi.oen.common.util.SerializationUtils;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;

public abstract class BaseManagedQueueModel<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
      implements ManagedQueueModel<Q, E, L, C>
{
   protected static final Logger log = LoggerFactory.getLogger(ManagedQueueModel.class);

   /**
    * @see com.cerner.fsi.oen.queue.model.ManagedQueueModel#createQueueEntry()
    */
   @Override
   public Q createQueueEntry()
   {
      Q queueEntry = doCreateQueueEntry();

      return queueEntry;
   }

   protected abstract Q doCreateQueueEntry();

   /**
    * @see com.cerner.fsi.oen.queue.model.ManagedQueueModel#createQueueEntry(com.cerner.fsi.oen.queue.dao.data.QueueEntryDo)
    */
   @Override
   public Q createQueueEntry(QueueEntryDo queueEntryDo) throws DataFormatException, IOException, ClassNotFoundException
   {
      Q queueEntry = doCreateQueueEntry(queueEntryDo);

      return queueEntry;
   }

   protected abstract Q doCreateQueueEntry(QueueEntryDo queueEntryDo) throws DataFormatException, IOException,
         ClassNotFoundException;

   /**
    * @see com.cerner.fsi.oen.queue.model.ManagedQueueModel#createQueueEntryDo(com.cerner.fsi.oen.queue.model.QueueEntry)
    */
   @Override
   public E createQueueEntryDo(QueueEntry queueEntry) throws IOException
   {
      E queueEntryDo = doCreateQueueEntryDo(queueEntry);

      return queueEntryDo;
   }

   protected abstract E doCreateQueueEntryDo(QueueEntry queueEntry) throws IOException;

   protected byte[] serializeQueueEntry(QueueEntry queueEntry, int compressionChunkSize, int compressionLevel) throws IOException
   {
      if (log.isDebugEnabled())
      {
         log.debug("[queueEntry = " + queueEntry + "]");
      }

      byte[] queueEntryBytes = SerializationUtils.serialize(queueEntry);

      if (compressionChunkSize > 0 && compressionLevel > -1)
      {
         queueEntryBytes = CompressionAssistant.compress(queueEntryBytes, compressionChunkSize, compressionLevel);
      }

      if (log.isDebugEnabled())
      {
         log.debug("[queueEntryBytes = " + queueEntryBytes + "]");
      }

      return queueEntryBytes;
   }

   protected QueueEntry deserializeQueueEntry(InputStream queueEntryStream, int compressionChunkSize, ClassLoader classLoader)
         throws IOException, DataFormatException, ClassNotFoundException
   {
      byte[] queueEntryBytes = IOUtils.toByteArray(queueEntryStream);

      if (log.isDebugEnabled())
      {
         log.debug("[queueEntryBytes = " + queueEntryBytes + "]");
      }

      if (compressionChunkSize > 0)
      {
         queueEntryBytes = CompressionAssistant.decompress(queueEntryBytes, compressionChunkSize);
      }

      QueueEntry queueEntry = (QueueEntry) SerializationUtils.deserialize(queueEntryBytes, classLoader);

      if (log.isDebugEnabled())
      {
         log.debug("[queueEntry = " + queueEntry + "]");
      }

      return queueEntry;
   }
}
