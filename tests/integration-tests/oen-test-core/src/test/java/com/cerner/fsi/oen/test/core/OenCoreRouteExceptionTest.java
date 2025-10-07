package com.cerner.fsi.oen.test.core;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class OenCoreRouteExceptionTest extends BaseOenCoreErrorRecoveryTest
{
   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();

      Mockito.doAnswer(new Answer<Object>()
      {
         public Object answer(InvocationOnMock invocation) throws Throwable
         {
            if (attempts++ < errors)
               throw new Exception("Simulated communication error!");

            return invocation.callRealMethod();
         }
      }).when(destinationService1).addCommitToWritten(Mockito.anyString());
   }

   @Test
   public void testRerouteAfterRouteException() throws Exception
   {
      errors = 1;

      countDownMessages();

      assertMessages();
      assertAcks(sourceConnection1);
      assertAcks(destinationConnection1);
   }

   @Test
   public void testRerouteAfterMultipleRouteExceptions() throws Exception
   {
      errors = 3;

      countDownMessages();

      assertMessages();
      assertAcks(sourceConnection1);
      assertAcks(destinationConnection1);
   }
}
