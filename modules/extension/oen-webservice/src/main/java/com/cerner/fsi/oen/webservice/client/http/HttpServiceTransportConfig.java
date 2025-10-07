package com.cerner.fsi.oen.webservice.client.http;

import com.cerner.fsi.oen.webservice.client.ServiceTransportConfig;

public class HttpServiceTransportConfig implements ServiceTransportConfig
{
   public static final int DEFAULT_CONNECTION_TIME_TO_LIVE = 60;

   public static final boolean DEFAULT_MULTIPLEX = false;

   private int maxConnections = DEFAULT_MAX_CONNECTIONS;

   private int maxPerHostConnections = DEFAULT_MAX_CONNECTIONS;

   private int connectionTimeToLive = DEFAULT_CONNECTION_TIME_TO_LIVE;

   private Long soTimeout;

   private Integer soLinger;

   private Boolean soKeepAlive;

   private Boolean tcpNoDelay;

   private boolean multiplex = DEFAULT_MULTIPLEX;

   public HttpServiceTransportConfig()
   {
   }

   @Override
   public int getMaxConnections()
   {
      return maxConnections;
   }

   @Override
   public void setMaxConnections(int maxConnections)
   {
      this.maxConnections = maxConnections;
   }

   public int getMaxPerHostConnections()
   {
      return maxPerHostConnections;
   }

   public void setMaxPerHostConnections(int maxPerHostConnections)
   {
      this.maxPerHostConnections = maxPerHostConnections;
   }

   public int getConnectionTimeToLive()
   {
      return connectionTimeToLive;
   }

   public void setConnectionTimeToLive(int connectionTimeToLive)
   {
      this.connectionTimeToLive = connectionTimeToLive;
   }

   public Long getSoTimeout()
   {
      return soTimeout;
   }

   public void setSoTimeout(Long soTimeout)
   {
      this.soTimeout = soTimeout;
   }

   public Integer getSoLinger()
   {
      return soLinger;
   }

   public void setSoLinger(Integer soLinger)
   {
      this.soLinger = soLinger;
   }

   public Boolean getSoKeepAlive()
   {
      return soKeepAlive;
   }

   public void setSoKeepAlive(Boolean soKeepAlive)
   {
      this.soKeepAlive = soKeepAlive;
   }

   public Boolean getTcpNoDelay()
   {
      return tcpNoDelay;
   }

   public void setTcpNoDelay(Boolean tcpNoDelay)
   {
      this.tcpNoDelay = tcpNoDelay;
   }

   public boolean isMultiplex()
   {
      return multiplex;
   }

   public void setMultiplex(boolean multiplex)
   {
      this.multiplex = multiplex;
   }

}
