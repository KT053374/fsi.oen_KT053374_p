package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import https.www_shafafiya_org.v2.ObjectFactory;
import https.www_shafafiya_org.v2.SearchTransactions;

import com.cerner.fsi.oen.model.message.MessageContext;

/**
 * Class to build {@link SearchTransactions}
 * @author [System Integration]
 */
public class SearchTransactionsRequestBuilder extends HaadRequestBuilder<SearchTransactions>
{
   /**
    * MessageContext used to get information to build transaction.
    * SearchTransactions class used for JAXBElement building(Declare type). 
    * @param messageContext
    */
   public SearchTransactionsRequestBuilder(MessageContext messageContext)
   {
      super(messageContext, SearchTransactions.class);
   }
   
   /**
    * Creates SearchTransactions based on the information in messageContext
    * Sets direction to 2(Received) and transaction status to 1 (not downloaded)
    * @param objectFactory used to create empty SearchTransactions
    * @param messageContext used to get information for created SearchTransactions
    * @return SearchTransactions
    * @see SearchTransactions
    */
   @Override
   protected SearchTransactions build(ObjectFactory objectFactory, MessageContext messageContext)
   {
      SearchTransactions searchTransactions = objectFactory.createSearchTransactions();

      searchTransactions.setLogin((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_LOGIN));
      searchTransactions.setPwd((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_PASSWORD));
      // set direction to 2 (received)
      searchTransactions.setDirection(2);
      
      searchTransactions.setCallerLicense((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID));
      messageContext.getMessageHeaders().set(MESSAGE_HEADER_POLL_CALLER_LICENSE, messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID));
      // set status to 1 (not downloaded)
      searchTransactions.setTransactionStatus(1);

      // set transactionId to 32 (prior authorization)
      searchTransactions.setTransactionID(32);
      messageContext.getMessageHeaders().set(MESSAGE_HEADER_POLL_TRANSACTION_TYPE, 32);
      //-1 indicates "unset"
      searchTransactions.setMinRecordCount(-1);
      searchTransactions.setMaxRecordCount(-1);
      
      return searchTransactions;
   }
}
