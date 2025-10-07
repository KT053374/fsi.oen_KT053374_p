package com.cerner.fsi.oen.plugin.connection.legacy.tdb;

/**
 * <p><i>I_1215357</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>Reply</b></tt> of STRUCT type.</p>
 * <pre>
 * trigger_id                           DOUBLE
 * status_data                          STRUCT
 *   status                               STRING
 *   subeventstatus                       LIST
 *     OperationName                        STRING [25]
 *     OperationStatus                      STRING [1]
 *     TargetObjectName                     STRING [25]
 *     TargetObjectValue                    STRING
 * </pre>
 *
 * <p>Indexes for the <tt><b>Request</b></tt> of STRUCT type.</p>
 * <pre>
 * tablename                            STRING
 * trigger_id                           DOUBLE
 * queue_id                             DOUBLE
 * listener_id                          DOUBLE
 * create_dt_tm                         STRING
 * process_start_dt_tm                  STRING
 * process_stop_dt_tm                   STRING
 * schedule_dt_tm                       STRING
 * priority                             LONG
 * active_ind                           SHORT
 * number_of_retries                    LONG
 * last_retry_dt_tm                     STRING
 * process_status_flag                  SHORT
 * trigger_status_text                  STRING
 * completion_sequence_id               DOUBLE
 * L_R_process_status_flag              SHORT
 * L_R_trigger_status_text              STRING
 * debug_ind                            SHORT
 * verbosity_flag                       SHORT
 * UPDT_ID                              DOUBLE
 * UPDT_TASK                            LONG
 * UPDT_CNT                             LONG
 * UPDT_APPLCTX                         DOUBLE
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 46501)
 */
public interface I_1215357
{

   /**
    * 
    * <p><i>Reply</i></p>
    *
    * <pre>
    * struct Reply
    * {
    *     double trigger_id;
    *     STATUS_DATA status_data;
    * }
    * </pre>
    */
   interface Reply
   {
      /**
       * <i>double trigger_id</i>
       */
      int TRIGGER_ID = 0;
      /**
       * <i>STATUS_DATA status_data</i>
       */
      int STATUS_DATA = 1;

      /**
       * 
       * <p><i>STATUS_DATA_</i></p>
       *
       * <pre>
       * struct STATUS_DATA
       * {
       *     string status;
       *     list (SUBEVENT) subeventstatus;
       * }
       * </pre>
       */
      interface STATUS_DATA_
      {
         /**
          * <i>string status</i>
          */
         int STATUS = 0;
         /**
          * <i>list (SUBEVENT) subeventstatus</i>
          */
         int SUBEVENTSTATUS = 1;

         /**
          * 
          * <p><i>SUBEVENTSTATUS_</i></p>
          *
          * <pre>
          * struct SUBEVENT
          * {
          *     string (25) OperationName;
          *     string (1) OperationStatus;
          *     string (25) TargetObjectName;
          *     string TargetObjectValue;
          * }
          * </pre>
          */
         interface SUBEVENTSTATUS_
         {
            /**
             * <i>string (25) OperationName</i>
             */
            int OPERATIONNAME = 0;
            /**
             * <i>string (1) OperationStatus</i>
             */
            int OPERATIONSTATUS = 1;
            /**
             * <i>string (25) TargetObjectName</i>
             */
            int TARGETOBJECTNAME = 2;
            /**
             * <i>string TargetObjectValue</i>
             */
            int TARGETOBJECTVALUE = 3;
         }
      }
   }

   /**
    * 
    * <p><i>Request</i></p>
    *
    * <pre>
    * struct Request
    * {
    *     string tablename;
    *     double trigger_id;
    *     double queue_id;
    *     double listener_id;
    *     string create_dt_tm;
    *     string process_start_dt_tm;
    *     string process_stop_dt_tm;
    *     string schedule_dt_tm;
    *     long priority;
    *     short active_ind;
    *     long number_of_retries;
    *     string last_retry_dt_tm;
    *     short process_status_flag;
    *     string trigger_status_text;
    *     double completion_sequence_id;
    *     short L_R_process_status_flag;
    *     string L_R_trigger_status_text;
    *     short debug_ind;
    *     short verbosity_flag;
    *     double UPDT_ID;
    *     long UPDT_TASK;
    *     long UPDT_CNT;
    *     double UPDT_APPLCTX;
    * }
    * </pre>
    */
   interface Request
   {
      /**
       * <i>string tablename</i>
       */
      int TABLENAME = 0;
      /**
       * <i>double trigger_id</i>
       */
      int TRIGGER_ID = 1;
      /**
       * <i>double queue_id</i>
       */
      int QUEUE_ID = 2;
      /**
       * <i>double listener_id</i>
       */
      int LISTENER_ID = 3;
      /**
       * <i>string create_dt_tm</i>
       */
      int CREATE_DT_TM = 4;
      /**
       * <i>string process_start_dt_tm</i>
       */
      int PROCESS_START_DT_TM = 5;
      /**
       * <i>string process_stop_dt_tm</i>
       */
      int PROCESS_STOP_DT_TM = 6;
      /**
       * <i>string schedule_dt_tm</i>
       */
      int SCHEDULE_DT_TM = 7;
      /**
       * <i>long priority</i>
       */
      int PRIORITY = 8;
      /**
       * <i>short active_ind</i>
       */
      int ACTIVE_IND = 9;
      /**
       * <i>long number_of_retries</i>
       */
      int NUMBER_OF_RETRIES = 10;
      /**
       * <i>string last_retry_dt_tm</i>
       */
      int LAST_RETRY_DT_TM = 11;
      /**
       * <i>short process_status_flag</i>
       */
      int PROCESS_STATUS_FLAG = 12;
      /**
       * <i>string trigger_status_text</i>
       */
      int TRIGGER_STATUS_TEXT = 13;
      /**
       * <i>double completion_sequence_id</i>
       */
      int COMPLETION_SEQUENCE_ID = 14;
      /**
       * <i>short L_R_process_status_flag</i>
       */
      int L_R_PROCESS_STATUS_FLAG = 15;
      /**
       * <i>string L_R_trigger_status_text</i>
       */
      int L_R_TRIGGER_STATUS_TEXT = 16;
      /**
       * <i>short debug_ind</i>
       */
      int DEBUG_IND = 17;
      /**
       * <i>short verbosity_flag</i>
       */
      int VERBOSITY_FLAG = 18;
      /**
       * <i>double UPDT_ID</i>
       */
      int UPDT_ID = 19;
      /**
       * <i>long UPDT_TASK</i>
       */
      int UPDT_TASK = 20;
      /**
       * <i>long UPDT_CNT</i>
       */
      int UPDT_CNT = 21;
      /**
       * <i>double UPDT_APPLCTX</i>
       */
      int UPDT_APPLCTX = 22;
   }
}
