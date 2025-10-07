package com.cerner.fsi.oen.http.client.apache;

import java.io.IOException;
import java.io.InputStream;

import org.apache.http.Header;

import com.cerner.fsi.oen.http.client.HttpEntity;

public class ApacheHttpEntity implements HttpEntity
{
   private final org.apache.http.HttpEntity entityImpl;

   public ApacheHttpEntity(org.apache.http.HttpEntity entityImpl)
   {
      this.entityImpl = entityImpl;
   }

   public InputStream getContent() throws IOException
   {
      return entityImpl.getContent();
   }

   public long getLength()
   {
      return entityImpl.getContentLength();
   }

   public String getCharset()
   {
      Header contentEncoding = entityImpl.getContentEncoding();
      return contentEncoding != null ? contentEncoding.getValue() : null;
   }

   public String getMimeType()
   {
      Header contentType = entityImpl.getContentType();
      return contentType != null ? contentType.getValue() : null;
   }

   public org.apache.http.HttpEntity getEntityImpl()
   {
      return entityImpl;
   }

}
