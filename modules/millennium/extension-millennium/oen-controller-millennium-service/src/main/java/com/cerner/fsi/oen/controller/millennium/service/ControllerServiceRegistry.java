package com.cerner.fsi.oen.controller.millennium.service;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author SS6485
 */
public class ControllerServiceRegistry
{
   private static volatile ControllerService SERVICE_INSTANCE = new NullControllerService();

   private ControllerServiceRegistry()
   {
      super();
   }

   public static synchronized void register(ControllerService controllerService)
   {
      SERVICE_INSTANCE = controllerService;
   }

   public static synchronized ControllerService getService()
   {
      return SERVICE_INSTANCE;
   }

   public static class NullControllerService implements ControllerService
   {
      @Override
      public List<ChannelProcessingStat> retrieveProcessingStats()
      {
         return Collections.emptyList();
      }

      @Override
      public Map<String, ComserverInfo> retrieveChannelTopography()
      {
         return Collections.emptyMap();
      }

      @Override
      public void startChannels(List<String> channels)
      {
      }

      @Override
      public void stopChannels(List<String> channels)
      {
      }

      @Override
      public long[] suspendTriggers(String channelName, long[] triggerIds)
      {
         return new long[0];
      }

      @Override
      public long[] skipTriggers(String channelName, long[] triggerIds)
      {
         return new long[0];
      }

      @Override
      public long[] nukeTriggers(String channelName, long[] triggerIds)
      {
         return new long[0];
      }

      @Override
      public long[] replayTriggers(String channelName, long[] triggerIds)
      {
         return new long[0];
      }

      @Override
      public ScanResult[] scanPorts(String hostname, int portRangeLow, int portRangeHigh, int startPort, int maxAvailable,
            int scanStrategy) throws UnknownHostException
      {
         return new ScanResult[0];
      }

      @Override
      public List<MsgviewRecord> listAllForServers(int[] scpEntryIds)
      {
         return new ArrayList<MsgviewRecord>(0);
      }

      @Override
      public List<MsgviewRecord> listAllForServers(int[] scpEntryIds, FilterCriteria filterCriteria)
      {
         return new ArrayList<MsgviewRecord>(0);
      }
   }
}
