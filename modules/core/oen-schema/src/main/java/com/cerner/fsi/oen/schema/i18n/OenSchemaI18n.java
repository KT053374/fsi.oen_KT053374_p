package com.cerner.fsi.oen.schema.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenSchemaI18n extends BaseOenI18nFactory
{
   private static final OenSchemaI18n instance = new OenSchemaI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
