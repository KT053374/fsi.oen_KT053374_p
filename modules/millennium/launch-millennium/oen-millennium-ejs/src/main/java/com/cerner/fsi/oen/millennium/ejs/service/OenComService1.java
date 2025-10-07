package com.cerner.fsi.oen.millennium.ejs.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.system.enterprise.server.ServerException;
import com.cerner.system.enterprise.server.ServerReply;
import com.cerner.system.enterprise.server.ServerRequest;

/**
 * <p>
 * <i>OenComService</i> is an Enterprise Server implementation for the OenComService.
 * </p>
 * 
 * @author com.cerner.system.enterprise.tools.server.ServerGenerator (Revision: 53533)
 */
public class OenComService1 extends BaseOenComService
{
   private static final Logger log = LoggerFactory.getLogger(OenComService1.class);

   /**
    * <p>
    * Handler for the OenComService1 messages.
    * </p>
    * <b><u>Request</u></b>
    * <p>
    * The <tt>OenComService</tt> strategy is used to support synchronous, remote procedure calls
    * <tt>(RPC)</tt> protocol, service calls to Java Open Engine <tt>(OEN)</tt>. The
    * {@code OenComService1} service, using message identifier <tt>1215270</tt>, provides a
    * <tt>RPC</tt> gateway to access a communication (com) server, using the message contract
    * defined in the {@code I_OenComService} index. The <tt>OenComService</tt> strategy uses a
    * service mapping concept of service: class, type, and sub-type. The service mappings will link
    * to a defined com channel, supported on a com sever. There are no restrictions on the naming
    * conventions, but the following is an example of a current implementation for an immunization
    * history query:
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
    * The {@code I_OenComService} index defines two optional values: {@code message_id}, and
    * {@code contributor_alias}. If the message identifier is valued, the value should be a
    * <tt>UUID</tt>, and if not valued Java <tt>OEN</tt> will assign a value, which will be returned
    * in the reply. The contributor alias should contain a sending system identifier, for an
    * application or com channel that invoked the service, and if not valued will be ignored. The
    * {@code String}, {@code Long}, and {@code Double} lists should contain message header
    * name/value pairs that are related to the message. These values can be used for auditing, P2
    * sentinel, or other functionality like <tt>HTTP</tt> form parameters. The message header names
    * should be prefixed with the predicate i.e. <tt>oen.iis</tt>. See the <a
    * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a> link
    * for more information.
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
    * context to the overall status of the transaction can be returned. The sub status will provide
    * a refinement of the overall transaction, and contain an optional sub status code, but a
    * required sub status text. If the sub status code is valued, the code can be used to make
    * programmatic decisions in relationship to the overall status. The required sub status text
    * will always be valued, and can contain text in relation to the overall success, partial
    * success, or failure of the transaction.
    * </p>
    * <p>
    * If the message identifier was valued in the request, that value will be reflected in the
    * reply, otherwise the value assigned by Java OEN will be returned.
    * </p>
    * <p>
    * The reply will also return {@code String}, {@code Long}, and {@code Double} lists that will
    * contain message header name/value pairs that are related to the response. The message header
    * names will be prefixed with the predicate i.e. <tt>oen.iis</tt>. See the <a
    * href="http://vmfsidev1/fsi_wiki/index.php/OEN:CernerAreaValues">OEN CernerAreaValues</a> link
    * for more information.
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
    */
   public void handleOenComService1(ServerRequest request, ServerReply reply) throws ServerException
   {
      handleService(request, reply);
   }

   @Override
   public Logger getLogger()
   {
      return log;
   }

}
