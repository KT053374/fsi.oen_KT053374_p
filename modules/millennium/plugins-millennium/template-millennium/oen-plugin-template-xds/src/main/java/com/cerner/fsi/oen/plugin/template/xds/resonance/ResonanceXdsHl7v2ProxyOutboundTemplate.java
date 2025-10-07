package com.cerner.fsi.oen.plugin.template.xds.resonance;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ResonanceXdsHl7v2ProxyOutboundTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-res-xds-hl7v2-proxy.xml";

   public ResonanceXdsHl7v2ProxyOutboundTemplate() throws TemplateException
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
