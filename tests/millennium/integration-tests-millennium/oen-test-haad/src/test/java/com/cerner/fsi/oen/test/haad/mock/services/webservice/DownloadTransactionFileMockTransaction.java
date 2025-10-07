
package com.cerner.fsi.oen.test.haad.mock.services.webservice;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.util.List;

import javax.xml.ws.Holder;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class DownloadTransactionFileMockTransaction extends HaadWebservicesTransaction
{
   //input
   private String login;
   private String pwd;
   private String fileId;
   
   //output
   private int downloadTransactionFileResult;
   private String fileName;
   private byte[] file;
   private String errorMessage;
   
   
   public DownloadTransactionFileMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }

   

   public DownloadTransactionFileMockTransaction input(String login, String pwd, String fileId)
   {
      this.login = login;
      this.pwd = pwd;
      this.fileId = fileId;
      return this;
   }

   public DownloadTransactionFileMockTransaction output(int downloadTransactionFileResult, String fileName, byte[] file, String errorMessage)
   {
      this.downloadTransactionFileResult = downloadTransactionFileResult;
      this.fileName = fileName;
      this.file = file;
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
            
            Holder<Integer> downloadTransactionFileResult = (Holder<Integer>) invocation.getArguments()[3];
            Holder<String> fileName = (Holder<String>) invocation.getArguments()[4];
            Holder<byte[]> file = (Holder<byte[]>) invocation.getArguments()[5];
            Holder<String> errorMessage = (Holder<String>) invocation.getArguments()[6];

            downloadTransactionFileResult.value = DownloadTransactionFileMockTransaction.this.downloadTransactionFileResult;
            fileName.value = DownloadTransactionFileMockTransaction.this.fileName;
            file.value = DownloadTransactionFileMockTransaction.this.file;
            errorMessage.value = DownloadTransactionFileMockTransaction.this.errorMessage;
            
            return null;
         }
      }).when(instance).downloadTransactionFile(Mockito.eq(login), Mockito.eq(pwd), Mockito.eq(fileId), 
                                                Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any(), Mockito.<Holder<byte[]>>any(), Mockito.<Holder<String>>any());
   }
   
   @Override
   public String getInputs()
   {
      return "DownloadTransactionFileMockTransaction [login=" + login + ", pwd=" + pwd + ", fileId=" + fileId + "]";
   }

   static void registerUnmatched(WebservicesSoap instance, final List<HaadWebservicesTransaction> unmatchedTransactions)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(new DownloadTransactionFileMockTransaction(0)
                  .input((String)invocation.getArguments()[0], (String)invocation.getArguments()[1], (String)invocation.getArguments()[2]));

            return null;
         }
      }).when(instance).downloadTransactionFile(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), 
                                                Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any(), Mockito.<Holder<byte[]>>any(), Mockito.<Holder<String>>any());
   }
}
