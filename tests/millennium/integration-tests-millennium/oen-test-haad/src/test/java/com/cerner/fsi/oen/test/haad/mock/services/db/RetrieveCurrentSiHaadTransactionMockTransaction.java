
package com.cerner.fsi.oen.test.haad.mock.services.db;

import java.util.List;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.system.code.Code;

/**
 * Open Engine should not call this API anymore and instead should call {@link SiHaadTransactionDBManager#retrieveSiHaadTransactions(com.cerner.fsi.haad.dataaccess.objects.RetrieveHAADTransactionInput) retrieveSiHaadTransactions}
 * @author [System Integration]
 *
 */
@Deprecated
public class RetrieveCurrentSiHaadTransactionMockTransaction extends SiHaadTransactionDBManagerMockTransaction
{
   //input
   private String authorizationId;
   
   //output
   private String statusCdf;
   
   private Exception exception;
   
   private int actualCalls = 0;
   
   public RetrieveCurrentSiHaadTransactionMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public RetrieveCurrentSiHaadTransactionMockTransaction input(String authorizationId)
   {
      this.authorizationId = authorizationId;
      return this;
   }
   
   public RetrieveCurrentSiHaadTransactionMockTransaction output(String statusCdf)
   {
      this.statusCdf = statusCdf;
      return this;
   }
   
   public RetrieveCurrentSiHaadTransactionMockTransaction exception(Exception exception)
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
               
               Code code = Mockito.mock(Code.class);
               Mockito.when(code.getMeaning()).thenReturn(RetrieveCurrentSiHaadTransactionMockTransaction.this.statusCdf);
               
               return new SiHaadTransaction.Builder()
                        .transactionIdent(RetrieveCurrentSiHaadTransactionMockTransaction.this.authorizationId)
                        .statusCode(code)
                        .build();
            }
         }).when(instance).retrieveCurrentSiHaadTransaction(Mockito.eq(this.authorizationId)); 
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
      return "RetrieveCurrentSiHaadTransactionMockTransaction [authorizationId=" + authorizationId + "]";
   } 
   
   static void registerUnmatched(SiHaadTransactionDBManager mockInstance, final List<SiHaadTransactionDBManagerMockTransaction> unmatchedTransactions)
   {
      Mockito.when(mockInstance.retrieveCurrentSiHaadTransaction(Mockito.<String>any()))
      .thenAnswer(new Answer<SiHaadTransaction>()
      {
         @Override
         public SiHaadTransaction answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(new RetrieveCurrentSiHaadTransactionMockTransaction(0)
                  .input((String)invocation.getArguments()[0]));

            return null;
         }
      });
   }
}
