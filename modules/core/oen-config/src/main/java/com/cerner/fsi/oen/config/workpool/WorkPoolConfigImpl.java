package com.cerner.fsi.oen.config.workpool;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.BaseContextualConfig;
import com.cerner.fsi.oen.config.dao.ContextualNameableDao;
import com.cerner.fsi.oen.config.dao.data.workpool.WorkPoolDo;
import com.cerner.fsi.oen.config.dao.workpool.WorkPoolDao;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptorImpl;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.config.WorkPoolType;

/**
 * Configuration API for WorkPool domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class WorkPoolConfigImpl extends BaseContextualConfig<OenWorkPoolDescriptor, WorkPoolDo, WorkPoolType> implements
      WorkPoolConfig
{
   public static final String NAME_BASE = "WorkPool";

   private volatile WorkPoolDao workPoolDao;

   public WorkPoolConfigImpl()
   {
   }

   @Override
   protected String getConfigType()
   {
      return OenConfigI18n.get("oen.config.nameable.type_work_pool");
   }

   @Override
   protected WorkPoolRegistry initRegistry(OenContext oenContext)
   {
      return new WorkPoolRegistry(this, oenContext);
   }

   @Override
   protected String deriveNameBase(Nameable... nameComponents)
   {
      return NAME_BASE;
   }

   @Override
   public OenWorkPoolDescriptor create(String name, Integer corePoolSize, Integer maxPoolSize, Integer keepAliveSeconds,
         Integer queueCapacity, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return create(name, corePoolSize, maxPoolSize, keepAliveSeconds, queueCapacity, oenContext);
   }

   @Override
   public OenWorkPoolDescriptor create(String name, Integer corePoolSize, Integer maxPoolSize, Integer keepAliveSeconds,
         Integer queueCapacity, OenContext oenContext)
   {
      final OenWorkPoolDescriptorImpl workPoolDescriptor = new OenWorkPoolDescriptorImpl();

      if (name != null)
      {
         workPoolDescriptor.setRestricted(OenWorkManager.isRestrictedWorkPool(name));
      }

      workPoolDescriptor.setName(name);
      workPoolDescriptor.setOenContext(oenContext);
      workPoolDescriptor.setCorePoolSize(corePoolSize);
      workPoolDescriptor.setMaxPoolSize(maxPoolSize);
      workPoolDescriptor.setKeepAliveSeconds(keepAliveSeconds);
      workPoolDescriptor.setQueueCapacity(queueCapacity);

      return workPoolDescriptor;
   }

   @Override
   protected OenWorkPoolDescriptor loadOrCreate(WorkPoolDo workPoolDo)
   {
      final String name = workPoolDo.getName();
      final String contextName = workPoolDo.getOenContextName();

      final OenWorkPoolDescriptorImpl baseWorkPoolDescriptor = (OenWorkPoolDescriptorImpl) create(name,
            workPoolDo.getCorePoolSize(), workPoolDo.getMaxPoolSize(), workPoolDo.getKeepAliveSeconds(),
            workPoolDo.getQueueCapacity(), contextName);

      if (baseWorkPoolDescriptor.getId() == null)
      {
         baseWorkPoolDescriptor.setId(workPoolDo.getId());
      }

      return baseWorkPoolDescriptor;
   }

   @Override
   public OenWorkPoolDescriptor create(WorkPoolType workPoolType, String contextName)
   {
      OenContext oenContext = oenContextConfig.get(contextName);
      if (oenContext == null)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.context.err.not_found", contextName));
      }

      return create(workPoolType, oenContext);
   }

   @Override
   public OenWorkPoolDescriptor create(WorkPoolType workPoolType, OenContext oenContext)
   {
      final String name = workPoolType.getName();
      final String contextName = oenContext.getName();
      final OenWorkPoolDescriptor workPoolDescriptor = create(name, workPoolType.getCorePoolSize(), workPoolType.getMaxPoolSize(),
            workPoolType.getKeepAliveSeconds(), workPoolType.getQueueCapacity(), contextName);

      return workPoolDescriptor;
   }

   @Override
   public WorkPoolDo toDataObject(OenWorkPoolDescriptor workPoolDescriptor)
   {
      final WorkPoolDo workPoolDo;

      final Long id = workPoolDescriptor.getId();
      if (id == null)
      {
         workPoolDo = new WorkPoolDo();
      }
      else
      {
         if (!isDataAccessEnabled())
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.data_access_disabled", getConfigType()));
         }

         workPoolDo = workPoolDao.findById(id);

         if (workPoolDo == null)
         {
            return null;
         }
      }

      workPoolDo.setName(workPoolDescriptor.getName());
      workPoolDo.setOenContext(oenContextConfig.toDataObject(workPoolDescriptor.getOenContext()));
      workPoolDo.setCorePoolSize(workPoolDescriptor.getCorePoolSize());
      workPoolDo.setMaxPoolSize(workPoolDescriptor.getMaxPoolSize());
      workPoolDo.setKeepAliveSeconds(workPoolDescriptor.getKeepAliveSeconds());
      workPoolDo.setQueueCapacity(workPoolDescriptor.getQueueCapacity());

      return workPoolDo;
   }

   @Override
   public WorkPoolType toXmlObject(OenWorkPoolDescriptor workPoolDescriptor, final ObjectFactory factory)
   {
      final WorkPoolType workPoolType = factory.createWorkPoolType();

      workPoolType.setName(workPoolDescriptor.getName());
      workPoolType.setCorePoolSize(workPoolDescriptor.getCorePoolSize());
      workPoolType.setMaxPoolSize(workPoolDescriptor.getMaxPoolSize());
      workPoolType.setKeepAliveSeconds(workPoolDescriptor.getKeepAliveSeconds());
      workPoolType.setQueueCapacity(workPoolDescriptor.getQueueCapacity());

      return workPoolType;
   }

   @Override
   public WorkPoolRegistry get(String contextName)
   {
      return (WorkPoolRegistry) super.get(contextName);
   }

   @Override
   protected ContextualNameableDao<WorkPoolDo> getNameableDao()
   {
      return workPoolDao;
   }

   public void setWorkPoolDao(WorkPoolDao workPoolDao)
   {
      this.workPoolDao = workPoolDao;
   }

   public static final class WorkPoolRegistry extends BaseContextualRegistry<OenWorkPoolDescriptor, WorkPoolDo, WorkPoolType>
   {
      private WorkPoolRegistry(WorkPoolConfigImpl workPoolConfig, OenContext oenContext)
      {
         super(workPoolConfig, oenContext);
      }

      @Override
      public void registerNew(OenWorkPoolDescriptor nameable)
      {
         super.registerNew(nameable);
      }
   }
}
