package com.cerner.fsi.oen.config.dao.data.subscription;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.BatchSize;

@Entity(name = "Subscription")
@Table(name = "si_oen_subscription")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "subscription_type")
@BatchSize(size = 1000)
public abstract class SubscriptionDo implements Serializable
{
   private static final long serialVersionUID = 771543910942341296L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_subscription_id")
   protected Long id;

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof SubscriptionDo)
      {
         SubscriptionDo that = (SubscriptionDo) obj;

         if (this.id != null && that.id != null && !this.id.equals(that.id))
         {
            return false;
         }

         return true;
      }

      return false;
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

}
