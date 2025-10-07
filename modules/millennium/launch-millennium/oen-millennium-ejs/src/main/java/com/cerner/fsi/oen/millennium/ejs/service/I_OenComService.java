package com.cerner.fsi.oen.millennium.ejs.service;

/**
 * <p>
 * <i>I_OenComService</i> is an Enterprise Data Index.
 * </p>
 * <b><u>Request</u></b>
 * <p>
 * The <tt>OenComService</tt> strategy is used to support synchronous, remote procedure calls
 * <tt>(RPC)</tt> protocol, service calls to Java Open Engine <tt>(OEN)</tt>. The {@code
 * OenComService1} service, using message identifier <tt>1215270</tt>, provides a <tt>RPC</tt>
 * gateway to access a communication (com) server, using the message contract defined in the {@code
 * I_OenComService} index. The <tt>OenComService</tt> strategy uses a service mapping concept of
 * service: class, type, and sub-type. The service mappings will link to a defined com channel,
 * supported on a com sever. There are no restrictions on the naming conventions, but the following
 * is an example of a current implementation for an immunization history query:
 * </p>
 * <ul>
 * <li>Class - <tt>HL7V2</tt></li>
 * <li>Type - <tt>REQUEST_IMMUNIZATION_HISTORY</tt></li>
 * <li>Sub-type - <tt>ALASKA_VACTRAK</tt></li>
 * </ul>
 * <p>
 * The service mappings can contain wild cards for scenarios where one com channel can support
 * multiple destination end-points. In the case where a single destination can be used as an
 * intermediary router, a com channel could be defined with the following service mapping values:
 * </p>
 * <ul>
 * <li>Class - <tt>HL7V2</tt></li>
 * <li>Type - <tt>REQUEST_IMMUNIZATION_HISTORY</tt></li>
 * <li>Sub-type - <tt>*</tt></li>
 * </ul>
 * <p>
 * The {@code I_OenComService} index defines two optional values: {@code message_id}, and {@code
 * contributor_alias}. If the message identifier is valued, the value should be a <tt>UUID</tt>, and
 * if not valued Java <tt>OEN</tt> will assign a value, which will be returned in the reply. The
 * contributor alias should contain a sending system identifier, for an application or com channel
 * that invoked the service, and if not valued will be ignored. The {@code String}, {@code Long},
 * and {@code Double} lists should contain message header name/value pairs that are related to the
 * message. These values can be used for auditing, P2 sentinel, or other functionality like
 * <tt>HTTP</tt> form parameters. The message header names should be prefixed with the predicate
 * i.e. <tt>oen.iis</tt>. See the <a
 * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a> link for
 * more information.
 * </p>
 * <p>
 * The {@code payload} will contain the payload being requested to be sent to a destination. The
 * corresponding payload encoding should be populated, so the payload can be transformed from a
 * {@code byte} array into a {@code String} if required.
 * </p>
 * <b><u>Reply</u></b>
 * <p>
 * The service returns an overall status of the reply, resulting in one of the following string
 * literal values:
 * </p>
 * <ul>
 * <li><tt>SUCCESS</tt></li>
 * <li><tt>PARTIAL</tt></li>
 * <li><tt>FAILURE</tt></li>
 * </ul>
 * <p>
 * In addition a corresponding <tt>optional</tt> list of sub statuses that provide additional
 * context to the overall status of the transaction can be returned. The sub status will provide a
 * refinement of the overall transaction, and contain an optional sub status code, but a required
 * sub status text. If the sub status code is valued, the code can be used to make programmatic
 * decisions in relationship to the overall status. The required sub status text will always be
 * valued, and can contain text in relation to the overall success, partial success, or failure of
 * the transaction.
 * </p>
 * <p>
 * If the message identifier was valued in the request, that value will be reflected in the reply,
 * otherwise the value assigned by Java OEN will be returned.
 * </p>
 * <p>
 * The reply will also return {@code String}, {@code Long}, and {@code Double} lists that will
 * contain message header name/value pairs that are related to the response. The message header
 * names will be prefixed with the predicate i.e. <tt>oen.iis</tt>. See the <a
 * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a> link for
 * more information.
 * </p>
 * <p>
 * The reply {@code payload} will contain the payload being returned from the destination. The
 * corresponding payload encoding should be populated, so the payload can be transformed from a
 * {@code byte} array into a {@code String} if required.
 * </p>
 * <p>
 * Indexes for the <tt><b>Reply</b></tt> of STRUCT type.
 * </p>
 * <pre>
 * status                               STRING
 * sub_statuses                         LIST
 *   sub_status_code                      STRING
 *   sub_status_text                      STRING
 * message_id                           STRING
 * class                                STRING
 * type                                 STRING
 * subtype                              STRING
 * subtype_detail                       STRING
 * string_list                          LIST
 *   name                                 STRING
 *   value                                STRING
 * long_list                            LIST
 *   name                                 STRING
 *   value                                LONG
 * double_list                          LIST
 *   name                                 STRING
 *   value                                DOUBLE
 * payload_encoding                     STRING
 * payload                              ASIS
 * </pre>
 *
 * <p>
 * Indexes for the <tt><b>Request</b></tt> of STRUCT type.
 * </p>
 *
 * <pre>
 * message_id                           STRING
 * contributor_alias                    STRING
 * class                                STRING
 * type                                 STRING
 * subtype                              STRING
 * subtype_detail                       STRING
 * string_list                          LIST
 *   name                                 STRING
 *   value                                STRING
 * long_list                            LIST
 *   name                                 STRING
 *   value                                LONG
 * double_list                          LIST
 *   name                                 STRING
 *   value                                DOUBLE
 * payload_encoding                     STRING
 * payload                              ASIS
 * </pre>
 *
 * @author com.cerner.system.enterprise.tools.data.DataIndexGenerator (Revision: 53533)
 */
public interface I_OenComService
{

   /**
    * <p>
    * <i>Reply</i>
    * </p>
    * 
    * <pre>
    * struct Reply
    * {
    *     string status;
    *     list (SubStatus) sub_statuses;
    *     string message_id;
    *     string class;
    *     string type;
    *     string subtype;
    *     string subtype_detail;
    *     list (StringList) string_list;
    *     list (LongList) long_list;
    *     list (DoubleList) double_list;
    *     string payload_encoding;
    *     asis payload;
    * }
    * </pre>
    */
   interface Reply
   {
      /**
       * The overall status of the reply, resulting in one of the following string literal values:
       * <ul>
       * <li>SUCCESS</li>
       * <li>PARTIAL</li>
       * <li>FAILURE</li>
       * </ul>
       */
      int STATUS = 0;
      /**
       * The <tt>optional</tt> list of sub statuses, that provides additional context to the overall
       * status of the transaction.
       */
      int SUB_STATUSES = 1;

      /**
       * <p>
       * <i>SUB_STATUSES_</i>
       * </p>
       * 
       * <pre>
       * struct SubStatus
       * {
       *     string sub_status_code;
       *     string sub_status_text;
       * }
       * </pre>
       */
      interface SUB_STATUSES_
      {
         /**
          * The <tt>optional</tt> sub status code, that provides additional context to the overall
          * status of the transaction.
          */
         int SUB_STATUS_CODE = 0;
         /**
          * A message containing the sub status text, that provides additional context to the
          * overall status of the transaction.
          */
         int SUB_STATUS_TEXT = 1;
      }

      /**
       * The unique message identifier assigned to the message. If a message identifier was passed
       * in the request this will be that value, otherwise the message identifier was generated by
       * OEN. This is typically a UUID.
       */
      int MESSAGE_ID = 2;
      /**
       * The service class identifies the transaction class, for the resolved com channel.
       */
      int CLASS = 3;
      /**
       * The service type identifies the transaction type, for the resolved com channel.
       */
      int TYPE = 4;
      /**
       * The service sub-type identifies the transaction sub-type, for the resolved com channel.
       */
      int SUBTYPE = 5;
      /**
       * The service sub-type details describes additional details of the transaction sub-type, for
       * the resolved com channel.
       */
      int SUBTYPE_DETAIL = 6;
      /**
       * Generic list of string name/value pairs that are related to the message. See the <a
       * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a>
       * link for more information.
       */
      int STRING_LIST = 7;

      /**
       * <p>
       * <i>STRING_LIST_</i>
       * </p>
       * 
       * <pre>
       * struct StringList
       * {
       *     string name;
       *     string value;
       * }
       * </pre>
       */
      interface STRING_LIST_
      {
         /**
          * The header name/meaning.
          */
         int NAME = 0;
         /**
          * The corresponding string value.
          */
         int VALUE = 1;
      }

      /**
       * Generic list of long name/value pairs that are related to the message. See the <a
       * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a>
       * link for more information.
       */
      int LONG_LIST = 8;

      /**
       * <p>
       * <i>LONG_LIST_</i>
       * </p>
       * 
       * <pre>
       * struct LongList
       * {
       *     string name;
       *     long value;
       * }
       * </pre>
       */
      interface LONG_LIST_
      {
         /**
          * The header name/meaning.
          */
         int NAME = 0;
         /**
          * The corresponding long value.
          */
         int VALUE = 1;
      }

      /**
       * Generic list of double name/value pairs that are related to the message. See the <a
       * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a>
       * link for more information.
       */
      int DOUBLE_LIST = 9;

      /**
       * <p>
       * <i>DOUBLE_LIST_</i>
       * </p>
       * 
       * <pre>
       * struct DoubleList
       * {
       *     string name;
       *     double value;
       * }
       * </pre>
       */
      interface DOUBLE_LIST_
      {
         /**
          * The header name/meaning.
          */
         int NAME = 0;
         /**
          * The corresponding double value.
          */
         int VALUE = 1;
      }

      /**
       * A string that represents the encoding of the payload.
       */
      int PAYLOAD_ENCODING = 10;
      /**
       * The {@code byte} array representation of the response payload.
       */
      int PAYLOAD = 11;
   }

   /**
    * <p>
    * <i>Request</i>
    * </p>
    * 
    * <pre>
    * struct Request
    * {
    *     string message_id;
    *     string contributor_alias;
    *     string class;
    *     string type;
    *     string subtype;
    *     string subtype_detail;
    *     list (StringList) string_list;
    *     list (LongList) long_list;
    *     list (DoubleList) double_list;
    *     string payload_encoding;
    *     asis payload;
    * }
    * </pre>
    */
   interface Request
   {
      /**
       * Message id is an optional field that the caller can use to assign an unique id to the
       * message for Open Engine to use in logging for auditing/troubleshooting purposes. If setting
       * this, it is recommended that this be an <tt>UUID</tt>.
       */
      int MESSAGE_ID = 0;
      /**
       * The contributor alias identifies an application or com channel that invoked the service.
       */
      int CONTRIBUTOR_ALIAS = 1;
      /**
       * The service class identifies the transaction class, used for routing purposes to locate a
       * com channel.
       */
      int CLASS = 2;
      /**
       * The service type identifies the transaction type, used for routing purposes to locate a com
       * channel.
       */
      int TYPE = 3;
      /**
       * The service sub-type identifies the transaction sub-type, used for routing purposes to
       * locate a com channel.
       */
      int SUBTYPE = 4;
      /**
       * The service sub-type details describes additional details of the transaction sub-type, used
       * for routing purposes to locate a com channel.
       */
      int SUBTYPE_DETAIL = 5;
      /**
       * Generic list of string name/value pairs that are related to the message. See the <a
       * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a>
       * link for more information.
       */
      int STRING_LIST = 6;

      /**
       * <p>
       * <i>STRING_LIST_</i>
       * </p>
       * 
       * <pre>
       * struct StringList
       * {
       *     string name;
       *     string value;
       * }
       * </pre>
       */
      interface STRING_LIST_
      {
         /**
          * The header name/meaning.
          */
         int NAME = 0;
         /**
          * The corresponding string value.
          */
         int VALUE = 1;
      }

      /**
       * Generic list of long name/value pairs that are related to the message. See the <a
       * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a>
       * link for more information.
       */
      int LONG_LIST = 7;

      /**
       * <p>
       * <i>LONG_LIST_</i>
       * </p>
       * 
       * <pre>
       * struct LongList
       * {
       *     string name;
       *     long value;
       * }
       * </pre>
       */
      interface LONG_LIST_
      {
         /**
          * The header name/meaning.
          */
         int NAME = 0;
         /**
          * The corresponding long value.
          */
         int VALUE = 1;
      }

      /**
       * Generic list of double name/value pairs that are related to the message. See the <a
       * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a>
       * link for more information.
       */
      int DOUBLE_LIST = 8;

      /**
       * <p>
       * <i>DOUBLE_LIST_</i>
       * </p>
       * 
       * <pre>
       * struct DoubleList
       * {
       *     string name;
       *     double value;
       * }
       * </pre>
       */
      interface DOUBLE_LIST_
      {
         /**
          * The header name/meaning.
          */
         int NAME = 0;
         /**
          * The corresponding double value.
          */
         int VALUE = 1;
      }

      /**
       * A string that represents the encoding of the payload.
       */
      int PAYLOAD_ENCODING = 9;
      /**
       * The {@code byte} array representation of the request payload.
       */
      int PAYLOAD = 10;
   }
}