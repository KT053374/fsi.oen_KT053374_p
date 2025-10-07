package com.cerner.fsi.oen.config.dao.data.subscription;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.cerner.fsi.oen.config.dao.data.step.StepDo;
import com.cerner.fsi.oen.config.dao.data.workpool.WorkPoolDo;

@Entity(name = "SubscriptionStepRelation")
@Table(name = "si_oen_subscription_step_r")
@BatchSize(size = 100)
public class SubscriptionStepRelationDo
{
   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_subscription_step_r_id")
   private Long id;

   @ManyToOne(cascade = { CascadeType.REFRESH }, fetch = FetchType.LAZY)
   @JoinColumn(name = "si_oen_subscription_id")
   private SubscriptionEntryDo subscription;

   @ManyToOne(cascade = { CascadeType.REFRESH }, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @JoinColumn(name = "si_oen_step_id")
   private StepDo step;

   @Column(name = "step_sequence")
   private Integer sequence;

   @ManyToOne(optional = true, cascade = { CascadeType.REFRESH }, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @JoinColumn(name = "si_oen_work_pool_id")
   private WorkPoolDo workPool;

   public SubscriptionStepRelationDo()
   {
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof SubscriptionStepRelationDo)
      {
         SubscriptionStepRelationDo that = (SubscriptionStepRelationDo) obj;

         if (this.id != null && that.id != null && !this.id.equals(that.id))
         {
            return false;
         }

         if (this.step.getName().equals(that.step.getName())
               && ((this.sequence == null && that.sequence == null) || (this.sequence != null && this.sequence.equals(that.sequence)))
               && ((this.workPool == null && that.workPool == null) || (this.workPool != null && this.workPool.getName().equals(
                     that.workPool.getName()))))
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + step.hashCode() + sequence.hashCode();
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   public SubscriptionEntryDo getSubscription()
   {
      return subscription;
   }

   public void setSubscription(SubscriptionEntryDo subscription)
   {
      this.subscription = subscription;
   }

   public StepDo getStep()
   {
      return step;
   }

   public void setStep(StepDo step)
   {
      this.step = step;
   }

   public Integer getSequence()
   {
      return sequence;
   }

   public void setSequence(Integer sequence)
   {
      this.sequence = sequence;
   }

   public WorkPoolDo getWorkPool()
   {
      return workPool;
   }

   public void setWorkPool(WorkPoolDo workPool)
   {
      this.workPool = workPool;
   }

   public String toString()
   {
      return "SubscriptionStepRelationDo[id=" + id + ", subscription="
            + (subscription != null ? subscription.getEventType() : null) + ", step=" + (step != null ? step.getName() : null)
            + ", sequence=" + sequence + ", workPool=" + (workPool != null ? workPool.getName() : null) + "]";
   }
}
