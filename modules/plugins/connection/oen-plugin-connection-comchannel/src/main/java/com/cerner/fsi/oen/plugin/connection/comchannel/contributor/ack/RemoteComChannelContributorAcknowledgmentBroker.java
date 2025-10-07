/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack;

import java.io.IOException;
import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface RemoteComChannelContributorAcknowledgmentBroker extends Remote
{
   boolean send(String correlationId, Map<String, Serializable> headers, Serializable payload) throws RemoteException;

   boolean abort(String correlationId) throws RemoteException;

   void abortAll() throws RemoteException;

   public interface ListenerAcknowledgment extends Serializable
   {
      Map<String, Serializable> getHeaders();

      Serializable getPayload();

      byte[] getPayloadBytes() throws IOException;

      boolean isCompleted();

      boolean isAborted();
   }
}
