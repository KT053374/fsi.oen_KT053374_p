/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.template.xml;

import java.net.URL;

import com.cerner.fsi.oen.model.template.BaseOenTemplate;
import com.cerner.fsi.oen.model.template.definition.TemplateException;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseXmlOenTemplate extends BaseOenTemplate
{
   public BaseXmlOenTemplate() throws TemplateException
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseOenTemplate#getEntityName()
    */
   @Override
   protected String getEntityName()
   {
      Class<?> clazz = getClass();
      String path = clazz.getPackage().getName().replace('.', '/') + '/' + getXmlFileName();
      URL url = getClass().getClassLoader().getResource(path);

      return url != null ? url.toExternalForm() : null;
   }

   /**
    * @return filename of xml template definition
    */
   protected abstract String getXmlFileName();

   /**
    * @see com.cerner.fsi.oen.model.template.BaseOenTemplate#getTemplateUriString(java.lang.String)
    */
   @Override
   protected String getTemplateUriString(String entityName)
   {
      return entityName;
   }
}
