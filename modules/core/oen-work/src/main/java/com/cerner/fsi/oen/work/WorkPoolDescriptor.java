package com.cerner.fsi.oen.work;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.Nameable;

public interface WorkPoolDescriptor extends Nameable, Identifiable, DescribedProperties
{
   Integer getCorePoolSize();

   Integer getMaxPoolSize();

   Integer getKeepAliveSeconds();

   Integer getQueueCapacity();

   boolean isRestricted();
}
