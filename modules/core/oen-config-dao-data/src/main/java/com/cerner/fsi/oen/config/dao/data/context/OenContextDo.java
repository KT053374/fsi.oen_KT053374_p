package com.cerner.fsi.oen.config.dao.data.context;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.config.dao.data.OenContextualDo;

@Entity(name = "OenContext")
@Table(name = "si_oen_context", uniqueConstraints = { @UniqueConstraint(columnNames = "context_name") })
@NamedQueries({ @NamedQuery(name = "findAllOenContexts", query = "select c from OenContext c where c.id > 0"),
      @NamedQuery(name = "findOenContextByName", query = "select c from OenContext c where c.id > 0 and c.name = :name") })
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class OenContextDo implements Serializable, NameableDo, OenContextualDo
{
   private static final long serialVersionUID = 7006816919088118102L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_context_id")
   private Long id;

   @Column(name = "context_name")
   private String name;

   @Column(name = "resource_group")
   private String resourceGroup;

   @Column(name = "description")
   private String description;

   @Column(name = "service_url")
   private String serviceUrl;

   @Column(name = "additional_params")
   private String launchParameters;
   
   @Column(name = "launch_entry")
   private String launchEntry;

   @Column(name = "launch_entry_type")
   private String launchEntryType;
   
   @Column(name = "current_node")
   private String currentNode;
   
   @Column(name = "failover_launch_entry")
   private String failoverLaunchEntry;

   public OenContextDo()
   {
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof OenContextDo)
      {
         OenContextDo that = (OenContextDo) obj;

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
      return "OenContextDo[id=" + id + ", name=" + name + ", resourceGroup=" + resourceGroup + ", description=" + description
            + ", serviceUrl=" + serviceUrl + ", launchParameters=" + launchParameters + "]";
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

   public String getResourceGroup()
   {
      return resourceGroup;
   }

   public void setResourceGroup(String resourceGroup)
   {
      this.resourceGroup = resourceGroup;
   }

   public String getLaunchParameters()
   {
      return launchParameters;
   }

   public void setLaunchParameters(String launchParameters)
   {
      this.launchParameters = launchParameters;
   }

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public String getOenContextName()
   {
      return name;
   }

   public String getServiceUrl()
   {
      return serviceUrl;
   }

   public void setServiceUrl(String serviceUrl)
   {
      this.serviceUrl = serviceUrl;
   }

   public String getLaunchEntry()
   {
      return launchEntry;
   }

   public void setLaunchEntry(String launchEntry)
   {
      this.launchEntry = launchEntry;
   }

   public String getLaunchEntryType()
   {
      return launchEntryType;
   }

   public void setLaunchEntryType(String launchEntryType)
   {
      this.launchEntryType = launchEntryType;
   }

   public String getCurrentNode()
   {
      return currentNode;
   }

   public void setCurrentNode(String currentNode)
   {
      this.currentNode = currentNode;
   }

   public String getFailoverLaunchEntry()
   {
      return failoverLaunchEntry;
   }

   public void setFailoverLaunchEntry(String failoverLaunchEntry)
   {
      this.failoverLaunchEntry = failoverLaunchEntry;
   }
}
