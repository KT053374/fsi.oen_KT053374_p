package com.cerner.fsi.oen.http.client;

import java.io.IOException;
import java.io.InputStream;

public interface HttpEntity
{
   InputStream getContent() throws IOException;

   long getLength();

   String getMimeType();

   String getCharset();
}