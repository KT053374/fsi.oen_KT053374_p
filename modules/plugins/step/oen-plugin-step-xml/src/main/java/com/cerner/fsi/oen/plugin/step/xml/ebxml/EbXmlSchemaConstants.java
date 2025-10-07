package com.cerner.fsi.oen.plugin.step.xml.ebxml;

public interface EbXmlSchemaConstants
{
   String JAXB_CONTEXT_PATH_LCM = oasis.names.tc.ebxml_regrep.xsd.lcm._3.ObjectFactory.class.getPackage().getName();

   String JAXB_CONTEXT_PATH_RIM = oasis.names.tc.ebxml_regrep.xsd.rim._3.ObjectFactory.class.getPackage().getName();

   String JAXB_CONTEXT_PATH_RS = oasis.names.tc.ebxml_regrep.xsd.rs._3.ObjectFactory.class.getPackage().getName();

   String[] JAXB_CONTEXT_PATH = new String[] { JAXB_CONTEXT_PATH_LCM, JAXB_CONTEXT_PATH_RIM, JAXB_CONTEXT_PATH_RS };

   String NAMESPACE_RS = "urn:oasis:names:tc:ebxml-regrep:xsd:rs:3.0";

   String NAMESPACE_RIM = "urn:oasis:names:tc:ebxml-regrep:xsd:rim:3.0";

   String NAMESPACE_LCM = "urn:oasis:names:tc:ebxml-regrep:xsd:lcm:3.0";

   String RESPONSE_STATUS_TYPE_FAILURE = "urn:oasis:names:tc:ebxml-regrep:ResponseStatusType:Failure";

   String RESPONSE_STATUS_TYPE_SUCCESS = "urn:oasis:names:tc:ebxml-regrep:ResponseStatusType:Success";

   String ASSOCIATION_TYPE_HAS_MEMBER = "urn:oasis:names:tc:ebxml-regrep:AssociationType:HasMember";

   String OBJECT_TYPE_ASSOCIATION = "urn:oasis:names:tc:ebxml-regrep:ObjectType:RegistryObject:Association";

   String STATUS_TYPE_APPROVED = "urn:oasis:names:tc:ebxml-regrep:StatusType:Approved";

   String STATUS_TYPE_DEPRECATED = "urn:oasis:names:tc:ebxml-regrep:StatusType:Deprecated";
}
