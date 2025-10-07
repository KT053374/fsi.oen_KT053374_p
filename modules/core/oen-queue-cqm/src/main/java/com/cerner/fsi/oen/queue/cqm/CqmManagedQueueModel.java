package com.cerner.fsi.oen.queue.cqm;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;
import java.util.zip.DataFormatException;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.queue.connection.ManagedQueueMessageHeaderConstants;
import com.cerner.fsi.oen.queue.cqm.dao.CqmConstants;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueContributorDao;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueEntryDao;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueListenerDao;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmQueueEntryDo;
import com.cerner.fsi.oen.queue.dao.QueueContributorDao;
import com.cerner.fsi.oen.queue.dao.QueueEntryDao;
import com.cerner.fsi.oen.queue.dao.QueueListenerDao;
import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;
import com.cerner.fsi.oen.queue.model.BaseManagedQueueModel;
import com.cerner.fsi.oen.queue.model.ManagedQueueStatus;
import com.cerner.fsi.oen.queue.model.QueueEntry;

public class CqmManagedQueueModel extends BaseManagedQueueModel<CqmQueueEntry, CqmQueueEntryDo, CqmListenerDo, CqmContributorDo>
{
   private CqmQueueContributorDao queueContributorDao;

   private CqmQueueListenerDao queueListenerDao;

   private CqmQueueEntryDao queueEntryDao;

   private TimeZoneRetriever timeZoneRetriever;

   private TimeZone timeZone;

   private static ThreadLocal<CurrentPayloadCache> currentPayloadCacheThreadLocal = new ThreadLocal<CurrentPayloadCache>();

   public CqmManagedQueueModel()
   {
   }

   @Override
   protected CqmQueueEntry doCreateQueueEntry()
   {
      return new CqmQueueEntry();
   }

   @Override
   protected CqmQueueEntry doCreateQueueEntry(QueueEntryDo queueEntryDo) throws DataFormatException, IOException,
         ClassNotFoundException
   {
      CqmQueueEntryDo cqmQueueEntryDo = (CqmQueueEntryDo) queueEntryDo;

      CqmMessagePayloadDo messagePayloadDo = cqmQueueEntryDo.getMessagePayload();

      CqmListenerDo listenerDo = cqmQueueEntryDo.getListener();
      int chunkSize = listenerDo.getChunkSize();

      CqmQueueEntry queueEntry = (CqmQueueEntry) deserializeQueueEntry(new ByteArrayInputStream(messagePayloadDo.getMessage()),
            chunkSize, getClass().getClassLoader());
      queueEntry.setCreateTime(cqmQueueEntryDo.getCreateDtTm().getTimeInMillis());
      queueEntry.setTriggerId(cqmQueueEntryDo.getTriggerId());
      queueEntry.setQueueId(messagePayloadDo.getQueueId());
      queueEntry.setContributorName(messagePayloadDo.getContributor().getContributorAlias());
      queueEntry.setListenerEndpointName(listenerDo.getListenerAlias());
      queueEntry.setQueueClass(messagePayloadDo.getCqmClass());
      queueEntry.setQueueType(messagePayloadDo.getCqmType());
      queueEntry.setQueueSubtype(messagePayloadDo.getCqmSubtype());
      queueEntry.setQueueSubtypeDetail(messagePayloadDo.getCqmSubtypeDetail());
      queueEntry.setDequeueTime(System.currentTimeMillis());
      queueEntry.setScheduledTime(cqmQueueEntryDo.getScheduleDtTm().getTimeInMillis());

      // TODO factor out setting headers from CQM - HeaderAssemblerRegistry

      Map<String, Serializable> headers = queueEntry.getHeaders();

      int splitIndex = queueEntry.getSplitIndex();

      headers.put("oen.queue.split", splitIndex);
      headers.put(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_TRIGGER_ID, queueEntry.getTriggerId());
      headers.put(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_QUEUE_ID, queueEntry.getQueueId());

      Number[] contributorSystemCds = (Number[]) headers.get("oen.contributor.systems." + listenerDo.getListenerAlias());

      if (contributorSystemCds != null)
      {
         // If there are multiple contributor system codes, then split index must be used to
         // indicate which contributor system is targeted by this message.
         if (contributorSystemCds.length > 1)
         {
            if (splitIndex >= contributorSystemCds.length)
            {
               throw new IllegalStateException("splitIndex >= contributorSystemCds [splitIndex = " + splitIndex
                     + ", contributorSystemCds = " + contributorSystemCds + "]");
            }

            headers.put("oen.contributor_system_cd", contributorSystemCds[splitIndex]);
         }
         else
         {
            headers.put("oen.contributor_system_cd", contributorSystemCds[0]);
         }
      }

      final ManagedQueueStatus status;

      final int processStatusFlag = cqmQueueEntryDo.getProcessStatusFlag();
      switch (processStatusFlag)
      {
         case CqmConstants.PROCESS_STATUS_UNPROCESSED:
            status = ManagedQueueStatus.UNPROCESSED;
            break;
         case CqmConstants.PROCESS_STATUS_PROCESSED:
            status = ManagedQueueStatus.PROCESSED;
            break;
         case CqmConstants.PROCESS_STATUS_IGNORE:
         case CqmConstants.PROCESS_STATUS_MANUAL_SKIP:
            status = ManagedQueueStatus.SKIPPED;
            break;
         case CqmConstants.PROCESS_STATUS_ERROR:
            status = ManagedQueueStatus.SUSPENDED;
            break;
         default:
            throw new IllegalArgumentException(String.valueOf(processStatusFlag));
      }

      queueEntry.setStatus(status);

      return queueEntry;
   }

   @Override
   protected CqmQueueEntryDo doCreateQueueEntryDo(QueueEntry queueEntry) throws IOException
   {
      final CqmQueueEntry cqmQueueEntry = (CqmQueueEntry) queueEntry;
      final Calendar calendar = Calendar.getInstance(getTimeZone());
      final CqmListenerDo listenerDo = createListenerDo(cqmQueueEntry.getListenerEndpointName());

      CqmQueueEntryDo cqmQueueEntryDo = new CqmQueueEntryDo();
      cqmQueueEntryDo.setMessagePayload(createMessagePayloadDo(cqmQueueEntry, listenerDo));
      cqmQueueEntryDo.setListener(listenerDo);
      cqmQueueEntryDo.setListenerId(listenerDo.getListenerId());
      cqmQueueEntryDo.setCreateDtTm(calendar);
      cqmQueueEntryDo.setProcessStartDtTm(calendar);
      cqmQueueEntryDo.setProcessStopDtTm(null);
      cqmQueueEntryDo.setScheduleDtTm(calendar);
      cqmQueueEntryDo.setPriority(CqmConstants.DEFAULT_TR_1_PRIORITY);
      cqmQueueEntryDo.setActiveInd((short) 1);
      cqmQueueEntryDo.setDebugInd((short) 0);
      cqmQueueEntryDo.setVerbosityFlag((short) 1);
      cqmQueueEntryDo.setNumberOfRetries(cqmQueueEntry.getSplitCount());
      cqmQueueEntryDo.setLastRetryDtTm(null);
      cqmQueueEntryDo.setProcessStatusFlag(CqmConstants.PROCESS_STATUS_UNPROCESSED);
      cqmQueueEntryDo.setTriggerStatusText("");
      cqmQueueEntryDo.setLRProcessStatusFlag(cqmQueueEntry.getSplitIndex());
      cqmQueueEntryDo.setLRTriggerStatusText("");
      cqmQueueEntryDo.setCompletionSequenceId(0);
      cqmQueueEntryDo.setUpdtDtTm(calendar);
      cqmQueueEntryDo.setUpdtId(1);
      cqmQueueEntryDo.setUpdtTask(1);
      cqmQueueEntryDo.setUpdtCnt(0);
      cqmQueueEntryDo.setUpdtApplCtx(1);
      cqmQueueEntryDo.setMessageSequence(calendar.getTimeInMillis());

      return cqmQueueEntryDo;
   }

   @Override
   public CqmListenerDo createListenerDo(String alias)
   {
      CqmListenerDo listenerDo = queueListenerDao.findByAlias(alias);
      if (listenerDo != null)
      {
         return listenerDo;
      }

      final Calendar calendar = Calendar.getInstance(getTimeZone());

      listenerDo = new CqmListenerDo();
      listenerDo.setApplicationName(CqmConstants.APPLICATION_NAME);
      listenerDo.setListenerAlias(alias);
      listenerDo.setListenerTriggerTableExt("1");
      listenerDo.setListenerImageName("");
      listenerDo.setListenerImageOptions(null); // this is a special value constructed from listener
                                                // properties
      listenerDo.setCommParams("RMI");
      listenerDo.setCreateDtTm(calendar);
      listenerDo.setUpdtDtTm(calendar);
      listenerDo.setUpdtId(1);
      listenerDo.setUpdtCnt(0);
      listenerDo.setUpdtTask(1);
      listenerDo.setUpdtApplCtx(1);

      return listenerDo;
   }

   @Override
   public CqmContributorDo createContributorDo(String alias)
   {
      CqmContributorDo contributorDo = queueContributorDao.findByAlias(alias);
      if (contributorDo != null)
      {
         return contributorDo;
      }

      final Calendar calendar = Calendar.getInstance(getTimeZone());

      contributorDo = new CqmContributorDo();
      contributorDo.setApplicationName(CqmConstants.APPLICATION_NAME);
      contributorDo.setContributorAlias(alias);
      contributorDo.setTargetPriority(CqmConstants.DEFAULT_QUE_PRIORITY);
      contributorDo.setDebugInd((short) 0);
      contributorDo.setVerbosityFlag((short) 0);
      contributorDo.setCreateDtTm(calendar);
      contributorDo.setUpdtDtTm(calendar);
      contributorDo.setUpdtId(1);
      contributorDo.setUpdtCnt(0);
      contributorDo.setUpdtTask(1);
      contributorDo.setUpdtApplCtx(1);

      return contributorDo;
   }

   private CqmMessagePayloadDo createMessagePayloadDo(CqmQueueEntry cqmQueueEntry, CqmListenerDo listenerDo) throws IOException
   {
      Object payload = cqmQueueEntry.getPayload();
      String contributorAlias = cqmQueueEntry.getContributorName();

      CurrentPayloadCache currentPayloadCache = currentPayloadCacheThreadLocal.get();
      if (currentPayloadCache != null)
      {
         if (payload == currentPayloadCache.payload
               && contributorAlias == currentPayloadCache.payloadDo.getContributor().getContributorAlias())
         {
            return currentPayloadCache.payloadDo;
         }
      }
      else
      {
         currentPayloadCache = new CurrentPayloadCache();
         currentPayloadCacheThreadLocal.set(currentPayloadCache);
      }

      final Calendar calendar = Calendar.getInstance(getTimeZone());
      final CqmContributorDo contributorDo = createContributorDo(contributorAlias);

      int chunkSize = listenerDo.getChunkSize();
      int compressionLevel = listenerDo.getCompressionLevel();

      final byte[] messageBytes = serializeQueueEntry(cqmQueueEntry, chunkSize, compressionLevel);

      String contributorRefNum = cqmQueueEntry.getContributorRefNum();
      if (contributorRefNum == null)
      {
         contributorRefNum = UUID.randomUUID().toString();
         cqmQueueEntry.setContributorRefNum(contributorRefNum);
      }

      final CqmMessagePayloadDo messagePayloadDo = new CqmMessagePayloadDo();
      messagePayloadDo.setContributor(contributorDo);
      messagePayloadDo.setContributorId(contributorDo.getContributorId());
      messagePayloadDo.setCreateDtTm(calendar);
      messagePayloadDo.setContributorRefnum(contributorRefNum);

      final Calendar contributorEventDtTmCalendar = Calendar.getInstance(getTimeZone());
      contributorEventDtTmCalendar.setTimeInMillis(cqmQueueEntry.getCreateTime());
      messagePayloadDo.setContributorEventDtTm(contributorEventDtTmCalendar);

      messagePayloadDo.setProcessStatusFlag(CqmConstants.PROCESS_STATUS_UNPROCESSED);
      messagePayloadDo.setPriority(CqmConstants.DEFAULT_QUE_PRIORITY);
      messagePayloadDo.setCreateReturnFlag(0);
      messagePayloadDo.setCreateReturnText("");
      messagePayloadDo.setTrigModuleIdentifier("");
      messagePayloadDo.setTrigCreateStartDtTm(calendar);
      messagePayloadDo.setTrigCreateEndDtTm(calendar);
      messagePayloadDo.setActiveInd((short) 1);
      messagePayloadDo.setParamListInd((short) 0);
      messagePayloadDo.setCqmClass(cqmQueueEntry.getQueueClass());
      messagePayloadDo.setCqmType(cqmQueueEntry.getQueueType());
      messagePayloadDo.setCqmSubtype(cqmQueueEntry.getQueueSubtype());
      messagePayloadDo.setCqmSubtypeDetail(cqmQueueEntry.getQueueSubtypeDetail());
      messagePayloadDo.setDebugInd((short) 0);
      messagePayloadDo.setVerbosityFlag((short) 1);
      messagePayloadDo.setMessage(messageBytes);
      messagePayloadDo.setMessageLen(messageBytes.length);
      messagePayloadDo.setUpdtDtTm(calendar);
      messagePayloadDo.setUpdtId(1);
      messagePayloadDo.setUpdtTask(1);
      messagePayloadDo.setUpdtCnt(0);
      messagePayloadDo.setUpdtApplCtx(1);

      currentPayloadCache.payload = payload;
      currentPayloadCache.payloadDo = messagePayloadDo;

      return messagePayloadDo;
   }

   private TimeZone getTimeZone()
   {
      if (timeZone == null)
      {
         timeZone = timeZoneRetriever.getTimeZone();
      }

      return timeZone;
   }

   @Override
   public CqmQueueContributorDao getQueueContributorDao()
   {
      return queueContributorDao;
   }

   @Override
   public void setQueueContributorDao(QueueContributorDao<CqmContributorDo> queueContributorDao)
   {
      this.queueContributorDao = (CqmQueueContributorDao) queueContributorDao;
   }

   @Override
   public CqmQueueListenerDao getQueueListenerDao()
   {
      return queueListenerDao;
   }

   @Override
   public void setQueueListenerDao(QueueListenerDao<CqmListenerDo> queueListenerDao)
   {
      this.queueListenerDao = (CqmQueueListenerDao) queueListenerDao;
   }

   @Override
   public CqmQueueEntryDao getQueueEntryDao()
   {
      return queueEntryDao;
   }

   @Override
   public void setQueueEntryDao(QueueEntryDao<CqmQueueEntryDo> queueEntryDao)
   {
      this.queueEntryDao = (CqmQueueEntryDao) queueEntryDao;
   }

   @Override
   public TimeZoneRetriever getTimeZoneRetriever()
   {
      return timeZoneRetriever;
   }

   @Override
   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }

   private static final class CurrentPayloadCache
   {
      private Object payload;

      private CqmMessagePayloadDo payloadDo;
   }
}
