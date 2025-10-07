
package com.cerner.fsi.oen.model.comchannel;

import java.util.Set;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;

public interface ComChannelReference extends Nameable, OenContextual
{
   Set<? extends EndpointReference> getSourceEndpoints();

   Set<? extends EndpointReference> getDestinationEndpoints();
}
