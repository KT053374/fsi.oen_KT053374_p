package com.cerner.fsi.oen.test.core;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class OenCoreNonacknowledgmentReceivedExceptionTest extends BaseOenCoreErrorRecoveryTest
{
   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();
   }

   @Test
   public void testResendMessageAfterNonacknowledgmentReceivedException() throws Exception
   {
      Mockito.when(destinationService1.isAckSuccess()).thenAnswer(new Answer<Object>()
      {
         public Object answer(InvocationOnMock invocation) throws Throwable
         {
            if (attempts++ < errors)
               return false;

            return invocation.callRealMethod();
         }
      });
      
      errors = 3;

      countDownMessages();

      assertMessages();
      assertAcks(sourceConnection1);
      assertAcks(destinationConnection1);
   }
   
   @Test
   public void testResendMessageAfterReceiveAcknowledgmentException() throws Exception
   {
      Mockito.when(destinationService1.readAck()).thenAnswer(new Answer<Object>()
      {
         public Object answer(InvocationOnMock invocation) throws Throwable
         {
            if (attempts++ < errors)
               throw new RuntimeException();

            return invocation.callRealMethod();
         }
      });
      
      errors = 3;

      countDownMessages();

      assertMessages();
      assertAcks(sourceConnection1);
      assertAcks(destinationConnection1);
   }
}
