package com.cerner.fsi.oen.plugin.template.iis;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

public class ImmunizationHistoryQueryOutboundHubTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-iis-query-hub.xml";

   public ImmunizationHistoryQueryOutboundHubTemplate() throws TemplateException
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