///CLOVER:OFF
package com.cerner.fsi.oen.plugin.template.bloodnet;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

public class BloodNetQueryTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-bloodnet-query.xml";

   public BloodNetQueryTemplate() throws TemplateException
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