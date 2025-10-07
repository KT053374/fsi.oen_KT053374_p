
package com.cerner.fsi.oen.plugin.step.haad.delegate;

import com.cerner.fsi.common.delegate.base.SiBaseServiceDelegate;
import com.cerner.fsi.common.status.SiStatusItem;
import com.cerner.fsi.oen.plugin.step.haad.delegate.index.I_HAADPriorAuthorization;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.enterprise.data.Instance;

/**
 * Service call to EJS for DownloadTransactionFileResponse
 * @author [System Integration]
 */
public class HaadPriorAuthorizationDelegate extends SiBaseServiceDelegate<Boolean>
{
   
   private final String fileName;
   private final byte[] file;
   private final String fileId;
   private final double si_haad_file_poll_id;

   public static final String REQUEST_NUMBER = "1202001";
   
   /**
    * @param fileName file name. Cannot be null
    * @param file file contents
    * @param status - A status item to which to append any status events which occur during processing (<i>Optional</i>)
    */
   public HaadPriorAuthorizationDelegate(String fileName, byte[] file, String fileId, double si_haad_file_poll_id, SiStatusItem status)
   {
      super(status);
      this.fileName = fileName;
      this.file = file;
      this.fileId = fileId;
      this.si_haad_file_poll_id = si_haad_file_poll_id;
   }

   /**
    * @see com.cerner.system.enterprise.client.ServiceDelegate#prepare(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public void prepare(Instance req)
   {
      req.setString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILENAME, fileName);
      req.setAsIs(I_HAADPriorAuthorization.HAADPriorAuthReq.MESSAGE, file);
      req.setString(I_HAADPriorAuthorization.HAADPriorAuthReq.FILEID, fileId);
      req.setDouble(I_HAADPriorAuthorization.HAADPriorAuthReq.SI_HAAD_FILE_POLL_ID, si_haad_file_poll_id);
   }

   /**
    * Returns true/false according to the replay messageStatus
    * 
    * @see com.cerner.system.enterprise.client.ServiceDelegate#translate(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public Boolean translate(Instance rep)
   {
      return rep.getShort("messageStatus") == 1 ? true : false;
   }
   
   /**
    * @see com.cerner.fsi.common.delegate.base.SiBaseServiceDelegate#getNullValue()
    */
   @Override
   protected Boolean getNullValue()
   {
      return false;
   }

   @Override
   public String getRequestNumber()
   {
      return REQUEST_NUMBER;
   }
   
   /**
    * Handles and throws DomainCallException 
    * @see com.cerner.fsi.common.delegate.base.SiBaseServiceDelegate#handleDomainCallException(DomainCallException)
    */
   @Override
   protected Boolean handleDomainCallException(DomainCallException exception)
   {
      super.handleDomainCallException(exception);
      throw exception;
   }

}
