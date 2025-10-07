package com.cerner.fsi.oen.webservice.security;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;

/**
 * @author Steve Schultes
 * @author [Foreign System Interfaces]
 */
public abstract class WsSecurityOptions
{
   public enum WsSecurityAction
   {
      NO_SECURITY("NoSecurity"),
      SIGNATURE("Signature"),
      TIMESTAMP("Timestamp"),
      USERNAME_TOKEN("UsernameToken");

      String value;

      WsSecurityAction(String value)
      {
         this.value = value;
      }

      public static WsSecurityAction stringToValue(String value)
      {
         for (WsSecurityAction a : WsSecurityAction.values())
            if (value != null && value.toLowerCase().equals(a.value.toLowerCase()))
               return a;
         return null;
      }
   }

   public enum KeyIdentifier
   {
      ISSUER_SERIAL("IssuerSerial"),
      DIRECT_REFERENCE("DirectReference");

      String value;

      KeyIdentifier(String value)
      {
         this.value = value;
      }

      public static KeyIdentifier stringToValue(String value)
      {
         for (KeyIdentifier k : KeyIdentifier.values())
            if (value != null && value.toLowerCase().equals(k.value.toLowerCase()))
               return k;
         return null;
      }
   }

   public static final List<WsSecurityAction> DEFAULT_ACTIONS = Collections.singletonList(WsSecurityAction.NO_SECURITY);

   public static final KeyIdentifier DEFAULT_KEY_IDENTIFIER = KeyIdentifier.DIRECT_REFERENCE;

   public static final boolean DEFAULT_ENABLE_SIGNATURE_CONFIRMATION = false;

   public static final boolean DEFAULT_USE_SINGLE_CERTIFICATE = true;

   public static final boolean DEFAULT_ENABLE_CERT_REVOCATION_CHECK = false;

   public static final int DEFAULT_TIME_TO_LIVE = 300; // 5 minutes

   public static final int DEFAULT_FUTURE_TIME_TO_LIVE = 60; // 1 minute

   public static final boolean DEFAULT_ENFORCE_TIMESTAMP_STRICT = true;

   public static final boolean DEFAULT_TIMESTAMP_PRECISION_MILLISECONDS = true;

   /**
    * WS-Security actions to be performed on the outbound request.
    */
   private List<WsSecurityAction> outboundActions = new LinkedList<WsSecurityAction>(DEFAULT_ACTIONS);

   /**
    * WS-Security actions to be performed on the inbound response.
    */
   private List<WsSecurityAction> inboundActions = new LinkedList<WsSecurityAction>(DEFAULT_ACTIONS);

   /*
    * Signature config
    */

   /**
    * Sets {@link WSHandlerConstants#USER} for WSS4j. Outbound only. The user sets the
    * <code>Username</code> for the <code>UsernameToken</code>.
    */
   private String user;

   /**
    * Sets {@link WSHandlerConstants#PASSWORD_TYPE} for WSS4j. Outbound only. The password type
    * specifies the encoding of the <code>UsernameToken</code> <code>Password</code>. The parameter
    * can be set to either {@link WSConstants#PW_DIGEST} or to {@link WSConstants#PW_TEXT}.
    */
   private String passwordType;

   /**
    * Sets <code>UsernameToken</code> <code>Password</code> for WSS4j. Outbound only.
    */
   private String password;

   /**
    * Sets {@link WSHandlerConstants#SIGNATURE_USER} for WSS4j. Outbound only. The alias that
    * identifies the private key and public certificate in the keystore.
    */
   private String signatureUser;

   /**
    * Sets the password returned by the {@link WSHandlerConstants#PW_CALLBACK_REF} for WSS4j.
    * Outbound only. The password to the private key and public certificate of the signature user in
    * the keystore.
    */
   private String signaturePassword;

   /**
    * Sets {@link WSHandlerConstants#SIG_ALGO} for WSS4j. Outbound only. The algorithm to use to
    * sign the request. When not valued, the signature algorithm specified by the certificate is
    * used.
    */
   private String signatureAlgo;

   /**
    * Sets {@link WSHandlerConstants#SIG_DIGEST_ALGO} for WSS4j. Outbound only. The digest algorithm
    * to use when signing the request.
    */
   private String signatureDigestAlgo;

   /**
    * Sets {@link WSHandlerConstants#SIG_KEY_ID} for WSS4j. Outbound only. This configures how the
    * public certificate will be sent to the server. There are only two valid options:
    * DirectReference and IssuerSerial. IssuerSerial requires that the server has the public
    * certificate in one of its keystores. DirectReference sends the public certificate as part of
    * the request so that the server does not need to have the public certificate.
    */
   private KeyIdentifier signatureKeyIdentifier = DEFAULT_KEY_IDENTIFIER;

   /**
    * Sets {@link WSHandlerConstants#ENABLE_SIGNATURE_CONFIRMATION} for WSS4j. Inbound and Outbound.
    * This enables the signature confirmation element in the response. It is used for verifying that
    * the response was for the original request sent.
    */
   private boolean enableSignatureConfirmation = DEFAULT_ENABLE_SIGNATURE_CONFIRMATION;

   /**
    * Sets {@link WSHandlerConstants#SIGNATURE_PARTS} for WSS4j. Outbound only. A string that
    * contains the components of the transaction that should be signed. The default behavior is to
    * sign the body. The format is a list of semi-colon separated element nanes that identify the
    * elements to encrypt. A signature mode specifier and a namespace identification, each inside a
    * pair of curly brackets, may preceed each element name. Note that the values are case
    * sensitive. For example: "{Element}{http://schemas.xmlsoap.org/soap/envelope/}Header" will sign
    * the soap header. Also note that leaving the namespace blank with default to the soap
    * namespace.
    * <p>
    * Refer to the WSS4J documentation for more info:
    * <p>
    * http://ws.apache.org/wss4j/apidocs/org/apache/ws/security/handler/WSHandlerConstants.html
    */
   private String signatureParts;

   /*
    * General certificate config
    */

   /**
    * Sets {@link WSHandlerConstants#USE_SINGLE_CERTIFICATE} for WSS4j. Outbound only. This is used
    * in combination with the key identifier type of DirectReference. It indicates whether just the
    * public certificate the full certificate chain should be sent. WSS4J defaults this to true.
    */
   private boolean useSingleCertificate = DEFAULT_USE_SINGLE_CERTIFICATE;

   /**
    * Sets {@link WSHandlerConstants#ENABLE_REVOCATION} for WSS4j. Inbound and Outbound. This
    * enables checking the certificate revocation list when verifying the trust chain of
    * certificates.
    */
   private boolean enableCertRevocationCheck = DEFAULT_ENABLE_CERT_REVOCATION_CHECK;

   /*
    * Timestamp config
    */

   /**
    * Sets {@link WSHandlerConstants#TTL_TIMESTAMP} for WSS4j. Outbound only. Time-To-Live is the
    * time difference between creation and expiry time in the WSS Timestamp. The time-to-live in
    * seconds. After this time the SOAP request is invalid.
    */
   private int timeToLive = DEFAULT_TIME_TO_LIVE;

   /**
    * Sets {@link WSHandlerConstants#TTL_FUTURE_TIMESTAMP} for WSS4j. Inbound only. Specifies the
    * time in seconds in the future within which the Created time of an incoming Timestamp is valid.
    * Helps when clocks are slightly askew. Set to 0 to reject all future-created timestamps.
    */
   private int futureTimeToLive = DEFAULT_FUTURE_TIME_TO_LIVE;

   /**
    * Sets {@link WSHandlerConstants#TIMESTAMP_PRECISION} for WSS4j. Outbound only. Should
    * timestamps have precision in milliseconds
    */
   private boolean timestampPrecisionMilliseconds = DEFAULT_TIMESTAMP_PRECISION_MILLISECONDS;

   /**
    * Sets {@link WSHandlerConstants#TIMESTAMP_STRICT} for WSS4j. Inbound only. Set the value of
    * this parameter to true to enable strict timestamp handling. Strict Timestamp handling: throw
    * an exception if a Timestamp contains an Expires element and the semantics of the request are
    * expired, i.e. the current time at the receiver is past the expires time.
    */
   private boolean enforceTimestampStrict = DEFAULT_ENFORCE_TIMESTAMP_STRICT;

   public List<WsSecurityAction> getOutboundActions()
   {
      return outboundActions;
   }

   public void setOutboundActions(List<WsSecurityAction> outboundActions)
   {
      this.outboundActions = outboundActions;
   }

   public List<WsSecurityAction> getInboundActions()
   {
      return inboundActions;
   }

   public void setInboundActions(List<WsSecurityAction> inboundActions)
   {
      this.inboundActions = inboundActions;
   }

   public String getUser()
   {
      return user;
   }

   public void setUser(String user)
   {
      this.user = user;
   }

   public String getPasswordType()
   {
      return passwordType;
   }

   public void setPasswordType(String passwordType)
   {
      this.passwordType = passwordType;
   }

   public String getPassword()
   {
      return password;
   }

   public void setPassword(String password)
   {
      this.password = password;
   }

   public String getSignatureUser()
   {
      return signatureUser;
   }

   public void setSignatureUser(String signatureUser)
   {
      this.signatureUser = signatureUser;
   }

   public String getSignaturePassword()
   {
      return signaturePassword;
   }

   public void setSignaturePassword(String signaturePassword)
   {
      this.signaturePassword = signaturePassword;
   }

   public String getSignatureAlgo()
   {
      return signatureAlgo;
   }

   public void setSignatureAlgo(String signatureAlgo)
   {
      this.signatureAlgo = signatureAlgo;
   }

   public String getSignatureDigestAlgo()
   {
      return signatureDigestAlgo;
   }

   public void setSignatureDigestAlgo(String signatureDigestAlgo)
   {
      this.signatureDigestAlgo = signatureDigestAlgo;
   }

   public KeyIdentifier getSignatureKeyIdentifier()
   {
      return signatureKeyIdentifier;
   }

   public void setSignatureKeyIdentifier(KeyIdentifier signatureKeyIdentifier)
   {
      this.signatureKeyIdentifier = signatureKeyIdentifier;
   }

   public boolean isEnableSignatureConfirmation()
   {
      return enableSignatureConfirmation;
   }

   public void setEnableSignatureConfirmation(boolean enableSignatureConfirmation)
   {
      this.enableSignatureConfirmation = enableSignatureConfirmation;
   }

   public String getSignatureParts()
   {
      return signatureParts;
   }

   public void setSignatureParts(String signatureParts)
   {
      this.signatureParts = signatureParts;
   }

   public boolean isUseSingleCertificate()
   {
      return useSingleCertificate;
   }

   public void setUseSingleCertificate(boolean useSingleCertificate)
   {
      this.useSingleCertificate = useSingleCertificate;
   }

   public boolean isEnableCertRevocationCheck()
   {
      return enableCertRevocationCheck;
   }

   public void setEnableCertRevocationCheck(boolean enableCertRevocationCheck)
   {
      this.enableCertRevocationCheck = enableCertRevocationCheck;
   }

   public int getTimeToLive()
   {
      return timeToLive;
   }

   public void setTimeToLive(int timeToLive)
   {
      this.timeToLive = timeToLive;
   }

   public int getFutureTimeToLive()
   {
      return futureTimeToLive;
   }

   public void setFutureTimeToLive(int futureTimeToLive)
   {
      this.futureTimeToLive = futureTimeToLive;
   }

   public boolean isEnforceTimestampStrict()
   {
      return enforceTimestampStrict;
   }

   public void setEnforceTimestampStrict(boolean enforceTimestampStrict)
   {
      this.enforceTimestampStrict = enforceTimestampStrict;
   }

   public boolean isTimestampPrecisionMilliseconds()
   {
      return timestampPrecisionMilliseconds;
   }

   public void setTimestampPrecisionMilliseconds(boolean timestampPrecisionMilliseconds)
   {
      this.timestampPrecisionMilliseconds = timestampPrecisionMilliseconds;
   }
}
