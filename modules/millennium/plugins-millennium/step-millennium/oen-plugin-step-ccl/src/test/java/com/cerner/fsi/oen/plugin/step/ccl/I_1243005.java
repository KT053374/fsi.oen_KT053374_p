package com.cerner.fsi.oen.plugin.step.ccl;

/**
 * <p><i>I_1243005</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>ScrDebugRep</b></tt> of STRUCT type.
 * <pre>
 * status                               ULONG
 * route_status                         SHORT
 * route_list                           LIST
 *   r_pid                                ULONG
 *   split_cnt                            ULONG
 * unpack1                              STRUCT
 *   format_status                        SHORT
 *   detail_format_status                 SHORT
 *   script_name                          STRING
 *   Tx_Out                               STRING
 *   CCL_Errors                           LIST
 *     error                                STRING
 * unpack2                              STRUCT
 *   format_status                        SHORT
 *   detail_format_status                 SHORT
 *   Script_Name                          STRING
 *   Tx_Form                              SHORT
 *   Tx_Out                               STRING
 *   Tx_Serialize_Out                     ASIS
 *   CCL_Errors                           LIST
 *     error                                STRING
 * unpack3                              STRUCT
 *   format_status                        SHORT
 *   detail_format_status                 SHORT
 *   Script_Name                          STRING
 *   Tx_Form                              SHORT
 *   Tx_Out                               STRING
 *   Tx_Serialize_Out                     ASIS
 *   CCL_Errors                           LIST
 *     error                                STRING
 * OUTBOUND_CLIENT                      LIST
 *   route_client_status                  SHORT
 *   route_pid                            ULONG
 *   pack1                                STRUCT
 *     format_status                        SHORT
 *     detail_format_status                 SHORT
 *     Script_Name                          STRING
 *     Tx_Form                              SHORT
 *     Tx_Out                               STRING
 *     Tx_Serialize_Out                     ASIS
 *     CCL_Errors                           LIST
 *       error                                STRING
 *   pack2                                STRUCT
 *     format_status                        SHORT
 *     detail_format_status                 SHORT
 *     script_name                          STRING
 *     Tx_Out                               STRING
 *     CCL_Errors                           LIST
 *       error                                STRING
 *   pack3                                STRUCT
 *     format_status                        SHORT
 *     detail_format_status                 SHORT
 *     script_name                          STRING
 *     Tx_Out                               STRING
 *     CCL_Errors                           LIST
 *       error                                STRING
 * </pre>
 * </p>
 *
 * <p>Indexes for the <tt><b>ScrDebugReq</b></tt> of STRUCT type.
 * <pre>
 * proc_id                              ULONG
 * transaction                          ASIS
 * stringList                           LIST
 *   name                                 STRING
 *   value                                STRING
 * </pre>
 * </p>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 46501)
 */
public interface I_1243005
{

   /**
    * 
    * <p><i>ScrDebugRep</i></p>
    *
    * <pre>
    * struct ScrDebugRep
    * {
    *     ulong status;
    *     short route_status;
    *     list (Route_PID) route_list;
    *     STR_TX_PHASE unpack1;
    *     SERI_STR_TX_PHASE unpack2;
    *     SERI_STR_TX_PHASE unpack3;
    *     list (OUT_CLIENT) OUTBOUND_CLIENT;
    * }
    * </pre>
    */
   interface ScrDebugRep
   {
      /**
       * <i>ulong status</i>
       */
      int STATUS = 0;

      /**
       * <i>short route_status</i>
       */
      int ROUTE_STATUS = 1;

      /**
       * <i>list (Route_PID) route_list</i>
       */
      int ROUTE_LIST = 2;

      /**
       * (017) MS2397 *
       * 
       * <p><i>ROUTE_LIST_</i></p>
       *
       * <pre>
       * struct Route_PID
       * {
       *     ulong r_pid;
       *     ulong split_cnt;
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
      }

      /**
       * <i>STR_TX_PHASE unpack1</i>
       */
      int UNPACK1 = 3;

      /**
       * 
       * <p><i>UNPACK1_</i></p>
       *
       * <pre>
       * struct STR_TX_PHASE
       * {
       *     short format_status;
       *     short detail_format_status;
       *     string script_name;
       *     string Tx_Out;
       *     list (Errors) CCL_Errors;
       * }
       * </pre>
       */
      interface UNPACK1_
      {
         /**
          * <i>short format_status</i>
          */
         int FORMAT_STATUS = 0;

         /**
          * <i>short detail_format_status</i>
          */
         int DETAIL_FORMAT_STATUS = 1;

         /**
          * <i>string script_name</i>
          */
         int SCRIPT_NAME = 2;

         /**
          * <i>string Tx_Out</i>
          */
         int TX_OUT = 3;

         /**
          * <i>list (Errors) CCL_Errors</i>
          */
         int CCL_ERRORS = 4;

         /**
          * 
          * <p><i>CCL_ERRORS_</i></p>
          *
          * <pre>
          * struct Errors
          * {
          *     string error;
          * }
          * </pre>
          */
         interface CCL_ERRORS_
         {
            /**
             * <i>string error</i>
             */
            int ERROR = 0;
         }
      }

      /**
       * <i>SERI_STR_TX_PHASE unpack2</i>
       */
      int UNPACK2 = 4;

      /**
       * 
       * <p><i>UNPACK2_</i></p>
       *
       * <pre>
       * struct SERI_STR_TX_PHASE
       * {
       *     short format_status;
       *     short detail_format_status;
       *     string Script_Name;
       *     short Tx_Form;
       *     string Tx_Out;
       *     asis Tx_Serialize_Out;
       *     list (Errors) CCL_Errors;
       * }
       * </pre>
       */
      interface UNPACK2_
      {
         /**
          * <i>short format_status</i>
          */
         int FORMAT_STATUS = 0;

         /**
          * <i>short detail_format_status</i>
          */
         int DETAIL_FORMAT_STATUS = 1;

         /**
          * <i>string Script_Name</i>
          */
         int SCRIPT_NAME = 2;

         /**
          * <i>short Tx_Form</i>
          */
         int TX_FORM = 3;

         /**
          * <i>string Tx_Out</i>
          */
         int TX_OUT = 4;

         /**
          * <i>asis Tx_Serialize_Out</i>
          */
         int TX_SERIALIZE_OUT = 5;

         /**
          * <i>list (Errors) CCL_Errors</i>
          */
         int CCL_ERRORS = 6;

         /**
          * 
          * <p><i>CCL_ERRORS_</i></p>
          *
          * <pre>
          * struct Errors
          * {
          *     string error;
          * }
          * </pre>
          */
         interface CCL_ERRORS_
         {
            /**
             * <i>string error</i>
             */
            int ERROR = 0;
         }
      }

      /**
       * <i>SERI_STR_TX_PHASE unpack3</i>
       */
      int UNPACK3 = 5;

      /**
       * 
       * <p><i>UNPACK3_</i></p>
       *
       * <pre>
       * struct SERI_STR_TX_PHASE
       * {
       *     short format_status;
       *     short detail_format_status;
       *     string Script_Name;
       *     short Tx_Form;
       *     string Tx_Out;
       *     asis Tx_Serialize_Out;
       *     list (Errors) CCL_Errors;
       * }
       * </pre>
       */
      interface UNPACK3_
      {
         /**
          * <i>short format_status</i>
          */
         int FORMAT_STATUS = 0;

         /**
          * <i>short detail_format_status</i>
          */
         int DETAIL_FORMAT_STATUS = 1;

         /**
          * <i>string Script_Name</i>
          */
         int SCRIPT_NAME = 2;

         /**
          * <i>short Tx_Form</i>
          */
         int TX_FORM = 3;

         /**
          * <i>string Tx_Out</i>
          */
         int TX_OUT = 4;

         /**
          * <i>asis Tx_Serialize_Out</i>
          */
         int TX_SERIALIZE_OUT = 5;

         /**
          * <i>list (Errors) CCL_Errors</i>
          */
         int CCL_ERRORS = 6;

         /**
          * 
          * <p><i>CCL_ERRORS_</i></p>
          *
          * <pre>
          * struct Errors
          * {
          *     string error;
          * }
          * </pre>
          */
         interface CCL_ERRORS_
         {
            /**
             * <i>string error</i>
             */
            int ERROR = 0;
         }
      }

      /**
       * <i>list (OUT_CLIENT) OUTBOUND_CLIENT</i>
       */
      int OUTBOUND_CLIENT = 6;

      /**
       * 
       * <p><i>OUTBOUND_CLIENT_</i></p>
       *
       * <pre>
       * struct OUT_CLIENT
       * {
       *     short route_client_status;
       *     ulong route_pid;
       *     SERI_STR_TX_PHASE pack1;
       *     STR_TX_PHASE pack2;
       *     STR_TX_PHASE pack3;
       * }
       * </pre>
       */
      interface OUTBOUND_CLIENT_
      {
         /**
          * <i>short route_client_status</i>
          */
         int ROUTE_CLIENT_STATUS = 0;

         /**
          * <i>ulong route_pid</i>
          */
         int ROUTE_PID = 1;

         /**
          * <i>SERI_STR_TX_PHASE pack1</i>
          */
         int PACK1 = 2;

         /**
          * 
          * <p><i>PACK1_</i></p>
          *
          * <pre>
          * struct SERI_STR_TX_PHASE
          * {
          *     short format_status;
          *     short detail_format_status;
          *     string Script_Name;
          *     short Tx_Form;
          *     string Tx_Out;
          *     asis Tx_Serialize_Out;
          *     list (Errors) CCL_Errors;
          * }
          * </pre>
          */
         interface PACK1_
         {
            /**
             * <i>short format_status</i>
             */
            int FORMAT_STATUS = 0;

            /**
             * <i>short detail_format_status</i>
             */
            int DETAIL_FORMAT_STATUS = 1;

            /**
             * <i>string Script_Name</i>
             */
            int SCRIPT_NAME = 2;

            /**
             * <i>short Tx_Form</i>
             */
            int TX_FORM = 3;

            /**
             * <i>string Tx_Out</i>
             */
            int TX_OUT = 4;

            /**
             * <i>asis Tx_Serialize_Out</i>
             */
            int TX_SERIALIZE_OUT = 5;

            /**
             * <i>list (Errors) CCL_Errors</i>
             */
            int CCL_ERRORS = 6;

            /**
             * 
             * <p><i>CCL_ERRORS_</i></p>
             *
             * <pre>
             * struct Errors
             * {
             *     string error;
             * }
             * </pre>
             */
            interface CCL_ERRORS_
            {
               /**
                * <i>string error</i>
                */
               int ERROR = 0;
            }
         }

         /**
          * <i>STR_TX_PHASE pack2</i>
          */
         int PACK2 = 3;

         /**
          * 
          * <p><i>PACK2_</i></p>
          *
          * <pre>
          * struct STR_TX_PHASE
          * {
          *     short format_status;
          *     short detail_format_status;
          *     string script_name;
          *     string Tx_Out;
          *     list (Errors) CCL_Errors;
          * }
          * </pre>
          */
         interface PACK2_
         {
            /**
             * <i>short format_status</i>
             */
            int FORMAT_STATUS = 0;

            /**
             * <i>short detail_format_status</i>
             */
            int DETAIL_FORMAT_STATUS = 1;

            /**
             * <i>string script_name</i>
             */
            int SCRIPT_NAME = 2;

            /**
             * <i>string Tx_Out</i>
             */
            int TX_OUT = 3;

            /**
             * <i>list (Errors) CCL_Errors</i>
             */
            int CCL_ERRORS = 4;

            /**
             * 
             * <p><i>CCL_ERRORS_</i></p>
             *
             * <pre>
             * struct Errors
             * {
             *     string error;
             * }
             * </pre>
             */
            interface CCL_ERRORS_
            {
               /**
                * <i>string error</i>
                */
               int ERROR = 0;
            }
         }

         /**
          * <i>STR_TX_PHASE pack3</i>
          */
         int PACK3 = 4;

         /**
          * 
          * <p><i>PACK3_</i></p>
          *
          * <pre>
          * struct STR_TX_PHASE
          * {
          *     short format_status;
          *     short detail_format_status;
          *     string script_name;
          *     string Tx_Out;
          *     list (Errors) CCL_Errors;
          * }
          * </pre>
          */
         interface PACK3_
         {
            /**
             * <i>short format_status</i>
             */
            int FORMAT_STATUS = 0;

            /**
             * <i>short detail_format_status</i>
             */
            int DETAIL_FORMAT_STATUS = 1;

            /**
             * <i>string script_name</i>
             */
            int SCRIPT_NAME = 2;

            /**
             * <i>string Tx_Out</i>
             */
            int TX_OUT = 3;

            /**
             * <i>list (Errors) CCL_Errors</i>
             */
            int CCL_ERRORS = 4;

            /**
             * 
             * <p><i>CCL_ERRORS_</i></p>
             *
             * <pre>
             * struct Errors
             * {
             *     string error;
             * }
             * </pre>
             */
            interface CCL_ERRORS_
            {
               /**
                * <i>string error</i>
                */
               int ERROR = 0;
            }
         }
      }
   }

   /**
    * 
    * <p><i>ScrDebugReq</i></p>
    *
    * <pre>
    * struct ScrDebugReq
    * {
    *     ulong proc_id;
    *     asis transaction;
    *     list (String_Name_Value) stringList;
    * }
    * </pre>
    */
   interface ScrDebugReq
   {
      /**
       * <i>ulong proc_id</i>
       */
      int PROC_ID = 0;

      /**
       * <i>asis transaction</i>
       */
      int TRANSACTION = 1;

      /**
       * <i>list (String_Name_Value) stringList</i>
       */
      int STRINGLIST = 2;

      /**
       * 
       * <p><i>STRINGLIST_</i></p>
       *
       * <pre>
       * struct String_Name_Value
       * {
       *     string name;
       *     string value;
       * }
       * </pre>
       */
      interface STRINGLIST_
      {
         /**
          * <i>string name</i>
          */
         int NAME = 0;

         /**
          * <i>string value</i>
          */
         int VALUE = 1;
      }
   }
}
