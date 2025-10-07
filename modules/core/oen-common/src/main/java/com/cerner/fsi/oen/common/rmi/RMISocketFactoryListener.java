package com.cerner.fsi.oen.common.rmi;

import java.net.ServerSocket;
import java.rmi.server.RMISocketFactory;
import java.util.EventListener;

/**
 * Listens to RMI socket factory events caused by the any RMI socket factories based on
 * {@link CustomizableRMISocketFactory}.
 * 
 * @author [System Integration]
 */
public abstract class RMISocketFactoryListener implements EventListener
{
   public void notifyServerSocketBindSuccess(RMISocketFactory socketFactory, int port, ServerSocket serverSocket)
   {
   }
}
