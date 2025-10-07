package com.cerner.fsi.oen.plugin.connection.legacy.util;

import org.springframework.transaction.support.TransactionTemplate;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.plugin.connection.legacy.LegacyComCommunicator;
import com.cerner.fsi.oen.plugin.connection.legacy.LegacyComCommunicatorImpl;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueContributorDao;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueEntryDao;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueListenerDao;

public class LegacyComCommunicatorFactory
{
   public static String LEGACY_COM_COMMUNICATOR_FACTORY_NAME = "OenLegacyComCommunicatorFactory";

   private CqmQueueEntryDao queueEntryDao = null;

   private CqmQueueContributorDao queueContributorDao = null;

   private CqmQueueListenerDao listenerDao = null;

   private TimeZoneRetriever timeZoneRetriever = null;

   private TransactionTemplate transactionTemplate = null;

   public LegacyComCommunicatorFactory()
   {
   }

   public void setQueueEntryDao(CqmQueueEntryDao queueEntryDao)
   {
      this.queueEntryDao = queueEntryDao;
   }

   public CqmQueueEntryDao getQueueEntryDao()
   {
      return queueEntryDao;
   }

   public void setQueueContributorDao(CqmQueueContributorDao queueContributorDao)
   {
      this.queueContributorDao = queueContributorDao;
   }

   public CqmQueueContributorDao getQueueContributorDao()
   {
      return queueContributorDao;
   }

   public void setListenerDao(CqmQueueListenerDao listenerDao)
   {
      this.listenerDao = listenerDao;
   }

   public CqmQueueListenerDao getListenerDao()
   {
      return listenerDao;
   }

   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }

   public TimeZoneRetriever getTimeZoneRetriever()
   {
      return timeZoneRetriever;
   }

   public void setTransactionTemplate(TransactionTemplate transactionTemplate)
   {
      this.transactionTemplate = transactionTemplate;
   }

   public LegacyComCommunicator createLegacyComCommunicator()
   {
      LegacyComCommunicatorImpl communicator = new LegacyComCommunicatorImpl();
      communicator.setListenerDao(listenerDao);
      communicator.setQueueContributorDao(queueContributorDao);
      communicator.setQueueEntryDao(queueEntryDao);
      communicator.setTimeZoneRetriever(timeZoneRetriever);
      communicator.setTransactionTemplate(transactionTemplate);

      return communicator;
   }
}
