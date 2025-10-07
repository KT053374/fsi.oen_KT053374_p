package com.cerner.fsi.oen.controller.proxy;

import java.io.IOException;

public interface ProxyComserverMBean extends ProxyMbean
{
   public void loadMemory() throws IOException;

   public void startServices() throws IOException;

   public void stopServices() throws IOException;

   public int getState() throws IOException;

   public boolean isOnline();

   public String getName();

}