
package com.cerner.fsi.oen.test.haad.mock.services;

import org.junit.AssertionFailedError;

import org.junit.Assert;

import com.cerner.fsi.oen.test.haad.mock.services.db.SiHaadFilePollDBManagerMockTransactionRegistry;
import com.cerner.fsi.oen.test.haad.mock.services.db.SiHaadTransactionDBManagerMockTransactionRegistry;
import com.cerner.fsi.oen.test.haad.mock.services.enterprise.client.NotifyUploadResultMockRegistry;
import com.cerner.fsi.oen.test.haad.mock.services.enterprise.client.ProcessPriorAuthMockRegistry;
import com.cerner.fsi.oen.test.haad.mock.services.webservice.HaadWebservicesMockTransactionRegistry;


public class HaadComserverServiceMocks
{
   public static NotifyUploadResultMockRegistry notifyUploadResult(String domain)
   {
      return NotifyUploadResultMockRegistry.getRegistry(domain);
   }

   public static ProcessPriorAuthMockRegistry processPriorAuth(String domain)
   {
      return ProcessPriorAuthMockRegistry.getRegistry(domain);
   }
   
   public static SiHaadTransactionDBManagerMockTransactionRegistry siHaadTransactionDBManager(String domain)
   {
      return SiHaadTransactionDBManagerMockTransactionRegistry.getRegistry(domain);
   }
   
   public static SiHaadFilePollDBManagerMockTransactionRegistry siHaadFilePollDBManager(String domain)
   {
      return SiHaadFilePollDBManagerMockTransactionRegistry.getRegistry(domain);
   }
   
   public static HaadWebservicesMockTransactionRegistry haadWebservices(String domain)
   {
      return HaadWebservicesMockTransactionRegistry.getRegistry(domain);
   }
   
   public static void assertCalls(String domain)
   {
      StringBuilder message = new StringBuilder();
      
      try
      {
         notifyUploadResult(domain).assertCalls();
      }
      catch(AssertionFailedError e)
      {
         if(message.length() > 0)
         {
            message.append("\n\n");
         }
         
         message.append(e.getMessage());
      }
      
      try
      {
         siHaadTransactionDBManager(domain).assertCalls();
      }
      catch(AssertionFailedError e)
      {
         if(message.length() > 0)
         {
            message.append("\n\n");
         }
         
         message.append(e.getMessage());
      }
      
      try
      {
         siHaadFilePollDBManager(domain).assertCalls();
      }
      catch(AssertionFailedError e)
      {
         if(message.length() > 0)
         {
            message.append("\n\n");
         }
         
         message.append(e.getMessage());
      }
      
      try
      {
         processPriorAuth(domain).assertCalls();
      }
      catch(AssertionFailedError e)
      {
         if(message.length() > 0)
         {
            message.append("\n\n");
         }
         
         message.append(e.getMessage());
      }
      
      try
      {
         haadWebservices(domain).assertCalls();
      }
      catch(AssertionFailedError e)
      {
         if(message.length() > 0)
         {
            message.append("\n\n");
         }
         
         message.append(e.getMessage());
      }
      
      if(message.length() > 0)
      {
         Assert.fail(message.toString());
      }
   }
   
   public static void clear(String domain)
   {
      notifyUploadResult(domain).clear();
      siHaadTransactionDBManager(domain).clear();
      siHaadFilePollDBManager(domain).clear();
      processPriorAuth(domain).clear();
      haadWebservices(domain).clear();
   }
}
