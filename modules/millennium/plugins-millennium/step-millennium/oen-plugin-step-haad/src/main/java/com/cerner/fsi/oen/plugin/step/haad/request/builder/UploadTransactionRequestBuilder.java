package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import https.www_shafafiya_org.v2.ObjectFactory;
import https.www_shafafiya_org.v2.UploadTransaction;

import com.cerner.fsi.oen.model.message.MessageContext;

/**
 * Class to build UploadTransaction
 * @see UploadTransaction
 * @author Arndt, Brad
 */
public class UploadTransactionRequestBuilder extends HaadRequestBuilder<UploadTransaction>
{
   /**
    * MessageContext used to get information to build transaction.
    * UploadTransaction class used for JAXBElement building(Declare type). 
    * @param messageContext
    */
   public UploadTransactionRequestBuilder(MessageContext messageContext)
   {
      super(messageContext, UploadTransaction.class);
   }

   /**
    * Creates UploadTransaction based on the information in messageContext
    * @param objectFactory used to create empty UploadTransaction
    * @param messageContext used to get information for created UploadTransaction
    * @return uploadTransaction
    * @see UploadTransaction
    */
   @Override
   protected UploadTransaction build(ObjectFactory objectFactory, MessageContext messageContext)
   {
      UploadTransaction uploadTransaction = objectFactory.createUploadTransaction();

      uploadTransaction.setLogin((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_LOGIN));
      uploadTransaction.setPwd((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_PASSWORD));
      uploadTransaction.setFileName((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_FILE_NAME));
      uploadTransaction.setFileContent((byte[]) messageContext.getMessagePayload().getContent());

      return uploadTransaction;
   }
}
