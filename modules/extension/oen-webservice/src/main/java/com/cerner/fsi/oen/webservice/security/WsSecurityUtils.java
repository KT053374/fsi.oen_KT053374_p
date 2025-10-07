package com.cerner.fsi.oen.webservice.security;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;

import org.apache.wss4j.common.ext.WSPasswordCallback;
import org.apache.wss4j.dom.handler.WSHandlerConstants;

import com.cerner.fsi.oen.webservice.security.WsSecurityOptions.WsSecurityAction;

public class WsSecurityUtils
{
   private static final String CRYPTO_SIG_PROP_REF_ID = "com.cerner.fsi.ws.security.crypto.signature.properties";

   public static Map<String, Object> createInboundWsHandlerMap(WsSecurityConfig config)
   {
      Map<String, Object> map = new HashMap<String, Object>();
      setWsHandlerMap(true, false, map, config);
      return map;
   }

   public static Map<String, Object> createInboundWsHandlerMap(WsSecurityParameters parameters)
   {
      Map<String, Object> map = new HashMap<String, Object>();
      setWsHandlerMap(true, false, map, parameters);
      return map;
   }

   public static Map<String, Object> createOutboundWsHandlerMap(WsSecurityConfig config)
   {
      Map<String, Object> map = new HashMap<String, Object>();
      setWsHandlerMap(false, true, map, config);
      return map;
   }

   public static Map<String, Object> createOutboundWsHandlerMap(WsSecurityParameters parameters)
   {
      Map<String, Object> map = new HashMap<String, Object>();
      setWsHandlerMap(false, true, map, parameters);
      return map;
   }

   public static Map<String, Object> createInboundOutboundWsHandlerMap(WsSecurityParameters parameters)
   {
      Map<String, Object> map = new HashMap<String, Object>();
      setWsHandlerMap(true, true, map, parameters);
      return map;
   }

   private static void setWsHandlerMap(boolean inbound, boolean outbound, Map<String, Object> map, WsSecurityConfig config)
   {
      setMapEntry(map, CRYPTO_SIG_PROP_REF_ID, config.getSignatureCryptoConfig() != null ? config.getSignatureCryptoConfig()
            .getProperties() : null);

      setWsHandlerMap(inbound, outbound, map, (WsSecurityOptions) config);
   }

   private static void setWsHandlerMap(boolean inbound, boolean outbound, Map<String, Object> map, WsSecurityParameters parameters)
   {
      setWsHandlerMap(inbound, outbound, map, (WsSecurityOptions) parameters);
   }

   private static void setWsHandlerMap(boolean inbound, boolean outbound, Map<String, Object> map, final WsSecurityOptions options)
   {
      if (inbound)
      {
         if (!outbound)
         {
            setMapEntry(map, WSHandlerConstants.ACTION, actionStringList(options.getInboundActions()));
         }

         // Timestamp configs used only inbound.
         setMapEntry(map, WSHandlerConstants.TTL_FUTURE_TIMESTAMP, options.getFutureTimeToLive());
         setMapEntry(map, WSHandlerConstants.TIMESTAMP_STRICT, options.isEnforceTimestampStrict());
      }

      if (outbound)
      {
         if (!inbound)
         {
            setMapEntry(map, WSHandlerConstants.ACTION, actionStringList(options.getOutboundActions()));
         }

         if (options.getUser() != null)
         {
            setMapEntry(map, WSHandlerConstants.USER, options.getUser());
         }
         else
         {
            // TODO temporarily use signature user for user though this should be configurable.
            setMapEntry(map, WSHandlerConstants.USER, options.getSignatureUser());
         }

         setMapEntry(map, WSHandlerConstants.SIGNATURE_USER, options.getSignatureUser());

         // Signature configs used only outbound.
         setMapEntry(map, WSHandlerConstants.SIGNATURE_USER, options.getSignatureUser());
         setMapEntry(map, WSHandlerConstants.SIG_ALGO, options.getSignatureAlgo());
         setMapEntry(map, WSHandlerConstants.SIG_DIGEST_ALGO, options.getSignatureDigestAlgo());
         setMapEntry(map, WSHandlerConstants.SIG_KEY_ID,
               options.getSignatureKeyIdentifier() != null ? options.getSignatureKeyIdentifier().value : null);
         setMapEntry(map, WSHandlerConstants.SIGNATURE_PARTS, options.getSignatureParts());

         // General certificate configs used only outbound.
         setMapEntry(map, WSHandlerConstants.USE_SINGLE_CERTIFICATE, options.isUseSingleCertificate());
         setMapEntry(map, WSHandlerConstants.PW_CALLBACK_REF, options.getSignaturePassword() != null ? new CallbackHandler()
         {
            @Override
            public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException
            {
               WSPasswordCallback passwordCallback = (WSPasswordCallback) callbacks[0];
               switch (passwordCallback.getUsage())
               {
                  case WSPasswordCallback.SIGNATURE:
                     passwordCallback.setPassword(options.getSignaturePassword());
                     break;
                  default:
                     throw new UnsupportedCallbackException(passwordCallback);
               }
            }
         } : null);

         setMapEntry(map, WSHandlerConstants.PASSWORD_TYPE, options.getPasswordType());

         setMapEntry(map, WSHandlerConstants.PW_CALLBACK_REF, options.getPassword() != null ? new CallbackHandler()
         {
            @Override
            public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException
            {
               WSPasswordCallback pc = (WSPasswordCallback) callbacks[0];
               pc.setPassword(options.getPassword());
            }
         } : null);

         // Timestamp configs used only outbound.
         setMapEntry(map, WSHandlerConstants.TTL_TIMESTAMP, options.getTimeToLive());
         setMapEntry(map, WSHandlerConstants.TIMESTAMP_PRECISION, options.isTimestampPrecisionMilliseconds());
      }

      // Signature crypto is used to sign and decode signatures inbound and outbound.
      setMapEntry(map, WSHandlerConstants.SIG_PROP_REF_ID, CRYPTO_SIG_PROP_REF_ID);

      // Signature confirmation is set outbound but checked on the inbound.
      setMapEntry(map, WSHandlerConstants.ENABLE_SIGNATURE_CONFIRMATION, options.isEnableSignatureConfirmation());

      // Certificate revocation lists are checked both inbound and outbound.
      setMapEntry(map, WSHandlerConstants.ENABLE_REVOCATION, options.isEnableCertRevocationCheck());
   }

   private static void setMapEntry(Map<String, Object> config, String name, Object value)
   {
      if (value != null)
      {
         if (value instanceof String)
         {
            if (((String) value).trim().length() > 0)
            {
               config.put(name, value);
            }
         }
         else if (value instanceof Boolean || value instanceof Number)
         {
            config.put(name, String.valueOf(value));
         }
         else
         {
            config.put(name, value);
         }
      }
   }

   private static String actionStringList(List<WsSecurityAction> actions)
   {
      StringBuilder actionStringList = new StringBuilder();

      for (WsSecurityAction action : actions)
      {
         actionStringList.append(action.value);
         actionStringList.append(" ");
      }

      return actionStringList.toString();
   }
}
