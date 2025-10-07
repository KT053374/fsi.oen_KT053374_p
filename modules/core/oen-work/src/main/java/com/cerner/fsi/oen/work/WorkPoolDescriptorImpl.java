package com.cerner.fsi.oen.work;

import java.io.Serializable;
import java.util.Map;

import com.cerner.fsi.oen.common.state.IsModified;
import com.cerner.fsi.oen.common.state.SetIdentity;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;

public class WorkPoolDescriptorImpl implements Serializable, WorkPoolDescriptor, IsModified, SetIdentity
{
   private static final long serialVersionUID = -4399726301706240027L;

   private String name;

   private Long id;

   private Integer corePoolSize;

   private Integer keepAliveSeconds;

   private Integer maxPoolSize;

   private Integer queueCapacity;

   private boolean restricted;

   private boolean modified;

   public WorkPoolDescriptorImpl()
   {
   }

   public WorkPoolDescriptorImpl(String name)
   {
      this.name = name;
   }

   @Override
   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   @Override
   public Integer getCorePoolSize()
   {
      return corePoolSize;
   }

   public void setCorePoolSize(Integer corePoolSize)
   {
      this.corePoolSize = corePoolSize;
   }

   @Override
   public Integer getKeepAliveSeconds()
   {
      return keepAliveSeconds;
   }

   public void setKeepAliveSeconds(Integer keepAliveSeconds)
   {
      this.keepAliveSeconds = keepAliveSeconds;
   }

   @Override
   public Integer getMaxPoolSize()
   {
      return maxPoolSize;
   }

   public void setMaxPoolSize(Integer maxPoolSize)
   {
      this.maxPoolSize = maxPoolSize;
   }

   @Override
   public Integer getQueueCapacity()
   {
      return queueCapacity;
   }

   public void setQueueCapacity(Integer queueCapacity)
   {
      this.queueCapacity = queueCapacity;
   }

   @Override
   public boolean isRestricted()
   {
      return restricted;
   }

   public void setRestricted(boolean restricted)
   {
      this.restricted = restricted;
   }

   @Override
   public Long getId()
   {
      return id;
   }

   @Override
   public void setId(Long id)
   {
      this.id = id;
   }

   @Override
   public boolean isModified()
   {
      return modified;
   }

   @Override
   public void setModified(boolean modified)
   {
      this.modified = modified;
   }

   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public String toString()
   {
      return "WorkPoolDescriptor [name=" + name + ", id=" + id + ", corePoolSize=" + corePoolSize + ", keepAliveSeconds="
            + keepAliveSeconds + ", maxPoolSize=" + maxPoolSize + ", queueCapacity=" + queueCapacity + ", restricted=" + restricted
            + ", modified=" + modified + "]";
   }

}
