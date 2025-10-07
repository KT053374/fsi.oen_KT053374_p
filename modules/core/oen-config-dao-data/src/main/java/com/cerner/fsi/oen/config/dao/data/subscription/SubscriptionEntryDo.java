package com.cerner.fsi.oen.config.dao.data.subscription;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;

@Entity(name = "SubscriptionEntry")
@DiscriminatorValue("entry")
@BatchSize(size = 1000)
public class SubscriptionEntryDo extends SubscriptionDo
{
   private static final long serialVersionUID = 488371047083838134L;

   @Column(name = "event_type")
   private String eventType;

   @Column(name = "broadcast_enabled_ind")
   private boolean broadcastEnabled;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "subscription_property_id")
   private PropertySetDo subscriptionProperties;

   @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @OrderBy("sequence ASC")
   private List<SubscriptionStepRelationDo> steps;

   @ManyToOne(cascade = { CascadeType.REFRESH }, fetch = FetchType.LAZY)
   @JoinColumn(name = "subscription_set_id")
   private SubscriptionSetDo subscriptionSet;

   public SubscriptionEntryDo()
   {
   }

   public SubscriptionEntryDo(String eventType, boolean broadcastEnabled)
   {
      this.eventType = eventType;
      this.broadcastEnabled = broadcastEnabled;
   }

   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof SubscriptionEntryDo)
         {
            SubscriptionEntryDo that = (SubscriptionEntryDo) obj;

            if (this.eventType.equals(that.eventType)
                  && ((this.subscriptionProperties == null && that.subscriptionProperties == null) || (this.subscriptionProperties != null && this.subscriptionProperties.equals(that.subscriptionProperties))))
            {
               return true;
            }
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + eventType.hashCode();
   }

   public String getEventType()
   {
      return eventType;
   }

   public void setEventType(String eventType)
   {
      this.eventType = eventType;
   }

   public boolean isBroadcastEnabled()
   {
      return broadcastEnabled;
   }

   public void setBroadcastEnabled(boolean broadcastEnabled)
   {
      this.broadcastEnabled = broadcastEnabled;
   }

   public PropertySetDo getSubscriptionProperties()
   {
      return subscriptionProperties;
   }

   public void setSubscriptionProperties(PropertySetDo subscriptionProperties)
   {
      this.subscriptionProperties = subscriptionProperties;
   }

   public List<SubscriptionStepRelationDo> getSteps()
   {
      return steps;
   }

   public void setSteps(List<SubscriptionStepRelationDo> steps)
   {
      this.steps = steps;
   }

   public SubscriptionSetDo getSubscriptionSet()
   {
      return subscriptionSet;
   }

   public void setSubscriptionSet(SubscriptionSetDo subscriptionSet)
   {
      this.subscriptionSet = subscriptionSet;
   }

   public String toString()
   {
      return "SubscriptionEntryDo[id=" + id + ", eventType=" + eventType + ", broadcastEnabled=" + broadcastEnabled
            + ", subscriptionProperties=" + subscriptionProperties + ", steps=" + steps + "]";
   }

}
