package com.cerner.fsi.oen.config.workpool;

import com.cerner.fsi.oen.config.ContextualConfig;
import com.cerner.fsi.oen.config.dao.data.workpool.WorkPoolDo;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.work.OenWorkPoolDescriptor;
import com.cerner.fsi.oen.schema.xml.bind.config.WorkPoolType;

/**
 * Configuration API for WorkPool domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface WorkPoolConfig extends ContextualConfig<OenWorkPoolDescriptor, WorkPoolDo, WorkPoolType>
{
   String NAME_BASE = "WorkPool";

   OenWorkPoolDescriptor create(String name, Integer corePoolSize, Integer maxPoolSize, Integer keepAliveSeconds,
         Integer queueCapacity, String contextName);

   OenWorkPoolDescriptor create(String name, Integer corePoolSize, Integer maxPoolSize, Integer keepAliveSeconds,
         Integer queueCapacity, OenContext oenContext);
}
