package com.cerner.fsi.oen.security.ssl;

import java.io.IOException;
import java.net.MalformedURLException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

import com.cerner.fsi.oen.security.util.SecurityUtils;

public class SslSecurityUtils extends SecurityUtils
{
   public static SSLContext createSslContext(final SslOptions sslOptions) throws KeyManagementException, NoSuchAlgorithmException,
         KeyStoreException, MalformedURLException, CertificateException, IOException, UnrecoverableKeyException
   {
      if (!sslOptions.isSslEnabled())
      {
         return null;
      }

      // Create SSL Context

      final String sslProtocol = isValued(sslOptions.getSslProtocol()) ? sslOptions.getSslProtocol()
            : SslOptions.DEFAULT_SSL_PROTOCOL;

      SSLContext sslContext = SSLContext.getInstance(sslProtocol);

      TrustManagerFactory trustManagerFactory = createTrustManagerFactory(sslOptions.getTruststore(), sslOptions.getTrustPassword());
      KeyManagerFactory keyManagerFactory = createKeyManagerFactory(sslOptions.getKeystore(), sslOptions.getKeystorePassword(),
            sslOptions.getKeyPassword());

      sslContext.init(keyManagerFactory.getKeyManagers(), trustManagerFactory.getTrustManagers(), null);

      return sslContext;
   }
}
