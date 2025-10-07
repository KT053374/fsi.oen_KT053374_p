package com.cerner.fsi.oen.model;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public interface EndpointLevelObject extends Nameable
{
   Endpoint getEndpoint();
}
