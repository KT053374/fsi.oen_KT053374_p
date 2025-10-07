package com.cerner.fsi.oen.plugin.connection.http.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenHttpConnI18n extends BaseOenI18nFactory
{
   private static final OenHttpConnI18n instance = new OenHttpConnI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
