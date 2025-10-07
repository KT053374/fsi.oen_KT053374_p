
package com.cerner.fsi.oen.http.server.util;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletParameters;

public abstract class HttpUtils
{
   private HttpUtils()
   {
   }
   
   public static String sanitize(String input)
   {
      if(input != null)
      {
         return input.replaceAll("\\\\", "\\\\\\\\").replaceAll("\n", "[\\\\n]").replaceAll("\r", "[\\\\r]");
      }
      else
      {
         return null;
      }
   }
   
   public static String sanitize(HttpServletParameters input)
   {
      return sanitize(String.valueOf(input));
   }
}
