package com.cerner.fsi.oen.config.context;

import com.cerner.fsi.oen.config.NameableConfig;
import com.cerner.fsi.oen.config.NameableRegistry;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.schema.xml.bind.config.ContextType;

/**
 * Configuration API for OenContext domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface OenContextConfig extends NameableConfig<OenContext, OenContextDo, ContextType>,
      NameableRegistry<OenContext, OenContextDo, ContextType>
{
   String NAME_BASE = "Comserver";

   OenContext create(String name);

   OenContext create(String name, String serviceUrl, String resourceGroup, String launchParameters);
}
