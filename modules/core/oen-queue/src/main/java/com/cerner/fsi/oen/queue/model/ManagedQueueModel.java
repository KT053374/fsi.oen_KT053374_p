package com.cerner.fsi.oen.queue.model;

import java.io.IOException;
import java.util.zip.DataFormatException;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.queue.dao.QueueContributorDao;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;
import com.cerner.fsi.oen.queue.dao.QueueListenerDao;
import com.cerner.fsi.oen.queue.dao.data.ContributorDo;
import com.cerner.fsi.oen.queue.dao.data.ListenerDo;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;

public interface ManagedQueueModel<Q extends QueueEntry, E extends QueueEntryDo, L extends ListenerDo, C extends ContributorDo>
{
   Q createQueueEntry();

   Q createQueueEntry(QueueEntryDo queueEntryDo) throws DataFormatException, IOException, ClassNotFoundException;

   E createQueueEntryDo(QueueEntry queueEntry) throws IOException;

   L createListenerDo(String listenerAlias);

   C createContributorDo(String contributorAlias);

   QueueContributorDao<C> getQueueContributorDao();

   void setQueueContributorDao(QueueContributorDao<C> dao);

   QueueListenerDao<L> getQueueListenerDao();

   void setQueueListenerDao(QueueListenerDao<L> dao);

   QueueEntryDao<E> getQueueEntryDao();

   void setQueueEntryDao(QueueEntryDao<E> dao);

   TimeZoneRetriever getTimeZoneRetriever();

   void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever);
}
