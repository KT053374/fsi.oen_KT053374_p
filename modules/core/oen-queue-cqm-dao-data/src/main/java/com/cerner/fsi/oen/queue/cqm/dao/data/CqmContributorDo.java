package com.cerner.fsi.oen.queue.cqm.dao.data;

import java.util.Calendar;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.cerner.fsi.oen.queue.dao.data.ContributorDo;

@Entity(name = "CqmContributor")
@Table(name = "cqm_contributor_config")
@NamedQueries(@NamedQuery(name = "findCqmContributorByAlias", query = "select c from CqmContributor c where c.contributorAlias = :alias"))
@Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
public class CqmContributorDo implements ContributorDo
{
   public static final String SEQUENCE_NAME = "cqm_contributor_id_seq";

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = SEQUENCE_NAME)
   @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
   @Column(name = "contributor_id")
   private long contributorId;

   @Column(name = "application_name")
   private String applicationName;

   @Column(name = "contributor_alias")
   private String contributorAlias;

   @Column(name = "target_priority")
   private int targetPriority;

   @Column(name = "debug_ind")
   private int debugInd;

   @Column(name = "verbosity_flag")
   private int verbosityFlag;

   @Column(name = "create_dt_tm")
   @Temporal(TemporalType.TIMESTAMP)
   private Calendar createDtTm;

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
   public long getContributorId()
   {
      return contributorId;
   }

   @Override
   public void setContributorId(long contributorId)
   {
      this.contributorId = contributorId;
   }

   public String getApplicationName()
   {
      return applicationName;
   }

   public void setApplicationName(String applicationName)
   {
      this.applicationName = applicationName;
   }

   @Override
   public String getContributorAlias()
   {
      return contributorAlias;
   }

   @Override
   public void setContributorAlias(String contributorAlias)
   {
      this.contributorAlias = contributorAlias;
   }

   public int getTargetPriority()
   {
      return targetPriority;
   }

   public void setTargetPriority(int targetPriority)
   {
      this.targetPriority = targetPriority;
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

   public Calendar getCreateDtTm()
   {
      return createDtTm;
   }

   public void setCreateDtTm(Calendar createDtTm)
   {
      this.createDtTm = createDtTm;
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
      return "CqmContributorDo [contributorId=" + contributorId + ", applicationName=" + applicationName + ", contributorAlias="
            + contributorAlias + ", targetPriority=" + targetPriority + ", debugInd=" + debugInd + ", verbosityFlag="
            + verbosityFlag + ", createDtTm=" + createDtTm + ", updtDtTm=" + updtDtTm + ", updtId=" + updtId + ", updtTask="
            + updtTask + ", updtCnt=" + updtCnt + ", updtApplctx=" + updtApplctx + "]";
   }

}
