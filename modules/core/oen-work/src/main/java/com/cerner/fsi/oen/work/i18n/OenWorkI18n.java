package com.cerner.fsi.oen.work.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenWorkI18n extends BaseOenI18nFactory
{
   private static final OenWorkI18n instance = new OenWorkI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
