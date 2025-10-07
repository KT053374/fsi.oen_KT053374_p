package com.cerner.fsi.oen.common.i18n;

public class OenCommonI18n extends BaseOenI18nFactory
{
   private static final OenCommonI18n instance = new OenCommonI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
