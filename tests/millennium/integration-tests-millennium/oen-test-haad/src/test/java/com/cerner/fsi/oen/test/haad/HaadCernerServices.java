
package com.cerner.fsi.oen.test.haad;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.plugin.step.haad.delegate.HaadPriorAuthorizationDelegate;
import com.cerner.fsi.oen.plugin.step.haad.delegate.index.I_HAADPriorAuthorization;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.client.mock.handler.RequestHandler;
import com.cerner.system.enterprise.data.Declaration;
import com.cerner.system.enterprise.data.DeclarationFactory;
import com.cerner.system.enterprise.data.Instance;

public class HaadCernerServices
{
   private static Map<String,HaadPriorAuthorizationHandler> priorAuthHandlers = new HashMap<String, HaadCernerServices.HaadPriorAuthorizationHandler>();
   private static Map<String,HaadUploadResponseHandler> uploadHandlers = new HashMap<String, HaadCernerServices.HaadUploadResponseHandler>();

   public static HaadPriorAuthorizationHandler getPriorAuthorizationHandler(String domain)
   {
      HaadPriorAuthorizationHandler handler = priorAuthHandlers.get(domain);
      if(handler == null)
      {
         handler = new HaadPriorAuthorizationHandler();
         MockManager.registerHandler(HaadPriorAuthorizationDelegate.REQUEST_NUMBER, domain, handler);
         priorAuthHandlers.put(domain, handler);
      }
      
      return handler;
   }
   
   public static HaadUploadResponseHandler getUploadResponseHandler(String domain)
   {
      HaadUploadResponseHandler handler = uploadHandlers.get(domain);
      if(handler == null)
      {
         handler = new HaadUploadResponseHandler();
         MockManager.registerHandler("1202002", domain, handler);
         uploadHandlers.put(domain, handler);
      }
      
      return handler;
   }
   
   public static class HaadUploadResponseTransaction
   {
      public static class Request
      {
         String authID;
         int resultCode;
         String errorMessage;
         byte[] errorReport;
         
         public Request(String authID, int resultCode, String errorMessage, byte[] errorReport)
         {
            this.authID = authID;
            this.resultCode = resultCode;
            this.errorMessage = errorMessage;
            this.errorReport = errorReport;
         }

         @Override
         public int hashCode()
         {
            final int prime = 31;
            int result = 1;
            result = prime * result + ((authID == null) ? 0 : authID.hashCode());
            result = prime * result + ((errorMessage == null) ? 0 : errorMessage.hashCode());
            result = prime * result + Arrays.hashCode(errorReport);
            result = prime * result + resultCode;
            return result;
         }

         @Override
         public boolean equals(Object obj)
         {
            if (this == obj)
               return true;
            if (obj == null)
               return false;
            if (getClass() != obj.getClass())
               return false;
            Request other = (Request) obj;
            if (authID == null)
            {
               if (other.authID != null)
                  return false;
            }
            else if (!authID.equals(other.authID))
               return false;
            if (errorMessage == null)
            {
               if (other.errorMessage != null)
                  return false;
            }
            else if (!errorMessage.equals(other.errorMessage))
               return false;
            if (!Arrays.equals(errorReport, other.errorReport))
               return false;
            if (resultCode != other.resultCode)
               return false;
            return true;
         }
      }
      
      public static class Response
      {
         
      }
   }
   
   public static class HaadUploadResponseHandler implements RequestHandler
   {
      @Override
      public Instance handleRequest(Instance request)
      {
         return DeclarationFactory.getFactory().createStruct().createInstance();
      }
   }
   
   public static class HaadPriorAuthorizationTransaction
   {
      public static class Request
      {
         String fileName;
         byte[] fileContent;
         
         Request(String fileName, byte[] fileContent)
         {
            this.fileName = fileName;
            this.fileContent = fileContent;
         }
         
         @Override
         public int hashCode()
         {
            final int prime = 31;
            int result = 1;
            result = prime * result + Arrays.hashCode(fileContent);
            result = prime * result + ((fileName == null) ? 0 : fileName.hashCode());
            return result;
         }
         
         @Override
         public boolean equals(Object obj)
         {
            if (this == obj)
               return true;
            if (obj == null)
               return false;
            if (getClass() != obj.getClass())
               return false;
            Request other = (Request) obj;
            if (!Arrays.equals(fileContent, other.fileContent))
               return false;
            if (fileName == null)
            {
               if (other.fileName != null)
                  return false;
            }
            else if (!fileName.equals(other.fileName))
               return false;
            return true;
         }
      }
      
      public static class Reply
      {
         short status;
         
         Reply(short status)
         {
            this.status = status;
         }
      }
   }
   
   public static class HaadPriorAuthorizationHandler implements RequestHandler
   {
      Map<HaadPriorAuthorizationTransaction.Request, HaadPriorAuthorizationTransaction.Reply> transactions = 
            new HashMap<HaadPriorAuthorizationTransaction.Request, HaadPriorAuthorizationTransaction.Reply>();
      
      public void mock(String fileName, byte[] fileContent, 
                       short status)
      {
          HaadPriorAuthorizationTransaction.Request req = new HaadPriorAuthorizationTransaction.Request(fileName, fileContent);
          
          HaadPriorAuthorizationTransaction.Reply rep = new HaadPriorAuthorizationTransaction.Reply(status);
          
          transactions.put(req, rep);
      }
      
      public void clearMocks()
      {
         transactions.clear();
      }

      @Override
      public Instance handleRequest(Instance request)
      {
         HaadPriorAuthorizationTransaction.Request req = 
               new HaadPriorAuthorizationTransaction.Request(
                     request.getString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILENAME), 
                     request.getAsIs(I_HAADPriorAuthorization.HAADPriorAuthReq.MESSAGE));
         
         HaadPriorAuthorizationTransaction.Reply rep = transactions.get(req);
         Instance reply = null;
         if(rep != null)
         {
            reply = constructBlankReply();
            reply.setShort("messageStatus", rep.status);            
         }
         
         return reply;
      }
      
      private static Instance constructBlankReply()
      {
         DeclarationFactory factory = DeclarationFactory.getFactory();
         return factory.createStruct(new Declaration[]{
                  factory.createShort("messageStatus")})
                .createInstance();
      }
      
   }
}
