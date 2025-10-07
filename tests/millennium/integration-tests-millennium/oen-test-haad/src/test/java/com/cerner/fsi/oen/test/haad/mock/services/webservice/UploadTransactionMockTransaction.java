
package com.cerner.fsi.oen.test.haad.mock.services.webservice;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.util.Arrays;
import java.util.List;

import javax.xml.ws.Holder;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class UploadTransactionMockTransaction extends HaadWebservicesTransaction
{
   //input
   private String login;
   private String pwd;
   private byte[] fileContent;
   private String fileName;
   
   //output
   private Integer uploadTransactionResult;
   private String errorMessage;
   private byte[] errorReport;
   
   //sleep delay
   Integer sleepDelay = null;
   
   //exception output
   private Exception exception;
   
   
   public UploadTransactionMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public UploadTransactionMockTransaction input(String login, String pwd, byte[] fileContent, String fileName)
   {
      this.login = login;
      this.pwd = pwd;
      this.fileContent = fileContent;
      this.fileName = fileName;
      return this;
   }

   public UploadTransactionMockTransaction output(Integer uploadTransactionResult, String errorMessage, byte[] errorReport)
   {
      this.uploadTransactionResult = uploadTransactionResult;
      this.errorMessage = errorMessage;
      this.errorReport = errorReport;
      return this;
   }

   public UploadTransactionMockTransaction sleep(int milliseconds)
   {
      this.sleepDelay = milliseconds;
      return this;
   }

   public UploadTransactionMockTransaction exception(Exception exception)
   {
      this.exception = exception;
      return this;
   }

   @Override
   protected void registerMock(WebservicesSoap instance)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @SuppressWarnings("unchecked")
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            actualCalls++;
            
            if(sleepDelay != null)
            {
               Thread.sleep(sleepDelay);
            }
            
            if(exception != null)
            {
               throw exception;
            }
            else
            {
            
               Holder<Integer> uploadTransactionResult = (Holder<Integer>) invocation.getArguments()[4];
               Holder<String> errorMessage = (Holder<String>) invocation.getArguments()[5];
               Holder<byte[]> errorReport = (Holder<byte[]>) invocation.getArguments()[6];
               
               uploadTransactionResult.value = UploadTransactionMockTransaction.this.uploadTransactionResult;
               errorMessage.value = UploadTransactionMockTransaction.this.errorMessage;
               errorReport.value = UploadTransactionMockTransaction.this.errorReport;
               
               return null;
            }
         }
      }).when(instance).uploadTransaction(Mockito.eq(login), Mockito.eq(pwd), Mockito.eq(fileContent), Mockito.eq(fileName), 
                                          Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any(), Mockito.<Holder<byte[]>>any());
   }

   @Override
   public String getInputs()
   {
      return "UploadTransactionMockTransaction [login=" + login + ", pwd=" + pwd + ", fileName=" + fileName + ", fileContent=" + Arrays.toString(fileContent)+ "]";
   }
   
   static void registerUnmatched(WebservicesSoap instance, final List<HaadWebservicesTransaction> unmatchedTransactions)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(new UploadTransactionMockTransaction(0)
                  .input((String)invocation.getArguments()[0], (String)invocation.getArguments()[1], (byte[])invocation.getArguments()[2], (String)invocation.getArguments()[3]));

            return null;
         }
      }).when(instance).uploadTransaction(Mockito.<String>any(), Mockito.<String>any(), Mockito.<byte[]>any(), Mockito.<String>any(), 
                                          Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any(), Mockito.<Holder<byte[]>>any());
   }
}
