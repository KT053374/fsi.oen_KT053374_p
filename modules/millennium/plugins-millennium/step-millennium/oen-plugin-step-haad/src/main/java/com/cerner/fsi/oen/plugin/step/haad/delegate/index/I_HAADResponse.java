package com.cerner.fsi.oen.plugin.step.haad.delegate.index;

/**
 * <p><i>I_HAADResponse</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>HAADResponseRep</b></tt> of STRUCT type.</p>
 * <pre>
 * </pre>
 *
 * <p>Indexes for the <tt><b>HAADResponseReq</b></tt> of STRUCT type.</p>
 * <pre>
 * authorizationIdent                   STRING
 * resultCode                           STRING
 * messageText                          STRING
 * validationFile                       ASIS
 * transactionNbr                       DOUBLE
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 53533)
 */
public interface I_HAADResponse
{

   /**
    * 
    * <p><i>HAADResponseRep</i></p>
    *
    * <pre>
    * struct HAADResponseRep
    * {
    * }
    * </pre>
    */
   interface HAADResponseRep
   {
   }

   /**
    * 
    * <p><i>HAADResponseReq</i></p>
    *
    * <pre>
    * struct HAADResponseReq
    * {
    *     string authorizationIdent;
    *     string resultCode;
    *     string messageText;
    *     asis validationFile;
    *     double transactionNbr;
    * }
    * </pre>
    */
   interface HAADResponseReq
   {
      /**
       * <i>string authorizationIdent</i>
       */
      int AUTHORIZATIONIDENT = 0;
      /**
       * <i>string resultCode</i>
       */
      int RESULTCODE = 1;
      /**
       * <i>string messageText</i>
       */
      int MESSAGETEXT = 2;
      /**
       * <i>asis validationFile</i>
       */
      int VALIDATIONFILE = 3;
      /**
       * <i>long transactionId</i>
       */
      int TRANSACTIONNBR = 4;
   }
}
