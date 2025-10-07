package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import https.www_shafafiya_org.v2.ObjectFactory;
import https.www_shafafiya_org.v2.SetTransactionDownloaded;

import com.cerner.fsi.oen.model.message.MessageContext;

/**
 * Class to build {@link SetTransactionDownloaded}
 * @author [System Integration]
 */
public class SetTransactionDownloadedRequestBuilder extends HaadRequestBuilder<SetTransactionDownloaded>
{
   /**
    * MessageContext used to get information to build transaction.
    * SetTransactionDownloaded class used for JAXBElement building(Declare type). 
    * @param messageContext
    */
   public SetTransactionDownloadedRequestBuilder(MessageContext messageContext)
   {
      super(messageContext, SetTransactionDownloaded.class);
   }

   /**
    * Creates SetTransactionDownloaded based on the information in messageContext
    * @param objectFactory used to create empty SetTransactionDownloaded
    * @param messageContext used to get information for created SetTransactionDownloaded
    * @return SetTransactionDownloaded
    * @see SetTransactionDownloaded
    */
   @Override
   protected SetTransactionDownloaded build(ObjectFactory objectFactory, MessageContext messageContext)
   {
      SetTransactionDownloaded setTransactionDownloaded = objectFactory.createSetTransactionDownloaded();
      setTransactionDownloaded.setLogin((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_LOGIN));
      setTransactionDownloaded.setPwd((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_REQUEST_PASSWORD));
      setTransactionDownloaded.setFileId((String) messageContext.getMessageHeaders().get(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID));

      return setTransactionDownloaded;
   }
}
