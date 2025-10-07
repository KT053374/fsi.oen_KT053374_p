package com.cerner.fsi.oen.common.util;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

public class UrlUtils
{
   public static File localUrltoFile(URL url)
   {
      if (url == null)
      {
         return null;
      }

      final File file = new File(urlToUri(url));
      if (!file.exists())
      {
         throw new IllegalArgumentException(url.toString());
      }

      return file;
   }

   public static URI urlToUri(URL url)
   {
      URI uri;
      try
      {
         uri = url.toURI();
      }
      catch (URISyntaxException e)
      {
         try
         {
            uri = new URI(url.getProtocol(), url.getUserInfo(), url.getHost(), url.getPort(), url.getPath(), url.getQuery(), url
                  .getRef());
         }
         catch (URISyntaxException e1)
         {
            throw new IllegalArgumentException(url.toString());
         }
      }

      return uri;
   }
}
