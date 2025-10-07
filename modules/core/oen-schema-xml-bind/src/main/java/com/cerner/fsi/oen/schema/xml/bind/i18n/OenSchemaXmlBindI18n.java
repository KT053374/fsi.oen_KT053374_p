package com.cerner.fsi.oen.schema.xml.bind.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenSchemaXmlBindI18n extends BaseOenI18nFactory
{
   private static final OenSchemaXmlBindI18n instance = new OenSchemaXmlBindI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
