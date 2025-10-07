package com.cerner.fsi.oen.plugin.template.xds.resonance;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ResonanceXdsRegisterOutboundTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-res-xds-register.xml";

   public ResonanceXdsRegisterOutboundTemplate() throws TemplateException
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
