package com.cerner.fsi.oen.queue.cqm.dao.data;

import java.util.Calendar;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.cerner.fsi.oen.queue.dao.data.MessagePayloadDo;

@Entity(name = "CqmMessagePayload")
@Table(name = "cqm_oeninterface_que")
public class CqmMessagePayloadDo implements MessagePayloadDo
{
   public static final String SEQUENCE_NAME = "cqm_queue_id_seq";

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = SEQUENCE_NAME)
   @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
   @Column(name = "queue_id")
   private long queueId;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "contributor_id")
   private CqmContributorDo contributor;

   @Column(name = "contributor_id", insertable = false, updatable = false)
   private Long contributorId;

   @Column(name = "create_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar createDtTm;

   @Column(name = "contributor_refnum")
   private String contributorRefnum;

   @Column(name = "contributor_event_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar contributorEventDtTm;

   @Column(name = "process_status_flag")
   private int processStatusFlag;

   @Column(name = "priority")
   private int priority;

   @Column(name = "create_return_flag")
   private int createReturnFlag;

   @Column(name = "create_return_text")
   private String createReturnText;

   @Column(name = "trig_module_identifier")
   private String trigModuleIdentifier;

   @Column(name = "trig_create_start_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar trigCreateStartDtTm;

   @Column(name = "trig_create_end_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar trigCreateEndDtTm;

   @Column(name = "active_ind")
   private int activeInd;

   @Column(name = "param_list_ind")
   private int paramListInd;

   @Column(name = "class")
   private String cqmClass;

   @Column(name = "type")
   private String cqmType;

   @Column(name = "subtype")
   private String cqmSubtype;

   @Column(name = "subtype_detail")
   private String cqmSubtypeDetail;

   @Column(name = "debug_ind")
   private int debugInd;

   @Column(name = "verbosity_flag")
   private int verbosityFlag;

   @Column(name = "message")
   @Basic(fetch = FetchType.EAGER)
   @Lob
   private byte[] message;

   @Column(name = "message_len")
   private int messageLen;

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

   @Override
   public long getQueueId()
   {
      return queueId;
   }

   public void setQueueId(long queueId)
   {
      this.queueId = queueId;
   }

   public CqmContributorDo getContributor()
   {
      return contributor;
   }

   public void setContributor(CqmContributorDo contributor)
   {
      this.contributor = contributor;
   }

   public Long getContributorId()
   {
      return contributorId;
   }

   public void setContributorId(Long contributorId)
   {
      this.contributorId = contributorId;
   }

   public Calendar getCreateDtTm()
   {
      return createDtTm;
   }

   public void setCreateDtTm(Calendar createDtTm)
   {
      this.createDtTm = createDtTm;
   }

   public String getContributorRefnum()
   {
      return contributorRefnum;
   }

   public void setContributorRefnum(String contributorRefnum)
   {
      this.contributorRefnum = contributorRefnum;
   }

   public Calendar getContributorEventDtTm()
   {
      return contributorEventDtTm;
   }

   public void setContributorEventDtTm(Calendar contributorEventDtTm)
   {
      this.contributorEventDtTm = contributorEventDtTm;
   }

   public int getProcessStatusFlag()
   {
      return processStatusFlag;
   }

   public void setProcessStatusFlag(int processStatusFlag)
   {
      this.processStatusFlag = processStatusFlag;
   }

   public int getPriority()
   {
      return priority;
   }

   public void setPriority(int priority)
   {
      this.priority = priority;
   }

   public int getCreateReturnFlag()
   {
      return createReturnFlag;
   }

   public void setCreateReturnFlag(int createReturnFlag)
   {
      this.createReturnFlag = createReturnFlag;
   }

   public String getCreateReturnText()
   {
      return createReturnText;
   }

   public void setCreateReturnText(String createReturnText)
   {
      this.createReturnText = createReturnText;
   }

   public String getTrigModuleIdentifier()
   {
      return trigModuleIdentifier;
   }

   public void setTrigModuleIdentifier(String trigModuleIdentifier)
   {
      this.trigModuleIdentifier = trigModuleIdentifier;
   }

   public Calendar getTrigCreateStartDtTm()
   {
      return trigCreateStartDtTm;
   }

   public void setTrigCreateStartDtTm(Calendar trigCreateStartDtTm)
   {
      this.trigCreateStartDtTm = trigCreateStartDtTm;
   }

   public Calendar getTrigCreateEndDtTm()
   {
      return trigCreateEndDtTm;
   }

   public void setTrigCreateEndDtTm(Calendar trigCreateEndDtTm)
   {
      this.trigCreateEndDtTm = trigCreateEndDtTm;
   }

   public int getActiveInd()
   {
      return activeInd;
   }

   public void setActiveInd(int activeInd)
   {
      this.activeInd = activeInd;
   }

   public int getParamListInd()
   {
      return paramListInd;
   }

   public void setParamListInd(int paramListInd)
   {
      this.paramListInd = paramListInd;
   }

   public String getCqmClass()
   {
      return cqmClass;
   }

   public void setCqmClass(String cqmClass)
   {
      this.cqmClass = cqmClass;
   }

   public String getCqmType()
   {
      return cqmType;
   }

   public void setCqmType(String cqmType)
   {
      this.cqmType = cqmType;
   }

   public String getCqmSubtype()
   {
      return cqmSubtype;
   }

   public void setCqmSubtype(String cqmSubtype)
   {
      this.cqmSubtype = cqmSubtype;
   }

   public String getCqmSubtypeDetail()
   {
      return cqmSubtypeDetail;
   }

   public void setCqmSubtypeDetail(String cqmSubtypeDetail)
   {
      this.cqmSubtypeDetail = cqmSubtypeDetail;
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

   public byte[] getMessage()
   {
      return message;
   }

   public void setMessage(byte[] message)
   {
      this.message = message;
   }

   public int getMessageLen()
   {
      return messageLen;
   }

   public void setMessageLen(int messageLen)
   {
      this.messageLen = messageLen;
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

   @Override
   public String toString()
   {
      return "CqmMessagePayloadDo [queueId=" + queueId + ", contributor=" + contributor + ", contributorId=" + contributorId
            + ", createDtTm=" + createDtTm + ", contributorRefnum=" + contributorRefnum + ", contributorEventDtTm="
            + contributorEventDtTm + ", processStatusFlag=" + processStatusFlag + ", priority=" + priority + ", createReturnFlag="
            + createReturnFlag + ", createReturnText=" + createReturnText + ", trigModuleIdentifier=" + trigModuleIdentifier
            + ", trigCreateStartDtTm=" + trigCreateStartDtTm + ", trigCreateEndDtTm=" + trigCreateEndDtTm + ", activeInd="
            + activeInd + ", paramListInd=" + paramListInd + ", cqmClass=" + cqmClass + ", cqmType=" + cqmType + ", cqmSubtype="
            + cqmSubtype + ", cqmSubtypeDetail=" + cqmSubtypeDetail + ", debugInd=" + debugInd + ", verbosityFlag=" + verbosityFlag
            + ", message=" + message + ", messageLen=" + messageLen + ", updtDtTm=" + updtDtTm + ", updtId=" + updtId
            + ", updtTask=" + updtTask + ", updtCnt=" + updtCnt + ", updtApplctx=" + updtApplctx + "]";
   }

}
