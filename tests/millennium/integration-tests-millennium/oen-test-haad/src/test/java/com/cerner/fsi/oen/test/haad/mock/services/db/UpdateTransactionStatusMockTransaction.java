
package com.cerner.fsi.oen.test.haad.mock.services.db;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.ReflectionToStringBuilder;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.system.code.Codes;

public class UpdateTransactionStatusMockTransaction extends SiHaadTransactionDBManagerMockTransaction
{
   //input
   private SiHaadTransaction input;
   
   private Exception exception;
   
   private int actualCalls = 0;
   
   public UpdateTransactionStatusMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public UpdateTransactionStatusMockTransaction input(double siHaadTransactionId, String domain, String statusCdf, boolean setUploadedDate, boolean setCompletedDate)
   {
      SiHaadTransaction.Builder builder = new SiHaadTransaction.Builder();
      
      if(setUploadedDate)
      {
         builder.uploadDtTm(new Date());
      }
      if(setCompletedDate)
      {
         builder.completedDtTm(new Date());
      }
      
      input(builder.siHaadTransactionId((long) siHaadTransactionId)
                   .statusCode(Codes.getCodeSet(Codes.constructCodeSetId(domain, 4003346)).getCode(statusCdf))
                   .build());
      
      return this;
   }
   
   public UpdateTransactionStatusMockTransaction input(double siHaadTransactionId, long retrieveQueueId)
   {
      input(new SiHaadTransaction.Builder()
         .siHaadTransactionId((long) siHaadTransactionId)
         .retrieveQueueId(retrieveQueueId)
         .build());
      
      return this;
   }
   
   public UpdateTransactionStatusMockTransaction input(double siHaadTransactionId, long submitMsgLogId, long submitRespMsgLogId)
   {
      input(new SiHaadTransaction.Builder()
         .siHaadTransactionId((long) siHaadTransactionId)
         .submitMsgLogId(submitMsgLogId)
         .submitRespMsgLogId(submitRespMsgLogId)
         .build());
      
      return this;
   }
   
   public UpdateTransactionStatusMockTransaction inputRequestMsgLogId(double siHaadTransactionId, long submitMsgLogId)
   {
      input(new SiHaadTransaction.Builder()
         .siHaadTransactionId((long) siHaadTransactionId)
         .submitMsgLogId(submitMsgLogId)
         .build());
      
      return this;
   }
   
   public UpdateTransactionStatusMockTransaction input(SiHaadTransaction transaction)
   {
      this.input = transaction;
      return this;
   }
   
   public UpdateTransactionStatusMockTransaction output()
   {
      return this;
   }
   
   public UpdateTransactionStatusMockTransaction exception(Exception exception)
   {
      this.exception = exception;
      return this;
   }
   
   private static class LocalMatcher extends ReflectionEqualsMatcher<SiHaadTransaction>
   {

      public LocalMatcher(SiHaadTransaction expected)
      {
         super(expected);
      }
      
      @Override
      public boolean matches(Object argument)
      {
         SiHaadTransaction actual = (SiHaadTransaction) argument;
         
         if(expected.getUploadDtTm() == null && actual.getUploadDtTm() != null)
         {
            return false;
         }

         if(expected.getUploadDtTm() != null && actual.getUploadDtTm() == null)
         {
            return false;
         }
         
         if(expected.getCompletedDtTm() == null && actual.getCompletedDtTm() != null)
         {
            return false;
         }
         
         if(expected.getCompletedDtTm() != null && actual.getCompletedDtTm() == null)
         {
            return false;
         }
         
         EqualsBuilder equalsBuilder = new EqualsBuilder();
         
         return equalsBuilder.append(expected.getTransactionIdent(), actual.getTransactionIdent())
                      .append(expected.getStatusCode(), actual.getStatusCode())
                      .append(expected.getRetrieveQueueId(), actual.getRetrieveQueueId())
                      .append(expected.getSendingLocationCd(), actual.getSendingLocationCd())
                      .append(expected.getSiHaadFileDownloadId(), actual.getSiHaadFileDownloadId())
                      .append(expected.getSubmitMsgLogId(), actual.getSubmitMsgLogId())
                      .append(expected.getSubmitRespMsgLogId(), actual.getSubmitRespMsgLogId())
                      .append(expected.getTransactionNbr(), actual.getTransactionNbr())
                      .append(expected.getUpdtId(), actual.getUpdtId())
                      .append(expected.getUploadQueueId(), actual.getUploadQueueId())
                      .append(expected.getSendingFacilityIdent(), actual.getSendingFacilityIdent())
                      .append(expected.getStatusText(), actual.getStatusText())
                      .append(expected.getTransactionIdent(), actual.getTransactionIdent())
                      .append(expected.getTransactionSubtype(), actual.getTransactionSubtype())
                      .append(expected.getTransactionType(), actual.getTransactionType())
                      .append(expected.getCreateDtTm(), actual.getCreateDtTm())
                      .append(expected.getUpdtDtTm(), actual.getUpdtDtTm())
                      .isEquals();
      }
   }

   @Override
   protected void registerMock(SiHaadTransactionDBManager instance)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            actualCalls++;
            
            if(exception != null)
            {
               throw exception;
            }
            
            return null;
         }
      }).when(instance).updateSiHaadTransaction(Mockito.argThat(new LocalMatcher(this.input)));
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
      return "UpdateTransactionStatusMockTransaction [" + ReflectionToStringBuilder.toString(input) + "]";
   } 
   
   static void registerUnmatched(SiHaadTransactionDBManager unmatchedMock, final List<SiHaadTransactionDBManagerMockTransaction> unmatchedTransactions)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(
                  new UpdateTransactionStatusMockTransaction(0)
                     .input((SiHaadTransaction)invocation.getArguments()[0]));
            
            return null;
         }
      }).when(unmatchedMock).updateSiHaadTransaction(Mockito.<SiHaadTransaction>any());
   }
}
