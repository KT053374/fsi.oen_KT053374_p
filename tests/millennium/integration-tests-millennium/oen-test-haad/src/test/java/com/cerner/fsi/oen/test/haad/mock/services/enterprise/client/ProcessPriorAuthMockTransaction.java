
package com.cerner.fsi.oen.test.haad.mock.services.enterprise.client;

import java.util.Arrays;

import com.cerner.fsi.oen.plugin.step.haad.delegate.index.I_HAADPriorAuthorization;
import com.cerner.system.enterprise.data.Declaration;
import com.cerner.system.enterprise.data.DeclarationFactory;
import com.cerner.system.enterprise.data.Instance;

public class ProcessPriorAuthMockTransaction extends MadhatterClientMockTransaction
{
   //request
   private String fileName;
   private byte[] fileContent;
   private String fileId;
   private double siHaadFilePollId;
   
   //response
   short messageStatus;
   
   public ProcessPriorAuthMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public ProcessPriorAuthMockTransaction input(String fileName, byte[] fileContent, String fileId, long siHaadFilePollId)
   {
      input(fileName, fileContent, fileId, (double) siHaadFilePollId);
      return this;
   }
   
   public ProcessPriorAuthMockTransaction input(String fileName, byte[] fileContent, String fileId, double siHaadFilePollId)
   {
      this.fileName = fileName;
      this.fileContent = fileContent;
      this.fileId = fileId;
      this.siHaadFilePollId = siHaadFilePollId;
      return this;
   }
   
   public ProcessPriorAuthMockTransaction output(int messageStatus)
   {
      this.messageStatus = (short)messageStatus;
      return this;
   }
   
   @Override
   public ProcessPriorAuthMockTransaction exception(RuntimeException exception)
   {
      return (ProcessPriorAuthMockTransaction) super.exception(exception);
   }

   @Override
   public boolean matches(Instance input)
   {
      if(!equalsSafe(fileName, input.getString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILENAME)))
      {
         return false;
      }

      if(!Arrays.equals(fileContent, input.getAsIs(I_HAADPriorAuthorization.HAADPriorAuthReq.MESSAGE)))
      {
         return false;
      }
      
      if(!equalsSafe(fileId, input.getString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILEID))) 
      {
         return false;
      }
      
      if(siHaadFilePollId != input.getDouble(I_HAADPriorAuthorization.HAADPriorAuthReq.SI_HAAD_FILE_POLL_ID))
      {
         return false;
      }
      
      return true;
   }
   
   public static ProcessPriorAuthMockTransaction fromInput(Instance instance)
   {
      return new ProcessPriorAuthMockTransaction(0)
         .input(instance.getString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILENAME), 
                instance.getAsIs(I_HAADPriorAuthorization.HAADPriorAuthReq.MESSAGE),
                instance.getString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILEID),                  
                instance.getDouble(I_HAADPriorAuthorization.HAADPriorAuthReq.SI_HAAD_FILE_POLL_ID));   
   }

   @Override
   public Instance createOutput()
   {
      Instance reply = constructBlankReply();
      reply.setShort("messageStatus", this.messageStatus);
      return reply;
   }
   
   private static Instance constructBlankReply()
   {
      DeclarationFactory factory = DeclarationFactory.getFactory();
      return factory.createStruct(new Declaration[]{
               factory.createShort("messageStatus")})
             .createInstance();
   }

   @Override
   public String getInputs()
   {
      return "ProcessPriorAuthMockTransaction [fileName=" + fileName + ", fileContent=<byte[]>" + ", fileId=" + fileId + ", siHaadFilePollId=" + siHaadFilePollId + "]";
   }
}
