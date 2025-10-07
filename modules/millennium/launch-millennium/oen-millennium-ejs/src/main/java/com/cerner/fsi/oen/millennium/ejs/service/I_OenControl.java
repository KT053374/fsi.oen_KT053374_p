package com.cerner.fsi.oen.millennium.ejs.service;

/**
 * <p><i>I_OenControl</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>channelInfoReply</b></tt> of STRUCT type.</p>
 * <pre>
 * comservers                           LIST
 *   scp_id                               LONG
 *   primary_scp_id                       LONG
 *   comserver_name                       STRING
 *   current_node                         STRING
 *   resource_group                       STRING
 *   comchannels                          LIST
 *     comchannel_name                      STRING
 *     si_oen_comchannel_id                 DOUBLE
 *     description                          STRING
 *     connection_type                      STRING
 *     direction                            STRING
 *     source_endpoints                     LIST
 *       si_oen_endpoint_id                   DOUBLE
 *       endpoint_name                        STRING
 *     destination_endpoints                LIST
 *       si_oen_endpoint_id                   DOUBLE
 *       endpoint_name                        STRING
 * </pre>
 *
 *
 * <p>Indexes for the <tt><b>cycleChannelRequest</b></tt> of STRUCT type.</p>
 * <pre>
 * comchannels                          LIST
 *   channel_name                         STRING
 * </pre>
 *
 * <p>Indexes for the <tt><b>getServiceUriReply</b></tt> of STRUCT type.</p>
 * <pre>
 * serviceUri                           STRING
 * serviceHost                          STRING
 * servicePort                          LONG
 * </pre>
 *
 * <p>Indexes for the <tt><b>modifyQueueReply</b></tt> of STRUCT type.</p>
 * <pre>
 * status                               LONG
 * error_text                           STRING
 * queue_entries                        LIST
 *   trigger_id                           DOUBLE
 * </pre>
 *
 * <p>Indexes for the <tt><b>modifyQueueRequest</b></tt> of STRUCT type.</p>
 * <pre>
 * comchannel_name                      STRING
 * action                               LONG
 * queue_entries                        LIST
 *   trigger_id                           DOUBLE
 * </pre>
 *
 * <p>Indexes for the <tt><b>portScanReply</b></tt> of STRUCT type.</p>
 * <pre>
 * host                                 STRING
 * port_range_low                       LONG
 * port_range_high                      LONG
 * start_port                           LONG
 * scan_strategy                        SHORT
 * max_available                        SHORT
 * port_infos                           LIST
 *   port                                 LONG
 *   status                               STRING
 * </pre>
 *
 * <p>Indexes for the <tt><b>portScanRequest</b></tt> of STRUCT type.</p>
 * <pre>
 * host                                 STRING
 * port_range_low                       LONG
 * port_range_high                      LONG
 * start_port                           LONG
 * scan_strategy                        SHORT
 * max_available                        SHORT
 * </pre>
 *
 * <p>Indexes for the <tt><b>statsReply</b></tt> of STRUCT type.</p>
 * <pre>
 * comchannels                          LIST
 *   comchannel_name                      STRING
 *   state                                STRING
 *   messages_processed                   LONG
 *   error_ind                            SHORT
 *   messages_pending                     LONG
 *   last_received_dt_tm                  DATE
 *   last_sent_dt_tm                      DATE
 *   last_submit_dt_tm                    DATE
 *   last_complete_dt_tm                  DATE
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 53533)
 */
public interface I_OenControl
{

   /**
    * 
    * <p><i>channelInfoReply</i></p>
    *
    * <pre>
    * struct channelInfoReply
    * {
    *     list (comserver) comservers;
    * }
    * </pre>
    */
   interface channelInfoReply
   {
      /**
       * List of all comservers in the environment.
       */
      int COMSERVERS = 0;

      /**
       * 
       * <p><i>COMSERVERS_</i></p>
       *
       * <pre>
       * struct comserver
       * {
       *     long scp_id;
       *     long primary_scp_id;
       *     string comserver_name;
       *     string current_node;
       *     string resource_group;
       *     list (comchannel_info) comchannels;
       * }
       * </pre>
       */
      interface COMSERVERS_
      {
         /**
          * The current SCP id that the comserver is running as.  This will only vary from
          * the primary when the comserver has been failed over to another node.
          */
         int SCP_ID = 0;
         /**
          * The scp id that the comserver will run as under normal conditions.
          */
         int PRIMARY_SCP_ID = 1;
         /**
          * The name of the comserver.  This is unique in the system.
          */
         int COMSERVER_NAME = 2;
         /**
          * The node that the comserver is currently running on.  It will differ from the
          * resource group when the comserver has been failed over to another node
          */
         int CURRENT_NODE = 3;
         /**
          * The node that the comserver will run on under normal conditions.
          */
         int RESOURCE_GROUP = 4;
         /**
          * List of comchannels that run within the comserver.
          */
         int COMCHANNELS = 5;

         /**
          * 
          * <p><i>COMCHANNELS_</i></p>
          *
          * <pre>
          * struct comchannel_info
          * {
          *     string comchannel_name;
          *     double si_oen_comchannel_id;
          *     string description;
          *     string connection_type;
          *     string direction;
          *     list (endpoint_info) source_endpoints;
          *     list (endpoint_info) destination_endpoints;
          * }
          * </pre>
          */
         interface COMCHANNELS_
         {
            /**
             * Name of the comchannel.  This is unique in the environment.
             */
            int COMCHANNEL_NAME = 0;
            /**
             * Unique id from the si_oen_comchannel table.
             */
            int SI_OEN_COMCHANNEL_ID = 1;
            /**
             * User provided description of the comchannel.  It may be blank.
             */
            int DESCRIPTION = 2;
            /**
             * Not currently populated since a comchannel can have multiple connection types.
             */
            int CONNECTION_TYPE = 3;
            /**
             * The direction in reference to HNAM/queue models of the comchannel.
             * Values include:
             * Inbound
             * Outbound
             * BiDirectional
             */
            int DIRECTION = 4;
            /**
             * List of source endpoints associated to the comchannel.
             */
            int SOURCE_ENDPOINTS = 5;

            /**
             * 
             * <p><i>SOURCE_ENDPOINTS_</i></p>
             *
             * <pre>
             * struct endpoint_info
             * {
             *     double si_oen_endpoint_id;
             *     string endpoint_name;
             * }
             * </pre>
             */
            interface SOURCE_ENDPOINTS_
            {
               /**
                * Unique id of the endpoint on the si_oen_endpoint table.
                */
               int SI_OEN_ENDPOINT_ID = 0;
               /**
                * Unique name for the endpoint
                */
               int ENDPOINT_NAME = 1;
            }

            /**
             * List of destination endpoints associated to the comchannel.
             */
            int DESTINATION_ENDPOINTS = 6;

            /**
             * 
             * <p><i>DESTINATION_ENDPOINTS_</i></p>
             *
             * <pre>
             * struct endpoint_info
             * {
             *     double si_oen_endpoint_id;
             *     string endpoint_name;
             * }
             * </pre>
             */
            interface DESTINATION_ENDPOINTS_
            {
               /**
                * Unique id of the endpoint on the si_oen_endpoint table.
                */
               int SI_OEN_ENDPOINT_ID = 0;
               /**
                * Unique name for the endpoint
                */
               int ENDPOINT_NAME = 1;
            }
         }
      }
   }

   /**
    * 
    * <p><i>cycleChannelRequest</i></p>
    *
    * <pre>
    * struct cycleChannelRequest
    * {
    *     list (comchannel) comchannels;
    * }
    * </pre>
    */
   interface cycleChannelRequest
   {
      /**
       * List of channels to start or stop.
       */
      int COMCHANNELS = 0;

      /**
       * 
       * <p><i>COMCHANNELS_</i></p>
       *
       * <pre>
       * struct comchannel
       * {
       *     string channel_name;
       * }
       * </pre>
       */
      interface COMCHANNELS_
      {
         /**
          * the name of the channel to start or stop.
          */
         int CHANNEL_NAME = 0;
      }
   }

   /**
    * 
    * <p><i>getServiceUriReply</i></p>
    *
    * <pre>
    * struct getServiceUriReply
    * {
    *     string serviceUri;
    *     string serviceHost;
    *     long servicePort;
    * }
    * </pre>
    */
   interface getServiceUriReply
   {
      /**
       * The service url that this instance of the OE Management service is listening on for JMX/RMI connections.
       */
      int SERVICEURI = 0;
      /**
       * The service host that this instance of the OE Management service is listening on for JMX/RMI connections.
       */
      int SERVICEHOST = 1;
      /**
       * The service port that this instance of the OE Management service is listening on for JMX/RMI connections.
       */
      int SERVICEPORT = 2;
   }

   /**
    * 
    * <p><i>modifyQueueReply</i></p>
    *
    * <pre>
    * struct modifyQueueReply
    * {
    *     long status;
    *     string error_text;
    *     list (queue_entry) queue_entries;
    * }
    * </pre>
    */
   interface modifyQueueReply
   {
      /**
       * The overall status of the request.  1 means success.  0 means failure. 2 means partial success.
       */
      int STATUS = 0;
      /**
       * Reason for failure.
       */
      int ERROR_TEXT = 1;
      /**
       * List of queue entries that could not be updated.
       */
      int QUEUE_ENTRIES = 2;

      /**
       * 
       * <p><i>QUEUE_ENTRIES_</i></p>
       *
       * <pre>
       * struct queue_entry
       * {
       *     double trigger_id;
       * }
       * </pre>
       */
      interface QUEUE_ENTRIES_
      {
         /**
          * The cqm_oeninterface_tr_1 trigger_id of the row to alter.
          */
         int TRIGGER_ID = 0;
      }
   }

   /**
    * 
    * <p><i>modifyQueueRequest</i></p>
    *
    * <pre>
    * struct modifyQueueRequest
    * {
    *     string comchannel_name;
    *     long action;
    *     list (queue_entry) queue_entries;
    * }
    * </pre>
    */
   interface modifyQueueRequest
   {
      /**
       * Name of the comchannel that the queue entries belong to.
       */
      int COMCHANNEL_NAME = 0;
      /**
       * The type of action to take on the queue entries.
       * Valid values are:
       * 1 - delete
       * 2 - suspend
       * 3 - In Error
       * 4 - Requeue
       */
      int ACTION = 1;
      /**
       * List of queue entries to alter.
       */
      int QUEUE_ENTRIES = 2;

      /**
       * 
       * <p><i>QUEUE_ENTRIES_</i></p>
       *
       * <pre>
       * struct queue_entry
       * {
       *     double trigger_id;
       * }
       * </pre>
       */
      interface QUEUE_ENTRIES_
      {
         /**
          * The cqm_oeninterface_tr_1 trigger_id of the row to alter.
          */
         int TRIGGER_ID = 0;
      }
   }

   /**
    * 
    * <p><i>portScanReply</i></p>
    *
    * <pre>
    * struct portScanReply
    * {
    *     string host;
    *     long port_range_low;
    *     long port_range_high;
    *     long start_port;
    *     short scan_strategy;
    *     short max_available;
    *     list (portInfo) port_infos;
    * }
    * </pre>
    */
   interface portScanReply
   {
      /**
       * The name of the host
       */
      int HOST = 0;
      /**
       * The minimum of the range of port numbers to scan
       */
      int PORT_RANGE_LOW = 1;
      /**
       * The maximum of the range of port numbers to scan
       */
      int PORT_RANGE_HIGH = 2;
      /**
       * The port on which the scanning will begin
       */
      int START_PORT = 3;
      /**
       * The method used to scan ports
       * 0 - LOW_TO_HIGH
       * 1 - HIGH_TO_LOW
       * 2 - RANDOM
       */
      int SCAN_STRATEGY = 4;
      /**
       * The service will stop scanning after finding the maximum desired available ports
       * 0 - scan the full range
       * &gt; 0 - stop scan after that number of available ports
       */
      int MAX_AVAILABLE = 5;
      /**
       * List of port infos.
       */
      int PORT_INFOS = 6;

      /**
       * 
       * <p><i>PORT_INFOS_</i></p>
       *
       * <pre>
       * struct portInfo
       * {
       *     long port;
       *     string status;
       * }
       * </pre>
       */
      interface PORT_INFOS_
      {
         /**
          * The port number
          */
         int PORT = 0;
         /**
          * The port's current status (UNKNOWN, LISTENING, ERROR, AVAILABLE, UNAVAILABLE, BLACKLISTED)
          */
         int STATUS = 1;
      }
   }

   /**
    * 
    * <p><i>portScanRequest</i></p>
    *
    * <pre>
    * struct portScanRequest
    * {
    *     string host;
    *     long port_range_low;
    *     long port_range_high;
    *     long start_port;
    *     short scan_strategy;
    *     short max_available;
    * }
    * </pre>
    */
   interface portScanRequest
   {
      /**
       * The name of the host
       */
      int HOST = 0;
      /**
       * The minimum of the range of port numbers to scan
       */
      int PORT_RANGE_LOW = 1;
      /**
       * The maximum of the range of port numbers to scan
       */
      int PORT_RANGE_HIGH = 2;
      /**
       * The port on which the scanning will begin
       */
      int START_PORT = 3;
      /**
       * The method used to scan ports
       * 0 - LOW_TO_HIGH
       * 1 - HIGH_TO_LOW
       * 2 - RANDOM
       */
      int SCAN_STRATEGY = 4;
      /**
       * The service will stop scanning after finding the maximum desired available ports
       * 0 - scan the full range
       * &gt; 0 - stop scan after that number of available ports
       */
      int MAX_AVAILABLE = 5;
   }

   /**
    * 
    * <p><i>statsReply</i></p>
    *
    * <pre>
    * struct statsReply
    * {
    *     list (comchannel_stats) comchannels;
    * }
    * </pre>
    */
   interface statsReply
   {
      /**
       * List of all comchannel processing stats.
       */
      int COMCHANNELS = 0;

      /**
       * 
       * <p><i>COMCHANNELS_</i></p>
       *
       * <pre>
       * struct comchannel_stats
       * {
       *     string comchannel_name;
       *     string state;
       *     long messages_processed;
       *     short error_ind;
       *     long messages_pending;
       *     date last_received_dt_tm;
       *     date last_sent_dt_tm;
       *     date last_submit_dt_tm;
       *     date last_complete_dt_tm;
       * }
       * </pre>
       */
      interface COMCHANNELS_
      {
         /**
          * The name of the channel.  This is unique within the deployment.
          */
         int COMCHANNEL_NAME = 0;
         /**
          * This is a string mnemonic that represents the state of the channel.
          * Valid values are:
          * OPEN
          * CLOSED
          * OPENING
          * CLOSING
          */
         int STATE = 1;
         /**
          * The number of messages processed since the channel was loaded into memory.
          */
         int MESSAGES_PROCESSED = 2;
         /**
          * Indicator of whether the channel is currently functioning in an in errored state.
          */
         int ERROR_IND = 3;
         /**
          * The number of messages sitting on the channel's source endpoints waiting to be processed.
          * This only currently applies to CQM based source endpoints.
          */
         int MESSAGES_PENDING = 4;
         /**
          * The last time that the channel's source endpoints received an incoming transaction.
          */
         int LAST_RECEIVED_DT_TM = 5;
         /**
          * The last time that the channel's destination endpoints sent out a transaction.
          */
         int LAST_SENT_DT_TM = 6;
         /**
          * The last time a transaction was submitted to the channel to be processed.
          */
         int LAST_SUBMIT_DT_TM = 7;
         /**
          * The last time a transaction was processed and completed by the channel.
          * Note that some channels are multi-threaded so the complete time could
          * be after the submit time, but there may still be transactions in flight.
          */
         int LAST_COMPLETE_DT_TM = 8;
      }
   }

   /**
    *
    * <p><i>retrieveMsgviewRecordsRequest</i></p>
    *
    * <pre>
    * struct retrieveMsgviewRecordsRequest
    * {
    *     list (scp_entries) scp_entries;
    *     short max_records;
    *     date min_date;
    *     date max_date;
    *     list (log_levels);
    *     string data;
    *     string event;
    * }
    *
    * struct scp_entries
    * {
    *     short scp_entry_id;
    * }
    *
    * struct log_levels
    * {
    *     short level;
    * }
    * </pre>
    */
   interface retrieveMsgviewRecordsRequest
   {
      int SCP_ENTRIES = 0;

      int MAX_RECORDS = 1;

      int MIN_DATE = 2;

      int MAX_DATE = 3;

      int LOG_LEVELS = 4;

      int DATA = 5;

      int EVENT = 6;

      /**
       *
       * <p><i>SCP_ENTRIES_</i></p>
       *
       * <pre>
       * struct scp_entries
       * {
       *     short scp_entry_id;
       * }
       * </pre>
       */
      interface SCP_ENTRIES_
      {
         /**
          * The SCP Entry ID to list records for.
          */
         int SCP_ENTRY_ID = 0;
      }

      /**
       *
       * <p><i>LOG_LEVELS_</i></p>
       *
       * <pre>
       * struct log_levels
       * {
       *     short level;
       * }
       * </pre>
       */
      interface LOG_LEVELS_
      {
         /**
          * (optional) The Log Level that filtered msgview records must qualify against.
          */
         int LEVEL = 0;
      }
   }

   /**
    *
    * <p><i>retrieveMsgviewRecordsReply</i></p>
    *
    * <pre>
    * struct retrieveMsgviewRecordsReply
    * {
    *     list (msgview_records) msgview_records;
    * }
    * </pre>
    */
   interface retrieveMsgviewRecordsReply
   {
      int MSGVIEW_RECORDS = 0;

      /**
       *
       * <p><i>MSGVIEW_RECORDS_</i></p>
       *
       * <pre>
       * struct msgview_records
       * {
       *     long number;
       *     date date;
       *     string user;
       *     string location;
       *     string source;
       *     string source_ref;
       *     string event;
       *     short level;
       *     string data;
       *     string server_name;
       *     short scp_entry_id;
       * }
       * </pre>
       */
      interface MSGVIEW_RECORDS_
      {
         /**
          * The record number.
          */
         int NUMBER = 0;

         int DATE = 1;

         int USER = 2;

         int LOCATION = 3;

         int SOURCE = 4;

         int SOURCE_REF = 5;

         int EVENT = 6;

         int LEVEL = 7;

         int DATA = 8;

         int SERVER_NAME = 9;

         int SCP_ENTRY_ID = 10;
      }
   }
}
