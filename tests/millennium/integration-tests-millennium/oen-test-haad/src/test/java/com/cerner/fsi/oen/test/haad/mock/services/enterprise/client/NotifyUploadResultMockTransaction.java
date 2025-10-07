
package com.cerner.fsi.oen.test.haad.mock.services.enterprise.client;

import java.util.Arrays;

import com.cerner.fsi.oen.plugin.step.haad.delegate.index.I_HAADResponse;
import com.cerner.system.enterprise.data.DeclarationFactory;
import com.cerner.system.enterprise.data.Instance;

public class NotifyUploadResultMockTransaction extends MadhatterClientMockTransaction
{
   private String authID;
   private String resultCode;
   private String errorMessage;
   private byte[] errorReport;
   private double transactionNbr;
   
   public NotifyUploadResultMockTransaction(int expectedOccurrences)
   {
      super(expectedOccurrences);
   }
   
   public NotifyUploadResultMockTransaction input(String authId, String resultCode, String errorMessage, byte[] errorReport, double transactionNbr)
   {
      this.authID = authId;
      this.resultCode = resultCode;
      this.errorMessage = errorMessage != null ? errorMessage : "";
      this.errorReport = errorReport != null ? errorReport : new byte[0];
      this.transactionNbr = transactionNbr;
      return this;
   }
   
   public NotifyUploadResultMockTransaction output()
   {
      return this;
   }
   
   @Override
   public NotifyUploadResultMockTransaction exception(RuntimeException exception)
   {
      return (NotifyUploadResultMockTransaction) super.exception(exception);
   }
   
   @Override
   public boolean matches(Instance input)
   {
      if(!equalsSafe(authID, input.getString(I_HAADResponse.HAADResponseReq.AUTHORIZATIONIDENT)))
      {
         return false;
      }
      
      if(!equalsSafe(resultCode, input.getString(I_HAADResponse.HAADResponseReq.RESULTCODE)))
      {
         return false;
      }
      
      if(!equalsSafe(errorMessage, input.getString(I_HAADResponse.HAADResponseReq.MESSAGETEXT)))
      {
         return false;
      }

      if(!Arrays.equals(errorReport, input.getAsIs(I_HAADResponse.HAADResponseReq.VALIDATIONFILE)))
      {
         return false;
      }
      
      if(this.transactionNbr != input.getDouble(I_HAADResponse.HAADResponseReq.TRANSACTIONNBR))
      {
         return false;
      }
      
      return true;
   }
   
   public static NotifyUploadResultMockTransaction fromInput(Instance instance)
   {
      return new NotifyUploadResultMockTransaction(0)
         .input(instance.getString(I_HAADResponse.HAADResponseReq.AUTHORIZATIONIDENT), 
                instance.getString(I_HAADResponse.HAADResponseReq.RESULTCODE), 
                instance.getString(I_HAADResponse.HAADResponseReq.MESSAGETEXT), 
                instance.getAsIs(I_HAADResponse.HAADResponseReq.VALIDATIONFILE),
                instance.getDouble(I_HAADResponse.HAADResponseReq.TRANSACTIONNBR));
   }

   @Override
   public Instance createOutput()
   {
      return DeclarationFactory.getFactory().createStruct().createInstance();
   }

   @Override
   public String getInputs()
   {
      return "NotifyUploadResultMockTransaction [authID=" + authID + ", resultCode=" + resultCode + ", errorMessage="
            + errorMessage + ", errorReport=<byte[]>" + ", transactionNbr="+transactionNbr+"]";
   }
   
   
}
