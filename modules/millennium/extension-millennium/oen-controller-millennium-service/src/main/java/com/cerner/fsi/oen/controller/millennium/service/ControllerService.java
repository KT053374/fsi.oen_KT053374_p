package com.cerner.fsi.oen.controller.millennium.service;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;

import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;

public interface ControllerService
{
   /**
    * This method produces a list of basic stats on the processing of channels. It will roll up the
    * stats from the endpoints for the channel
    * 
    * @return a list of processing stats for the comchannels
    */
   public List<ChannelProcessingStat> retrieveProcessingStats();

   /**
    * @return a map of all of the comservers and the channels in those comservers.
    */
   public Map<String, ComserverInfo> retrieveChannelTopography();

   /**
    * Attempts to start the channels passed in.
    * 
    * @param channels
    *           - names of channels to start.
    */
   public void startChannels(List<String> channels);

   /**
    * Attempts to stop the channels passed in.
    * 
    * @param channels
    *           - names of channels to stop.
    */
   public void stopChannels(List<String> channels);

   /**
    * This will put the triggers passed in into a suspended state. For CQM this means a process
    * status flag of 1100
    * 
    * @param channelName
    *           - the name of the comchannel the triggers belong to.
    * @param triggerIds
    *           - the triggers to suspend
    * @return an array of all of the triggers that were successfully updated.
    */
   public long[] suspendTriggers(String channelName, long[] triggerIds);

   /**
    * This will put the triggers passed in into a manually skipped state. For CQM this means a
    * process status flag of 70
    * 
    * @param channelName
    *           - the name of the comchannel the triggers belong to.
    * @param triggerIds
    *           - the triggers to suspend
    * @return an array of all of the triggers that were successfully updated.
    */
   public long[] skipTriggers(String channelName, long[] triggerIds);

   /**
    * This will put the triggers passed in into a processed state. For CQM this means a process
    * status flag of 90
    * 
    * @param channelName
    *           - the name of the comchannel the triggers belong to.
    * @param triggerIds
    *           - the triggers to suspend
    * @return an array of all of the triggers that were successfully updated.
    */
   public long[] nukeTriggers(String channelName, long[] triggerIds);

   /**
    * This will put the triggers passed in into a unprocessed state. For CQM this means a process
    * status flag of 10. It also has the side effect of notifying the listener of the new triggers
    * to process.
    * 
    * @param channelName
    *           - the name of the comchannel the triggers belong to.
    * @param triggerIds
    *           - the triggers to suspend
    * @return an array of all of the triggers that were successfully updated.
    */
   public long[] replayTriggers(String channelName, long[] triggerIds);

   public ScanResult[] scanPorts(String hostname, int portRangeLow, int portRangeHigh, int startPort, int maxAvailable,
         int scanStrategy) throws UnknownHostException;

   public class ScanResult
   {
      public int port;
      public String status;
   }

   /* Msgview API */

   /**
    * @param scpEntryIds set of SCP entry IDs to list records for.
    * @return list of records from server logs for identified servers.
    */
   List<MsgviewRecord> listAllForServers(int[] scpEntryIds);

   /**
    * @param scpEntryIds set of SCP entry IDs to list records for.
    * @param filterCriteria criteria to use to qualify records so that non-qualifying records are filtered out.
    * @return list of filtered records from server logs for identified servers.
    */
   List<MsgviewRecord> listAllForServers(int[] scpEntryIds, FilterCriteria filterCriteria);
}