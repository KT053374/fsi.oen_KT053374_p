
package com.cerner.fsi.oen.test.haad.mock.services.webservice;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.util.List;

import javax.xml.ws.Holder;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class SearchTransactionsMockTransaction extends HaadWebservicesTransaction
{
   public static final int TRANSACTION_ID_ALL = 0;
   public static final int TRANSACTION_ID_CLAIM_SUBMISSION = 2;
   public static final int TRANSACTION_ID_PERSON_REGISTER = 4;
   public static final int TRANSACTION_ID_REMITTANCE_ADVICE = 8;
   public static final int TRANSACTION_ID_PRIOR_REQUEST = 16;
   public static final int TRANSACTION_ID_PRIOR_AUTHORIZATION = 32;
   
   
   //input
   private String login;
   private String pwd;
   private int direction;
   private String callerLicense;
   private String ePartner;
   private int transactionID;
   private int transactionStatus;
   private String transactionFileName;
   private String transactionFromDate;
   private String transactionToDate;
   private int minRecordCount;
   private int maxRecordCount;
   
   //output
   private Integer searchTransactionsResult;
   private String foundTransactions;
   private String errorMessage;
   
   
   public SearchTransactionsMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   //simplified for only fields we support
   public SearchTransactionsMockTransaction input(String login, String pwd, String callerLicense, int transactionID)
   {
      //always the same for every search
      int direction = 2;
      int transactionStatus = 1;
      int minRecordCount = -1;
      int maxRecordCount = -1;
      
      return input(login, pwd, direction, callerLicense, null, transactionID, transactionStatus, null, null, null, minRecordCount, maxRecordCount);
   }

   public SearchTransactionsMockTransaction input(String login, String pwd, int direction, String callerLicense,
         String ePartner, int transactionID, int transactionStatus, String transactionFileName, String transactionFromDate,
         String transactionToDate, int minRecordCount, int maxRecordCount)
   {
      this.login = login;
      this.pwd = pwd;
      this.direction = direction;
      this.callerLicense = callerLicense;
      this.ePartner = ePartner;
      this.transactionID = transactionID;
      this.transactionStatus = transactionStatus;
      this.transactionFileName = transactionFileName;
      this.transactionFromDate = transactionFromDate;
      this.transactionToDate = transactionToDate;
      this.minRecordCount = minRecordCount;
      this.maxRecordCount = maxRecordCount;
      return this;
   }
   
   public SearchTransactionsMockTransaction output(Integer searchTransactionsResult, String foundTransactions, String errorMessage)
   {
      this.searchTransactionsResult = searchTransactionsResult;
      this.foundTransactions = foundTransactions;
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
            
            Holder<Integer> searchTransactionsResult = (Holder<Integer>) invocation.getArguments()[12];
            Holder<String> foundTransactions = (Holder<String>) invocation.getArguments()[13];
            Holder<String> errorMessage = (Holder<String>) invocation.getArguments()[14];
            
            searchTransactionsResult.value = SearchTransactionsMockTransaction.this.searchTransactionsResult;
            foundTransactions.value = SearchTransactionsMockTransaction.this.foundTransactions;
            errorMessage.value = SearchTransactionsMockTransaction.this.errorMessage;
            
            return null;
         }
      }).when(instance).searchTransactions(Mockito.eq(login), Mockito.eq(pwd), Mockito.eq(direction), Mockito.eq(callerLicense), Mockito.eq(ePartner), Mockito.eq(transactionID), Mockito.eq(transactionStatus), Mockito.eq(transactionFileName), Mockito.eq(transactionFromDate), Mockito.eq(transactionToDate), Mockito.eq(minRecordCount), Mockito.eq(maxRecordCount), 
                                           Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any(), Mockito.<Holder<String>>any());
   }

   @Override
   public String getInputs()
   {
      return "SearchTransactionsMockTransaction [login=" + login + ", pwd=" + pwd + ", direction=" + direction + ", callerLicense="
            + callerLicense + ", ePartner=" + ePartner + ", transactionID=" + transactionID + ", transactionStatus="
            + transactionStatus + ", transactionFileName=" + transactionFileName + ", transactionFromDate=" + transactionFromDate
            + ", transactionToDate=" + transactionToDate + ", minRecordCount=" + minRecordCount + ", maxRecordCount="
            + maxRecordCount + "]";
   }

   static void registerUnmatched(WebservicesSoap instance, final List<HaadWebservicesTransaction> unmatchedTransactions)
   {
      Mockito.doAnswer(new Answer<Void>()
      {
         @Override
         public Void answer(InvocationOnMock invocation) throws Throwable
         {
            unmatchedTransactions.add(new SearchTransactionsMockTransaction(0)
                  .input((String)invocation.getArguments()[0], 
                         (String)invocation.getArguments()[1], 
                         (Integer)invocation.getArguments()[2], 
                         (String)invocation.getArguments()[3], 
                         (String)invocation.getArguments()[4], 
                         (Integer)invocation.getArguments()[5], 
                         (Integer)invocation.getArguments()[6], 
                         (String)invocation.getArguments()[7], 
                         (String)invocation.getArguments()[8], 
                         (String)invocation.getArguments()[9], 
                         (Integer)invocation.getArguments()[10], 
                         (Integer)invocation.getArguments()[11]));

            return null;
         }
      }).when(instance).searchTransactions(Mockito.<String>any(), Mockito.<String>any(), Mockito.anyInt(), Mockito.<String>any(), Mockito.<String>any(), Mockito.anyInt(),  Mockito.anyInt(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.anyInt(), Mockito.anyInt(), 
                                           Mockito.<Holder<Integer>>any(), Mockito.<Holder<String>>any(), Mockito.<Holder<String>>any());
   }
}
