package com.cerner.fsi.oen.http.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenHttpI18n extends BaseOenI18nFactory
{
   private static final OenHttpI18n instance = new OenHttpI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
