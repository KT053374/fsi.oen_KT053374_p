package com.cerner.fsi.oen.comserver.jmx;

import java.io.IOException;

public interface ComserverMBean extends OenContextMBean
{
   public enum ComserverState
   {
      STOPPED,
      LOADING,
      LOADED,
      STARTING,
      STARTED,
      STOPPING
   }
   
   void loadMemory() throws IOException;

   void startServices() throws IOException;

   void stopServices() throws IOException;

   void clearMemory() throws IOException;

   int getState() throws IOException;

   boolean isError() throws IOException;

   boolean isRemotingEnabled() throws IOException;;

   boolean isOnline() throws IOException;

   String getNodeName() throws IOException;

   int getRemotePort() throws IOException;
}
