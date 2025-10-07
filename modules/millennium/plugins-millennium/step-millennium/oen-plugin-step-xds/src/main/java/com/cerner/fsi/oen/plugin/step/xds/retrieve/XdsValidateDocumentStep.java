package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.helpers.DefaultHandler;

import com.cerner.fsi.common.constant.camm.ContentTypeKey;
import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.protocol.XdsRetrieveProtocol;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument.DocumentState;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes(XdsMessageLevelDocumentEvent.class)
public class XdsValidateDocumentStep extends BaseStep implements XdsMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(XdsValidateDocumentStep.class);
   
   private static final String SHA1_HASH_ZERO_LENGTH_DOCUMENT = "da39a3ee5e6b4b0d3255bfef95601890afd80709";

   @Property
   private volatile boolean validateSize = true;

   @Property
   private volatile boolean validateHash = true;

   @Property
   private volatile boolean validateParse = true;

   public XdsValidateDocumentStep()
   {
   }

   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      if (event instanceof XdsMessageLevelDocumentEvent)
      {
         validateDocument(event, ((XdsMessageLevelDocumentEvent) event).getDocument());
      }
      else
      {
         throw new IllegalArgumentException(event.toString());
      }
   }

   private void validateDocument(final MessageLevelEvent event, final XDSDocument document) throws XdsCorruptDocumentException,
         GeneralMessageLevelException
   {
      if (log.isTraceEnabled())
      {
         log.trace("[document = " + document + "]");
      }
      
      Protocol endpointProtocol = event.getEndpoint().getProtocol();
      
      boolean sizeAndHashValidaion = endpointProtocol instanceof  XdsRetrieveProtocol ?
              ((XdsRetrieveProtocol) endpointProtocol).isSizeAndHashValidation() : XdsRetrieveProtocol.DEFAULT_SIZE_AND_HASH_VALIDATION;
      
      boolean preParsing = endpointProtocol instanceof  XdsRetrieveProtocol ?
              ((XdsRetrieveProtocol) endpointProtocol).isPreParsing() : XdsRetrieveProtocol.DEFAULT_PRE_PARSING;
      
      
      if(!sizeAndHashValidaion)
      {
    	  if (!(document instanceof XDSOnDemandDocument))
          {
             if (validateSize)
             {
                validateSizeWithWarning(event, document);
             }

             if (validateHash)
             {
                validateHashWithWarning(event, document);
             }
          }
      }
      else {
      // Only check size and hash for stable, in case another system is erroneously
      // sending size and hash.
      if (!(document instanceof XDSOnDemandDocument))
      {
         if (validateSize)
         {
            validateSize(event, document);
         }

         if (validateHash)
         {
            validateHash(event, document);
         }
      }
      }
      if(!preParsing) 
      {
    	  if (validateParse)
          {
             validateParseWithWarning(event, document);
          }  
      }
      else {
      if (validateParse)
      {
         validateParse(event, document);
      }

      document.setState(DocumentState.VALIDATED);
      }
   }

   private static void validateSize(MessageLevelEvent event, XDSDocument document) throws XdsCorruptDocumentException
   {
      if (document.getSize() <= 0)
      {
         log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_size", document.getUniqueId()));
         return;
      }

      int docBytesSize = document.getDocument().length;

      if (document.getSize() > 0 && document.getSize() != docBytesSize)
      {
         throw new XdsCorruptDocumentException(XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, OenXdsStepI18n.get(
               "oen.step.xds.validate_document.err.size_mismatch", document.getUniqueId(), document.getSize(), docBytesSize),
               event.getMessageContext(), document);
      }
   }

   private static void validateHash(MessageLevelEvent event, XDSDocument document) throws XdsCorruptDocumentException,
         GeneralMessageLevelException
   {
      String hashValue = StringUtils.trim(document.getHash());
      if (StringUtils.isBlank(hashValue) || hashValue.equals("0") || hashValue.equals("-1"))
      {
         log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_hash", hashValue));
         return;
      }
      
      if(hashValue.equals(SHA1_HASH_ZERO_LENGTH_DOCUMENT))
      {
    	  log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.zero_length_file_document_hash",document.getHomeCommunityId(), document.getRepositoryUniqueId()));
    	  return;
      }

      char[] docBytesHash = null;

      boolean validHash = false;
      try
      {
         MessageDigest digest = MessageDigest.getInstance("SHA1");
         digest.update(document.getDocument());

         byte[] digestBytes = digest.digest();

         docBytesHash = Hex.encodeHex(digestBytes);

         validHash = MessageDigest.isEqual(digestBytes, Hex.decodeHex(document.getHash().toCharArray()));
      }
      catch (NoSuchAlgorithmException e)
      {
         throw new GeneralMessageLevelException(e, event.getMessageContext());
      }
      catch (DecoderException e)
      {
         throw new XdsCorruptDocumentException(XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_HASH_ERR, e,
               event.getMessageContext(), document);
      }

      if (!validHash)
      {
         throw new XdsCorruptDocumentException(XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_HASH_ERR, OenXdsStepI18n.get(
               "oen.step.xds.validate_document.err.hash_mismatch", document.getUniqueId(), document.getHash(),
               String.valueOf(docBytesHash)), event.getMessageContext(), document);
      }
   }

   private static void validateParse(MessageLevelEvent event, XDSDocument document) throws XdsCorruptDocumentException
   {
      if (!ContentTypeKey.XDOC_CDA.name().equals(document.getContentTypeKey()))
      {
         log.trace("Not CDA - cannot validate parseable.");

         return;
      }

      try
      {
         SAXParserFactory factory = SAXParserFactory.newInstance();
         factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
         factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

         SAXParser saxParser = factory.newSAXParser();
         saxParser.parse(new ByteArrayInputStream(document.getDocument()), new DefaultHandler(), event.getMessageContext()
               .getId()
               .toString());
      }
      catch (Exception e)
      {
         throw new XdsCorruptDocumentException(XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR, OenXdsStepI18n.get(
               "oen.step.xds.validate_document.err.unparseable", document.getUniqueId()), event.getMessageContext(), document);
      }
   }
   
   private static void validateSizeWithWarning(MessageLevelEvent event, XDSDocument document) throws XdsCorruptDocumentException
   {
      if (document.getSize() <= 0)
      {
         log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_size", document.getUniqueId()));
         return;
      }

      int docBytesSize = document.getDocument().length;

      if (document.getSize() > 0 && document.getSize() != docBytesSize)
      {
    	  log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.size_fail", document.getUniqueId(),document.getHomeCommunityId(),document.getRepositoryUniqueId(),document.getSize(), docBytesSize));
          return;
      }
   }

   private static void validateHashWithWarning(MessageLevelEvent event, XDSDocument document) throws XdsCorruptDocumentException,
         GeneralMessageLevelException
   {
      String hashValue = StringUtils.trim(document.getHash());
      if (StringUtils.isBlank(hashValue) || hashValue.equals("0") || hashValue.equals("-1"))
      {
         log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_hash", hashValue));
         return;
      }
      
      if(hashValue.equals(SHA1_HASH_ZERO_LENGTH_DOCUMENT))
      {
    	  log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.zero_length_file_document_hash",document.getHomeCommunityId(), document.getRepositoryUniqueId()));
    	  return;
      }

      char[] docBytesHash = null;

      boolean validHash = false;
      try
      {
         MessageDigest digest = MessageDigest.getInstance("SHA1");
         digest.update(document.getDocument());

         byte[] digestBytes = digest.digest();

         docBytesHash = Hex.encodeHex(digestBytes);

         validHash = MessageDigest.isEqual(digestBytes, Hex.decodeHex(document.getHash().toCharArray()));
      }
      catch (NoSuchAlgorithmException e)
      {
    	 log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.hash_algo_exception",document.getUniqueId(),document.getHomeCommunityId(), document.getRepositoryUniqueId())); 
         return;
      }
      catch (DecoderException e)
      {
    	  log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.hash_decoder_exception",document.getUniqueId(),document.getHomeCommunityId(), document.getRepositoryUniqueId()));
    	  return;
      }

      if (!validHash)
      {
    	  log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.hash_fail",document.getUniqueId(),document.getHomeCommunityId(), document.getRepositoryUniqueId(), document.getHash(),
                  String.valueOf(docBytesHash)));
    	  return;
      }
   }

   private static void validateParseWithWarning(MessageLevelEvent event, XDSDocument document) throws XdsCorruptDocumentException
   {
      if (!ContentTypeKey.XDOC_CDA.name().equals(document.getContentTypeKey()))
      {
         log.trace("Not CDA - cannot validate parseable.");

         return;
      }

      try
      {
         SAXParserFactory factory = SAXParserFactory.newInstance();
         factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
         factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

         SAXParser saxParser = factory.newSAXParser();
         saxParser.parse(new ByteArrayInputStream(document.getDocument()), new DefaultHandler(), event.getMessageContext()
               .getId()
               .toString());
      }
      catch (Exception e)
      {   if(e.getMessage()!= null) 
          {
    	     log.warn(e.getMessage());
          }   
    	  log.warn(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.parse_fail",document.getUniqueId(),document.getHomeCommunityId(), document.getRepositoryUniqueId()));
    	  return;
      }
   }

   public boolean isValidateSize()
   {
      return validateSize;
   }

   public void setValidateSize(boolean validateSize)
   {
      this.validateSize = validateSize;
   }

   public boolean isValidateHash()
   {
      return validateHash;
   }

   public void setValidateHash(boolean validateHash)
   {
      this.validateHash = validateHash;
   }

   public boolean isValidateParse()
   {
      return validateParse;
   }

   public void setValidateParse(boolean validateParse)
   {
      this.validateParse = validateParse;
   }

}
