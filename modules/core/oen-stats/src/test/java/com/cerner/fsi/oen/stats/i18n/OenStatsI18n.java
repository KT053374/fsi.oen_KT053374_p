package com.cerner.fsi.oen.stats.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenStatsI18n extends BaseOenI18nFactory
{
   private static final OenStatsI18n instance = new OenStatsI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}