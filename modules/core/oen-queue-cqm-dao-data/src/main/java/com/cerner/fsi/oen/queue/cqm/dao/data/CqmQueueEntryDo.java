package com.cerner.fsi.oen.queue.cqm.dao.data;

import java.util.Calendar;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.cerner.fsi.oen.queue.dao.data.QueueEntryDo;

@Entity(name = "CqmQueueEntry")
@Table(name = "cqm_oeninterface_tr_1")
@NamedQueries({
      @NamedQuery(name = "findCqmQueueEntriesByListenerId", query = "select q, p from CqmQueueEntry q inner join fetch q.messagePayload p where q.listenerId = :listenerId and q.processStatusFlag = :processStatusFlag and q.activeInd = 1 order by q.messageSequence, q.triggerId"),
      @NamedQuery(name = "findCqmQueueEntryIdsdByListenerId", query = "select q.triggerId from CqmQueueEntry q where q.listenerId = :listenerId and q.processStatusFlag = :processStatusFlag and q.activeInd = 1 order by q.messageSequence, q.triggerId"),
      @NamedQuery(name = "countCqmQueueEntriesByListenerId", query = "select count(*) from CqmQueueEntry q where q.listenerId = :listenerId and q.processStatusFlag = :processStatusFlag") })
public class CqmQueueEntryDo implements QueueEntryDo
{
   public static final String SEQUENCE_NAME = "cqm_trigger_id_seq";

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = SEQUENCE_NAME)
   @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
   @Column(name = "trigger_id")
   private long triggerId;

   @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @JoinColumn(name = "queue_id")
   private CqmMessagePayloadDo messagePayload;

   @ManyToOne
   @JoinColumn(name = "listener_id")
   private CqmListenerDo listener;

   @Column(name = "listener_id", insertable = false, updatable = false)
   private Long listenerId;

   @Column(name = "create_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar createDtTm;

   @Column(name = "process_start_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar processStartDtTm;

   @Column(name = "process_stop_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar processStopDtTm;

   @Column(name = "schedule_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar scheduleDtTm;

   @Column(name = "priority")
   private int priority;

   @Column(name = "active_ind")
   private int activeInd;

   @Column(name = "debug_ind")
   private int debugInd;

   @Column(name = "verbosity_flag")
   private int verbosityFlag;

   @Column(name = "number_of_retries")
   private int numberOfRetries;

   @Column(name = "last_retry_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar lastRetryDtTm;

   @Column(name = "process_status_flag")
   private int processStatusFlag;

   @Column(name = "trigger_status_text")
   private String triggerStatusText;

   @Column(name = "l_r_process_status_flag")
   private int lRProcessStatusFlag;

   @Column(name = "l_r_trigger_status_text")
   private String lRTriggerStatusText;

   @Column(name = "completion_sequence_id")
   private long completionSequenceId;

   @Column(name = "updt_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar updtDtTm;

   @Column(name = "updt_id")
   private long updtId;

   @Column(name = "updt_task")
   private int updtTask;

   @Column(name = "updt_cnt")
   private int updtCnt;

   @Column(name = "updt_applctx")
   private long updtApplctx;

   @Column(name = "message_sequence")
   private long messageSequence;

   @Override
   public long getTriggerId()
   {
      return triggerId;
   }

   public void setTriggerId(long triggerId)
   {
      this.triggerId = triggerId;
   }

   @Override
   public CqmMessagePayloadDo getMessagePayload()
   {
      return messagePayload;
   }

   public void setMessagePayload(CqmMessagePayloadDo messagePayload)
   {
      this.messagePayload = messagePayload;
   }

   public CqmListenerDo getListener()
   {
      return listener;
   }

   public void setListener(CqmListenerDo listener)
   {
      this.listener = listener;
   }

   public Long getListenerId()
   {
      return listenerId;
   }

   public void setListenerId(long listenerId)
   {
      this.listenerId = listenerId;
   }

   public Calendar getCreateDtTm()
   {
      return createDtTm;
   }

   public void setCreateDtTm(Calendar createDtTm)
   {
      this.createDtTm = createDtTm;
   }

   public Calendar getProcessStartDtTm()
   {
      return processStartDtTm;
   }

   public void setProcessStartDtTm(Calendar processStartDtTm)
   {
      this.processStartDtTm = processStartDtTm;
   }

   public Calendar getProcessStopDtTm()
   {
      return processStopDtTm;
   }

   public void setProcessStopDtTm(Calendar processStopDtTm)
   {
      this.processStopDtTm = processStopDtTm;
   }

   public Calendar getScheduleDtTm()
   {
      return scheduleDtTm;
   }

   public void setScheduleDtTm(Calendar scheduleDtTm)
   {
      this.scheduleDtTm = scheduleDtTm;
   }

   public int getPriority()
   {
      return priority;
   }

   public void setPriority(int priority)
   {
      this.priority = priority;
   }

   public int getActiveInd()
   {
      return activeInd;
   }

   public void setActiveInd(int activeInd)
   {
      this.activeInd = activeInd;
   }

   public int getDebugInd()
   {
      return debugInd;
   }

   public void setDebugInd(int debugInd)
   {
      this.debugInd = debugInd;
   }

   public int getVerbosityFlag()
   {
      return verbosityFlag;
   }

   public void setVerbosityFlag(int verbosityFlag)
   {
      this.verbosityFlag = verbosityFlag;
   }

   public int getNumberOfRetries()
   {
      return numberOfRetries;
   }

   public void setNumberOfRetries(int numberOfRetries)
   {
      this.numberOfRetries = numberOfRetries;
   }

   public Calendar getLastRetryDtTm()
   {
      return lastRetryDtTm;
   }

   public void setLastRetryDtTm(Calendar lastRetryDtTm)
   {
      this.lastRetryDtTm = lastRetryDtTm;
   }

   public int getProcessStatusFlag()
   {
      return processStatusFlag;
   }

   public void setProcessStatusFlag(int processStatusFlag)
   {
      this.processStatusFlag = processStatusFlag;
   }

   public String getTriggerStatusText()
   {
      return triggerStatusText;
   }

   public void setTriggerStatusText(String triggerStatusText)
   {
      this.triggerStatusText = triggerStatusText;
   }

   public int getLRProcessStatusFlag()
   {
      return lRProcessStatusFlag;
   }

   public void setLRProcessStatusFlag(int processStatusFlag)
   {
      lRProcessStatusFlag = processStatusFlag;
   }

   public String getLRTriggerStatusText()
   {
      return lRTriggerStatusText;
   }

   public void setLRTriggerStatusText(String lRtriggerStatusText)
   {
      lRTriggerStatusText = lRtriggerStatusText;
   }

   public long getCompletionSequenceId()
   {
      return completionSequenceId;
   }

   public void setCompletionSequenceId(long completionSequenceId)
   {
      this.completionSequenceId = completionSequenceId;
   }

   public Calendar getUpdtDtTm()
   {
      return updtDtTm;
   }

   public void setUpdtDtTm(Calendar updtDtTm)
   {
      this.updtDtTm = updtDtTm;
   }

   public long getUpdtId()
   {
      return updtId;
   }

   public void setUpdtId(long updtId)
   {
      this.updtId = updtId;
   }

   public int getUpdtTask()
   {
      return updtTask;
   }

   public void setUpdtTask(int updtTask)
   {
      this.updtTask = updtTask;
   }

   public int getUpdtCnt()
   {
      return updtCnt;
   }

   public void setUpdtCnt(int updtCnt)
   {
      this.updtCnt = updtCnt;
   }

   public long getUpdtApplCtx()
   {
      return updtApplctx;
   }

   public void setUpdtApplCtx(long updtApplCtx)
   {
      this.updtApplctx = updtApplCtx;
   }

   public float getMessageSequence()
   {
      return messageSequence;
   }

   public void setMessageSequence(long messageSequence)
   {
      this.messageSequence = messageSequence;
   }

   @Override
   public String toString()
   {
      return "CqmQueueEntryDo [triggerId=" + triggerId + ", messagePayload=" + messagePayload + ", listener=" + listener
            + ", listenerId=" + listenerId + ", createDtTm=" + createDtTm + ", processStartDtTm=" + processStartDtTm
            + ", processStopDtTm=" + processStopDtTm + ", scheduleDtTm=" + scheduleDtTm + ", priority=" + priority + ", activeInd="
            + activeInd + ", debugInd=" + debugInd + ", verbosityFlag=" + verbosityFlag + ", numberOfRetries=" + numberOfRetries
            + ", lastRetryDtTm=" + lastRetryDtTm + ", processStatusFlag=" + processStatusFlag + ", triggerStatusText="
            + triggerStatusText + ", lRProcessStatusFlag=" + lRProcessStatusFlag + ", lRTriggerStatusText=" + lRTriggerStatusText
            + ", completionSequenceId=" + completionSequenceId + ", updtDtTm=" + updtDtTm + ", updtId=" + updtId + ", updtTask="
            + updtTask + ", updtCnt=" + updtCnt + ", updtApplctx=" + updtApplctx + ", messageSequence=" + messageSequence + "]";
   }

}
