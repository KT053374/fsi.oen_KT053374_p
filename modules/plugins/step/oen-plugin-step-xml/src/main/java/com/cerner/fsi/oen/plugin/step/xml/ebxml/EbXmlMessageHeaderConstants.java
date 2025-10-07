package com.cerner.fsi.oen.plugin.step.xml.ebxml;

public interface EbXmlMessageHeaderConstants
{
   String MESSAGE_HEADER_PREDICATE_EBXML = "oen.ebxml.";

   String MESSAGE_HEADER_EBXML_RESPONSE_STATUS = "oen.ebxml.response.status";

   String MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES = "oen.ebxml.response.error.codes";

   String MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS = "oen.ebxml.response.error.code_contexts";

   String MESSAGE_HEADER_EBXML_RESPONSE_SUCCESS = "oen.ebxml.response.success";

   String MESSAGE_HEADER_EBXML_RESPONSE_DISPOSITION = "oen.ebxml.response.disposition";

   interface EbXmlQueryMessageHeaderConstants
   {
      String MESSAGE_HEADER_PREDICATE_EBXML_QUERY = "oen.ebxml.query.";

      String MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM = "oen.ebxml.query.param.";

      String MESSAGE_HEADER_EBXML_QUERY_NAME = "oen.ebxml.query.name";

      String MESSAGE_HEADER_EBXML_QUERY_URN = "oen.ebxml.query.urn";

      String MESSAGE_HEADER_EBXML_QUERY_HOME = "oen.ebxml.query.home";

      String MESSAGE_HEADER_EBXML_QUERY_HOMES = "oen.ebxml.query.homes";

      String MESSAGE_HEADER_EBXML_QUERY_RETURN_TYPE = "oen.ebxml.query.return_type";
   }
}
