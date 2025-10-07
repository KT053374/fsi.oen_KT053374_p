package com.cerner.fsi.oen.test.haad.mock.services.webservice;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.math.BigDecimal;

import javax.xml.ws.Holder;

public class HaadWebservices implements WebservicesSoap
{
   private static WebservicesSoap mockService;

   @Override
   public void addDRGToEClaim(String login, String pwd, byte[] originalFileContent, String originalFileName, BigDecimal baseRate,
         Holder<Integer> addDRGToEClaimResult, Holder<byte[]> drgFileContent, Holder<String> drgFileName,
         Holder<byte[]> auditFileContent, Holder<byte[]> reportFileContent, Holder<String> errorMessage, Holder<byte[]> errorReport)
   {
      mockService.addDRGToEClaim(login, pwd, originalFileContent, originalFileName, baseRate, addDRGToEClaimResult, drgFileContent,
            drgFileName, auditFileContent, reportFileContent, errorMessage, errorReport);
   }

   @Override
   public void uploadTransaction(String login, String pwd, byte[] fileContent, String fileName,
         Holder<Integer> uploadTransactionResult, Holder<String> errorMessage, Holder<byte[]> errorReport)
   {
      uploadTransactionResult.value = 0;

      mockService.uploadTransaction(login, pwd, fileContent, fileName, uploadTransactionResult, errorMessage, errorReport);
   }

   @Override
   public void getNewPriorAuthorizationTransactions(String login, String pwd,
         Holder<Integer> getNewPriorAuthorizationTransactionsResult, Holder<String> foundTransactions, Holder<String> errorMessage)
   {
      getNewPriorAuthorizationTransactionsResult.value = 0;

      mockService.getNewPriorAuthorizationTransactions(login, pwd, getNewPriorAuthorizationTransactionsResult, foundTransactions,
            errorMessage);
   }

   @Override
   public void setTransactionDownloaded(String login, String pwd, String fileId, Holder<Integer> setTransactionDownloadedResult,
         Holder<String> errorMessage)
   {
      setTransactionDownloadedResult.value = 0;

      mockService.setTransactionDownloaded(login, pwd, fileId, setTransactionDownloadedResult, errorMessage);
   }

   @Override
   public void searchTransactions(String login, String pwd, int direction, String callerLicense, String ePartner,
         int transactionID, int transactionStatus, String transactionFileName, String transactionFromDate,
         String transactionToDate, int minRecordCount, int maxRecordCount, Holder<Integer> searchTransactionsResult,
         Holder<String> foundTransactions, Holder<String> errorMessage)
   {
      searchTransactionsResult.value = 0;

      mockService.searchTransactions(login, pwd, direction, callerLicense, ePartner, transactionID, transactionStatus,
            transactionFileName, transactionFromDate, transactionToDate, minRecordCount, maxRecordCount, searchTransactionsResult,
            foundTransactions, errorMessage);
   }

   @Override
   public void checkForNewPriorAuthorizationTransactions(String login, String pwd,
         Holder<Integer> checkForNewPriorAuthorizationTransactionsResult, Holder<String> errorMessage)
   {
      checkForNewPriorAuthorizationTransactionsResult.value = 0;

      mockService.checkForNewPriorAuthorizationTransactions(login, pwd, checkForNewPriorAuthorizationTransactionsResult,
            errorMessage);
   }

   @Override
   public void getDRGDetails(String login, String pwd, String xmlClaimInput, Holder<Integer> getDRGDetailsResult,
         Holder<String> xmlDRGDetails, Holder<byte[]> auditFileContent, Holder<byte[]> reportFileContent,
         Holder<String> errorMessage)
   {
      getDRGDetailsResult.value = 0;

      mockService.getDRGDetails(login, pwd, xmlClaimInput, getDRGDetailsResult, xmlDRGDetails, auditFileContent, reportFileContent,
            errorMessage);
   }

   @Override
   public void getPrescriptions(String login, String pwd, String payerID, String memberID, Holder<Integer> getPrescriptionsResult,
         Holder<byte[]> prescription, Holder<String> errorMessage)
   {
      getPrescriptionsResult.value = 0;

      mockService.getPrescriptions(login, pwd, payerID, memberID, getPrescriptionsResult, prescription, errorMessage);
   }

   @Override
   public void downloadTransactionFile(String login, String pwd, String fileId, Holder<Integer> downloadTransactionFileResult,
         Holder<String> fileName, Holder<byte[]> file, Holder<String> errorMessage)
   {
      downloadTransactionFileResult.value = 0;
      
      mockService.downloadTransactionFile(login, pwd, fileId, downloadTransactionFileResult, fileName, file, errorMessage);
   }

   @Override
   public void getNewTransactions(String login, String pwd, Holder<Integer> getNewTransactionsResult,
         Holder<String> xmlTransactions, Holder<String> errorMessage)
   {
      getNewTransactionsResult.value = 0;

      mockService.getNewTransactions(login, pwd, getNewTransactionsResult, xmlTransactions, errorMessage);
   }

   public static void setMockService(WebservicesSoap mockService)
   {
      HaadWebservices.mockService = mockService;
   }

   public static WebservicesSoap getMockService()
   {
      return mockService;
   }

}
