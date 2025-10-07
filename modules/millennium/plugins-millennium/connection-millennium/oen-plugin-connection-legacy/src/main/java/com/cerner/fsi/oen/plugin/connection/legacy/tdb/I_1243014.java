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
 * <p><i>I_1243014</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>UpdtInStatsRep</b></tt> of STRUCT type.</p>
 * <pre>
 * updt_stats_status                    ULONG
 * </pre>
 *
 * <p>Indexes for the <tt><b>UpdtInStatsReq</b></tt> of STRUCT type.</p>
 * <pre>
 * in_pid                               STRUCT
 *   pid                                  ULONG
 *   direction                            SHORT
 *   queue_quota                          ULONG
 *   owner_pid                            ULONG
 *   date_created                         DATE
 *   enqueue_tm                           DOUBLE
 *   dequeue_tm                           DOUBLE
 *   inbound_cycle_tm                     DOUBLE
 *   outbound_cycle_tm                    DOUBLE
 *   stat_period                          ULONG
 *   tx_handled_count                     ULONG
 *   tx_current_count                     ULONG
 *   tx_active_avg                        FLOAT
 *   tx_max_count                         ULONG
 *   dt_max_count                         DATE
 *   tx_size_avg                          FLOAT
 *   tx_size_max                          ULONG
 *   tx_size_max_date                     DATE
 *   tx_size_min                          ULONG
 *   tx_size_min_date                     DATE
 *   tx_per_hour_avg                      FLOAT
 *   tx_delta_min                         FLOAT
 *   dt_delta_min                         DATE
 *   tx_delta_max                         FLOAT
 *   dt_delta_max                         DATE
 *   tx_list                              LIST
 *     tx_id                                STRING
 * out_pid                              LIST
 *   pid                                  ULONG
 *   split_cnt                            ULONG
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 46501)
 */
public interface I_1243014
{
   /**
    * 
    * <p><i>UpdtInStatsRep</i></p>
    *
    * <pre>
    * struct UpdtInStatsRep
    * {
    *     ulong updt_stats_status;
    * }
    * </pre>
    */
   interface UpdtInStatsRep
   {
      /**
       * <i>ulong updt_stats_status</i>
       */
      int UPDT_STATS_STATUS = 0;
   }

   /**
    * **************************************************************
    * UpdtInStats will be called from an inbound client to
    * update the queue counts, times, etc.
    * ***************************************************************
    * 
    * <p><i>UpdtInStatsReq</i></p>
    *
    * <pre>
    * struct UpdtInStatsReq
    * {
    *     stats_struct in_pid;
    *     list (pid_split_struct) out_pid;
    * }
    * </pre>
    */
   interface UpdtInStatsReq
   {
      /**
       * <i>stats_struct in_pid</i>
       */
      int IN_PID = 0;

      /**
       * 
       * <p><i>IN_PID_</i></p>
       *
       * <pre>
       * struct stats_struct
       * {
       *     ulong pid;
       *     short direction;
       *     ulong queue_quota;
       *     ulong owner_pid;
       *     date date_created;
       *     double enqueue_tm;
       *     double dequeue_tm;
       *     double inbound_cycle_tm;
       *     double outbound_cycle_tm;
       *     ulong stat_period;
       *     ulong tx_handled_count;
       *     ulong tx_current_count;
       *     float tx_active_avg;
       *     ulong tx_max_count;
       *     date dt_max_count;
       *     float tx_size_avg;
       *     ulong tx_size_max;
       *     date tx_size_max_date;
       *     ulong tx_size_min;
       *     date tx_size_min_date;
       *     float tx_per_hour_avg;
       *     float tx_delta_min;
       *     date dt_delta_min;
       *     float tx_delta_max;
       *     date dt_delta_max;
       *     list (TxId) tx_list;
       * }
       * </pre>
       */
      interface IN_PID_
      {
         /**
          * <i>ulong pid</i>
          */
         int PID = 0;

         /**
          * <i>short direction</i>
          */
         int DIRECTION = 1;

         /**
          * <i>ulong queue_quota</i>
          */
         int QUEUE_QUOTA = 2;

         /**
          * <i>ulong owner_pid</i>
          */
         int OWNER_PID = 3;

         /**
          * <i>date date_created</i>
          */
         int DATE_CREATED = 4;

         /**
          * These are the times something was enqueue/dequeued
          */
         int ENQUEUE_TM = 5;

         /**
          * <i>double dequeue_tm</i>
          */
         int DEQUEUE_TM = 6;

         /**
          * These are the current time - the above times, respectivel.
          */
         int INBOUND_CYCLE_TM = 7;

         /**
          * <i>double outbound_cycle_tm</i>
          */
         int OUTBOUND_CYCLE_TM = 8;

         /**
          * <i>ulong stat_period</i>
          */
         int STAT_PERIOD = 9;

         /**
          * <i>ulong tx_handled_count</i>
          */
         int TX_HANDLED_COUNT = 10;

         /**
          * <i>ulong tx_current_count</i>
          */
         int TX_CURRENT_COUNT = 11;

         /**
          * <i>float tx_active_avg</i>
          */
         int TX_ACTIVE_AVG = 12;

         /**
          * <i>ulong tx_max_count</i>
          */
         int TX_MAX_COUNT = 13;

         /**
          * <i>date dt_max_count</i>
          */
         int DT_MAX_COUNT = 14;

         /**
          * <i>float tx_size_avg</i>
          */
         int TX_SIZE_AVG = 15;

         /**
          * <i>ulong tx_size_max</i>
          */
         int TX_SIZE_MAX = 16;

         /**
          * <i>date tx_size_max_date</i>
          */
         int TX_SIZE_MAX_DATE = 17;

         /**
          * <i>ulong tx_size_min</i>
          */
         int TX_SIZE_MIN = 18;

         /**
          * <i>date tx_size_min_date</i>
          */
         int TX_SIZE_MIN_DATE = 19;

         /**
          * <i>float tx_per_hour_avg</i>
          */
         int TX_PER_HOUR_AVG = 20;

         /**
          * <i>float tx_delta_min</i>
          */
         int TX_DELTA_MIN = 21;

         /**
          * <i>date dt_delta_min</i>
          */
         int DT_DELTA_MIN = 22;

         /**
          * <i>float tx_delta_max</i>
          */
         int TX_DELTA_MAX = 23;

         /**
          * <i>date dt_delta_max</i>
          */
         int DT_DELTA_MAX = 24;

         /**
          * <i>list (TxId) tx_list</i>
          */
         int TX_LIST = 25;

         /**
          * 
          * <p><i>TX_LIST_</i></p>
          *
          * <pre>
          * struct TxId
          * {
          *     string tx_id;
          * }
          * </pre>
          */
         interface TX_LIST_
         {
            /**
             * <i>string tx_id</i>
             */
            int TX_ID = 0;
         }
      }

      /**
       * <i>list (pid_split_struct) out_pid</i>
       */
      int OUT_PID = 1;

      /**
       * 
       * <p><i>OUT_PID_</i></p>
       *
       * <pre>
       * struct pid_split_struct
       * {
       *     ulong pid;
       *     ulong split_cnt;
       * }
       * </pre>
       */
      interface OUT_PID_
      {
         /**
          * <i>ulong pid</i>
          */
         int PID = 0;

         /**
          * <i>ulong split_cnt</i>
          */
         int SPLIT_CNT = 1;
      }
   }
}
