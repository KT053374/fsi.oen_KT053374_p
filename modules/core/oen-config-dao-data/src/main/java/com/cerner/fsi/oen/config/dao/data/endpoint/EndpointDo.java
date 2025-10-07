package com.cerner.fsi.oen.config.dao.data.endpoint;

import java.io.Serializable;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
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
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.cerner.fsi.oen.config.dao.data.SubscribableDo;
import com.cerner.fsi.oen.config.dao.data.comchannel.EndpointComChannelRelationDo;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.subscription.SubscriptionSetDo;

@Entity(name = "Endpoint")
@Table(name = "si_oen_endpoint", uniqueConstraints = { @UniqueConstraint(columnNames = "endpoint_name") })
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "endpoint_type")
@NamedQueries({
      @NamedQuery(name = "findAllEndpoints", query = "select e from Endpoint e where e.id > 0"),
      @NamedQuery(name = "findAllEndpointsByContextName", query = "select e from Endpoint e where e.id > 0 and e.oenContext.name = :contextName "),
      @NamedQuery(name = "findEndpointByNameAndContext", query = "select e from Endpoint e where e.name = :name and e.oenContext.name = :context"),
      @NamedQuery(name = "findEndpointByName", query = "select e from Endpoint e where e.name = :name") })
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public abstract class EndpointDo implements Serializable, SubscribableDo
{
   private static final long serialVersionUID = -6183790513385527978L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_endpoint_id")
   private Long id;

   @Column(name = "endpoint_name")
   private String name;

   @Column(name = "description")
   private String description;

   @Column(name = "protocol_type")
   private String protocolType;

   @Column(name = "connection_type")
   private String connectionType;

   @Column(name = "dedicated_ind")
   private boolean dedicatedInd;

   @Column(name = "exclusionary_ind")
   private boolean exclusionaryInd;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Fetch(FetchMode.JOIN)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "endpoint_property_id")
   private PropertySetDo endpointProperties;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "connection_property_id")
   private PropertySetDo connectionProperties;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "protocol_property_id")
   private PropertySetDo protocolProperties;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "si_oen_subscription_id")
   private SubscriptionSetDo subscriptions;

   @OneToMany(mappedBy = "endpoint", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   // FIXME won't work when deleting individual endpoints without some kind of cascade
   // @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   private Set<EndpointComChannelRelationDo> comChannels;

   @ManyToOne(cascade = { CascadeType.REFRESH }, fetch = FetchType.EAGER, optional = false)
   @JoinColumn(name = "si_oen_context_id")
   private OenContextDo oenContext;

   public EndpointDo()
   {
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof EndpointDo)
      {
         EndpointDo that = (EndpointDo) obj;

         if (this.id != null && !this.id.equals(that.id))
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
      return 17 + name.hashCode();
   }

   public String toString()
   {
      return "EndpointDo[id=" + id + ", name=" + name + ", description=" + description + ", protocolType=" + protocolType
            + ", connectionType=" + connectionType + ", dedicatedInd=" + dedicatedInd + ", exclusionaryInd=" + exclusionaryInd
            + ", endpointProperties=" + endpointProperties + ", connectionProperties=" + connectionProperties
            + ", protocolProperties=" + protocolProperties + ", subscriptions=" + subscriptions + ", oenContext=" + oenContext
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

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public String getProtocolType()
   {
      return protocolType;
   }

   public void setProtocolType(String protocolType)
   {
      this.protocolType = protocolType;
   }

   public String getConnectionType()
   {
      return connectionType;
   }

   public void setConnectionType(String connectionType)
   {
      this.connectionType = connectionType;
   }

   public boolean isDedicatedInd()
   {
      return dedicatedInd;
   }

   public void setDedicatedInd(boolean dedicatedInd)
   {
      this.dedicatedInd = dedicatedInd;
   }

   public boolean isExclusionaryInd()
   {
      return exclusionaryInd;
   }

   public void setExclusionaryInd(boolean exclusionaryInd)
   {
      this.exclusionaryInd = exclusionaryInd;
   }

   public PropertySetDo getEndpointProperties()
   {
      return endpointProperties;
   }

   public void setEndpointProperties(PropertySetDo endpointProperties)
   {
      this.endpointProperties = endpointProperties;
   }

   public PropertySetDo getConnectionProperties()
   {
      return connectionProperties;
   }

   public void setConnectionProperties(PropertySetDo connectionProperties)
   {
      this.connectionProperties = connectionProperties;
   }

   public PropertySetDo getProtocolProperties()
   {
      return protocolProperties;
   }

   public void setProtocolProperties(PropertySetDo protocolProperties)
   {
      this.protocolProperties = protocolProperties;
   }

   public SubscriptionSetDo getSubscriptions()
   {
      return subscriptions;
   }

   public void setSubscriptions(SubscriptionSetDo subscriptions)
   {
      this.subscriptions = subscriptions;
   }

   public Set<EndpointComChannelRelationDo> getComChannels()
   {
      return comChannels;
   }

   public void setComChannels(Set<EndpointComChannelRelationDo> comChannels)
   {
      this.comChannels = comChannels;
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
