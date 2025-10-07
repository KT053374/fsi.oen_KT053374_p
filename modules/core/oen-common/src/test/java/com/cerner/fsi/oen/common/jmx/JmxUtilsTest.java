package com.cerner.fsi.oen.common.jmx;

import static org.junit.Assert.assertEquals;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;

import javax.management.remote.JMXServiceURL;

import org.junit.Test;

public class JmxUtilsTest
{
   @Test
   public void testGetServiceUrlInfo() throws MalformedURLException, URISyntaxException
   {
      _testGetServiceUrlInfo("service:jmx:rmi://spoon:1098/jndi/rmi://spoon:1098/controllerconnector");
      _testGetServiceUrlInfo("service:jmx:rmi://spoon/jndi/rmi://spoon:1098/controllerconnector");
      _testGetServiceUrlInfo("service:jmx:rmi:///jndi/rmi://spoon:1098/controllerconnector");
      _testGetServiceUrlInfo("service:jmx:rmi://spoon:1098/jndi/controllerconnector");
   }

   private void _testGetServiceUrlInfo(String serviceUrl) throws MalformedURLException, URISyntaxException
   {
      JMXServiceURL jmxServiceUrl = new JMXServiceURL(serviceUrl);

      printServiceUrl(jmxServiceUrl);

      String host = JmxUtils.getServiceUrlHost(serviceUrl);

      assertEquals("spoon", host);

      int port = JmxUtils.getServiceUrlPort(serviceUrl);

      assertEquals(1098, port);
   }

   @Test
   public void testBuildJmxServiceUrl() throws MalformedURLException, URISyntaxException
   {
      String serviceUrl = JmxUtils.buildServiceUrl("spoon", 1098, "controllerconnector");

      System.out.println("built JMXServiceURL: " + serviceUrl);

      printServiceUrl(new JMXServiceURL(serviceUrl));
   }

   @Test
   public void testReplaceUrlBeggining()
   {
      String url = JmxUtils.buildServiceUrl("provide", 8080, "junittest");

      String serviceUrl = JmxUtils.getServiceUrlPath(url);

      System.out.println("replaced service url " + serviceUrl);

      assertEquals("rmi://provide:8080/junittest", serviceUrl);
   }

   private static void printServiceUrl(JMXServiceURL jmxServiceUrl) throws URISyntaxException {
      System.out.println("JMXServiceURL [" + jmxServiceUrl + "]");
      System.out.println("\tprotocol: " + jmxServiceUrl.getProtocol());
      System.out.println("\thost: " + jmxServiceUrl.getHost());
      System.out.println("\tport: " + jmxServiceUrl.getPort());
      System.out.println("\tpath: " + jmxServiceUrl.getURLPath());

      URI url = new URI(jmxServiceUrl.getURLPath().replaceFirst("/jndi/", ""));
      System.out.println("URL Path");
      System.out.println("\thost: " + url.getHost());
      System.out.println("\tport: " + url.getPort());
      System.out.println("\tpath: " + url.getPath());
   }

}
