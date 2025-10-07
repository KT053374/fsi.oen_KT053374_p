package com.cerner.fsi.oen.plugin.template.haad;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

public class HaadFileRetrievalOutboundTemplate extends BaseXmlOenTemplate
{
   public static final String FILE_NAME = "oen-template-definition-haad-file-retrieval.xml";

   public HaadFileRetrievalOutboundTemplate() throws TemplateException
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