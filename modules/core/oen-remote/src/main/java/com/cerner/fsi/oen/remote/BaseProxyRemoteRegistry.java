package com.cerner.fsi.oen.remote;

public abstract class BaseProxyRemoteRegistry implements RemoteRegistryReference
{
   protected static final int DEFAULT_MAX_ATTEMPTS = 3;

   protected static final int DEFAULT_BASE_TIMEOUT = 1000;

   protected static final int DEFAULT_TIMEOUT_MULTIPLER = 3;

   protected volatile String remoteHost;

   protected volatile int remotePort;

   protected volatile int maxAttempts = DEFAULT_MAX_ATTEMPTS;

   protected volatile long baseTimeout = DEFAULT_BASE_TIMEOUT;

   protected volatile int timeoutMultiplier = DEFAULT_TIMEOUT_MULTIPLER;

   public BaseProxyRemoteRegistry(String remoteHost, int remotePort)
   {
      this.remoteHost = remoteHost;
      this.remotePort = remotePort;
   }

   protected long getRefreshTimeout(int attempt)
   {
      return attempt == 0 ? 0 : (long) (baseTimeout * Math.pow(timeoutMultiplier, attempt - 1));
   }

   @Override
   public String getLocalRemoteHost()
   {
      return remoteHost;
   }

   public void setLocalRemoteHost(String remoteHost)
   {
      this.remoteHost = remoteHost;
   }

   @Override
   public int getLocalRemotePort()
   {
      return remotePort;
   }

   public void setLocalRemotePort(int remotePort)
   {
      this.remotePort = remotePort;
   }

   public int getMaxAttempts()
   {
      return maxAttempts;
   }

   public void setMaxAttempts(int maxAttempts)
   {
      this.maxAttempts = maxAttempts;
   }

   public long getBaseTimeout()
   {
      return baseTimeout;
   }

   public void setBaseTimeout(long baseTimeout)
   {
      this.baseTimeout = baseTimeout;
   }

   public int getTimeoutMultiplier()
   {
      return timeoutMultiplier;
   }

   public void setTimeoutMultiplier(int timeoutMultiplier)
   {
      this.timeoutMultiplier = timeoutMultiplier;
   }
}
