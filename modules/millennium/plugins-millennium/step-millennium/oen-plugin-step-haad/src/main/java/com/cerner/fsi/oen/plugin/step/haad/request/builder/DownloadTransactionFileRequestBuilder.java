package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import https.www_shafafiya_org.v2.DownloadTransactionFile;
import https.www_shafafiya_org.v2.ObjectFactory;

import com.cerner.fsi.oen.model.message.MessageContext;

/**
 * Class to build {@link DownloadTransactionFile}
 * @author [System Integration]
 */
public class DownloadTransactionFileRequestBuilder extends HaadRequestBuilder<DownloadTransactionFile>
{
   /**
    * MessageContext used to get information to build transaction.
    * DownloadTransactionFile class used for JAXBElement building(Declare type). 
    * @param messageContext
    */
   public DownloadTransactionFileRequestBuilder(MessageContext messageContext)
   {
      super(messageContext, DownloadTransactionFile.class);
   }

   /**
    * Creates DownloadTransactionFile based on the information in messageContext
    * @param objectFactory used to create empty DownloadTransactionFile
    * @param messageContext used to get information for created DownloadTransactionFile
    * @return DownloadTransactionFile
    * @see DownloadTransactionFile
    */
   @Override
   protected DownloadTransactionFile build(ObjectFactory objectFactory, MessageContext messageContext)
   {
      DownloadTransactionFile downloadTransactionFile = objectFactory.createDownloadTransactionFile();
      downloadTransactionFile.setLogin((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_LOGIN));
      downloadTransactionFile.setPwd((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_PASSWORD));
      downloadTransactionFile.setFileId((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID));

      return downloadTransactionFile;
   }
}
