package com.cerner.fsi.oen.plugin.connection.legacy;

import java.io.IOException;
import java.util.Calendar;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.plugin.connection.legacy.i18n.OenLegacyConnI18n;
import com.cerner.fsi.oen.plugin.connection.legacy.util.MessageInfo;
import com.cerner.fsi.oen.queue.cqm.CqmManagedQueueModel;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueContributorDao;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueEntryDao;
import com.cerner.fsi.oen.queue.cqm.dao.CqmQueueListenerDao;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmContributorDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmListenerDo;
import com.cerner.fsi.oen.queue.cqm.dao.data.CqmMessagePayloadDo;
import com.cerner.system.enterprise.client.Connection;
import com.cerner.system.enterprise.client.ConnectionFactory;
import com.cerner.system.enterprise.client.ScriptCall;
import com.cerner.system.enterprise.client.ServiceCall;

/**
 * <p>
 * LegacyComCommunicatorImpl does the actual send to legacy out-bound com server. It is responsible for inserting a row in
 * cqm_oeninterface_tr_1 and cqm_oeninterface_queue tables, sending message to legacy out-bound com server that is identified by the
 * connection adapter property class and updating stats for the same. Inserting row in queue and interface tables is executed as a
 * single transaction and if one of them fails, the send is considered fail.
 * </P>
 * 
 * @author JS011247
 * @author [System Integration]
 */
public class LegacyComCommunicatorImpl implements LegacyComCommunicator
{
   protected static final Logger log = LoggerFactory.getLogger(LegacyComCommunicatorImpl.class);

   private static final String SEND_TO_LEGACY_COM_COMSERVER_TDB_ID = "1243110";

   private static final String UPDATE_INTERFACE_STAT_REQUEST_ID = "1243014";

   // This is a wrapper script to cqm_ins_trigger since cqm_ins_trigger tdb has binding of cqmlib
   private static final String INSERT_TRIGGER_SCRITP_NAME = "cqm_ins_trigger_wrapper";

   private static final String COMSERVER_BINDING = "OEN.ComService.";

   private boolean init;

   private final LegacyComCommunicatorConfig config = new LegacyComCommunicatorConfig();

   private long contributorId;

   private long listenerId;

   private long procId;

   private String serviceBinding;

   private final CqmManagedQueueModel managedQueueModel = new CqmManagedQueueModel();

   private CqmQueueEntryDao queueEntryDao;

   private CqmQueueContributorDao queueContributorDao;

   private CqmQueueListenerDao listenerDao;

   private TimeZoneRetriever timeZoneRetriever;

   private TransactionTemplate transactionTemplate;

   public LegacyComCommunicatorImpl()
   {
   }

   @Override
   public void init() throws Exception
   {
      if (isInit())
      {
         return;
      }

      init = true;

      managedQueueModel.setQueueContributorDao(queueContributorDao);
      managedQueueModel.setQueueEntryDao(queueEntryDao);
      managedQueueModel.setQueueListenerDao(listenerDao);
      managedQueueModel.setTimeZoneRetriever(timeZoneRetriever);

      loadCqmContributorId(config.getContributorAlias());

      String listenerAlias = config.getListenerAlias();

      loadCqmListenerId(listenerAlias);

      serviceBinding = COMSERVER_BINDING + listenerAlias;
      procId = Long.parseLong(listenerAlias);
   }

   @Override
   public boolean isInit()
   {
      return init;
   }

   @Override
   public void send(LegacyComRequest request) throws IOException
   {
      final Connection clientConnection = ConnectionFactory.getInstance().getConnection(config.getSubject(), config.getDomain());

      // Create a transaction. If insert into one of the queue or trigger table fails, transaction
      // should be rolled back and send should be considered failed. Since JDBC and CCL are two different process, transaction will
      // not work. Not getting error at this time because development environment is not enabled with table constraints between
      // queue and tr1 table.

      final double queueId;
      final double triggerId;
      try
      {
         queueId = insertOENCQMQueue(contributorId, request.message, config.getInterfaceId(), request.messageInfo);
         triggerId = insertOENCQMTrigger(queueId, listenerId, clientConnection);
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenLegacyConnI18n.get("com.cerner.fsi.oen.libconn.legacy.outbound.legacycomcommunicator.send_failed"), e);
         }

         throw new IOException(e.getMessage());
      }
      
      // Update the statistics and notify the com server that it has new triggers to process. We don't stop processing if the call
      // to update the statistics or notify the com server fails because they are not critical to routing the message. All we really
      // care about is whether or not the queue and tr_1 rows were created for the transaction.
      // See LegacyMessageSender.java for more information.
      // http://scm.fsi.cerner.corp/svn/com.cerner.fsi.eso/trunk/oen-route-dms-document/src/main/java/com/cerner/fsi/oen/route/dms/LegacyMessageSender.java
      try
      {
         updateStats(procId, listenerId, clientConnection);
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenLegacyConnI18n.get("com.cerner.fsi.oen.libconn.legacy.outbound.legacycomcommunicator.updateStats.failed",
                  procId), e);
         }
      }
      
      try
      {
         notifyComserver(queueId, request.message.length, triggerId, procId, Long.parseLong(config.getInterfaceId()),
               clientConnection);
      }
      catch (Exception e)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenLegacyConnI18n.get("com.cerner.fsi.oen.libconn.legacy.outbound.legacycomcommunicator.notifycomserver.failed",
                  queueId, triggerId, procId), e);
         }
      }

      if (log.isDebugEnabled())
      {
         log.debug(OenLegacyConnI18n.get("com.cerner.fsi.oen.libconn.legacy.outbound.legacycomcommunicator.send_success", queueId,
               triggerId));
      }
   }

   /**
    * <p>
    * Method that will be utilized by sendToLegacyCom to notify legacy out-bound com server for the newly inserted message into
    * queue table and its trigger id.
    * </P>
    * 
    * @param cqmQueueId
    *           Queue id from cqm_oeninterface_queue table that identifies the message legacy out-bound Com server needs to process.
    * @param rawMsgLen
    *           Length of the message that is stored in the cqm_oeninterface_queue table.
    * @param cqmTriggerId
    *           from cqm_oeninterface_tr_1 table that identifies the trigger that legacy out-bound Com server needs to process.
    *           Trigger id
    * @param procId
    *           OpenView proc id, that identifies the legacy out-bound Com server to whom service is to be requested.
    * @param interfaceId
    *           Interface id that is obtained from cqm_contributor_config table to identify what interface the message is coming
    *           from.
    */
   private void notifyComserver(double cqmQueueId, long rawMsgLen, double cqmTriggerId, long procId, long interfaceId,
         Connection clientConnection)
   {
      final ServiceCall serviceCall = clientConnection.getServiceCall(SEND_TO_LEGACY_COM_COMSERVER_TDB_ID, serviceBinding,
            new SendToLegacyComServerServiceDelegate(cqmQueueId, rawMsgLen, cqmTriggerId, procId, interfaceId));

      serviceCall.call();
   }

   /**
    * Method to insert row in cqm_oeninterface_queue table.
    * 
    * @param cqmContribId
    *           Id identifying the contributor of this message
    * @param compressedMessage
    *           Compressed version of above message.
    * @param interfaceId
    *           Interface Id to generate contributor ref number.
    * @param info
    *           MessageInfo that identifies class, type and subtype of message.
    * @return double - A uniqueue queue id that identifies the row that was just inserted in cqm_oeninterface_queue table
    * @throws IOException
    *            If insert into queue table fails.
    */
   private double insertOENCQMQueue(long cqmContribId, byte[] compressedMessage, String interfaceId, MessageInfo info)
         throws IOException
   {
      try
      {
         final CqmMessagePayloadDo payloadDo = new CqmMessagePayloadDo();

         // Get the domain time zone and set it to calander.
         final TimeZone timeZone = timeZoneRetriever.getTimeZone();
         final Calendar cal = Calendar.getInstance(timeZone);

         payloadDo.setActiveInd(CQMConstants.ActivityIndicators.ACTIVE);
         payloadDo.setCqmClass(info.messageClass);
         payloadDo.setCqmType(info.messageType);
         payloadDo.setCqmSubtype(info.messageSubType);
         payloadDo.setContributorEventDtTm(cal);
         payloadDo.setContributor(queueContributorDao.findById(cqmContribId));
         payloadDo.setContributorRefnum(info.messageRefNum);
         payloadDo.setCreateDtTm(cal);
         payloadDo.setDebugInd(CQMConstants.CQM_DEBUG_IND_DEFAULT);
         payloadDo.setMessage(compressedMessage);
         payloadDo.setMessageLen(compressedMessage.length);
         payloadDo.setParamListInd(CQMConstants.CQM_PARAM_LIST_IND_DEFAULT);
         payloadDo.setPriority(CQMConstants.Priorities.LOW);
         payloadDo.setProcessStatusFlag(CQMConstants.ProcessStatuses.PROCESSED);
         payloadDo.setVerbosityFlag(CQMConstants.VerbosityFlags.SUCCESS);
         payloadDo.setTrigModuleIdentifier(CQMConstants.CQM_TRIG_MODULE_IDENTIFIER);
         payloadDo.setUpdtDtTm(cal);
         payloadDo.setUpdtApplCtx(CQMConstants.CQM_UPDT_APPLCTX_DEFAULT);
         payloadDo.setUpdtId(CQMConstants.CQM_UPDT_ID_DEFAULT);
         payloadDo.setUpdtCnt(CQMConstants.CQM_INITIAL_UPDT_CNT);

         // Finally add to the table.
         double queueId = transactionTemplate.execute(new TransactionCallback<Double>()
         {
            @Override
            public Double doInTransaction(TransactionStatus status)
            {
               return queueEntryDao.add(payloadDo).doubleValue();
            }
         });
         
         if (log.isTraceEnabled())
         {
            log.trace(OenLegacyConnI18n.get(
                  "com.cerner.fsi.oen.libconn.legacy.outbound.legacycomconversationadapter.insertoencqmqueue.success", queueId));
         }

         return queueId;
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(
                  OenLegacyConnI18n.get("com.cerner.fsi.oen.libconn.legacy.outbound.legacycomconversationadapter.insertoencqmqueue.failed"),
                  e);
         }

         IOException ioe = new IOException(e.getMessage());
         ioe.setStackTrace(e.getStackTrace());
         throw ioe;
      }
   }

   /**
    * Method to insert a row in cqm_oeninterface_tr_1. This is achieved by calling the script service that will run a CCL script
    * cqm_ins_trig. This needs to be done as triggers are executed based on time sequence that is dependent on CCL.
    * 
    * @param cqmQueueId
    *           Queue Id from the cqm_oeninterface_queue table, that identifies the message.
    * @param listenerId
    *           Listener id obtained from cqm_listener_config table to identify the listener for the trigger.
    * @return Trigger id that is the unique id representing row in the cqm_oneinterface_tr_1 table.
    * @throws IOException
    *            If script call throws exception or script is executed success fully but status is failure.
    */
   private double insertOENCQMTrigger(double cqmQueueId, long listenerId, Connection clientConnection) throws Exception
   {
      try
      {
         // Initialize trigger id with 0. Script creates new trigger id if passed one is zero.
         double triggerId = 0.0;

         final ScriptCall scriptCall = clientConnection.getScriptCall(INSERT_TRIGGER_SCRITP_NAME,
               new CqmInsertTriggerScriptDelegate(triggerId, cqmQueueId, listenerId));

         triggerId = (Double) scriptCall.call();

         if (triggerId > 0.0)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenLegacyConnI18n.get(
                     "com.cerner.fsi.oen.libconn.legacy.outbound.legacycomconversationadapter.insertoencqmtrigger.success",
                     cqmQueueId, triggerId));
            }
            return triggerId;
         }
         else
         {
            throw new IllegalStateException(OenLegacyConnI18n.get(
                  "com.cerner.fsi.oen.libconn.legacy.outbound.legacycomconversationadapter.insertoencqmtrigger.failed", cqmQueueId));
         }
      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(
                  OenLegacyConnI18n.get(
                        "com.cerner.fsi.oen.libconn.legacy.outbound.legacycomconversationadapter.insertoencqmtrigger.failed",
                        cqmQueueId), e);
         }

         throw e;
      }
   }

   /**
    * Method to let old controller know that a message has been queued for legacy out-bound com server and to update statistics for
    * the same.
    * 
    * @param procId
    *           Proc Id (Listener Alias) that identifies the legacy out-bound Com server
    * @param interfaceId
    *           Interface Id that identifies the interface that is sending message to legacy out-bound Com server.
    */
   private void updateStats(long procId, long interfaceId, Connection clientConnection)
   {
      final ServiceCall serviceCall = clientConnection.getServiceCall(UPDATE_INTERFACE_STAT_REQUEST_ID,
            new UpdateInterfaceStatsServiceDelegate(procId, interfaceId));
      serviceCall.call();
   }

   private void loadCqmContributorId(String contributorAlias) throws IllegalStateException
   {
      CqmContributorDo contribDo = queueContributorDao.findByAlias(contributorAlias);
      if (contribDo != null)
      {
         contributorId = contribDo.getContributorId();
      }
      else
      {
         contributorId = registerContributor(contributorAlias).longValue();
      }
   }

   private void loadCqmListenerId(String listenerAlias)
   {
      CqmListenerDo listenerDo = listenerDao.findByAlias(listenerAlias, "OENINTERFACE");
      if (listenerDo == null || listenerDo.getListenerId() <= 0)
      {
         throw new IllegalStateException(OenLegacyConnI18n.get(
               "com.cerner.fsi.oen.libconn.legacy.outbound.invalid_cqmlisteneralias", listenerAlias));
      }

      listenerId = listenerDo.getListenerId();
   }

   /**
    * Creates and add a new contributor.
    * 
    * @param contributorName
    *           - Same as the communication channel name that is registered to endpoint that utilizes LegacyComConnectionAdapter
    * @return contributor id
    */
   public Number registerContributor(final String contributorName)
   {
      return (Number) transactionTemplate.execute(new TransactionCallback()
      {
         @Override
         public Object doInTransaction(TransactionStatus status)
         {
            CqmContributorDo contributorDo = managedQueueModel.createContributorDo(contributorName);
            managedQueueModel.getQueueContributorDao().add(contributorDo);

            return contributorDo.getContributorId();
         }
      });
   }

   public void setQueueEntryDao(CqmQueueEntryDao queueEntryDao)
   {
      this.queueEntryDao = queueEntryDao;
   }

   public void setQueueContributorDao(CqmQueueContributorDao queueContributorDao)
   {
      this.queueContributorDao = queueContributorDao;
   }

   public void setListenerDao(CqmQueueListenerDao listenerDao)
   {
      this.listenerDao = listenerDao;
   }

   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }

   public void setTransactionTemplate(TransactionTemplate transactionTemplate)
   {
      this.transactionTemplate = transactionTemplate;
   }

   @Override
   public LegacyComCommunicatorConfig getConfig()
   {
      return config;
   }
}
