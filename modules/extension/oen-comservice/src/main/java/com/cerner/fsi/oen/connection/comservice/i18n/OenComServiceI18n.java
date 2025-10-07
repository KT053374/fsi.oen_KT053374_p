package com.cerner.fsi.oen.connection.comservice.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenComServiceI18n extends BaseOenI18nFactory
{
   private static final OenComServiceI18n instance = new OenComServiceI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
