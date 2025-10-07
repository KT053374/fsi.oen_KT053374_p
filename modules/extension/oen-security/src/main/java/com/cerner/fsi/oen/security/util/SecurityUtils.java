package com.cerner.fsi.oen.security.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.TrustManagerFactory;

public class SecurityUtils
{
   public static TrustManagerFactory createTrustManagerFactory(String truststore, String trustPassword) throws KeyStoreException,
         MalformedURLException, NoSuchAlgorithmException, CertificateException, IOException
   {
      // Configure Truststore

      TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());

      if (isValued(truststore))
      {
         KeyStore ks = loadKeystore(truststore, passwordChars(trustPassword));
         trustManagerFactory.init(ks);
      }
      else
      {
         // The truststore was not configured so attempt to use the JVM's default trust store.
         trustManagerFactory.init((KeyStore) null);
      }

      return trustManagerFactory;
   }

   public static KeyManagerFactory createKeyManagerFactory(String keystore, String keystorePassword, String keyPassword)
         throws UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, MalformedURLException,
         CertificateException, IOException
   {
      // Configure Keystore

      KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());

      if (isValued(keystore))
      {
         KeyStore ks = loadKeystore(keystore, keystorePassword != null ? passwordChars(keystorePassword)
               : passwordChars(keyPassword));
         keyManagerFactory.init(ks, keyPassword != null ? passwordChars(keyPassword) : passwordChars(keystorePassword));
      }

      return keyManagerFactory;
   }

   public static KeyStore loadKeystore(String location, char[] password) throws KeyStoreException, MalformedURLException,
         IOException, NoSuchAlgorithmException, CertificateException
   {
      KeyStore ks = KeyStore.getInstance("jks");

      if (!location.startsWith("file:"))
      {
         location = "file:" + location;
      }

      URL url = new URL(location);

      InputStream inputStream = url.openStream();
      try
      {
         ks.load(inputStream, password);
      }
      finally
      {
         try
         {
            inputStream.close();
         }
         catch (IOException e)
         {
            // ignore
         }
      }

      return ks;
   }

   protected static boolean isValued(String option)
   {
      return option != null && option.trim().length() > 0;
   }

   protected static char[] passwordChars(String password)
   {
      return password != null ? password.toCharArray() : new char[0];
   }
}
