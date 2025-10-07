package com.cerner.fsi.oen.webservice.security;

import java.util.Properties;

public abstract class CryptoConfig
{
   protected static final String CRYPTO_PROVIDER_PROPERTY = "org.apache.ws.security.crypto.provider";

   protected String keystore;

   protected String keystorePassword;

   protected String keyPassword;

   protected String keyAlias;

   protected String truststore;

   protected String trustPassword;

   protected boolean loadCaCerts;

   protected String crlFile;

   public CryptoConfig()
   {
   }

   public abstract Properties getProperties();

   protected static void setProperty(Properties properties, String name, Object value)
   {
      String stringValue = value != null ? String.valueOf(value) : null;
      if (stringValue != null && stringValue.trim().length() > 0)
      {
         properties.setProperty(name, stringValue);
      }
   }

   public String getKeystore()
   {
      return keystore;
   }

   public void setKeystore(String keystore)
   {
      this.keystore = keystore;
   }

   public String getKeystorePassword()
   {
      return keystorePassword;
   }

   public void setKeystorePassword(String keystorePassword)
   {
      this.keystorePassword = keystorePassword;
   }

   public String getKeyPassword()
   {
      return keyPassword;
   }

   public void setKeyPassword(String keyPassword)
   {
      this.keyPassword = keyPassword;
   }

   public String getKeyAlias()
   {
      return keyAlias;
   }

   public void setKeyAlias(String keyAlias)
   {
      this.keyAlias = keyAlias;
   }

   public String getTruststore()
   {
      return truststore;
   }

   public void setTruststore(String truststore)
   {
      this.truststore = truststore;
   }

   public String getTrustPassword()
   {
      return trustPassword;
   }

   public void setTrustPassword(String trustPassword)
   {
      this.trustPassword = trustPassword;
   }

   public boolean isLoadCaCerts()
   {
      return loadCaCerts;
   }

   public void setLoadCaCerts(boolean loadCaCerts)
   {
      this.loadCaCerts = loadCaCerts;
   }

   public String getCrlFile()
   {
      return crlFile;
   }

   public void setCrlFile(String crlFile)
   {
      this.crlFile = crlFile;
   }

}
