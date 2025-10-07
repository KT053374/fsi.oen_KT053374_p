package com.cerner.fsi.oen.plugin.step.haad.delegate;

import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.exception.VerifyException;

/**
 * Unit test for {@link HaadNotifyUploadResultDelegate}
 * 
 * @author [System Integration]
 */
public class HaadNotifyUploadResultDelegateTest
{
   private static final String domain = "provide";

   @BeforeClass
   public static void initialize()
   {
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
   }

   /**
    * Uses request/reply 1202002.provide.success.request/1202002.provide.success.reply
    */
   @Test
   public void testSuccess()
   {
      String authID = "123456789";
      String resultCode = "0";
      String errorMessage = "this is success message";
      byte[] errorReport = "this is success report".getBytes();
      double transactionId = 111;
      

      assertTrue(new HaadNotifyUploadResultDelegate(authID, resultCode, errorMessage, errorReport, transactionId, null).call(domain));
   }
   
   /**
    * Uses 1202002.provide.NullErrorMessageAndErrorReport.request.xml/1202002.provide.NullErrorMessageAndErrorReport.reply.xml
    */
   @Test
   public void testSuccessWithNullErrorMessageAndErrorReport()
   {
      String authID = "123456789";
      String resultCode = "0";
      String errorMessage = null;
      byte[] errorReport = null;
      double transactionId = 1234;

      assertTrue(new HaadNotifyUploadResultDelegate(authID, resultCode, errorMessage, errorReport, transactionId, null).call(domain));
   }

   /**
    * Intentionally uses null authID to cause exception.
    */
   @Test(expected = VerifyException.class)
   public void testConstructorNullauthID()
   {
      String authID = null;
      String resultCode = "0";
      String errorMessage = "this is success message";
      byte[] errorReport = "this is success report".getBytes();
      double transactionId = 1234;

      new HaadNotifyUploadResultDelegate(authID, resultCode, errorMessage, errorReport, transactionId, null);
   }
   
   /**
    * Intentionally uses request/reply template which does not exist in order to cause exception
    */
   @Test(expected = DomainCallException.class)
   public void testException()
   {
      String authID = "987654321";
      String resultCode = "0";
      String errorMessage = "this is success message";
      byte[] errorReport = "this is success report".getBytes();
      double transactionId = 1234;

      new HaadNotifyUploadResultDelegate(authID, resultCode, errorMessage, errorReport, transactionId, null).call(domain);
   }
}
