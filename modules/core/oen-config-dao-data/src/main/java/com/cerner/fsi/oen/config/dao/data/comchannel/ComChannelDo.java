package com.cerner.fsi.oen.config.dao.data.comchannel;

import java.io.Serializable;
import java.util.Set;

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
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;

import com.cerner.fsi.oen.config.dao.data.SubscribableDo;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;

@Entity(name = "ComChannel")
@Table(name = "si_oen_comchannel", uniqueConstraints = { @UniqueConstraint(columnNames = "comchannel_name") })
@NamedQueries({
      @NamedQuery(name = "findAllComChannels", query = "select c from ComChannel c where c.id > 0"),
      @NamedQuery(name = "findAllComChannelsByContextName", query = "select c from ComChannel c where c.id > 0 and c.oenContext.name = :contextName"),
      @NamedQuery(name = "findComChannelByNameAndContext", query = "select c from ComChannel c where c.name = :name and c.oenContext.name = :context"),
      @NamedQuery(name = "findComChannelByName", query = "select c from ComChannel c where c.name = :name") })
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class ComChannelDo implements Serializable, SubscribableDo
{
   private static final long serialVersionUID = 7006816919088118102L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_comchannel_id")
   private Long id;

   @Column(name = "comchannel_name")
   private String name;

   @Column(name = "comchannel_type")
   private String type;

   @Column(name = "description")
   private String description;

   @Column(name = "autostart_ind")
   private Boolean autostartInd;

   @Column(name = "router_type")
   private String routerType;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "router_property_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private PropertySetDo routerProperties;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "comchannel_property_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private PropertySetDo comChannelProperties;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "si_oen_subscription_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private SubscriptionSetDo subscriptions;

   @OneToMany(mappedBy = "comChannel", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   private Set<EndpointComChannelRelationDo> endpoints;

   @ManyToOne(cascade = { CascadeType.REFRESH }, fetch = FetchType.EAGER, optional = false)
   @JoinColumn(name = "si_oen_context_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private OenContextDo oenContext;

   public ComChannelDo()
   {
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof ComChannelDo)
      {
         ComChannelDo that = (ComChannelDo) obj;

         if (this.id != null && that.id != null && !this.id.equals(that.id))
         {
            return false;
         }

         if (this.name.equals(that.name))
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return name.hashCode();
   }

   public String toString()
   {
      return "ComChannelDo[id=" + id + ", name=" + name + ", type=" + type + ", description=" + description + ", autostartInd="
            + autostartInd + ", routerType=" + routerType + ", routerProperties=" + routerProperties + ", comChannelProperties="
            + comChannelProperties + ", subscriptions=" + subscriptions + ", endpoints=" + endpoints + ", oenContext=" + oenContext
            + "]";
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public String getType()
   {
      return type;
   }

   public void setType(String type)
   {
      this.type = type;
   }

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public Boolean isAutostartInd()
   {
      return autostartInd;
   }

   public void setAutostartInd(Boolean autostartInd)
   {
      this.autostartInd = autostartInd;
   }

   public SubscriptionSetDo getSubscriptions()
   {
      return subscriptions;
   }

   public void setSubscriptions(SubscriptionSetDo subscriptions)
   {
      this.subscriptions = subscriptions;
   }

   public Set<EndpointComChannelRelationDo> getEndpoints()
   {
      return endpoints;
   }

   public void setEndpoints(Set<EndpointComChannelRelationDo> endpoints)
   {
      this.endpoints = endpoints;
   }

   public String getRouterType()
   {
      return routerType;
   }

   public void setRouterType(String routerType)
   {
      this.routerType = routerType;
   }

   public PropertySetDo getRouterProperties()
   {
      return routerProperties;
   }

   public void setRouterProperties(PropertySetDo routerProperties)
   {
      this.routerProperties = routerProperties;
   }

   public PropertySetDo getComChannelProperties()
   {
      return comChannelProperties;
   }

   public void setComChannelProperties(PropertySetDo comChannelProperties)
   {
      this.comChannelProperties = comChannelProperties;
   }

   public OenContextDo getOenContext()
   {
      return oenContext;
   }

   public void setOenContext(OenContextDo oenContext)
   {
      this.oenContext = oenContext;
   }

   public String getOenContextName()
   {
      return oenContext.getName();
   }

}
