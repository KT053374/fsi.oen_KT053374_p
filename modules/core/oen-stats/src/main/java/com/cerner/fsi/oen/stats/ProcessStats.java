package com.cerner.fsi.oen.stats;

import java.io.Serializable;

public class ProcessStats implements Serializable
{
   private static final long serialVersionUID = -6617507035563084481L;

   private EndpointStats endpointStats;

   private ComChannelStats comChannelStats;

   public ProcessStats()
   {
   }

   public EndpointStats getEndpointStats()
   {
      return endpointStats;
   }

   public void setEndpointStats(EndpointStats endpointStats)
   {
      this.endpointStats = endpointStats;
   }

   public ComChannelStats getComChannelStats()
   {
      return comChannelStats;
   }

   public void setComChannelStats(ComChannelStats comChannelStats)
   {
      this.comChannelStats = comChannelStats;
   }

   public String toString()
   {
      return ProcessStats.class.getSimpleName() + "{endpointStats = " + endpointStats.toString() + ", comChannelStats = "
            + comChannelStats + "}";
   }
}
