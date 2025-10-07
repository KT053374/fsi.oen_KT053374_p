package com.cerner.fsi.oen.plugin.connection.comservice.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenComServiceConnI18n extends BaseOenI18nFactory
{
   private static final OenComServiceConnI18n instance = new OenComServiceConnI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
