package com.cerner.fsi.oen.plugin.connection.webservice;

public interface WebserviceClientMessageHeadersConstants
{
   String MESSAGE_HEADER_PREDICATE_SOAP = "oen.soap.";

   String MESSAGE_HEADER_PREDICATE_SOAP_URI_PATH_VARS = "oen.soap.uri_path_vars.";

   String MESSAGE_HEADER_SOAP_ACTION = MESSAGE_HEADER_PREDICATE_SOAP + "action";

   String MESSAGE_HEADER_SOAP_SECURITY_SIGN_ALIAS = MESSAGE_HEADER_PREDICATE_SOAP + "sig_alias";
   
   String MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY = "oen.soap.ws.security.";

   String MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY_USER = MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY + "user";

   String MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY_PASSWORD = MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY + "password";
}
