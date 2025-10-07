package com.cerner.fsi.oen.http.client;

import java.net.URI;

public class HttpRequestParameters
{
   private URI requestUri;

   private Protocol protocol;

   private String elementCharset;

   private String contentCharset;

   private String userAgent;

   private Boolean strictTransferEncoding;

   private Boolean useExpectContinue;

   private Long waitForContinueTimeout;

   private Boolean chunked;

   public HttpRequestParameters()
   {
   }

   public URI getRequestUri()
   {
      return requestUri;
   }

   public void setRequestUri(URI requestUri)
   {
      this.requestUri = requestUri;
   }

   public Protocol getProtocol()
   {
      return protocol;
   }

   public void setProtocol(Protocol protocol)
   {
      this.protocol = protocol;
   }

   public String getElementCharset()
   {
      return elementCharset;
   }

   public void setElementCharset(String elementCharset)
   {
      this.elementCharset = elementCharset;
   }

   public String getContentCharset()
   {
      return contentCharset;
   }

   public void setContentCharset(String contentCharset)
   {
      this.contentCharset = contentCharset;
   }

   public String getUserAgent()
   {
      return userAgent;
   }

   public void setUserAgent(String userAgent)
   {
      this.userAgent = userAgent;
   }

   public Boolean getStrictTransferEncoding()
   {
      return strictTransferEncoding;
   }

   public void setStrictTransferEncoding(Boolean strictTransferEncoding)
   {
      this.strictTransferEncoding = strictTransferEncoding;
   }

   public Boolean getUseExpectContinue()
   {
      return useExpectContinue;
   }

   public void setUseExpectContinue(Boolean useExpectContinue)
   {
      this.useExpectContinue = useExpectContinue;
   }

   public Long getWaitForContinueTimeout()
   {
      return waitForContinueTimeout;
   }

   public void setWaitForContinueTimeout(Long waitForContinueTimeout)
   {
      this.waitForContinueTimeout = waitForContinueTimeout;
   }

   public Boolean getChunked()
   {
      return chunked;
   }

   public void setChunked(Boolean chunked)
   {
      this.chunked = chunked;
   }

   public String toString()
   {
      return "HttpRequestParameters [requestUri=" + requestUri + ", protocol=" + protocol + ", elementCharset=" + elementCharset
            + ", contentCharset=" + contentCharset + ", userAgent=" + userAgent + ", strictTransferEncoding="
            + strictTransferEncoding + ", useExpectContinue=" + useExpectContinue + ", waitForContinueTimeout="
            + waitForContinueTimeout + ", chunked=" + chunked + "]";
   }

   public enum Protocol
   {
      HTTP_1_0("HTTP/1.0"),
      HTTP_1_1("HTTP/1.1");

      private String line;

      Protocol(String line)
      {
         this.line = line;
      }

      public String getLine()
      {
         return line;
      }

      public String toString()
      {
         return getLine();
      }
   }
}
