package com.cerner.fsi.oen.config.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenConfigI18n extends BaseOenI18nFactory
{
   private static final OenConfigI18n instance = new OenConfigI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
