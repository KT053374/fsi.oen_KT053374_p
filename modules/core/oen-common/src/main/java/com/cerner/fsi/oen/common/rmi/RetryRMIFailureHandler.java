
package com.cerner.fsi.oen.common.rmi;

import java.rmi.server.RMIFailureHandler;
import java.rmi.server.RMISocketFactory;

import com.cerner.fsi.oen.common.state.Initializable;

/**
 * Overrides the retry handler to allow for multiple failure retries before giving up
 * 
 * @author [System Integration]
 */
public class RetryRMIFailureHandler implements Initializable, RMIFailureHandler
{

   private boolean init = false;
   private int maxAttempts = 6;
   private int baseTimeout = 1000;
   private int timeoutMultiplier = 3;
   private int attemptCount = 0;

   @Override
   public void init() throws Exception
   {
      RMISocketFactory.setFailureHandler(this);
      init = true;
   }

   @Override
   public boolean isInit()
   {
      return init;
   }

   @Override
   public boolean failure(Exception ex)
   {
      attemptCount++;
      if (attemptCount > maxAttempts)
      {
         return false;
      }

      try
      {
         Thread.sleep((long) (baseTimeout * Math.pow(timeoutMultiplier, (attemptCount - 1))));
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return false;
      }

      return true;
   }

   public int getMaxAttempts()
   {
      return maxAttempts;
   }

   public void setMaxAttempts(int maxAttempts)
   {
      this.maxAttempts = maxAttempts;
   }

   public int getBaseTimeout()
   {
      return baseTimeout;
   }

   public void setBaseTimeout(int baseTimeout)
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
