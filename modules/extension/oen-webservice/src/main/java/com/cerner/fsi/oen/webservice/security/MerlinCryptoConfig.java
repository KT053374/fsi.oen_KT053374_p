package com.cerner.fsi.oen.webservice.security;

import java.util.Properties;

public class MerlinCryptoConfig extends CryptoConfig
{
   @Override
   public Properties getProperties()
   {
      Properties properties = new Properties();

      setProperty(properties, CRYPTO_PROVIDER_PROPERTY, "org.apache.ws.security.components.crypto.Merlin");

      setProperty(properties, "org.apache.ws.security.crypto.merlin.keystore.file", keystore);
      setProperty(properties, "org.apache.ws.security.crypto.merlin.keystore.password", keystorePassword);
      setProperty(properties, "org.apache.ws.security.crypto.merlin.keystore.alias", keyAlias);
      // setProperty(properties, "org.apache.ws.security.crypto.merlin.keystore.private.password", keyPassword); // TODO
      setProperty(properties, "org.apache.ws.security.crypto.merlin.keystore.type", "jks");

      // TODO
      setProperty(properties, "org.apache.ws.security.crypto.merlin.load.cacerts", loadCaCerts);
      // setProperty(properties, "org.apache.ws.security.crypto.merlin.truststore.file", truststore);
      // setProperty(properties, "org.apache.ws.security.crypto.merlin.truststore.password", trustPassword);
      // setProperty(properties, "org.apache.ws.security.crypto.merlin.truststore.type", "jks");

      setProperty(properties, "org.apache.ws.security.crypto.merlin.x509crl.file", crlFile);

      return properties;
   }

}
