package com.cerner.fsi.oen.test.core;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class OenCoreCloseChannelTest extends BaseOenCoreErrorRecoveryTest
{
   protected int getNumberOfCountDownErrors()
   {
      return 3;
   }

   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();

      Mockito.doAnswer(new Answer<Object>()
      {
         public Object answer(InvocationOnMock invocation) throws Throwable
         {
            System.err.println("*** ERROR " + attempts++);
            errorCountDownLatch.countDown();

            throw new RuntimeException();
         }
      }).when(destinationService1).addCommitToWritten(Mockito.anyString());
   }

   @Test
   public void testCloseChannelWhileRetryingRoutingAfterMultipleRouteExceptions() throws Exception
   {
      errors = Integer.MAX_VALUE;

      countDownErrors();

      channel1.close();
      channel1.pauseUntilClosed(TIMEOUT_MS);

      Assert.assertTrue(!channel1.isOpen());
   }

}
