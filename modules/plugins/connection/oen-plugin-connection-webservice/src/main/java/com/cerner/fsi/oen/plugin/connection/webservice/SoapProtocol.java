package com.cerner.fsi.oen.plugin.connection.webservice;

import java.util.List;

import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.plugin.connection.webservice.i18n.OenWebserviceConnI18n;

@TypeDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.display")
@TypeDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.description")
public class SoapProtocol extends XmlProtocol
{
   protected static final String WS_SEC_KEY_IDENTIFIER_DIRECT_REFERENCE = "DirectReference";

   protected static final String WS_SEC_KEY_IDENTFIER_ISSUER_SERIAL = "IssuerSerial";

   protected static final String WS_SEC_ACTION_SIGNATURE = "Signature";

   protected static final String WS_SEC_ACTION_TIMESTAMP = "Timestamp";

   protected static final String WS_SEC_ACTION_USERNAME_TOKEN = "UsernameToken";
   
   protected static final String WS_SEC_ACTION_NO_SECURITY = "NoSecurity";

   protected static final String WS_SEC_PASSWORD_TYPE_PW_TEXT = WSConstants.PW_TEXT;

   protected static final String WS_SEC_PASSWORD_TYPE_PW_DIGEST = WSConstants.PW_DIGEST;

   public static final String SOAP_VERSION_1_1 = "1.1";

   public static final String SOAP_VERSION_1_2 = "1.2";

   public static final String DEFAULT_SOAP_VERSION = SOAP_VERSION_1_2;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.mtomenabled.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.mtomenabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean mtomEnabled;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.mtomthreshhold.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.mtomthreshhold.description")
   @PropertyRequired(false)
   protected int mtomThreshhold;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.wsaddressingenabled.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.wsaddressingenabled.description")
   @PropertyRequired(false)
   protected boolean wsAddressingEnabled;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.wsaddressingrequired.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.wsaddressingrequired.description")
   @PropertyRequired(false)
   protected boolean wsAddressingRequired;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.version.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.version.description")
   @PropertyRequired(false)
   @PropertyChoice( { SOAP_VERSION_1_1, SOAP_VERSION_1_2 })
   protected String soapVersion = DEFAULT_SOAP_VERSION;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.defaultsoapaction.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.defaultsoapaction.description")
   @PropertyRequired(false)
   protected String defaultSoapAction;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.wssecurityenabled.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.wssecurityenabled.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean wsSecurityEnabled = false;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.outboundwssecurityactions.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.outboundwssecurityactions.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   @PropertyChoice( { WS_SEC_ACTION_TIMESTAMP, WS_SEC_ACTION_SIGNATURE, WS_SEC_ACTION_USERNAME_TOKEN, WS_SEC_ACTION_NO_SECURITY })
   protected List<String> outboundWsSecurityActions;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.inboundwssecurityactions.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.inboundwssecurityactions.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   @PropertyChoice( { WS_SEC_ACTION_TIMESTAMP, WS_SEC_ACTION_SIGNATURE, WS_SEC_ACTION_NO_SECURITY })
   protected List<String> inboundWsSecurityActions;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeyalias.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeyalias.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String signKeyAlias;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeypassword.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeypassword.description")
   @PropertyRequired(false)
   protected String signKeyPassword;

   // TODO - create a choice using the XMLSignature class constants?
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signalgorithm.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signalgorithm.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected String signAlgorithm;

   // TODO - create a choice using the XMLSignature class constants?
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signdigest.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signdigest.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   protected String signDigest;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeystorelocation.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeystorelocation.description")
   @PropertyRequired(false)
   protected String signKeyStoreLocation;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeystorepassword.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeystorepassword.description")
   @PropertyRequired(false)
   protected String signKeyStorePassword;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signtrustlocation.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signtrustlocation.description")
   @PropertyRequired(false)
   protected String signTrustLocation;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signtrustpassword.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signtrustpassword.description")
   @PropertyRequired(false)
   protected String signTrustPassword;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeyidentifier.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signkeyidentifier.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   @PropertyChoice( { WS_SEC_KEY_IDENTFIER_ISSUER_SERIAL, WS_SEC_KEY_IDENTIFIER_DIRECT_REFERENCE })
   protected String signKeyIdentifier;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.crlfilelocation.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.crlfilelocation.description")
   @PropertyRequired(false)
   protected String crlFileLocation;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.loaddefaulttrust.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.loaddefaulttrust.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean loadDefaultTrust;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.enablesignatureconfirmation.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.enablesignatureconfirmation.description")
   @PropertyRequired(false)
   protected boolean enableSignatureConfirmation;

   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.usesinglecertificate.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.usesinglecertificate.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected boolean useSingleCertificate;

   /**
    * Time-To-Live is the time difference between creation and expiry time in the WSS Timestamp. The
    * time-to-live in seconds. After this time the SOAP request is invalid.
    */
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.timetolive.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.timetolive.description")
   @PropertyRequired(false)
   protected int timeToLive = 300;

   /**
    * Should timestamps have precision in milliseconds
    */
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.sendtimestampmilliseconds.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.sendtimestampmilliseconds.description")
   @PropertyRequired(false)
   protected boolean sendTimestampMilliseconds;

   /**
    * Set the value of this parameter to true to enable strict timestamp handling. Strict Timestamp
    * handling: throw an exception if a Timestamp contains an Expires element and the semantics of
    * the request are expired, i.e. the current time at the receiver is past the expires time.
    */
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.enforcetimestampstrict.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.enforcetimestampstrict.description")
   @PropertyRequired(false)
   protected boolean enforceTimestampStrict;

   /**
    * Set the value of this parameter to true to enable strict timestamp handling. Strict Timestamp
    * handling: throw an exception if a Timestamp contains an Expires element and the semantics of
    * the request are expired, i.e. the current time at the receiver is past the expires time.
    */
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signatureparts.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.signatureparts.description")
   @PropertyRequired(false)
   @PropertyRecommended(true)
   protected String signatureParts;

   /**
    *Sets {@link WSHandlerConstants#PASSWORD_TYPE} for WSS4j. Outbound only. The password type
    * specifies the encoding of the <code>UsernameToken</code> <code>Password</code>. The parameter
    * can be set to either {@link WSConstants#PW_DIGEST} or to {@link WSConstants#PW_TEXT}.
    */
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.passwordtype.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.soap.passwordtype.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   @PropertyChoice( { WS_SEC_PASSWORD_TYPE_PW_TEXT, WS_SEC_PASSWORD_TYPE_PW_DIGEST })
   protected String passwordType;

   public SoapProtocol()
   {
   }

   public SoapProtocol(List<String> elementPackages, String applicationProtocolName, String[] applicationProtocolVersion,
         String charset)
   {
      super(elementPackages, applicationProtocolName, applicationProtocolVersion, charset);
   }

   public SoapProtocol(boolean mtomEnabled, int mtomThreshhold, boolean wsAddressingEnabled, boolean wsAddressingRequired,
         String defaultSoapAction, String soapVersion, List<String> elementPackages, String applicationProtocolName,
         String[] applicationProtocolVersion, String charset)
   {
      super(elementPackages, applicationProtocolName, applicationProtocolVersion, charset);

      this.mtomEnabled = mtomEnabled;
      this.mtomThreshhold = mtomThreshhold;
      this.wsAddressingEnabled = wsAddressingEnabled;
      this.wsAddressingRequired = wsAddressingRequired;
      this.defaultSoapAction = defaultSoapAction;
      this.soapVersion = soapVersion;
   }

   public boolean isMtomEnabled()
   {
      return mtomEnabled;
   }

   public void setMtomEnabled(boolean mtomEnabled)
   {
      this.mtomEnabled = mtomEnabled;
   }

   public int getMtomThreshhold()
   {
      return mtomThreshhold;
   }

   public void setMtomThreshhold(int mtomThreshhold)
   {
      this.mtomThreshhold = mtomThreshhold;
   }

   public boolean isWsAddressingEnabled()
   {
      return wsAddressingEnabled;
   }

   public void setWsAddressingEnabled(boolean wsAddressingEnabled)
   {
      this.wsAddressingEnabled = wsAddressingEnabled;
   }

   public boolean isWsAddressingRequired()
   {
      return wsAddressingRequired;
   }

   public void setWsAddressingRequired(boolean wsAddressingRequired)
   {
      if (wsAddressingRequired)
         wsAddressingEnabled = true;

      this.wsAddressingRequired = wsAddressingRequired;
   }

   public String getSoapVersion()
   {
      return soapVersion;
   }

   public void setSoapVersion(String soapVersion)
   {
      if (!SOAP_VERSION_1_1.equals(soapVersion) && !SOAP_VERSION_1_2.equals(soapVersion))
      {
         throw new IllegalArgumentException("soapVersion = " + soapVersion);
      }

      this.soapVersion = soapVersion;
   }

   public String getDefaultSoapAction()
   {
      return defaultSoapAction;
   }

   public void setDefaultSoapAction(String defaultSoapAction)
   {
      this.defaultSoapAction = defaultSoapAction;
   }

   public boolean isWsSecurityEnabled()
   {
      return wsSecurityEnabled;
   }

   public void setWsSecurityEnabled(boolean wsSecurityEnabled)
   {
      this.wsSecurityEnabled = wsSecurityEnabled;
   }

   public List<String> getOutboundWsSecurityActions()
   {
      return outboundWsSecurityActions;
   }

   public void setOutboundWsSecurityActions(List<String> outboundWsSecurityActions)
   {
      this.outboundWsSecurityActions = outboundWsSecurityActions;
   }

   public List<String> getInboundWsSecurityActions()
   {
      return inboundWsSecurityActions;
   }

   public void setInboundWsSecurityActions(List<String> inboundWsSecurityActions)
   {
      this.inboundWsSecurityActions = inboundWsSecurityActions;
   }

   public String getSignKeyAlias()
   {
      return signKeyAlias;
   }

   public void setSignKeyAlias(String signKeyAlias)
   {
      this.signKeyAlias = signKeyAlias;
   }

   public String getSignKeyPassword()
   {
      return signKeyPassword;
   }

   public void setSignKeyPassword(String signKeyPassword)
   {
      this.signKeyPassword = signKeyPassword;
   }

   public String getSignAlgorithm()
   {
      return signAlgorithm;
   }

   public void setSignAlgorithm(String signAlgorithm)
   {
      this.signAlgorithm = signAlgorithm;
   }

   public String getSignDigest()
   {
      return signDigest;
   }

   public void setSignDigest(String signDigest)
   {
      this.signDigest = signDigest;
   }

   public String getSignKeyStoreLocation()
   {
      return signKeyStoreLocation;
   }

   public void setSignKeyStoreLocation(String signKeyStoreLocation)
   {
      this.signKeyStoreLocation = signKeyStoreLocation;
   }

   public String getSignKeyStorePassword()
   {
      return signKeyStorePassword;
   }

   public void setSignKeyStorePassword(String signKeyStorePassword)
   {
      this.signKeyStorePassword = signKeyStorePassword;
   }

   public String getSignTrustLocation()
   {
      return signTrustLocation;
   }

   public void setSignTrustLocation(String signTrustLocation)
   {
      this.signTrustLocation = signTrustLocation;
   }

   public String getSignTrustPassword()
   {
      return signTrustPassword;
   }

   public void setSignTrustPassword(String signTrustPassword)
   {
      this.signTrustPassword = signTrustPassword;
   }

   public String getCrlFileLocation()
   {
      return crlFileLocation;
   }

   public void setCrlFileLocation(String crlFileLocation)
   {
      this.crlFileLocation = crlFileLocation;
   }

   public boolean getLoadDefaultTrust()
   {
      return loadDefaultTrust;
   }

   public void setLoadDefaultTrust(boolean loadDefaultTrust)
   {
      this.loadDefaultTrust = loadDefaultTrust;
   }

   public boolean getEnableSignatureConfirmation()
   {
      return enableSignatureConfirmation;
   }

   public void setEnableSignatureConfirmation(boolean enableSignatureConfirmation)
   {
      this.enableSignatureConfirmation = enableSignatureConfirmation;
   }

   public boolean getUseSingleCertificate()
   {
      return useSingleCertificate;
   }

   public void setUseSingleCertificate(boolean useSingleCertificate)
   {
      this.useSingleCertificate = useSingleCertificate;
   }

   public String getSignKeyIdentifier()
   {
      return signKeyIdentifier;
   }

   public void setSignKeyIdentifier(String signKeyIdentifier)
   {
      this.signKeyIdentifier = signKeyIdentifier;
   }

   public int getTimeToLive()
   {
      return timeToLive;
   }

   public void setTimeToLive(int timeToLive)
   {
      this.timeToLive = timeToLive;
   }

   public boolean getSendTimestampMilliseconds()
   {
      return sendTimestampMilliseconds;
   }

   public void setSendTimestampMilliseconds(boolean sendTimestampMilliseconds)
   {
      this.sendTimestampMilliseconds = sendTimestampMilliseconds;
   }

   public boolean getEnforceTimestampStrict()
   {
      return enforceTimestampStrict;
   }

   public void setEnforceTimestampStrict(boolean enforceTimestampStrict)
   {
      this.enforceTimestampStrict = enforceTimestampStrict;
   }

   /**
    * Sets a string that contains the components of the transaction that should be signed. The
    * default behavior is to sign the body. The format is a list of semi-colon separated element
    * nanes that identify the elements to encrypt. A signature mode specifier and a namespace
    * identification, each inside a pair of curly brackets, may preceed each element name. Note that
    * the values are case sensitive. For example:
    * "{Element}{http://schemas.xmlsoap.org/soap/envelope/}Header" will sign the soap header. Also
    * note that leaving the namespace blank with default to the soap namespace.
    * 
    * @param signatureParts
    */
   public void setSignatureParts(String signatureParts)
   {
      this.signatureParts = signatureParts;
   }

   public String getSignatureParts()
   {
      return this.signatureParts;
   }

   public String getPasswordType()
   {
      return passwordType;
   }

   public void setPasswordType(String passwordType)
   {
      this.passwordType = passwordType;
   }

   @Override
   public String toString()
   {
      return getType().getSimpleName() + " [mtomEnabled=" + mtomEnabled + ", mtomThreshhold=" + mtomThreshhold
            + ", wsAddressingEnabled=" + wsAddressingEnabled + ", wsAddressingRequired=" + wsAddressingRequired + ", soapVersion="
            + soapVersion + ", defaultSoapAction=" + defaultSoapAction + ", wsSecurityEnabled=" + wsSecurityEnabled
            + ", outboundWsSecurityActions=" + outboundWsSecurityActions + ", inboundWsSecurityActions=" + inboundWsSecurityActions
            + ", signKeyAlias=" + signKeyAlias + ", signKeyPassword=" + signKeyPassword + ", signAlgorithm=" + signAlgorithm
            + ", signDigest=" + signDigest + ", signKeyStoreLocation=" + signKeyStoreLocation + ", signKeyStorePassword="
            + signKeyStorePassword + ", signTrustLocation=" + signTrustLocation + ", signTrustPassword=" + signTrustPassword
            + ", signKeyIdentifier=" + signKeyIdentifier + ", crlFileLocation=" + crlFileLocation + ", loadDefaultTrust="
            + loadDefaultTrust + ", enableSignatureConfirmation=" + enableSignatureConfirmation + ", useSingleCertificate="
            + useSingleCertificate + ", timeToLive=" + timeToLive + ", sendTimestampMilliseconds=" + sendTimestampMilliseconds
            + ", enforceTimestampStrict=" + enforceTimestampStrict + ", signatureParts=" + signatureParts + ", elementPackages="
            + elementPackages + ", passwordType=" + passwordType + ", " + getBaseToString() + "]";
   }

}
