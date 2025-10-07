package com.cerner.fsi.oen.plugin.connection.webservice.client;

import java.util.ArrayList;
import java.util.List;

import javax.xml.ws.soap.AddressingFeature;
import javax.xml.ws.soap.MTOMFeature;

import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
import com.cerner.fsi.oen.security.ssl.SslOptions;
import com.cerner.fsi.oen.webservice.client.soap.SoapBindingConfig;
import com.cerner.fsi.oen.webservice.client.soap.SoapBindingConfig.Version;
import com.cerner.fsi.oen.webservice.security.CryptoConfig;
import com.cerner.fsi.oen.webservice.security.MerlinCryptoConfig;
import com.cerner.fsi.oen.webservice.security.WsSecurityConfig;
import com.cerner.fsi.oen.webservice.security.WsSecurityOptions.KeyIdentifier;
import com.cerner.fsi.oen.webservice.security.WsSecurityOptions.WsSecurityAction;

public class WebserviceClientUtils
{
   public static void setSoapBindingConfig(SoapBindingConfig<?> soapBindingConfig, SoapProtocol protocol,
         SslOptions defaultSslOptions)
   {
      soapBindingConfig.getFeatures().add(
            new AddressingFeature(protocol.isWsAddressingEnabled(), protocol.isWsAddressingRequired()));
      soapBindingConfig.getFeatures().add(new MTOMFeature(protocol.isMtomEnabled(), protocol.getMtomThreshhold()));

      if (SoapProtocol.SOAP_VERSION_1_1.equals(protocol.getSoapVersion()))
      {
         soapBindingConfig.setVersion(Version.SOAP11);
      }
      else if (SoapProtocol.SOAP_VERSION_1_2.equals(protocol.getSoapVersion()))
      {
         soapBindingConfig.setVersion(Version.SOAP12);
      }
      else
      {
         throw new IllegalArgumentException(protocol.getSoapVersion());
      }
      
      if (protocol.getDefaultSoapAction() != null)
      {
         soapBindingConfig.getDefaultRequestParameters().setAction(protocol.getDefaultSoapAction());
      }

      soapBindingConfig.setMtom(protocol.isMtomEnabled());

      WsSecurityConfig securityConfig = soapBindingConfig.getWsSecurityConfig();
      securityConfig.setWsSecurityEnabled(protocol.isWsSecurityEnabled());
      securityConfig.setInboundActions(toWsSecurityActionList(protocol.getInboundWsSecurityActions()));
      securityConfig.setOutboundActions(toWsSecurityActionList(protocol.getOutboundWsSecurityActions()));

      //
      // Signature
      //

      if (isActionSet(WsSecurityAction.SIGNATURE, securityConfig))
      {
         boolean usingDefaultSslOptionsKeystore = protocol.getSignKeyStoreLocation() == null;
         boolean usingDefaultSslOptionsTruststore = protocol.getSignTrustLocation() == null;

         CryptoConfig signCrypto = new MerlinCryptoConfig();
         securityConfig.setSignatureCryptoConfig(signCrypto);
         signCrypto.setKeyAlias(protocol.getSignKeyAlias());
         signCrypto.setKeystore(toFilePath(usingDefaultSslOptionsKeystore ? defaultSslOptions.getKeystore()
               : protocol.getSignKeyStoreLocation()));
         signCrypto.setKeyPassword(usingDefaultSslOptionsKeystore ? defaultSslOptions.getKeyPassword()
               : protocol.getSignKeyPassword());
         signCrypto.setKeystorePassword(usingDefaultSslOptionsKeystore ? defaultSslOptions.getKeystorePassword()
               : protocol.getSignKeyStorePassword());
         signCrypto.setTruststore(toFilePath(usingDefaultSslOptionsTruststore ? defaultSslOptions.getTruststore()
               : protocol.getSignTrustLocation()));
         signCrypto.setTrustPassword(usingDefaultSslOptionsTruststore ? defaultSslOptions.getTrustPassword()
               : protocol.getSignTrustPassword());
         signCrypto.setCrlFile(protocol.getCrlFileLocation());
         signCrypto.setLoadCaCerts(protocol.getLoadDefaultTrust());

         securityConfig.setSignatureUser(protocol.getSignKeyAlias());
         securityConfig.setSignaturePassword(usingDefaultSslOptionsKeystore ? (defaultSslOptions.getKeyPassword() != null ? defaultSslOptions.getKeyPassword()
               : defaultSslOptions.getKeystorePassword())
               : protocol.getSignKeyPassword());
         securityConfig.setSignatureAlgo(protocol.getSignAlgorithm());
         securityConfig.setSignatureDigestAlgo(protocol.getSignDigest());
         securityConfig.setUseSingleCertificate(protocol.getUseSingleCertificate());
         securityConfig.setSignatureKeyIdentifier(protocol.getSignKeyIdentifier() != null ? KeyIdentifier.stringToValue(protocol.getSignKeyIdentifier())
               : null);
         securityConfig.setSignatureParts(protocol.getSignatureParts());
         securityConfig.setEnableSignatureConfirmation(protocol.getEnableSignatureConfirmation());
      }

      //
      // Timestamp
      //

      if (isActionSet(WsSecurityAction.TIMESTAMP, securityConfig))
      {
         securityConfig.setEnforceTimestampStrict(protocol.getEnforceTimestampStrict());
         securityConfig.setTimestampPrecisionMilliseconds(protocol.getSendTimestampMilliseconds());
         securityConfig.setTimeToLive(protocol.getTimeToLive());
      }
      
      //
      // Username Token
      //

      if (isActionSet(WsSecurityAction.USERNAME_TOKEN, securityConfig))
      {
         securityConfig.setPasswordType(protocol.getPasswordType());
      }
   }

   private static boolean isActionSet(WsSecurityAction action, WsSecurityConfig securityConfig)
   {
      return (securityConfig.getInboundActions() != null && securityConfig.getInboundActions().contains(action))
            || (securityConfig.getOutboundActions() != null && securityConfig.getOutboundActions().contains(action));
   }

   private static List<WsSecurityAction> toWsSecurityActionList(List<String> actionStrings)
   {
      List<WsSecurityAction> actions = new ArrayList<WsSecurityAction>();

      if (actionStrings != null)
      {
         for (String actionString : actionStrings)
         {
            WsSecurityAction action = WsSecurityAction.stringToValue(actionString);
            actions.add(action);
         }
      }

      return actions;
   }

   private static String toFilePath(String location)
   {
      if (location != null)
      {
         if (location.startsWith("file:"))
         {
            location = location.substring("file:".length());
         }
      }
      return location;
   }

}
