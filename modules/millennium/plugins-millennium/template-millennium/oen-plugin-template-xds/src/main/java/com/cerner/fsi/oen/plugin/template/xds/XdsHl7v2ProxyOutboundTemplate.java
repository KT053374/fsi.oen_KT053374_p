package com.cerner.fsi.oen.plugin.template.xds;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsHl7v2ProxyOutboundTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-xds-hl7v2-proxy.xml";

   public XdsHl7v2ProxyOutboundTemplate() throws TemplateException
   {
   }

   /**
    * @see com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate#getXmlFileName()
    */
   @Override
   protected String getXmlFileName()
   {
      return FILE_NAME;
   }
}
