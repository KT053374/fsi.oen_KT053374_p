package com.cerner.fsi.oen.webservice.client.http;

import java.util.Map;

import com.cerner.fsi.oen.webservice.client.http.HttpSessionData.Cookie;
import com.cerner.fsi.oen.webservice.client.session.SessionData;
import com.cerner.fsi.oen.webservice.client.session.SessionData.SessionDataEntry;

public class HttpSessionData extends SessionData<Cookie>
{
   public HttpSessionData(Map<String, Cookie> entries)
   {
      super(entries);
   }

   public static class Cookie extends SessionDataEntry
   {
      private String path;

      private Integer maxAge;

      public String getPath()
      {
         return path;
      }

      public void setPath(String path)
      {
         this.path = path;
      }

      public Integer getMaxAge()
      {
         return maxAge;
      }

      public void setMaxAge(Integer maxAge)
      {
         this.maxAge = maxAge;
      }

      @Override
      public String toString()
      {
         return "Cookie [path=" + path + ", maxAge=" + maxAge + ", name=" + name + ", value=" + value + "]";
      }

   }

}
