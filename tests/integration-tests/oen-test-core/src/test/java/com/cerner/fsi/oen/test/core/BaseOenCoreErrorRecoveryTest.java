
package com.cerner.fsi.oen.test.core;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Before;

public abstract class BaseOenCoreErrorRecoveryTest extends BaseOenCoreTest
{
   protected static int DEFAULT_NUMBER_OF_COUNTDOWN_MESSAGES = 2;
   
   protected static int DEFAULT_NUMBER_OF_COUNTDOWN_ERRORS = 2;
   
   protected CountDownLatch errorCountDownLatch;
   
   protected int attempts;

   protected int errors;

   protected int getNumberOfCountDownMessages()
   {
      return DEFAULT_NUMBER_OF_COUNTDOWN_MESSAGES;
   }
   
   protected int getNumberOfCountDownErrors()
   {
      return DEFAULT_NUMBER_OF_COUNTDOWN_ERRORS;
   }
   
   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();
      
      errorCountDownLatch = new CountDownLatch(getNumberOfCountDownErrors());
      
      attempts = 0;
      errors = 0;
   }
   
   protected void countDownErrors() throws Exception
   {
      oenComserver.start();

      errorCountDownLatch.await(TIMEOUT_MS, TimeUnit.SECONDS);

      if (errorCountDownLatch.getCount() > 0)
      {
         Assert.fail();
      }
   }
}
