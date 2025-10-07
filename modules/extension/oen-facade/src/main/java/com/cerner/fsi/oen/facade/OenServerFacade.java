package com.cerner.fsi.oen.facade;

public interface OenServerFacade
{
   ServerFacadeDefinition getServerDefinition();

   void onChannelOpen();

   void onChannelClose();

}
