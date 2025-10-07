
package com.cerner.fsi.oen.test.haad.mock.services.db;

import java.util.List;

import org.apache.commons.lang.builder.ReflectionToStringBuilder;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.haad.dataaccess.SiHaadFilePollDBManager;
import com.cerner.fsi.haad.dataaccess.objects.HAADTransactionType;

public class LogPollMockTransaction extends SiHaadFilePollDBManagerMockTransaction
{
   //input
   private String facilityIdent;
   private HAADTransactionType transactionType;
   private boolean successful;
   
   //output
   private long siHaadFilePollId;
   
   private Exception exception;
   
   private int actualCalls = 0;
   
   public LogPollMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public LogPollMockTransaction input(String facilityIdent, HAADTransactionType transactionType, boolean successful)
   {
      this.facilityIdent = facilityIdent;
      this.transactionType = transactionType;
      this.successful = successful;
      return this;
   }
   
   public LogPollMockTransaction output(long siHaadFilePollId)
   {
      this.siHaadFilePollId = siHaadFilePollId;
      return this;
   }
   
   public LogPollMockTransaction exception(Exception exception)
   {
      this.exception = exception;
      return this;
   }

   @Override
   protected void registerMock(SiHaadFilePollDBManager instance)
   {
      Mockito.doAnswer(new Answer<Long>()
      {
         @Override
         public Long answer(InvocationOnMock invocation) throws Throwable
         {
            actualCalls++;
            
            if(exception != null)
            {
               throw exception;
            }
            
            return siHaadFilePollId;
         }
      }).when(instance).logPoll(Mockito.eq(facilityIdent), Mockito.eq(transactionType), Mockito.eq(successful));
   }

   @Override
   public int getActualCalls()
   {
      return actualCalls;
   }

   @Override
   public void clearActualCalls()
   {
      actualCalls = 0;
   }

   @Override
   public String getInputs()
   {
      return ReflectionToStringBuilder.toString(this);
   } 
   
   static void registerUnmatched(SiHaadFilePollDBManager unmatchedMock, final List<SiHaadFilePollDBManagerMockTransaction> unmatchedTransactions)
   {
      Mockito.doAnswer(new Answer<Long>()
      {
         @Override
         public Long answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(
                  new LogPollMockTransaction(0)
                     .input((String)invocation.getArguments()[0], 
                            (HAADTransactionType)invocation.getArguments()[1], 
                            (Boolean)invocation.getArguments()[2]));
            
            return 0L;
         }
      }).when(unmatchedMock).logPoll(Mockito.anyString(), Mockito.<HAADTransactionType>any(), Mockito.anyBoolean());
   }
}
