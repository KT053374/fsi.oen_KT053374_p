package com.cerner.fsi.oen.model.endpoint;

import java.util.Set;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannelReference;
import com.cerner.fsi.oen.model.context.OenContextual;

public interface EndpointReference extends Nameable, OenContextual
{
   /**
    * Get a set of all {@link ComChannelReference}s that are registered to this endpoint.
    * 
    * @return {@link Set} of registered channels
    */
   Set<? extends ComChannelReference> getRegisteredComChannels();

   /**
    * Determine if the endpoint is a source endpoint.
    * 
    * @return true if the endpoint is a source endpoint.
    */
   boolean isSource();

   /**
    * Determine if the endpoint is a destination endpoint.
    * 
    * @return true if the endpoint is a destination endpoint.
    */
   boolean isDestination();

   /**
    * Determine if the endpoint is dedicated.
    * 
    * @return whether the endpoint is dedicated
    */
   boolean isDedicated();

   /**
    * Determine if the endpoint is exclusionary.
    * 
    * @return whether the endpoint is exclusionary
    */
   boolean isExclusionary();
}
