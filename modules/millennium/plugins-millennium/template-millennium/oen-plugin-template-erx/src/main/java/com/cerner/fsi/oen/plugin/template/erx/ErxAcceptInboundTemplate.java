package com.cerner.fsi.oen.plugin.template.erx;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

/**
 * @author [System Integration]
 */
public class ErxAcceptInboundTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-erx-accept-http.xml";

   public ErxAcceptInboundTemplate() throws TemplateException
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
