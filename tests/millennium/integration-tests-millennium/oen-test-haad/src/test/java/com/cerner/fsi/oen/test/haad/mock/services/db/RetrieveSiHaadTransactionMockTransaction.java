
package com.cerner.fsi.oen.test.haad.mock.services.db;

import java.util.List;

import org.apache.commons.lang.builder.ReflectionToStringBuilder;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.system.code.Code;

public class RetrieveSiHaadTransactionMockTransaction extends SiHaadTransactionDBManagerMockTransaction
{
   //input
   private long siHaadTransactionId;
   
   //output
   private SiHaadTransaction output;
   
   private Exception exception;
   
   private int actualCalls = 0;
   
   private String statusCdf;
   
   public RetrieveSiHaadTransactionMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   /**
    * Convenience method for an input that queries only by si_haad_transaction_id (most common oen use case)
    */
   public RetrieveSiHaadTransactionMockTransaction input(double siHaadTransactionId)
   {
      this.siHaadTransactionId = new Double(siHaadTransactionId).longValue();
      return this;
   }
   
   public RetrieveSiHaadTransactionMockTransaction output(String statusCdf)
   {
      this.statusCdf = statusCdf;
      
      Code code = Mockito.mock(Code.class);
      Mockito.when(code.getMeaning()).thenReturn(statusCdf);
      
      output(new SiHaadTransaction.Builder()
               .statusCode(code)
               .build());

      return this;
   }
   
   public RetrieveSiHaadTransactionMockTransaction output(SiHaadTransaction output)
   {
      this.output = output;
      return this;
   }
   
   public RetrieveSiHaadTransactionMockTransaction exception(Exception exception)
   {
      this.exception = exception;
      return this;
   }

   @Override
   protected void registerMock(SiHaadTransactionDBManager instance)
   {
      Mockito.doAnswer(new Answer<SiHaadTransaction>()
      {
         @Override
         public SiHaadTransaction answer(InvocationOnMock invocation) throws Throwable
         {
            actualCalls++;
            
            if(exception != null)
            {
               throw exception;
            }
            
            return output;
         }
      }).when(instance).retrieveSiHaadTransaction(this.siHaadTransactionId); 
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
      return "RetrieveSiHaadTransactionMockTransaction [" + ReflectionToStringBuilder.toString(siHaadTransactionId) + " statusCdf=" + this.statusCdf +"]";
   } 
   
//   private static String toString(RetrieveHAADTransactionInput input)
//   {
//      String value = "RetrieveHAADTransactionInput[";
//      value += "siHaadTransactionId="+input.getSiHaadTransactionId();
//      value += ", transactionIdent="+input.getTransactionIdent();
//      value += ", CDFMeanings="+input.getCDFMeanings();
//      value += "]";
//      return value;
//   }
   
   static void registerUnmatched(SiHaadTransactionDBManager mockInstance, final List<SiHaadTransactionDBManagerMockTransaction> unmatchedTransactions)
   {
      Mockito.when(mockInstance.retrieveSiHaadTransaction(Mockito.anyLong()))
      .thenAnswer(new Answer<SiHaadTransaction>()
      {
         @Override
         public SiHaadTransaction answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(new RetrieveSiHaadTransactionMockTransaction(0)
                  .input((Long)invocation.getArguments()[0]));

            return null;
         }
      });
   }
}
