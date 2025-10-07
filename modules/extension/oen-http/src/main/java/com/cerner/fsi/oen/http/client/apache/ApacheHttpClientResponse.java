package com.cerner.fsi.oen.http.client.apache;

import java.io.IOException;

import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;

import com.cerner.fsi.oen.http.client.HttpClientResponse;
import com.cerner.fsi.oen.http.client.HttpEntity;

public class ApacheHttpClientResponse implements HttpClientResponse
{
   private final int statusCode;

   private final NameValuePair[] headers;

   private final HttpEntity entity;

   private final HttpResponse responseImpl;

   org.apache.http.HttpEntity entityImpl;

   public ApacheHttpClientResponse(HttpResponse responseImpl) throws IOException
   {
      this.responseImpl = responseImpl;
      this.entityImpl = responseImpl.getEntity();
      this.statusCode = responseImpl.getStatusLine().getStatusCode();
      this.headers = createHeaders(responseImpl);
      this.entity = createEntity(entityImpl);
   }

   private NameValuePair[] createHeaders(HttpResponse responseImpl)
   {
      Header[] headerImpls = responseImpl.getAllHeaders();

      NameValuePair[] headers = new NameValuePair[headerImpls.length];

      for (int i = 0; i < headers.length; i++)
      {
         NameValuePair nvPair = new NameValuePair();
         nvPair.name = headerImpls[i].getName();
         nvPair.value = headerImpls[i].getValue();
         headers[i] = nvPair;
      }

      return headers;
   }

   private HttpEntity createEntity(org.apache.http.HttpEntity entityImpl) throws IOException
   {
      return entityImpl != null ? new ApacheHttpEntity(entityImpl) : null;
   }

   public void dispose() throws IOException
   {
      if (entityImpl != null)
      {
         EntityUtils.consume(entityImpl);
      }
   }

   public int getStatusCode()
   {
      return statusCode;
   }

   public NameValuePair[] getHeaders()
   {
      return headers;
   }

   public HttpEntity getEntity()
   {
      return entity;
   }

   public HttpResponse getResponseImpl()
   {
      return responseImpl;
   }
}
