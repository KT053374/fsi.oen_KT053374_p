package com.cerner.fsi.oen.plugin.connection.comchannel.contributor;

import com.cerner.fsi.oen.model.comchannel.ComChannelTypeAwareConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.MultiConnectionConnectionAdapterDescriptor;
import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapterDescriptor;

public interface ComChannelContributorConnectionAdapterDescriptor extends MultiConnectionConnectionAdapterDescriptor,
      PersistentConnectionAdapterDescriptor, ComChannelTypeAwareConnectionAdapterDescriptor
{
   String getChannelName();

   String getChannelType();

   int getQuota();
}
