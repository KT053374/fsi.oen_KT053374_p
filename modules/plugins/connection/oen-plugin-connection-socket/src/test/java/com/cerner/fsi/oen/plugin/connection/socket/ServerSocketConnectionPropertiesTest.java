package com.cerner.fsi.oen.plugin.connection.socket;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

public class ServerSocketConnectionPropertiesTest
{
   private String localHostName = "test Host";
   private int localPort = 123987;
   private int receiveBufferSize = 256;
   private boolean reuseAddress = false;
   private int soTimeout = 60;
   private int sendBufferSize = 256;
   private int soLinger = 10;
   private boolean keepAlive = false;
   private boolean tcpNoDelay = false;
   private boolean sslEnabled = false;
   private String sslProtocol = "test protocol";
   private String keystore = "test keystore";
   private String keystorePassword = "test keystore password";
   private String keyPassword = "test key password";
   private boolean useKeystoreAsTruststore = false;
   private String truststore = "test trust store";
   private String trustPassword = "test trust password";
   private boolean loadCaCerts = false;
   private List<String> includeCypherFilters = new ArrayList<String>();
   private List<String> excludeCypherFilters = new ArrayList<String>();
   private boolean persistentEnabled = false;
   private long prepareConnectionTimeout = 60;
   private long closeConversationTimeout = 60;
   private int maxConnections = 10;

   private ServerSocketConnectionProperties testSSCProp;

   @Test
   public void test()
   {
      testSSCProp = new ServerSocketConnectionProperties("", 0, receiveBufferSize, reuseAddress, soTimeout, sendBufferSize,
            soLinger, keepAlive, tcpNoDelay, sslEnabled, sslProtocol, keystore, keystorePassword, keyPassword,
            useKeystoreAsTruststore, truststore, trustPassword, loadCaCerts, includeCypherFilters, excludeCypherFilters,
            persistentEnabled, prepareConnectionTimeout, closeConversationTimeout, 0);
      
      String testSSCPropToString = testSSCProp.toString();

      // validate toString method returned masked passwords.
      int beginPos = testSSCPropToString.indexOf("Password");
      while(beginPos != -1)
      {
         assertEquals("*****", testSSCPropToString.subSequence(beginPos + 9, beginPos + 14));
         beginPos = testSSCPropToString.indexOf("Password", beginPos + 9);
      }

      // clone current ServerSocketConnectionProperties.
      ServerSocketConnectionProperties clonedSSCProp = (ServerSocketConnectionProperties) testSSCProp.clone();

      // make sure they are equal at this point.
      Assert.assertTrue(testSSCProp.equals(clonedSSCProp));

      // set values to the testSSCProp.
      testSSCProp.setLocalHostName(localHostName);
      testSSCProp.setLocalPort(localPort);
      testSSCProp.setMaxConnections(maxConnections);
      
      // validate that the two ServerSocketConnectionProperties are not equal
      Assert.assertFalse(testSSCProp.equals(clonedSSCProp));

      // set values to clonedSSCProp.
      clonedSSCProp.setLocalHostName(localHostName);
      clonedSSCProp.setLocalPort(localPort);
      clonedSSCProp.setMaxConnections(maxConnections);

      // validate that the two ServerSocketConnectionAdapters are equal.
      Assert.assertTrue(testSSCProp.equals(clonedSSCProp));
   }
}
