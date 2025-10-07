package com.cerner.fsi.oen.dao.test.dao.data;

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

@Entity(name = "Dummy")
@Table(name = "dummy")
@NamedQueries(@NamedQuery(name = "findDummyByAlias", query = "select d from Dummy d where d.alias = :alias"))
@Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
public class DummyDo
{
   public static final String SEQUENCE_NAME = "dummy_seq";

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = SEQUENCE_NAME)
   @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME)
   @Column(name = "dummy_id")
   private long id;

   @Column(name = "alias")
   private String alias;

   @Column(name = "create_dt_tm")
   @Temporal(TemporalType.DATE)
   private Calendar createDtTm;

   @Column(name = "updt_dt_tm")
   @Temporal(TemporalType.DATE)
   private Calendar updtDtTm;

   @Column(name = "updt_id")
   private long updtId;

   @Column(name = "updt_task")
   private int updtTask;

   @Column(name = "updt_cnt")
   private int updtCnt;

   @Column(name = "updt_applctx")
   private long updtApplctx;

   public long getId()
   {
      return id;
   }

   public void setId(long id)
   {
      this.id = id;
   }

   public String getAlias()
   {
      return alias;
   }

   public void setAlias(String alias)
   {
      this.alias = alias;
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

   public long getUpdtApplctx()
   {
      return updtApplctx;
   }

   public void setUpdtApplctx(long updtApplctx)
   {
      this.updtApplctx = updtApplctx;
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((alias == null) ? 0 : alias.hashCode());
      result = prime * result + ((createDtTm == null) ? 0 : createDtTm.hashCode());
      result = prime * result + (int) (id ^ (id >>> 32));
      result = prime * result + (int) (updtApplctx ^ (updtApplctx >>> 32));
      result = prime * result + updtCnt;
      result = prime * result + ((updtDtTm == null) ? 0 : updtDtTm.hashCode());
      result = prime * result + (int) (updtId ^ (updtId >>> 32));
      result = prime * result + updtTask;
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      DummyDo other = (DummyDo) obj;
      if (alias == null)
      {
         if (other.alias != null)
            return false;
      }
      else if (!alias.equals(other.alias))
         return false;
      if (createDtTm == null)
      {
         if (other.createDtTm != null)
            return false;
      }
      else if (!createDtTm.equals(other.createDtTm))
         return false;
      if (id != other.id)
         return false;
      if (updtApplctx != other.updtApplctx)
         return false;
      if (updtCnt != other.updtCnt)
         return false;
      if (updtDtTm == null)
      {
         if (other.updtDtTm != null)
            return false;
      }
      else if (!updtDtTm.equals(other.updtDtTm))
         return false;
      if (updtId != other.updtId)
         return false;
      if (updtTask != other.updtTask)
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "DummyDo [dummyId=" + id + ", alias=" + alias + ", createDtTm=" + createDtTm + ", updtDtTm=" + updtDtTm + ", updtId="
            + updtId + ", updtTask=" + updtTask + ", updtCnt=" + updtCnt + ", updtApplctx=" + updtApplctx + "]";
   }

}
