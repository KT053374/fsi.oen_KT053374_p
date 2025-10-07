package com.cerner.fsi.oen.model.comchannel;

public interface ComChannelTypeAwareConnectionProperties extends ComChannelTypeAwareConnectionAdapterDescriptor
{
   void setChannelType(String channelType);
   
   void setChannelName(String channelName);
}
