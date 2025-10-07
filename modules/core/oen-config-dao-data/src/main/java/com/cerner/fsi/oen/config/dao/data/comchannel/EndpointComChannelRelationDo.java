package com.cerner.fsi.oen.config.dao.data.comchannel;

import java.io.Serializable;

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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;

@Entity(name = "ComChannelEndpointRelation")
@Table(name = "si_oen_chann_endpoint_r")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "relation_type")
public abstract class EndpointComChannelRelationDo implements Serializable
{
   private static final long serialVersionUID = 2823870452867541709L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_chann_endpoint_r_id")
   private Long id;

   @ManyToOne(cascade = { CascadeType.PERSIST, CascadeType.REFRESH }, fetch = FetchType.EAGER)
   @JoinColumn(name = "si_oen_comchannel_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private ComChannelDo comChannel;

   @ManyToOne(cascade = { CascadeType.PERSIST, CascadeType.REFRESH }, fetch = FetchType.EAGER)
   @JoinColumn(name = "si_oen_endpoint_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private EndpointDo endpoint;

   public EndpointComChannelRelationDo()
   {
   }

   public EndpointComChannelRelationDo(ComChannelDo comChannel, EndpointDo endpoint)
   {
      this.comChannel = comChannel;
      this.endpoint = endpoint;
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof EndpointComChannelRelationDo)
      {
         EndpointComChannelRelationDo that = (EndpointComChannelRelationDo) obj;

         if (this.id != null && that.id != null && !this.id.equals(that.id))
         {
            return false;
         }

         if (this.comChannel.getName().equals(that.comChannel.getName()) && this.endpoint.getName().equals(that.endpoint.getName()))
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + (comChannel != null ? comChannel.hashCode() : 0);
   }

   public String toString()
   {
      return "EndpointComChannelRelationDo[id=" + id + ", comChannel=" + (comChannel != null ? comChannel.getName() : null)
            + ", endpoint=" + (endpoint != null ? endpoint.getName() : null) + "]";
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   public EndpointDo getEndpoint()
   {
      return endpoint;
   }

   public void setEndpoint(EndpointDo endpoint)
   {
      this.endpoint = endpoint;
   }

   public ComChannelDo getComChannel()
   {
      return comChannel;
   }

   public void setComChannel(ComChannelDo comChannel)
   {
      this.comChannel = comChannel;
   }
}
