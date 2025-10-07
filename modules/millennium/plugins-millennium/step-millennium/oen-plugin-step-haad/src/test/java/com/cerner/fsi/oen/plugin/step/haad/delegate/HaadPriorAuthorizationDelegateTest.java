
package com.cerner.fsi.oen.plugin.step.haad.delegate;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.system.enterprise.client.DomainCallException;

/**
 * Unit test for {@link HaadPriorAuthorizationDelegate}
 * @author [System Integration]
 *
 */
public class HaadPriorAuthorizationDelegateTest
{
   private static final String domain = "provide";

   @BeforeClass
   public static void initialize()
   {
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
   }

   /**
    * Uses request/reply  1202001.provide.priorAuthorizationSuccess.request/1202001.provide.priorAuthorizationSuccess.reply
    */
   @Test
   public void testSuccess()
   {
      String fileName ="existing_fileName_success";
      byte[] file = "file content".getBytes();
      String fileId = "123";
      double siHaadFilePollId = 10000;

      assertTrue(new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(domain));
   }

   /**
    * Uses request/reply  1202001.provide.priorAuthorizationFailure.request/1202001.provide.priorAuthorizationFailure.reply
    */
   @Test
   public void testFailure()
   {
      String fileName = "existing_fileName_failure";
      byte[] file = "file content".getBytes();
      String fileId = "123";
      double siHaadFilePollId = 10000;

      assertFalse(new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(domain));
   }

   
   /**
    * Intentionally uses request/reply template which does not exist in order to cause exception
    */
   @Test(expected = DomainCallException.class)
   public void testExceptionDifferentFileName()
   {
      String fileName = "none_existing_fileName";
      byte[] file = "file content".getBytes();
      String fileId = "123";
      double siHaadFilePollId = 10000;

      assertFalse(new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(domain));
   }
   
   /**
    * Intentionally uses request/reply template which does not exist in order to cause exception
    */
   @Test(expected = DomainCallException.class)
   public void testExceptionDifferentFileContent()
   {
      String fileName = "existing_fileName";
      byte[] file = "different file content".getBytes();
      String fileId = "123";
      double siHaadFilePollId = 10000;
      
      assertFalse(new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(domain));
   }
   
   /**
    * Intentionally uses request/reply template which does not exist in order to cause exception
    */
   @Test(expected = DomainCallException.class)
   public void testExceptionDifferentFileId()
   {
      String fileName = "existing_fileName";
      byte[] file = "different file content".getBytes();
      String fileId = "321";
      double siHaadFilePollId = 10000;
      
      assertFalse(new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(domain));
   }
   
   /**
    * Intentionally uses request/reply template which does not exist in order to cause exception
    */
   @Test(expected = DomainCallException.class)
   public void testExceptionDifferentSiHaadFilePollId()
   {
      String fileName = "existing_fileName";
      byte[] file = "file content".getBytes();
      String fileId = "123";
      double siHaadFilePollId = 20000;
      
      assertFalse(new HaadPriorAuthorizationDelegate(fileName, file, fileId, siHaadFilePollId, null).call(domain));
   }
}
