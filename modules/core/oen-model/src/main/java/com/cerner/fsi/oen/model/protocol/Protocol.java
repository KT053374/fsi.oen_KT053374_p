package com.cerner.fsi.oen.model.protocol;

import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.plugin.OenPluginProperties;
import com.cerner.fsi.oen.plugin.OenPluginType;

public interface Protocol extends OenPluginType, OenPluginProperties, TransportProtocolLayer, ApplicationProtocolLayer, Cloneable
{
   boolean isPayloadWellDefined() throws UnsupportedEncodingException;

   Protocol clone();

   Class<? extends Protocol> getType();
}
