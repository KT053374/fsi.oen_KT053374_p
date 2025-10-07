package com.cerner.fsi.oen.config.endpoint;

import java.util.Map;

import com.cerner.fsi.oen.config.ContextualConfig;
import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType;

/**
 * Configuration API for Endpoint domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface EndpointConfig extends ContextualConfig<Endpoint, EndpointDo, EndpointType>
{
   public static final String NAME_BASE = "Endpoint";

   Endpoint create(String name, Class<? extends Protocol> protocolClass, Map<String, String> protocolProperties,
         Class<? extends ConnectionAdapter<?>> connectionAdapterClass, Map<String, String> connectionProperties, boolean isSource,
         boolean isDestination, Map<String, String> endpointProperties, String contextName);

   Endpoint create(String name, Class<? extends Protocol> protocolClass, Map<String, String> protocolProperties,
         Class<? extends ConnectionAdapter<?>> connectionAdapterClass, Map<String, String> connectionProperties, boolean isSource,
         boolean isDestination, Map<String, String> endpointProperties, OenContext oenContext);
}
