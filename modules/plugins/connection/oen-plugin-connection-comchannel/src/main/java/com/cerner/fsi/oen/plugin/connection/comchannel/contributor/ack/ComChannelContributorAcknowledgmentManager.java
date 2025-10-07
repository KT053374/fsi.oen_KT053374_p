/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ack;

import java.rmi.RemoteException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.remote.RemoteObjectKey;
import com.cerner.fsi.oen.remote.RemotingManager;

public class ComChannelContributorAcknowledgmentManager
{
   private final RemotingManager remotingManager;

   private final String listenerAlias;

   private final Collection<String> contributorNames;

   private final Map<String, ComChannelContributorAcknowledgmentBroker> ackBrokers = new HashMap<String, ComChannelContributorAcknowledgmentBroker>();

   public ComChannelContributorAcknowledgmentManager(RemotingManager remotingManager, String listenerAlias,
         Collection<String> contributorNames)
   {
      this.remotingManager = remotingManager;
      this.listenerAlias = listenerAlias;
      this.contributorNames = contributorNames;
   }

   public void init() throws RemoteException
   {
      for (String contributorName : contributorNames)
      {
         ComChannelContributorAcknowledgmentBroker comChannelContributorAcknowledgmentBroker = new ComChannelContributorAcknowledgmentBroker();
         ackBrokers.put(contributorName, comChannelContributorAcknowledgmentBroker);

         remotingManager.registerObject(new RemoteObjectKey(buildRemoteObjectKeyName(listenerAlias, contributorName),
               RemoteComChannelContributorAcknowledgmentBroker.class), comChannelContributorAcknowledgmentBroker);
      }
   }

   public void destroy() throws RemoteException
   {
      for (String contributorName : contributorNames)
      {
         RemoteObjectKey key = new RemoteObjectKey(buildRemoteObjectKeyName(listenerAlias, contributorName),
               RemoteComChannelContributorAcknowledgmentBroker.class);

         remotingManager.unregisterObject(key);
      }

      ackBrokers.clear();
   }

   public ComChannelContributorAcknowledgmentBroker getAcknowledgmentBroker(String contributorName)
   {
      return ackBrokers.get(contributorName);
   }

   public static String buildRemoteObjectKeyName(String contributorName, String listenerAlias)
   {
      return contributorName + ":" + listenerAlias;
   }
}
