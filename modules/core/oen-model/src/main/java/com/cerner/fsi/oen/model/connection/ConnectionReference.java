package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.context.OenContextual;

public interface ConnectionReference extends Nameable, OenContextual, EndpointLevelObject
{
   int INT_VALUE_UNDEFINED = -1;
}
