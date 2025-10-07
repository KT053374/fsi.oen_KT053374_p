package com.cerner.fsi.oen.http.client.apache;

import java.io.IOException;
import java.net.MalformedURLException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import javax.net.ssl.SSLContext;

import org.apache.http.HttpVersion;
import org.apache.http.ProtocolVersion;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.conn.ssl.X509HostnameVerifier;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.CoreConnectionPNames;
import org.apache.http.params.CoreProtocolPNames;
import org.apache.http.params.HttpParams;

import com.cerner.fsi.oen.http.client.HttpClientConfig;
import com.cerner.fsi.oen.http.client.HttpClientInitException;
import com.cerner.fsi.oen.http.client.HttpRequestParameters;
import com.cerner.fsi.oen.http.client.HttpRequestParameters.Protocol;
import com.cerner.fsi.oen.security.ssl.SslSecurityUtils;

public class ApacheHttpClientUtils
{
   public static HttpParams createHttpParams(HttpClientConfig config)
   {
      HttpParams params = new BasicHttpParams();

      setHttpParams(params, config);
      setHttpParams(params, config.getDefaultRequestParameters());

      return params;
   }

   public static HttpParams createHttpParams(HttpRequestParameters requestParameters)
   {
      HttpParams params = new BasicHttpParams();

      setHttpParams(params, requestParameters);

      return params;
   }

   private static void setHttpParams(HttpParams params, HttpClientConfig config)
   {
      Integer connectionTimeout = config.getConnectionTimeout();
      if (connectionTimeout != null)
      {
         params.setParameter(CoreConnectionPNames.CONNECTION_TIMEOUT, connectionTimeout);
      }

      Integer socketBufferSize = config.getSocketBufferSize();
      if (socketBufferSize != null)
      {
         params.setParameter(CoreConnectionPNames.SOCKET_BUFFER_SIZE, socketBufferSize);
      }

      Integer soTimeout = config.getSoTimeout();
      if (soTimeout != null)
      {
         params.setParameter(CoreConnectionPNames.SO_TIMEOUT, soTimeout);
      }

      Integer soLinger = config.getSoLinger();
      if (soLinger != null)
      {
         params.setParameter(CoreConnectionPNames.SO_LINGER, soLinger);
      }

      Boolean soKeepAlive = config.getSoKeepAlive();
      if (soKeepAlive != null)
      {
         params.setParameter(CoreConnectionPNames.SO_KEEPALIVE, soKeepAlive);
      }

      Boolean tcpNoDelay = config.getTcpNoDelay();
      if (tcpNoDelay != null)
      {
         params.setParameter(CoreConnectionPNames.TCP_NODELAY, tcpNoDelay);
      }

      Integer minChunkSize = config.getMinChunkSize();
      if (minChunkSize != null)
      {
         params.setParameter(CoreConnectionPNames.MIN_CHUNK_LIMIT, minChunkSize);
      }
   }

   private static void setHttpParams(HttpParams params, HttpRequestParameters requestParameters)
   {
      Protocol protocol = requestParameters.getProtocol();
      if (protocol != null)
      {
         ProtocolVersion protocolVersion;

         switch (protocol)
         {
            case HTTP_1_0:
               protocolVersion = HttpVersion.HTTP_1_0;
               break;
            case HTTP_1_1:
               protocolVersion = HttpVersion.HTTP_1_1;
               break;
            default:
               throw new IllegalArgumentException(protocol.toString());
         }

         params.setParameter(CoreProtocolPNames.PROTOCOL_VERSION, protocolVersion);
      }

      String elementCharset = requestParameters.getElementCharset();
      if (elementCharset != null)
      {
         params.setParameter(CoreProtocolPNames.HTTP_ELEMENT_CHARSET, elementCharset);
      }

      String contentCharset = requestParameters.getContentCharset();
      if (contentCharset != null)
      {
         params.setParameter(CoreProtocolPNames.HTTP_CONTENT_CHARSET, contentCharset);
      }

      String userAgent = requestParameters.getUserAgent();
      if (userAgent != null)
      {
         params.setParameter(CoreProtocolPNames.USER_AGENT, userAgent);
      }

      Boolean strictTransferEncoding = requestParameters.getStrictTransferEncoding();
      if (strictTransferEncoding != null)
      {
         params.setParameter(CoreProtocolPNames.STRICT_TRANSFER_ENCODING, strictTransferEncoding);
      }

      Boolean useExpectContinue = requestParameters.getUseExpectContinue();
      if (useExpectContinue != null)
      {
         params.setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, useExpectContinue);
      }

      Long waitForContinueTimeout = requestParameters.getWaitForContinueTimeout();
      if (waitForContinueTimeout != null)
      {
         params.setParameter(CoreProtocolPNames.WAIT_FOR_CONTINUE, waitForContinueTimeout);
      }
   }

   public static SchemeRegistry createSchemeRegistry(HttpClientConfig config) throws HttpClientInitException
   {
      try
      {
         final SchemeRegistry schemeRegistry = new SchemeRegistry();

         if (config.isSslEnabled())
         {
            SSLContext sslContext = SslSecurityUtils.createSslContext(config);

            X509HostnameVerifier hostNameVerifier = config.isVerifyHost() ? SSLSocketFactory.STRICT_HOSTNAME_VERIFIER
                  : SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER;

            SSLSocketFactory sslSocketFactory = new SSLSocketFactory(sslContext, hostNameVerifier);

            schemeRegistry.register(new Scheme("https", 443, sslSocketFactory));
         }
         else
         {
            PlainSocketFactory socketFactory = new PlainSocketFactory();

            schemeRegistry.register(new Scheme("http", 80, socketFactory));
         }

         return schemeRegistry;
      }
      catch (KeyManagementException e)
      {
         throw new HttpClientInitException(e);
      }
      catch (UnrecoverableKeyException e)
      {
         throw new HttpClientInitException(e);
      }
      catch (NoSuchAlgorithmException e)
      {
         throw new HttpClientInitException(e);
      }
      catch (KeyStoreException e)
      {
         throw new HttpClientInitException(e);
      }
      catch (MalformedURLException e)
      {
         throw new HttpClientInitException(e);
      }
      catch (CertificateException e)
      {
         throw new HttpClientInitException(e);
      }
      catch (IOException e)
      {
         throw new HttpClientInitException(e);
      }
   }

}
