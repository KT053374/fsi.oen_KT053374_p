package com.cerner.fsi.oen.http.server.test;

import com.cerner.fsi.oen.http.client.HttpClientRequest.RequestMethod;
import com.cerner.fsi.oen.http.server.BaseHttpServerTest;

import org.apache.commons.io.IOUtils;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import static org.junit.Assert.assertEquals;

public class HttpServerTestUtils
{
   public static String sendMessage(URL url, String message) throws IOException
   {
      return sendMessage(url, message, 200);
   }

   public static String sendMessage(URL url, String message, int expectedResponseCode) throws IOException
   {
      return sendMessage(url, message, expectedResponseCode, true, true);
   }

   public static String sendMessage(URL url, String message, int expectedResponseCode, boolean readResponse, boolean forceClose)
           throws IOException {
      return sendMessage(url, message, expectedResponseCode, readResponse, forceClose, RequestMethod.POST);
   }

   public static String sendMessage(URL url, String message, int expectedResponseCode, boolean readResponse, boolean forceClose, RequestMethod method)
         throws IOException
   {
      HttpURLConnection conn = null;
      OutputStream out = null;
      try
      {
         conn = (HttpURLConnection) url.openConnection();
         conn.setDoOutput(true);
         conn.setInstanceFollowRedirects(false);
         conn.setRequestMethod(method.name());
         conn.setRequestProperty("Connection", "close");
         conn.setRequestProperty("User-Agent", BaseHttpServerTest.class.getName());
         conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
         conn.setRequestProperty("charset", "utf-8");
         conn.setUseCaches(false);

         byte[] messageBytes = message.getBytes("utf-8");
         conn.setRequestProperty("Content-Length", Integer.toString(messageBytes.length));

         if(method.equals(RequestMethod.POST))
         {
            out = new DataOutputStream(conn.getOutputStream());
            out.write(messageBytes);
            out.flush();
         }

         int responseCode = -1;

         if (expectedResponseCode > 0)
         {
            responseCode = conn.getResponseCode();
            assertEquals(expectedResponseCode, responseCode);
         }

         if (readResponse)
         {
            String response = IOUtils.toString(conn.getInputStream());
            System.err.println(response);
            return response;
         }
         else
         {
            return null;
         }
      }
      finally
      {
         if (forceClose)
         {
            if (out != null)
            {
               out.close();
            }
            if (conn != null)
            {
               conn.disconnect();
            }
         }
      }
   }
}
