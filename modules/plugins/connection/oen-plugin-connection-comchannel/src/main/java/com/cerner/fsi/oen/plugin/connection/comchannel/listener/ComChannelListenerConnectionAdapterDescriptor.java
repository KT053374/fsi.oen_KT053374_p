package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import com.cerner.fsi.oen.model.comchannel.ComChannelListenerAliasAwareConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionAdapterDescriptor;
import com.cerner.fsi.oen.queue.connection.ManagedQueueListenerConnectionAdapterDescriptor;

public interface ComChannelListenerConnectionAdapterDescriptor extends MultiConnectionConnectionAdapterDescriptor,
      PersistentConnectionAdapterDescriptor, TransactionalConnectionAdapterDescriptor,
      ComChannelListenerAliasAwareConnectionAdapterDescriptor, ManagedQueueListenerConnectionAdapterDescriptor
{
   boolean isCompressionEnabled();

   int getCompressionChunkSize();

   int getCompressionLevel();
}
