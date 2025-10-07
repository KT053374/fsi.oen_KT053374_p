package com.cerner.fsi.oen.plugin.step.esi;

/**
 * <p><i>I_SystemIntegrationESI</i> is an Enterprise Data Index.</p>
 *
 * 
 * <p>Indexes for the <tt><b>Reply</b></tt> of STRUCT type..</p>
 * <pre>
 * msg_id                               STRING
 * person_id                            DOUBLE
 * person_update                        LONG
 * encounter_id                         DOUBLE
 * encounter_update                     LONG
 * entity_list                          LIST
 *   type                                 STRING
 *   id                                   DOUBLE
 * status                               LONG
 * status_detail                        LONG
 * status_text                          STRING
 * status_list                          LIST
 *   status_code                          STRING
 *   severity                             SHORT
 *   message_parameters                   LIST
 *     parameter                            STRING
 *   status_message                       STRING
 *   substatuses                          LIST
 * </pre>
 *
 * <p>Indexes for the <tt><b>Request</b></tt> of STRUCT type..</p>
 * <pre>
 * oeinfo                               STRUCT
 *   queue_id                             DOUBLE
 *   message_id                           STRING
 *   tx_key                               STRING
 *   esi_tx_key                           STRING
 *   replay_flag                          SHORT
 *   si_message_log_id                    DOUBLE
 * longList                             LIST
 *   name                                 STRING
 *   value                                LONG
 * doubleList                           LIST
 *   name                                 STRING
 *   value                                DOUBLE
 * stringList                           LIST
 *   name                                 STRING
 *   value                                STRING
 * message                              STRUCT
 *   format                               SHORT
 *   encoding                             SHORT
 *   message                              ASIS
 * status_list_level                    SHORT
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 46501)
 */
public interface I_SystemIntegrationESI
{

   /**
    * 
    * <p><i>Reply</i></p>
    *
    * <pre>
    * struct Reply
    * {
    *     string msg_id;
    *     double person_id;
    *     long person_update;
    *     double encounter_id;
    *     long encounter_update;
    *     list (EntityItem) entity_list;
    *     long status;
    *     long status_detail;
    *     string status_text;
    *     list (StatusItem) status_list;
    * }
    * </pre>
    */
   interface Reply
   {
      /**
       * <i>string msg_id</i>
       */
      int MSG_ID = 0;

      /**
       * <i>double person_id</i>
       */
      int PERSON_ID = 1;

      /**
       * <i>long person_update</i>
       */
      int PERSON_UPDATE = 2;

      /**
       * <i>double encounter_id</i>
       */
      int ENCOUNTER_ID = 3;

      /**
       * <i>long encounter_update</i>
       */
      int ENCOUNTER_UPDATE = 4;

      /**
       * <i>list (EntityItem) entity_list</i>
       */
      int ENTITY_LIST = 5;

      /**
       * 
       * <p><i>ENTITY_LIST_</i></p>
       *
       * <pre>
       * struct EntityItem
       * {
       *     string type;
       *     double id;
       * }
       * </pre>
       */
      interface ENTITY_LIST_
      {
         /**
          * <i>string type</i>
          */
         int TYPE = 0;

         /**
          * <i>double id</i>
          */
         int ID = 1;
      }

      /**
       * <i>long status</i>
       */
      int STATUS = 6;

      /**
       * <i>long status_detail</i>
       */
      int STATUS_DETAIL = 7;

      /**
       * <i>string status_text</i>
       */
      int STATUS_TEXT = 8;

      /**
       * <i>list (StatusItem) status_list</i>
       */
      int STATUS_LIST = 9;

      /**
       * 
       * <p><i>STATUS_LIST_</i></p>
       *
       * <pre>
       * struct StatusItem
       * {
       *     string status_code;
       *     short severity;
       *     list (MessageParameter) message_parameters;
       *     string status_message;
       *     list (dynamic) substatuses;
       * }
       * </pre>
       */
      interface STATUS_LIST_
      {
         /**
          * <i>string status_code</i>
          */
         int STATUS_CODE = 0;

         /**
          * <i>short severity</i>
          */
         int SEVERITY = 1;

         /**
          * <i>list (MessageParameter) message_parameters</i>
          */
         int MESSAGE_PARAMETERS = 2;

         /**
          * 
          * <p><i>MESSAGE_PARAMETERS_</i></p>
          *
          * <pre>
          * struct MessageParameter
          * {
          *     string parameter;
          * }
          * </pre>
          */
         interface MESSAGE_PARAMETERS_
         {
            /**
             * <i>string parameter</i>
             */
            int PARAMETER = 0;
         }

         /**
          * <i>string status_message</i>
          */
         int STATUS_MESSAGE = 3;

         /**
          * <i>list (dynamic) substatuses</i>
          */
         int SUBSTATUSES = 4;
      }
   }

   /**
    * 
    * <p><i>Request</i></p>
    *
    * <pre>
    * struct Request
    * {
    *     oeinfo oeinfo;
    *     list (longList) longList;
    *     list (doubleList) doubleList;
    *     list (stringList) stringList;
    *     message message;
    *     short status_list_level;
    * }
    * </pre>
    */
   interface Request
   {
      /**
       * <i>oeinfo oeinfo</i>
       */
      int OEINFO = 0;

      /**
       * 
       * <p><i>OEINFO_</i></p>
       *
       * <pre>
       * struct oeinfo
       * {
       *     double queue_id;
       *     string message_id;
       *     string tx_key;
       *     string esi_tx_key;
       *     short replay_flag;
       *     double si_message_log_id;
       * }
       * </pre>
       */
      interface OEINFO_
      {
         /**
          * <i>double queue_id</i>
          */
         int QUEUE_ID = 0;

         /**
          * <i>string message_id</i>
          */
         int MESSAGE_ID = 1;

         /**
          * <i>string tx_key</i>
          */
         int TX_KEY = 2;

         /**
          * <i>string esi_tx_key</i>
          */
         int ESI_TX_KEY = 3;

         /**
          * <i>short replay_flag</i>
          */
         int REPLAY_FLAG = 4;

         /**
          * <i>double si_message_log_id</i>
          */
         int SI_MESSAGE_LOG_ID = 5;
      }

      /**
       * <i>list (longList) longList</i>
       */
      int LONGLIST = 1;

      /**
       * 
       * <p><i>LONGLIST_</i></p>
       *
       * <pre>
       * struct longList
       * {
       *     string name;
       *     long value;
       * }
       * </pre>
       */
      interface LONGLIST_
      {
         /**
          * <i>string name</i>
          */
         int NAME = 0;

         /**
          * <i>long value</i>
          */
         int VALUE = 1;
      }

      /**
       * <i>list (doubleList) doubleList</i>
       */
      int DOUBLELIST = 2;

      /**
       * 
       * <p><i>DOUBLELIST_</i></p>
       *
       * <pre>
       * struct doubleList
       * {
       *     string name;
       *     double value;
       * }
       * </pre>
       */
      interface DOUBLELIST_
      {
         /**
          * <i>string name</i>
          */
         int NAME = 0;

         /**
          * <i>double value</i>
          */
         int VALUE = 1;
      }

      /**
       * <i>list (stringList) stringList</i>
       */
      int STRINGLIST = 3;

      /**
       * 
       * <p><i>STRINGLIST_</i></p>
       *
       * <pre>
       * struct stringList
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

      /**
       * <i>message message</i>
       */
      int MESSAGE = 4;

      /**
       * 
       * <p><i>MESSAGE_</i></p>
       *
       * <pre>
       * struct message
       * {
       *     short format;
       *     short encoding;
       *     asis message;
       * }
       * </pre>
       */
      interface MESSAGE_
      {
         /**
          * <i>short format</i>
          */
         int FORMAT = 0;

         /**
          * <i>short encoding</i>
          */
         int ENCODING = 1;

         /**
          * <i>asis message</i>
          */
         int MESSAGE = 2;
      }

      /**
       * <i>short status_list_level</i>
       */
      int STATUS_LIST_LEVEL = 5;
   }
}
