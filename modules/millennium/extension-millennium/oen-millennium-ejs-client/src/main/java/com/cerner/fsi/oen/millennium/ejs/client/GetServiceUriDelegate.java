package com.cerner.fsi.oen.millennium.ejs.client;

import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;

/**
 * Delegate to allow a service call to OEN Management Server for uri/host/port
 * 
 * @author [System Integration]
 */
public class GetServiceUriDelegate implements ServiceDelegate
{
   public static final String REQUEST_NUMBER = "1244005";

   public GetServiceUriDelegate()
   {
   }

   @Override
   public void begin(ServiceCall call)
   {
   }

   /**
    * @see com.cerner.system.enterprise.client.ServiceDelegate#prepare(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public void prepare(Instance req)
   {

   }

   /**
    * Returns the server reply
    * 
    * @see com.cerner.system.enterprise.client.ServiceDelegate#translate(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public GetServiceUriReply translate(Instance rep)
   {
      GetServiceUriReply serverReply = new GetServiceUriReply();
      serverReply.setUrl(rep.getString(I_OenControl.getServiceUriReply.SERVICEURI));
      serverReply.setHost(rep.getString(I_OenControl.getServiceUriReply.SERVICEHOST));
      serverReply.setPort(rep.getLong(I_OenControl.getServiceUriReply.SERVICEPORT));
      return serverReply;
   }

   @Override
   public void error(Exception e)
   {
   }

   @Override
   public void end()
   {
   }

   public static class GetServiceUriReply
   {
      private String url;
      private String host;
      private long port;

      public GetServiceUriReply()
      {

      }

      public void setUrl(String serviceUrl)
      {
         url = serviceUrl;
      }

      public String getUrl()
      {
         return url;
      }

      public void setHost(String hostName)
      {
         host = hostName;
      }

      public String getHost()
      {
         return host;
      }

      public void setPort(long portNumber)
      {
         port = portNumber;
      }

      public long getPort()
      {
         return port;
      }

      @Override
      public String toString()
      {
         return "GetServiceUriReply [url=" + url + ", host=" + host + ", port=" + port + "]";
      }
   }
}
