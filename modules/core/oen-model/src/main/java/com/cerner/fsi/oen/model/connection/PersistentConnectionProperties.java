package com.cerner.fsi.oen.model.connection;

public interface PersistentConnectionProperties extends ConnectionProperties, PersistentConnectionAdapterDescriptor
{
   boolean DEFAULT_PERSISTENT_ENABLED = true;

   void setPersistentEnabled(boolean persistentEnabled);
}
