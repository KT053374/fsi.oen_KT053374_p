
package com.cerner.fsi.oen.test.haad.mock.services.webservice;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.util.List;

import javax.xml.ws.Holder;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class SetTransactionDownloadedMockTransaction extends HaadWebservicesTransaction
{
   //input
   private String login;
   private String pwd;
   private String fileId;
   
   //output
   private int setTransactionDownloadedResult;
   private String errorMessage;
   
   
   public SetTransactionDownloadedMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }

   

   public SetTransactionDownloadedMockTransaction input(String login, String pwd, String fileId)
   {
      this.login = login;
      this.pwd = pwd;
      this.fileId = fileId;
      return this;
   }

   public SetTransactionDownloadedMockTransaction output(int setTransactionDownloadedResult, String errorMessage)
   {
      this.setTransactionDownloadedResult = setTransactionDownloadedResult;
      this.errorMessage = errorMessage;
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
            
            Holder<Integer> setTransactionDownloadedResult = (Holder<Integer>) invocation.getArguments()[3];
            Holder<String> errorMessage = (Holder<String>) invocation.getArguments()[4];

            setTransactionDownloadedResult.value = SetTransactionDownloadedMockTransaction.this.setTransactionDownloadedResult;
            errorMessage.value = SetTransactionDownloadedMockTransaction.this.errorMessage;
            
            return null;
         }
      }).when(instance).setTransactionDownloaded(Mockito.eq(login), Mockito.eq(pwd), Mockito.eq(fileId), 
                                                 Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any());
   }
   
   @Override
   public String getInputs()
   {
      return "SetTransactionDownloadedMockTransaction [login=" + login + ", pwd=" + pwd + ", fileId=" + fileId + "]";
   }

   static void registerUnmatched(WebservicesSoap instance, final List<HaadWebservicesTransaction> unmatchedTransactions)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(new SetTransactionDownloadedMockTransaction(0)
                  .input((String)invocation.getArguments()[0], (String)invocation.getArguments()[1], (String)invocation.getArguments()[2]));

            return null;
         }
      }).when(instance).setTransactionDownloaded(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), 
                                                 Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any());
   }
}
