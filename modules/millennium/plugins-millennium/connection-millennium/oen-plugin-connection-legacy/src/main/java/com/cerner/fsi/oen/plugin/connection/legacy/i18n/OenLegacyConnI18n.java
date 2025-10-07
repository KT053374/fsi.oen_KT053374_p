package com.cerner.fsi.oen.plugin.connection.legacy.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenLegacyConnI18n extends BaseOenI18nFactory
{
   private static final OenLegacyConnI18n instance = new OenLegacyConnI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
