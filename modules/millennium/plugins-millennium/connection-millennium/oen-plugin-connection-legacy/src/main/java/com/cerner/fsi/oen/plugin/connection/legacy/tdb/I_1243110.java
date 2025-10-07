/**
 * Created: Dec 1, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Dec 1, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.connection.legacy.tdb;


/**
 * <p><i>I_1243110</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>RouteRep</b></tt> of STRUCT type.</p>
 * <pre>
 * route_status                         ULONG
 * </pre>
 *
 * <p>Indexes for the <tt><b>RouteReq</b></tt> of STRUCT type.</p>
 * <pre>
 * interfaceid                          ULONG
 * tx_size                              ULONG
 * queueid                              DOUBLE
 * route_list                           LIST
 *   r_pid                                ULONG
 *   split_cnt                            ULONG
 *   triggers                             LIST
 *     tid                                  DOUBLE
 *   cs_id_list                           LIST
 *     cs_id                                ULONG
 * rollbackflag                         ULONG
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 46501)
 */
public interface I_1243110
{
   /**
    * 
    * <p><i>RouteRep</i></p>
    *
    * <pre>
    * struct RouteRep
    * {
    *     ulong route_status;
    * }
    * </pre>
    */
   interface RouteRep
   {
      /**
       * <i>ulong route_status</i>
       */
      int ROUTE_STATUS = 0;
   }

   /**
    * 
    * <p><i>RouteReq</i></p>
    *
    * <pre>
    * struct RouteReq
    * {
    *     ulong interfaceid;
    *     ulong tx_size;
    *     double queueid;
    *     list (Route_INFO) route_list;
    *     ulong rollbackflag;
    * }
    * </pre>
    */
   interface RouteReq
   {
      /**
       * <i>ulong interfaceid</i>
       */
      int INTERFACEID = 0;

      /**
       * <i>ulong tx_size</i>
       */
      int TX_SIZE = 1;

      /**
       * <i>double queueid</i>
       */
      int QUEUEID = 2;

      /**
       * 002
       */
      int ROUTE_LIST = 3;

      /**
       * 
       * <p><i>ROUTE_LIST_</i></p>
       *
       * <pre>
       * struct Route_INFO
       * {
       *     ulong r_pid;
       *     ulong split_cnt;
       *     list (TRIGGERID) triggers;
       *     list (CONT_SYS_ID) cs_id_list;
       * }
       * </pre>
       */
      interface ROUTE_LIST_
      {
         /**
          * <i>ulong r_pid</i>
          */
         int R_PID = 0;

         /**
          * <i>ulong split_cnt</i>
          */
         int SPLIT_CNT = 1;

         /**
          * <i>list (TRIGGERID) triggers</i>
          */
         int TRIGGERS = 2;

         /**
          * **************************************************************
          * RouteTrigger is performed on an outbound ComServer by an
          * inbound ComServer to send it a transaction.
          * ***************************************************************
          * 
          * <p><i>TRIGGERS_</i></p>
          *
          * <pre>
          * struct TRIGGERID
          * {
          *     double tid;
          * }
          * </pre>
          */
         interface TRIGGERS_
         {
            /**
             * <i>double tid</i>
             */
            int TID = 0;
         }

         /**
          * <i>list (CONT_SYS_ID) cs_id_list</i>
          */
         int CS_ID_LIST = 3;

         /**
          * 
          * <p><i>CS_ID_LIST_</i></p>
          *
          * <pre>
          * struct CONT_SYS_ID
          * {
          *     ulong cs_id;
          * }
          * </pre>
          */
         interface CS_ID_LIST_
         {
            /**
             * <i>ulong cs_id</i>
             */
            int CS_ID = 0;
         }
      }

      /**
       * <i>ulong rollbackflag</i>
       */
      int ROLLBACKFLAG = 4;
   }
}
