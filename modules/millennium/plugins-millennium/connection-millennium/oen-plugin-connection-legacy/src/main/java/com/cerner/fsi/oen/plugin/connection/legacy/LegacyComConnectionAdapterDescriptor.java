package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapterDescriptor;

public interface LegacyComConnectionAdapterDescriptor extends PersistentConnectionAdapterDescriptor
{
   String getListenerAlias();
}
