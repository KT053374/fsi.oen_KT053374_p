package com.cerner.fsi.oen.plugin.step.haad.delegate.index;

/**
 * <p><i>I_HAADPriorAuthorization</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>HAADPriorAuthRep</b></tt> of STRUCT type.</p>
 * <pre>
 * messageStatus                       SHORT
 * </pre>
 *
 * <p>Indexes for the <tt><b>HAADPriorAuthReq</b></tt> of STRUCT type.</p>
 * <pre>
 * message                              ASIS
 * fileName                             STRING
 * fileId                               STRING
 * si_haad_file_poll_id                 DOUBLE
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 53533)
 */
public interface I_HAADPriorAuthorization
{

   /**
    * 
    * <p><i>HAADPriorAuthRep</i></p>
    *
    * <pre>
    * struct HAADPriorAuthRep
    * {
    *    short messageStatus
    * }
    * </pre>
    */
   interface HAADPriorAuthRep
   {
      int messageStatus = 0;
   }

   /**
    * 
    * <p><i>HAADPriorAuthReq</i></p>
    *
    * <pre>
    * struct HAADPriorAuthReq
    * {
    *     asis message;
    *     string fileName;
    *     string fileId;
    *     double si_haad_file_poll_id;
    * }
    * </pre>
    */
   interface HAADPriorAuthReq
   {
      /**
       * <i>asis message</i>
       */
      int MESSAGE = 0;
      /**
       * <i>string fileName</i>
       */
      int FILENAME = 1;
      /**
       * <i>string fileId</i>
       */
      int FILEID = 2;
      /**
       * <i>double si_haad_file_poll_id</i>
       */
      int SI_HAAD_FILE_POLL_ID = 3;
   }
}
