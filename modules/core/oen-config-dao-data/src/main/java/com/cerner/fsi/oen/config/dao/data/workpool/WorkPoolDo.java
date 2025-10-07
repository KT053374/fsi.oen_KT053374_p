package com.cerner.fsi.oen.config.dao.data.workpool;

import java.io.Serializable;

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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.config.dao.data.OenContextualDo;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;

@Entity(name = "WorkPool")
@Table(name = "si_oen_work_pool", uniqueConstraints = { @UniqueConstraint(columnNames = { "work_pool_name", "si_oen_context_id" }) })
@NamedQueries( {
      @NamedQuery(name = "findAllWorkPools", query = "select w from WorkPool w where w.id > 0"),
      @NamedQuery(name = "findAllWorkPoolsByContextName", query = "select w from WorkPool w where w.id > 0 and w.oenContext.name = :contextName"),
      @NamedQuery(name = "findWorkPoolByNameAndContext", query = "select w from WorkPool w where w.name = :name and w.oenContext.name = :context") })
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class WorkPoolDo implements Serializable, NameableDo, OenContextualDo
{
   private static final long serialVersionUID = -3760396467092590829L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_work_pool_id")
   private Long id;

   @Column(name = "work_pool_name")
   private String name;

   @Column(name = "core_pool_size")
   private Integer corePoolSize;

   @Column(name = "max_pool_size")
   private Integer maxPoolSize;

   @Column(name = "keep_alive_seconds")
   private Integer keepAliveSeconds;

   @Column(name = "queue_capacity")
   private Integer queueCapacity;

   @ManyToOne(optional = true, cascade = { CascadeType.REFRESH }, fetch = FetchType.EAGER)
   @Fetch(FetchMode.JOIN)
   @JoinColumn(name = "si_oen_context_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private OenContextDo oenContext;

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof WorkPoolDo)
      {
         WorkPoolDo that = (WorkPoolDo) obj;

         if (this.id != null && that.id != null && !this.id.equals(that.id))
         {
            return false;
         }

         if (this.name.equals(that.name) && this.oenContext.getName().equals(that.oenContext.getName()))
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
      return name;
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

   public Integer getCorePoolSize()
   {
      return corePoolSize;
   }

   public void setCorePoolSize(Integer corePoolSize)
   {
      this.corePoolSize = corePoolSize;
   }

   public Integer getMaxPoolSize()
   {
      return maxPoolSize;
   }

   public void setMaxPoolSize(Integer maxPoolSize)
   {
      this.maxPoolSize = maxPoolSize;
   }

   public Integer getKeepAliveSeconds()
   {
      return keepAliveSeconds;
   }

   public void setKeepAliveSeconds(Integer keepAliveSeconds)
   {
      this.keepAliveSeconds = keepAliveSeconds;
   }

   public Integer getQueueCapacity()
   {
      return queueCapacity;
   }

   public void setQueueCapacity(Integer queueCapacity)
   {
      this.queueCapacity = queueCapacity;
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
      return oenContext != null ? oenContext.getName() : null;
   }
}
