package com.cerner.fsi.oen.config.dao.data.subscription;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity(name = "SubscriptionSet")
@DiscriminatorValue("set")
@BatchSize(size = 1000)
public class SubscriptionSetDo extends SubscriptionDo
{
   private static final long serialVersionUID = 5106709870564672216L;

   @OneToMany(mappedBy = "subscriptionSet", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @BatchSize(size = 1000)
   private Set<SubscriptionEntryDo> subscriptions;

   public SubscriptionSetDo()
   {
   }

   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof SubscriptionSetDo)
         {
            SubscriptionSetDo that = (SubscriptionSetDo) obj;

            if (((this.subscriptions == null || this.subscriptions.size() == 0) && (that.subscriptions == null || that.subscriptions.size() == 0))
                  || (this.subscriptions != null && this.subscriptions.equals(that.subscriptions)))
            {
               return true;
            }
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + (subscriptions != null ? subscriptions.hashCode() : 0);
   }

   public Set<SubscriptionEntryDo> getSubscriptions()
   {
      return subscriptions;
   }

   public void setSubscriptions(Set<SubscriptionEntryDo> subscriptions)
   {
      this.subscriptions = subscriptions;
   }

   public String toString()
   {
      return "SubscriptionSetDo[id=" + id + ", subscriptions=" + subscriptions + "]";
   }

}
