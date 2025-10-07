//package com.cerner.fsi.oen.test.functional.util;
//
//import java.io.IOException;
//import java.net.HttpURLConnection;
//import java.net.InetAddress;
//import java.net.URL;
//import java.net.UnknownHostException;
//import java.util.ArrayList;
//import java.util.Map;
//
//import com.cerner.fsi.oen.common.jmx.JmxUtils;
//import com.cerner.fsi.oen.controller.jmx.OenControllerMBean;
//
//public class TestOenConfigurationMaintainer
//{
//   private String remoteHost;
//
//   private OenControllerMBean endpoints;
//
//   private String[] generatedEndpointUrls;
//
//   private boolean verifyEndpoints = true;
//
//   private boolean init;
//
//   public void init() throws Exception
//   {
//      if (init)
//      {
//         return;
//      }
//
//      if (endpoints.length != serviceNames.length)
//      {
//         throw new IllegalStateException("endpoints.length[" + endpoints.length + "] != serviceNames.length[" + serviceNames.length
//               + "]");
//      }
//
//      existingProperties = new ArrayList<EndpointProperties>(endpoints.length);
//      generatedEndpointUrls = new String[endpoints.length];
//
//      initEndpointUrls();
//
//      init = true;
//   }
//
//   private void initEndpointUrls() throws IOException
//   {
//      for (int i = 0; i < endpoints.length; i++)
//      {
//         if (endpoints[i] != null)
//         {
//            existingProperties.add(new EndpointProperties(endpoints[i].getConnectionProperties(),
//                  endpoints[i].getProtocolProperties()));
//         }
//      }
//   }
//
//   private String constructLocalServiceUrl(String service) throws UnknownHostException
//   {
//      String host = JmxUtils.isBlankHost(remoteHost) ? InetAddress.getLocalHost().getCanonicalHostName() : remoteHost;
//
//      String endpointAddress = "http://" + host + ":9090/" + service;
//
//      return endpointAddress;
//   }
//
//   public void configureMockEndpointUrls() throws IOException
//   {
//      for (int i = 0; i < endpoints.length; i++)
//      {
//         if (endpoints[i] != null)
//         {
//            String generatedEndpointUrl = constructLocalServiceUrl(serviceNames[i]);
//            verifyEndpointUrlConnection(generatedEndpointUrl);
//
//            System.out.println("Setting endpoint URL [" + generatedEndpointUrl + "] for endpoint URL ["
//                  + existingProperties.get(i).connectionProperties.get("endpointAddress") + "]");
//            try
//            {
//               endpoints[i].setConnectionProperty("endpointAddress", generatedEndpointUrl);
//
//               if (generatedEndpointUrl.startsWith("https://"))
//               {
//                  endpoints[i].setConnectionProperty("sslEnabled", "true");
//               }
//               else
//               {
//                  endpoints[i].setConnectionProperty("sslEnabled", "false");
//               }
//
//               endpoints[i].setProtocolProperty("wsSecurityEnabled", "false");
//            }
//            finally
//            {
//               generatedEndpointUrls[i] = generatedEndpointUrl;
//            }
//         }
//      }
//   }
//
//   private void verifyEndpointUrlConnection(String endpointAddress) throws IOException
//   {
//      if (!verifyEndpoints)
//      {
//         return;
//      }
//
//      URL url = new URL(endpointAddress);
//      HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//      conn.setRequestMethod("OPTIONS");
//
//      System.out.println(String.format("Testing %s ...", url));
//
//      int responseCode = conn.getResponseCode();
//      if (responseCode < 0)
//      {
//         throw new IllegalStateException("Invalid HTTP response received from " + endpointAddress);
//      }
//   }
//
//   public void restoreEndpointUrls() throws IOException
//   {
//      if (init && endpoints != null)
//      {
//         for (int i = 0; i < endpoints.length; i++)
//         {
//            if (generatedEndpointUrls[i] != null)
//            {
//               Map<String, String> connectionProperties = existingProperties.get(i).connectionProperties;
//
//               endpoints[i].setConnectionProperty("endpointAddress", connectionProperties.get("endpointAddress"));
//               endpoints[i].setConnectionProperty("sslEnabled", existingProperties.get(i).connectionProperties.get("sslEnabled"));
//
//               Map<String, String> protocolProperties = existingProperties.get(i).protocolProperties;
//
//               endpoints[i].setProtocolProperty("wsSecurityEnabled", protocolProperties.get("wsSecurityEnabled"));
//            }
//         }
//      }
//   }
//
//   private static final class EndpointProperties
//   {
//      final Map<String, String> connectionProperties;
//
//      final Map<String, String> protocolProperties;
//
//      EndpointProperties(Map<String, String> connectionProperties, Map<String, String> protocolProperties)
//      {
//         this.connectionProperties = connectionProperties;
//         this.protocolProperties = protocolProperties;
//      }
//   }
//}
